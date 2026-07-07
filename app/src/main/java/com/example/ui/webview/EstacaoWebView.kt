package com.example.ui.webview

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.util.Log
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.service.AudioPlaybackService

/**
 * Native JavaScript Interface to bridge webpage audio play/pause states and music metadata to native AudioPlaybackService.
 */
class WebAppInterface(
    private val context: Context
) {
    @JavascriptInterface
    fun onPlay(streamUrl: String?) {
        Log.d("WebAppInterface", "JavaScript detected playback START with stream URL: $streamUrl")
        val intent = Intent(context, AudioPlaybackService::class.java).apply {
            action = AudioPlaybackService.ACTION_PLAY
            putExtra(AudioPlaybackService.EXTRA_STREAM_URL, streamUrl)
        }
        context.startService(intent)
    }

    @JavascriptInterface
    fun onPause() {
        Log.d("WebAppInterface", "JavaScript detected playback PAUSE")
        val intent = Intent(context, AudioPlaybackService::class.java).apply {
            action = AudioPlaybackService.ACTION_PAUSE
        }
        context.startService(intent)
    }

    @JavascriptInterface
    fun syncState() {
        Log.d("WebAppInterface", "JavaScript requested state sync")
        val intent = Intent(context, AudioPlaybackService::class.java).apply {
            action = AudioPlaybackService.ACTION_SYNC_STATE
        }
        context.startService(intent)
    }

    @JavascriptInterface
    fun updateMetadata(title: String, artist: String, album: String, artworkUrl: String) {
        Log.d("WebAppInterface", "updateMetadata received: Title='$title', Artist='$artist', ArtworkUrl='$artworkUrl'")
        val intent = Intent(context, AudioPlaybackService::class.java).apply {
            action = AudioPlaybackService.ACTION_UPDATE_METADATA
            putExtra(AudioPlaybackService.EXTRA_TITLE, title)
            putExtra(AudioPlaybackService.EXTRA_ARTIST, artist)
            putExtra(AudioPlaybackService.EXTRA_ALBUM, album)
            putExtra(AudioPlaybackService.EXTRA_ARTWORK_URL, artworkUrl)
        }
        context.startService(intent)
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun EstacaoWebView(
    url: String,
    modifier: Modifier = Modifier,
    onWebViewCreated: (WebView) -> Unit = {}
) {
    val context = LocalContext.current
    var isOffline by remember { mutableStateOf(!isInternetAvailable(context)) }
    var isLoading by remember { mutableStateOf(true) }
    var loadingProgress by remember { mutableFloatStateOf(0f) }
    var webViewInstance by remember { mutableStateOf<WebView?>(null) }
    
    // Scale animation for Splash screen logo pulse
    val scaleAnim = remember { Animatable(0.9f) }
    
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                // Refresh webview when app is brought back to foreground
                if (!isOffline && webViewInstance != null) {
                    Log.d("EstacaoWebView", "App resumed, reloading webview")
                    webViewInstance?.reload()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(key1 = isLoading) {
        if (isLoading) {
            scaleAnim.animateTo(
                targetValue = 1.05f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1200, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                )
            )
        }
    }

    // Handles native back press to navigate inside webview history
    BackHandler(enabled = webViewInstance?.canGoBack() == true) {
        webViewInstance?.goBack()
    }

    // Dynamic Broadcast Receiver to handle play/pause commands coming from the notification bar
    DisposableEffect(webViewInstance) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                if (intent?.action == AudioPlaybackService.ACTION_STATE_CHANGED) {
                    val shouldPlay = intent.getBooleanExtra(AudioPlaybackService.EXTRA_IS_PLAYING, false)
                    Log.d("EstacaoWebView", "Broadcast action state received: isPlaying=$shouldPlay")
                    webViewInstance?.post {
                        if (shouldPlay) {
                            webViewInstance?.evaluateJavascript(
                                "const audios = document.querySelectorAll('audio, video'); " +
                                "audios.forEach(a => { if (a.paused) { a.play().catch(err => console.log(err)); } });",
                                null
                            )
                        } else {
                            webViewInstance?.evaluateJavascript(
                                "const audios = document.querySelectorAll('audio, video'); " +
                                "audios.forEach(a => { if (!a.paused) { a.pause(); } });",
                                null
                            )
                        }
                    }
                }
            }
        }
        
        val filter = IntentFilter(AudioPlaybackService.ACTION_STATE_CHANGED)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            context.registerReceiver(receiver, filter)
        }

        onDispose {
            try {
                context.unregisterReceiver(receiver)
            } catch (e: Exception) {
                Log.e("EstacaoWebView", "Error unregistering receiver", e)
            }
        }
    }

    // Pure Black background as requested
    Box(modifier = modifier.fillMaxSize().background(Color.Black)) {
        if (isOffline) {
            OfflineScreen(
                onRetry = {
                    isOffline = !isInternetAvailable(context)
                    if (!isOffline) {
                        webViewInstance?.reload()
                    }
                }
            )
        } else {
            // Main WebView container
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        
                        // Performance and responsiveness optimizations
                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            databaseEnabled = true
                            cacheMode = WebSettings.LOAD_DEFAULT
                            
                            // Audio streaming compatibility
                            mediaPlaybackRequiresUserGesture = false
                            
                            // Load mixed HTTP/HTTPS contents (vital for external radio stream servers)
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                            }
                            
                            // Responsive scaling
                            useWideViewPort = true
                            loadWithOverviewMode = true
                            supportZoom()
                            builtInZoomControls = true
                            displayZoomControls = false
                        }

                        // Enable Cookies
                        val cookieManager = CookieManager.getInstance()
                        cookieManager.setAcceptCookie(true)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                            cookieManager.setAcceptThirdPartyCookies(this, true)
                        }

                        // Google Auth Fix: Create a clean standard browser User-Agent
                        // Removing WebView identifiers "; wv" and "Version/X.X" lets Google Sign-In load safely.
                        val defaultUserAgent = settings.userAgentString
                        val customUserAgent = defaultUserAgent
                            .replace("; wv", "")
                            .replace(Regex("Version/\\d+\\.\\d+"), "")
                        settings.userAgentString = customUserAgent

                        // Inject the native JavaScript interface
                        addJavascriptInterface(WebAppInterface(ctx), "AndroidInterface")

                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                                super.onPageStarted(view, url, favicon)
                                if (isInternetAvailable(ctx)) {
                                    isLoading = true
                                } else {
                                    isOffline = true
                                }
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                isLoading = false
                                
                                // JavaScript script to intercept MediaSession API metadata + monitor audio + poll DOM elements for live music titles/covers
                                val jsListener = """
                                    (function() {
                                        // 1. Monitor and control audio elements
                                        function monitorAudio() {
                                            const audios = document.querySelectorAll('audio, video');
                                            audios.forEach(audio => {
                                                if (!audio.hasAttribute('data-hooked')) {
                                                    audio.setAttribute('data-hooked', 'true');
                                                    
                                                    // Force mute to prevent double audio when playing natively
                                                    audio.muted = true;

                                                    function getStreamUrl() {
                                                        let src = audio.currentSrc || audio.src;
                                                        if (!src) {
                                                            let source = audio.querySelector('source');
                                                            if (source) src = source.src;
                                                        }
                                                        return src || '';
                                                    }

                                                    if (!audio.paused) {
                                                        let src = getStreamUrl();
                                                        if (window.AndroidInterface) { 
                                                            window.AndroidInterface.onPlay(src); 
                                                        }
                                                    }

                                                    audio.addEventListener('play', () => {
                                                        let src = getStreamUrl();
                                                        if (window.AndroidInterface && document.visibilityState !== 'hidden') { 
                                                            window.AndroidInterface.onPlay(src); 
                                                        }
                                                    });
                                                    audio.addEventListener('pause', () => {
                                                        if (window.AndroidInterface && document.visibilityState !== 'hidden') { 
                                                            window.AndroidInterface.onPause(); 
                                                        }
                                                    });
                                                    audio.addEventListener('ended', () => {
                                                        if (window.AndroidInterface && document.visibilityState !== 'hidden') { 
                                                            window.AndroidInterface.onPause(); 
                                                        }
                                                    });
                                                    audio.addEventListener('volumechange', () => {
                                                        // Keep it muted in WebView
                                                        if (!audio.muted) {
                                                            audio.muted = true;
                                                        }
                                                    });
                                                    audio.addEventListener('durationchange', () => {
                                                        let src = getStreamUrl();
                                                        if (!audio.paused && window.AndroidInterface && document.visibilityState !== 'hidden') {
                                                            window.AndroidInterface.onPlay(src);
                                                        }
                                                    });
                                                }
                                            });
                                        }
                                        setInterval(monitorAudio, 1000);

                                        // Sync state when coming back to foreground
                                        document.addEventListener('visibilitychange', () => {
                                            if (document.visibilityState === 'visible' && window.AndroidInterface && window.AndroidInterface.syncState) {
                                                window.AndroidInterface.syncState();
                                            }
                                        });

                                        // 2. Intercept native MediaSession API updates
                                        if ('mediaSession' in navigator) {
                                            let currentMetadata = null;
                                            try {
                                                Object.defineProperty(navigator.mediaSession, 'metadata', {
                                                    get: function() {
                                                        return currentMetadata;
                                                    },
                                                    set: function(val) {
                                                        currentMetadata = val;
                                                        if (val && window.AndroidInterface) {
                                                            let title = val.title || '';
                                                            let artist = val.artist || '';
                                                            let album = val.album || '';
                                                            let artworkUrl = '';
                                                            if (val.artwork && val.artwork.length > 0) {
                                                                artworkUrl = val.artwork[0].src || '';
                                                            }
                                                            window.AndroidInterface.updateMetadata(title, artist, album, artworkUrl);
                                                        }
                                                    },
                                                    configurable: true
                                                });
                                            } catch (e) {
                                                console.log("Error hook mediaSession: ", e);
                                            }
                                        }

                                        // 4. Fallback polling for DOM elements (e.g. Zeno player elements)
                                        let lastTitle = '';
                                        let lastArtist = '';
                                        let lastArtwork = '';

                                        function pollDOMMetadata() {
                                            const titleSelectors = [
                                                '.player-song-title', '.zeno-player-title', '#zeno-player-title',
                                                '.current-track', '.track-title', '.song-title', '.playing-title',
                                                '.now-playing .title', '.player-title', '.music-title', '.now-playing-title'
                                            ];
                                            const artistSelectors = [
                                                '.player-artist-name', '.zeno-player-artist', '#zeno-player-artist',
                                                '.current-artist', '.track-artist', '.artist-name', '.playing-artist',
                                                '.now-playing .artist', '.player-artist', '.music-artist', '.now-playing-artist'
                                            ];
                                            const artworkSelectors = [
                                                '.player-cover-image', '.zeno-player-cover', '.player-cover img',
                                                '.album-art', '.track-cover', '.playing-cover', '.now-playing img',
                                                'img.cover', 'img.album-art', '.player-artwork'
                                            ];

                                            let title = '';
                                            let artist = '';
                                            let artworkUrl = '';

                                            // Try title selectors
                                            for (let sel of titleSelectors) {
                                                let el = document.querySelector(sel);
                                                if (el && el.innerText && el.innerText.trim()) {
                                                    title = el.innerText.trim();
                                                    break;
                                                }
                                            }

                                            // Try artist selectors
                                            for (let sel of artistSelectors) {
                                                let el = document.querySelector(sel);
                                                if (el && el.innerText && el.innerText.trim()) {
                                                    artist = el.innerText.trim();
                                                    break;
                                                }
                                            }

                                            // Try artwork selectors
                                            for (let sel of artworkSelectors) {
                                                let el = document.querySelector(sel);
                                                if (el) {
                                                    if (el.tagName === 'IMG' && el.src) {
                                                        artworkUrl = el.src;
                                                        break;
                                                    } else {
                                                        let bg = window.getComputedStyle(el).backgroundImage;
                                                        if (bg && bg !== 'none') {
                                                            let match = bg.match(/url\("?([^"\s)]+)"?\)/);
                                                            if (match && match[1]) {
                                                                artworkUrl = match[1];
                                                                break;
                                                            }
                                                        }
                                                    }
                                                }
                                            }

                                            // Try parsing document title
                                            if (!title && document.title) {
                                                let docTitle = document.title;
                                                if (docTitle.includes(' - ')) {
                                                    let parts = docTitle.split(' - ');
                                                    title = parts[1].trim();
                                                    artist = parts[0].trim();
                                                } else {
                                                    title = docTitle.trim();
                                                    artist = 'Estação Online';
                                                }
                                            }

                                            if (title && (title !== lastTitle || artist !== lastArtist || artworkUrl !== lastArtwork)) {
                                                lastTitle = title;
                                                lastArtist = artist;
                                                lastArtwork = artworkUrl;
                                                if (window.AndroidInterface) {
                                                    window.AndroidInterface.updateMetadata(title, artist, '', artworkUrl);
                                                }
                                            }
                                        }
                                        setInterval(pollDOMMetadata, 2000);
                                    })();
                                """.trimIndent()
                                view?.evaluateJavascript(jsListener, null)
                            }

                            @Deprecated("Deprecated in Java")
                            override fun shouldOverrideUrlLoading(view: WebView?, urlString: String?): Boolean {
                                val currentUrl = urlString ?: return false
                                
                                // Intercept deep links (WhatsApp, Instagram, Social Media, Google auth redirects)
                                if (currentUrl.startsWith("mailto:") || 
                                    currentUrl.startsWith("tel:") || 
                                    currentUrl.startsWith("whatsapp:") || 
                                    currentUrl.startsWith("intent:") ||
                                    currentUrl.startsWith("instagram:") ||
                                    !currentUrl.startsWith("http")) {
                                    try {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(currentUrl))
                                        ctx.startActivity(intent)
                                        return true
                                    } catch (e: Exception) {
                                        Log.e("EstacaoWebView", "Error opening deep link: $currentUrl", e)
                                        return true
                                    }
                                }
                                return false
                            }
                        }

                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                super.onProgressChanged(view, newProgress)
                                loadingProgress = newProgress / 100f
                                if (newProgress >= 85) {
                                    isLoading = false
                                }
                            }
                        }

                        loadUrl(url)
                        webViewInstance = this
                        onWebViewCreated(this)
                    }
                },
                modifier = Modifier.fillMaxSize().testTag("estacao_webview")
            )

            // Linear progress indicator at the top for sub-page transitions
            if (isLoading && loadingProgress > 0f) {
                LinearProgressIndicator(
                    progress = { loadingProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .align(Alignment.TopCenter),
                    color = Color(0xFF38ef7d),
                    trackColor = Color(0x33FFFFFF)
                )
            }
        }

        // Custom animated Splash overlay - Pure black background as requested
        AnimatedVisibility(
            visible = isLoading && !isOffline,
            enter = fadeIn(animationSpec = tween(300)),
            exit = fadeOut(animationSpec = tween(500))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Pulsing logo container
                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .scale(scaleAnim.value)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(Color(0x3338ef7d), Color.Transparent),
                                    radius = 350f
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = com.example.R.drawable.app_logo),
                            contentDescription = "Estação Online Logo",
                            modifier = Modifier
                                .size(130.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Text(
                        text = "Estação Online",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Conectando você ao melhor som...",
                        fontSize = 14.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    CircularProgressIndicator(
                        color = Color(0xFF38ef7d),
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }
    }
}

/**
 * High-fidelity Native Offline fallback screen with retry button and clear indicators.
 * Pure Black background as requested.
 */
@Composable
fun OfflineScreen(onRetry: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.Black
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0x1AEE5253)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.WifiOff,
                    contentDescription = "Sem Conexão",
                    modifier = Modifier.size(48.dp),
                    tint = Color(0xFFEE5253)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Sem conexão com a internet",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Não conseguimos conectar à Estação Online. Verifique seus dados móveis ou rede Wi-Fi e tente novamente.",
                fontSize = 14.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF38ef7d),
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(48.dp)
                    .testTag("retry_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = "Tentar Novamente",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

/**
 * Utility function to check device internet connection state.
 */
fun isInternetAvailable(context: Context): Boolean {
    val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        val network = connectivityManager.activeNetwork ?: return false
        val activeNetwork = connectivityManager.getNetworkCapabilities(network) ?: return false
        return when {
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true
            else -> false
        }
    } else {
        @Suppress("DEPRECATION")
        val networkInfo = connectivityManager.activeNetworkInfo ?: return false
        @Suppress("DEPRECATION")
        return networkInfo.isConnected
    }
}
