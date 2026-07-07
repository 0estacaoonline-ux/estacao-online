package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.net.wifi.WifiManager
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.util.Log
import com.example.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AudioPlaybackService : Service() {

    private var mediaSession: MediaSession? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var wifiLock: WifiManager.WifiLock? = null
    private var audioManager: AudioManager? = null
    private var isPlayingState = false

    // Native MediaPlayer for continuous background playback
    private var mediaPlayer: android.media.MediaPlayer? = null
    private var currentStreamUrl: String? = null

    // Metadata states
    private var currentTitle = "Estação Online"
    private var currentArtist = "Sintonizada • Ao Vivo"
    private var currentArtwork: Bitmap? = null

    // Coroutine Scope for loading cover art image in the background
    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(Dispatchers.Main + serviceJob)

    companion object {
        private const val TAG = "AudioPlaybackService"
        private const val NOTIFICATION_ID = 202
        private const val CHANNEL_ID = "estacao_audio_playback_channel"

        const val ACTION_PLAY = "com.example.action.PLAY"
        const val ACTION_PAUSE = "com.example.action.PAUSE"
        const val ACTION_STOP = "com.example.action.STOP"
        const val ACTION_UPDATE_METADATA = "com.example.action.UPDATE_METADATA"
        
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_ARTIST = "extra_artist"
        const val EXTRA_ALBUM = "extra_album"
        const val EXTRA_ARTWORK_URL = "extra_artwork_url"
        const val EXTRA_STREAM_URL = "extra_stream_url"
        
        // Broadcast for communicating state back to WebView
        const val ACTION_STATE_CHANGED = "com.example.action.STATE_CHANGED"
        const val ACTION_SYNC_STATE = "com.example.action.SYNC_STATE"
        const val EXTRA_IS_PLAYING = "extra_is_playing"
        
        var isServiceRunning = false
            private set
    }

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "Creating AudioPlaybackService")
        isServiceRunning = true
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager

        setupMediaSession()
        acquireLocks()
        requestAudioFocus()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        Log.d(TAG, "onStartCommand action: $action")
        
        when (action) {
            ACTION_PLAY -> handlePlay(intent)
            ACTION_PAUSE -> handlePause()
            ACTION_STOP -> handleStop()
            ACTION_UPDATE_METADATA -> handleUpdateMetadata(intent)
            ACTION_SYNC_STATE -> sendStateBroadcast(isPlayingState)
        }
        
        return START_NOT_STICKY
    }

    private fun setupMediaSession() {
        mediaSession = MediaSession(this, "EstacaoMediaSession").apply {
            setCallback(object : MediaSession.Callback() {
                override fun onPlay() {
                    super.onPlay()
                    handlePlay(null)
                    sendStateBroadcast(true)
                }

                override fun onPause() {
                    super.onPause()
                    handlePause()
                    sendStateBroadcast(false)
                }

                override fun onStop() {
                    super.onStop()
                    handleStop()
                }
            })
            isActive = true
        }
        updateMediaSessionMetadata()
    }

    private fun requestAudioFocus(): Boolean {
        if (audioManager == null) return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAcceptsDelayedFocusGain(true)
                .setOnAudioFocusChangeListener { focusChange ->
                    if (focusChange == AudioManager.AUDIOFOCUS_LOSS || focusChange == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) {
                        handlePause()
                        sendStateBroadcast(false)
                    }
                }
                .build()
            audioManager!!.requestAudioFocus(focusRequest) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        } else {
            @Suppress("DEPRECATION")
            audioManager!!.requestAudioFocus(
                { focusChange ->
                    if (focusChange == AudioManager.AUDIOFOCUS_LOSS || focusChange == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) {
                        handlePause()
                        sendStateBroadcast(false)
                    }
                },
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN
            ) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        }
    }

    private fun acquireLocks() {
        try {
            val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
            wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Estacao:AudioWakeLock").apply {
                acquire(3600 * 1000L) // 1 hour safety timeout
            }

            val wm = getSystemService(Context.WIFI_SERVICE) as WifiManager
            wifiLock = wm.createWifiLock(WifiManager.WIFI_MODE_FULL_HIGH_PERF, "Estacao:AudioWifiLock").apply {
                acquire()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error acquiring locks", e)
        }
    }

    private fun playStream(url: String) {
        if (url.isEmpty()) return
        Log.d(TAG, "playStream called with URL: $url")
        
        if (mediaPlayer != null && url == currentStreamUrl) {
            if (!mediaPlayer!!.isPlaying) {
                try {
                    mediaPlayer!!.start()
                    isPlayingState = true
                    updatePlaybackState(PlaybackState.STATE_PLAYING)
                    updateNotification()
                } catch (e: Exception) {
                    Log.e(TAG, "Error resuming MediaPlayer", e)
                }
            }
            return
        }

        releaseMediaPlayer()
        currentStreamUrl = url

        try {
            mediaPlayer = android.media.MediaPlayer().apply {
                setWakeMode(applicationContext, PowerManager.PARTIAL_WAKE_LOCK)
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(url)
                setOnPreparedListener { mp ->
                    Log.d(TAG, "MediaPlayer prepared, starting playback")
                    try {
                        mp.start()
                        isPlayingState = true
                        updatePlaybackState(PlaybackState.STATE_PLAYING)
                        updateNotification()
                        sendStateBroadcast(true)
                    } catch (e: Exception) {
                        Log.e(TAG, "Error starting playback in onPrepared", e)
                    }
                }
                setOnErrorListener { mp, what, extra ->
                    Log.e(TAG, "MediaPlayer error: what=$what, extra=$extra")
                    isPlayingState = false
                    updatePlaybackState(PlaybackState.STATE_ERROR)
                    updateNotification()
                    sendStateBroadcast(false)
                    true
                }
                setOnCompletionListener {
                    Log.d(TAG, "MediaPlayer stream completed")
                    isPlayingState = false
                    updatePlaybackState(PlaybackState.STATE_STOPPED)
                    updateNotification()
                    sendStateBroadcast(false)
                }
                prepareAsync()
            }

            isPlayingState = true
            updatePlaybackState(PlaybackState.STATE_BUFFERING)
            updateNotification()
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing MediaPlayer with url: $url", e)
        }
    }

    private fun releaseMediaPlayer() {
        try {
            mediaPlayer?.let {
                if (it.isPlaying) {
                    it.stop()
                }
                it.release()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error releasing MediaPlayer", e)
        } finally {
            mediaPlayer = null
        }
    }

    private fun handlePlay(intent: Intent?) {
        isPlayingState = true
        requestAudioFocus()
        
        val url = "https://stm11.xcast.com.br:9536/stream"
        
        if (mediaPlayer != null && currentStreamUrl == url) {
            try {
                mediaPlayer!!.start()
                updatePlaybackState(PlaybackState.STATE_PLAYING)
                updateNotification()
                sendStateBroadcast(true)
            } catch (e: java.lang.Exception) {
                Log.e(TAG, "Error resuming MediaPlayer in handlePlay", e)
            }
        } else {
            playStream(url)
        }

        val notification = buildNotification(isPlayingState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIFICATION_ID, notification, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun handlePause() {
        try {
            mediaPlayer?.let {
                if (it.isPlaying) {
                    it.pause()
                }
            }
        } catch (e: java.lang.Exception) {
            Log.e(TAG, "Error pausing MediaPlayer", e)
        }
        isPlayingState = false
        updatePlaybackState(PlaybackState.STATE_PAUSED)
        updateNotification()
        
        // Stop foreground but keep notification
        stopForeground(false)
        
        // Broadcast state change to WebView
        sendStateBroadcast(false)
    }

    private fun handleStop() {
        isPlayingState = false
        isServiceRunning = false
        mediaSession?.isActive = false
        mediaSession?.release()
        
        releaseMediaPlayer()
        
        wakeLock?.let { if (it.isHeld) it.release() }
        wifiLock?.let { if (it.isHeld) it.release() }
        
        stopForeground(true)
        stopSelf()
    }

    private fun updateNotification() {
        val notification = buildNotification(isPlayingState)
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    private fun handleUpdateMetadata(intent: Intent?) {
        val title = intent?.getStringExtra(EXTRA_TITLE) ?: return
        val artist = intent.getStringExtra(EXTRA_ARTIST) ?: ""
        val artworkUrl = intent.getStringExtra(EXTRA_ARTWORK_URL) ?: ""

        if (title.isEmpty() || (title == currentTitle && artist == currentArtist && artworkUrl.isEmpty())) {
            return
        }

        currentTitle = title
        currentArtist = if (artist.isNotEmpty()) artist else "Sintonizada • Ao Vivo"

        // Update Media Session Metadata instantly with text info
        updateMediaSessionMetadata()

        // Force a notification update if we are playing or in foreground
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, buildNotification(isPlayingState))

        // Asynchronously load artwork if a URL is provided
        if (artworkUrl.isNotEmpty()) {
            serviceScope.launch {
                try {
                    val bitmap = loadBitmapFromUrl(artworkUrl)
                    if (bitmap != null) {
                        currentArtwork = bitmap
                        updateMediaSessionMetadata()
                        notificationManager.notify(NOTIFICATION_ID, buildNotification(isPlayingState))
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error loading artwork from URL: $artworkUrl", e)
                }
            }
        }
    }

    private suspend fun loadBitmapFromUrl(url: String): Bitmap? = withContext(Dispatchers.IO) {
        try {
            val imageLoader = coil.ImageLoader(this@AudioPlaybackService)
            val request = coil.request.ImageRequest.Builder(this@AudioPlaybackService)
                .data(url)
                .allowHardware(false) // Required to get Bitmap for notifications
                .build()
            val result = imageLoader.execute(request)
            if (result is coil.request.SuccessResult) {
                (result.drawable as? BitmapDrawable)?.bitmap
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load bitmap from url: $url", e)
            null
        }
    }

    private fun updateMediaSessionMetadata() {
        val metadataBuilder = android.media.MediaMetadata.Builder()
            .putString(android.media.MediaMetadata.METADATA_KEY_TITLE, currentTitle)
            .putString(android.media.MediaMetadata.METADATA_KEY_ARTIST, currentArtist)
            
        currentArtwork?.let {
            metadataBuilder.putBitmap(android.media.MediaMetadata.METADATA_KEY_ALBUM_ART, it)
            metadataBuilder.putBitmap(android.media.MediaMetadata.METADATA_KEY_DISPLAY_ICON, it)
            metadataBuilder.putBitmap(android.media.MediaMetadata.METADATA_KEY_ART, it)
        }
        
        mediaSession?.setMetadata(metadataBuilder.build())
    }

    private fun updatePlaybackState(state: Int) {
        val actions = PlaybackState.ACTION_STOP
                
        val stateBuilder = PlaybackState.Builder()
            .setActions(actions)
            .setState(state, PlaybackState.PLAYBACK_POSITION_UNKNOWN, 1.0f)
            
        mediaSession?.setPlaybackState(stateBuilder.build())
    }

    private fun sendStateBroadcast(isPlaying: Boolean) {
        val intent = Intent(ACTION_STATE_CHANGED).apply {
            putExtra(EXTRA_IS_PLAYING, isPlaying)
            setPackage(packageName)
        }
        sendBroadcast(intent)
    }

    private fun buildNotification(isPlaying: Boolean): Notification {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent, PendingIntent.FLAG_IMMUTABLE
        )

        val playIntent = Intent(this, AudioPlaybackService::class.java).apply { action = ACTION_PLAY }
        val playPendingIntent = PendingIntent.getService(this, 1, playIntent, PendingIntent.FLAG_IMMUTABLE)

        val pauseIntent = Intent(this, AudioPlaybackService::class.java).apply { action = ACTION_PAUSE }
        val pausePendingIntent = PendingIntent.getService(this, 2, pauseIntent, PendingIntent.FLAG_IMMUTABLE)

        val stopIntent = Intent(this, AudioPlaybackService::class.java).apply { action = ACTION_STOP }
        val stopPendingIntent = PendingIntent.getService(this, 3, stopIntent, PendingIntent.FLAG_IMMUTABLE)

        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }

        builder.setContentTitle(currentTitle)
            .setContentText(currentArtist)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentIntent(pendingIntent)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setOngoing(isPlaying)

        // Set cover art as Large Icon if available, or fallback to default app logo
        if (currentArtwork != null) {
            builder.setLargeIcon(currentArtwork)
        } else {
            try {
                val appLogoDrawable = getDrawable(com.example.R.drawable.app_logo)
                if (appLogoDrawable is BitmapDrawable) {
                    builder.setLargeIcon(appLogoDrawable.bitmap)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to load fallback logo for notification", e)
            }
        }

        if (mediaSession != null) {
            val mediaStyle = Notification.MediaStyle()
                .setMediaSession(mediaSession!!.sessionToken)
            builder.setStyle(mediaStyle)
        }

        return builder.build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Estação Online - Ao Vivo",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Controles de reprodução em segundo plano da Estação Online"
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        isServiceRunning = false
        serviceJob.cancel()
        super.onDestroy()
    }
}
