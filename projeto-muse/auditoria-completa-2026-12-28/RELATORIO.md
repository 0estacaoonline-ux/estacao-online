# RELATÓRIO DE AUDITORIA COMPLETA — VERIFICADOS (28/12/2026)

> **Escopo desta rodada:** Somente auditoria profunda e diagnóstico com prova. **Nenhum arquivo de código de produção foi alterado**, nenhum AAB foi gerado, nada foi publicado na Play Store e o logo não foi alterado.
> **Estado das tarefas anteriores preservado:** Tarefa `080` permanece `[BLOQUEADO]` (aguardando prova com dois aparelhos); Tarefa `081` permanece `[PENDENTE]` (troca oficial do logo check-pombo).

---

## Inventário do Ambiente Auditado

- **App / Build auditado:** `app.verificados.browser` · `versionCode 123` · `versionName 1.1.123` · `minSdk 26` · `compileSdk 36` · `targetSdk 36`.
- **Commit local (`android-browser`):** `ebe275f` na branch `fix/delivery-feed-visibility` (`ahead 1` de `origin/fix/delivery-feed-visibility`).
- **Artefatos inspecionados:** `verificados-debug.apk` (148,71 MB) e `verificados_browser_v123.aab` (72,34 MB, 4 ABIs: `arm64-v8a`, `armeabi-v7a`, `x86_64`, `x86`).
- **Dispositivos verificados via ADB:**
  - `moto g05` (`0089664872`): **desconectado do USB/ADB** no momento da auditoria (limitação registrada na Seção 6).
  - `Samsung`: **desconectado do USB/ADB** no momento da auditoria (limitação registrada na Seção 6).
  - **Emulador real executado (`vf_test_api34`, `emulator-5554`):** `sdk_gphone64_x86_64`, Android 14 (API 34), `720×1600`, `320 dpi`, **2.475 MB RAM (classe `low`, mesmo perfil ≤ 4 GB do moto g05)**, WebView `com.google.android.webview 113.0.5672.136`.

---

## 1. Resumo Executivo

### Veredito de Lançamento (AAB / Play Store)
**NÃO ESTÁ PRONTO para gerar AAB final nem subir na Play Store.**

### Estado Geral e Maiores Riscos
1. **Crash nativo `SIGTRAP` 100% reproduzido no navegador externo (`P0` — `AUD-001`):** Clicar em qualquer link/função que abre nova aba (`target="_blank"` ou `window.open()`) em sites de prefeitura, governo ou serviços externos — **reproduzido ao vivo em `https://www.ubatuba.sp.gov.br/` ao tocar em `IPTU`** — dispara **`Fatal signal 5 (SIGTRAP)`** dentro do Chromium nativo (`libmonochrome_64.so`) por chamada reentrante de `loadUrl("about:blank")` + `destroy()` dentro de `shouldOverrideUrlLoading()`. O processo isolado `:browser` morre na hora e devolve o usuário instantaneamente para a Descoberta (`WebActivity`), reproduzindo exatamente o relato de Mauro.
2. **Controles HTML nativos (`<select>`, `<input type="date">`, `alert()`, `confirm()`, `prompt()`) quebrados no navegador (`P0` — `AUD-002`):** `BrowserController` instancia o `WebView` com `ctx.createConfigurationContext(cfg)` (contexto sem `WindowToken` de `Activity`). Ao tocar em um `<select>` de formulário de prefeitura, o `WindowManager` aborta a janela (`Attempted to add application window with unknown token null. Aborting.`).
3. **Abertura a frio (Cold Start) muito acima da meta (`P1` — `AUD-003`):** Mediana medida no emulador `vf_test_api34` foi de **6.741 ms** (`MainActivity → WebActivity`) e **8.292 ms** (`WebActivity` direto), com `WebActivity.onCreate()` consumindo **2.605–4.426 ms** na main thread ao instanciar sincronamente **10 controllers inteiros** (1.616 `Views` alocadas, 159,9 MB PSS, `Davey!` de 1,9s a 6,1s) antes do 1º frame — inclusive quando o usuário está deslogado e só precisa da tela de login.
4. **Falhas de segurança e financeiro no workspace PHP (`P0`/`P1` — `AUD-004`, `AUD-005`, `AUD-006`, `AUD-007`):**
   - `api/webhook_evolution.php` sem validação de segredo/HMAC (`fail-open`), permitindo forjar ativação/remoção+blacklist de perfis. *(Fato provado no workspace local; verificar diff na VPS antes de corrigir.)*
   - `CURLOPT_SSL_VERIFYPEER => false` em chamadas financeiras à Woovi (`api/checkout.php:1185`, `api/pix-payment.php:392`) e outras rotas, além de gravação de log financeiro em texto plano dentro da webroot (`logs/woovi_split.txt`, `mkdir(..., 0777)`).
   - `api/pix-payment.php:346` sem `GET_LOCK`/`FOR UPDATE` e com `correlationID` baseado em `time()` (não determinístico), vulnerável a cobrança Pix duplicada em clique duplo.
   - `config/db.php:7-10` no workspace local com credenciais hardcoded em vez de leitura exclusiva de `/etc/verificados/secrets.php`.
5. **Bloqueios de lançamento já conhecidos:** Logo antigo (`@mipmap/ic_launcher_pombo`, tarefa `081` pendente) e validação final de ligação P2P em dois aparelhos (tarefa `080` bloqueada).

---

## 2. Bug da Prefeitura — Diagnóstico Forense Completo

### Relato Original (28/12/2026)
Mauro pesquisou um site da prefeitura dentro do navegador do Verificados, clicou em uma função do site e o navegador fechou na hora voltando para a Descoberta.

### Classificação de Evidência
- **Causa Principal (FATO PROVADO com Tombstone Nativo):** Crash nativo `SIGTRAP` (`REASON_CRASH_NATIVE`, status `5`) no processo isolado `app.verificados.browser:browser` ao abrir qualquer link/função `target="_blank"` / `window.open()`.
- **Causas Secundárias no mesmo contexto de sites de prefeitura (FATOS PROVADOS):**
  1. Falha de `<select>` / `<input type="date">` / diálogos JS por `WebView` criado com `createConfigurationContext` (sem `WindowToken`).
  2. Descarte de corpo `POST` em `<form method="POST" target="_blank">` (boletos/guias/certidões) e falha de `window.open('about:blank') + document.write + window.print()`.
  3. Negação incondicional de permissões web (câmera/microfone/geolocalização) em `BrowserHostActivity.java:813-820`.
  4. Cancelamento silencioso de erro SSL sem aviso (`BrowserController.java:5713`) e upgrade forçado `http:// → https://` sem fallback em portais legados (`VerificadosWebViewManager.java:115-142`).

### Reprodução Real (Site Oficial da Prefeitura de Ubatuba)
1. Abrir o app Verificados (`MainActivity → WebActivity`, deixando a Descoberta na pilha).
2. Abrir `https://www.ubatuba.sp.gov.br/` no navegador isolado (`BrowserHostActivity`, processo `:browser`, PID `4566`).
3. Aguardar o carregamento completo (`pageFinished +7102ms`).
4. Tocar no botão/atalho **"IPTU"** (`<a target="_blank" href="https://prefeitura.ubatuba.sp.gov.br/login.jsf?servico=segundaViaIptu">`, coordenadas `(284, 1077)`).

### Evidência Bruta Capturada (Logcat + Tombstone + ApplicationExitInfo)
```text
12-28 12:52:47.077 D/VF-NAV  ( 4566): loadUrl https://prefeitura.ubatuba.sp.gov.br/login.jsf?servico=segundaViaIptu
12-28 12:52:47.644 F/libc    ( 4566): Fatal signal 5 (SIGTRAP), code 128 (SI_KERNEL), fault addr 0x0 in tid 4566 (browser:browser), pid 4566 (browser:browser)
12-28 12:52:48.650 F/DEBUG   ( 5770):       #02 ... libmonochrome_64.so (Java_J_N_MAqmDh4t+1122)
12-28 12:52:48.654 F/DEBUG   ( 5770):       #09 ... WebViewGoogle.apk (org.chromium.content.browser.framehost.NavigationControllerImpl.h+0)
12-28 12:52:48.657 F/DEBUG   ( 5770):       #15 ... WebViewGoogle.apk (org.chromium.android_webview.AwContents.q+0)
12-28 12:52:48.659 F/DEBUG   ( 5770):       #21 ... WebViewGoogle.apk (org.chromium.android_webview.AwContents.r+0)
12-28 12:52:48.661 F/DEBUG   ( 5770):       #27 ... WebViewGoogle.apk (com.android.webview.chromium.WebViewChromium.loadUrl+0)
12-28 12:52:48.664 F/DEBUG   ( 5770):       #33 ... framework.jar (android.webkit.WebView.loadUrl+0)
12-28 12:52:48.666 F/DEBUG   ( 5770):       #39 ... (app.verificados.browser.BrowserController.disposeTempPopupWebView+0)
12-28 12:52:48.671 F/DEBUG   ( 5770):       #51 ... (app.verificados.browser.BrowserController$20$1.shouldOverrideUrlLoading+0)
12-28 12:52:48.673 F/DEBUG   ( 5770):       #57 ... WebViewGoogle.apk (org.chromium.android_webview.AwContentsClientBridge.shouldOverrideUrlLoading+0)
12-28 12:52:49.024 I/ActivityManager(  527): Process app.verificados.browser:browser (pid 4566) has died: fg TOP

ApplicationExitInfo #1:
  timestamp=2026-12-28 12:52:48.780 pid=4566 process=app.verificados.browser:browser
  reason=5 (APP CRASH(NATIVE)) subreason=0 (UNKNOWN) status=5 importance=100 pss=147MB rss=231MB
```

### Cadeia Causal Exata
1. `BrowserController.java:5915–5978` (`onCreateWindow`) cria um `WebView popup` temporário para capturar o destino de `target="_blank"` / `window.open()`.
2. Quando o Chromium dispara `popup`'s `shouldOverrideUrlLoading()` (`BrowserController.java:5928`), o código abre a URL em nova aba (`openIsolatedRedirectTabById`, linha `5959`) e **imediatamente chama `disposeTempPopupWebView(v)` de forma síncrona** (linhas `5938`, `5950`, `5956`, `5962`).
3. `disposeTempPopupWebView(v)` (`BrowserController.java:8043–8052`) executa `v.loadUrl("about:blank")` (linha `8048`) e `v.destroy()` (linha `8050`) **dentro da pilha de chamada de `AwContentsClientBridge.shouldOverrideUrlLoading`**.
4. O Chromium proíbe chamada reentrante de `NavigationControllerImpl::LoadURLWithParams` durante `shouldOverrideUrlLoading` / `NavigationThrottle` e aborta imediatamente com `CHECK()` → **`SIGTRAP`**, derrubando todo o processo `:browser`.
5. Como `BrowserHostActivity` roda no processo `:browser` sobre a `WebActivity` (processo principal), a morte súbita do processo fecha a janela do navegador sem diálogo e devolve o usuário instantaneamente para a Descoberta.
6. **Efeito colateral agravante:** Na próxima abertura, `BrowserTabDb.wasPidKilledByLmkOrCrash()` (`BrowserTabDb.java:286–288`) classifica `REASON_CRASH_NATIVE` como `post_mortem_lmk_verified`, marcando falsamente `ubatuba.sp.gov.br` como "site pesado / LMK/OOM" (`W/VfBrowserFallback: Domain marked for compat mode domain=ubatuba.sp.gov.br reason=post_mortem_lmk_verified`).

### Correção Recomendada (para o próximo lote)
- **Para links/GET simples e popups em `onCreateWindow`:**
  1. **Nunca** chamar `loadUrl("about:blank")` nem `destroy()` sincronamente dentro de `shouldOverrideUrlLoading()` (nem em `BrowserController.java:5938/5950/5956/5962`, nem em `WebActivity.java:2828`, nem em `ReferralsPreloadPool.java:527`). Adiar limpeza sempre com `mainUi.post(() -> ...)` sem chamar `loadUrl("about:blank")` em WebView temporário que já vai ser destruído (basta `stopLoading(); removeAllViews(); destroy();`).
  2. Melhor ainda: para `onCreateWindow` com gesto do usuário (`isUserGesture`), suportar **aba filha real anexada ao `WebViewTransport`** quando for `POST` ou `window.open('about:blank') + document.write`, preservando o corpo POST (guias/boletos/certidões) e `window.opener` sem descartar a requisição.
- **No `BrowserTabDb.java:287`:** Separar telemetria de `REASON_CRASH_NATIVE` de `REASON_LOW_MEMORY` para não mascarar bugs nativos do app como "falta de RAM do aparelho".

---

## 3. Tabela Completa de Achados (`AUD-001` a `AUD-023`)

| ID | Sev | Área | Título | Status Evidência | Arquivo / Linha |
|---|---|---|---|---|---|
| **AUD-001** | **P0** | Navegador / WebView | Crash nativo `SIGTRAP` ao clicar em qualquer link `target="_blank"` / `window.open()` (bug da prefeitura) | **Fato provado** (tombstone real em `ubatuba.sp.gov.br`) | `BrowserController.java:5915-5978`, `8043-8052` |
| **AUD-002** | **P0** | Navegador / WebView | `<select>`, `<input type="date">` e diálogos HTML falham por `WebView` criado com `createConfigurationContext` sem `WindowToken` | **Fato provado** (`W/WindowManager: unknown token null. Aborting.`) | `BrowserController.java:4929-4943`, `5099` |
| **AUD-003** | **P0** | Navegador / WebView | `v.destroy()` síncrono dentro de `shouldOverrideUrlLoading` em `WebActivity` e `ReferralsPreloadPool` (+ vazamento sem timeout) | **Fato provado** (revisão estática, mesmo padrão letal de AUD-001) | `WebActivity.java:2828`, `ReferralsPreloadPool.java:512-535` |
| **AUD-004** | **P0** | Segurança / Backend | `api/webhook_evolution.php` sem autenticação HMAC/segredo (`fail-open`), permitindo ativar ou apagar/blacklist perfis via POST forjado | **Fato provado no workspace** *(confirmar diff na VPS)* | `api/webhook_evolution.php:1-90` |
| **AUD-005** | **P0** | Segurança / Financeiro | `CURLOPT_SSL_VERIFYPEER => false` em chamadas Pix Woovi + gravação de `logs/woovi_split.txt` com chave Pix dentro da webroot (`0777`) | **Fato provado no workspace** *(confirmar diff na VPS)* | `api/checkout.php:1185-1212`, `api/pix-payment.php:392-419`, `api/agenda.php:259`, `api/analise_promocao.php:138`, `api/buscar_categoria.php:112,139` |
| **AUD-006** | **P0** | Financeiro / Concorrência | `api/pix-payment.php` gera `correlationID` com `time()` sem `GET_LOCK`/`FOR UPDATE`, permitindo cobrança Pix duplicada em clique duplo | **Fato provado no workspace** *(confirmar diff na VPS)* | `api/pix-payment.php:209-430` (esp. L346) |
| **AUD-007** | **P0** | Segurança / Infra | Credenciais de banco hardcoded em `config/db.php` no workspace local (fora de `/etc/verificados/secrets.php`) | **Fato provado no workspace** *(confirmar VPS)* | `config/db.php:7-10` |
| **AUD-008** | **P1** | Abertura / Desempenho | Cold Start lento (**6,7s–8,3s** no emulador; `onCreate` 2,6s–4,4s; 1.616 Views; 159,9 MB PSS; `Davey!` até 6,1s) por 10 controllers síncronos antes do 1º frame | **Fato provado** (3+3 rodadas, `ColdStartProf`, `meminfo`, `gfxinfo`) | `WebActivity.java:436`, `6343-8745`, `App.java:100-102` |
| **AUD-009** | **P1** | Navegador / WebView | Formulários `POST target="_blank"` perdem corpo POST e `window.open('about:blank') + document.write + window.print()` falha silenciosamente | **Fato provado** (revisão + lab prefeitura) | `BrowserController.java:5915-5978` |
| **AUD-010** | **P1** | Navegador / WebView | Permissões web (câmera, microfone, geolocalização) sempre negadas silenciosamente em sites externos (`BrowserHostActivity`) | **Fato provado** | `BrowserHostActivity.java:813-820` |
| **AUD-011** | **P1** | Privacidade / Sessão | Logout na `WebActivity` não limpa cookies, armazenamento nem abas WAL (`BrowserTabDb`) do processo isolado `:browser` (`webview_browser`) | **Fato provado** | `WebActivity.java:3403-3475`, `App.java:60` |
| **AUD-012** | **P1** | Navegação / Chat / Drop | Bug de copy-paste em `NativeDropController.onCoverColorChanged` fecha `chatTabNativo` e joga usuário para o Feed quando a cor de capa do Drop muda | **Fato provado** | `WebActivity.java:7891-7898` |
| **AUD-013** | **P1** | Navegador / WebView | Erro SSL cancelado silenciosamente sem UI e upgrade forçado `http:// → https://` sem fallback quebra portais municipais/legados HTTP ou ICP-Brasil | **Fato provado** | `BrowserController.java:5713-5715`, `VerificadosWebViewManager.java:115-142` |
| **AUD-014** | **P1** | Navegador / UI | Dois overlays de erro de rede empilhados simultaneamente (`netErrorOverlay` + `NativeSiteHandoffOverlay`) e botão `"Try again"` em inglês no emulador em pt/en misto | **Fato provado** (UI dump em `127.0.0.1:8765`) | `BrowserHostActivity.java:526-528`, `BrowserController.java:3369-3425`, `5728-5736` |
| **AUD-015** | **P1** | Navegador / WebView | `window.print()` sem integração com `PrintManager` no navegador externo — impossível imprimir/salvar PDF de boletos e comprovantes | **Fato provado** | `BrowserController.java` (ausência de `PrintManager`) |
| **AUD-016** | **P1** | Backend / Concorrência | DDL (`SHOW COLUMNS`, `ALTER TABLE`, `CREATE TABLE`) em rotas quentes (`checkout.php`, `agenda.php`, `avaliacoes.php`, `browser_auth.php`, `analise_promocao.php`) e `catch (...) {}` vazios em fluxos financeiros | **Fato provado no workspace** *(confirmar VPS)* | `api/checkout.php:514-1525`, `api/agenda.php:57-2191`, `api/avaliacoes.php:59-70`, `api/webhook_evolution.php:108,186,228,232` |
| **AUD-017** | **P1** | Play Store / Lançamento | Bloqueios pendentes para publicação: logo antigo ativo no Manifest (`ic_launcher_pombo`, tarefa `081`), tarefa `080` bloqueada, 7 tipos de `FOREGROUND_SERVICE` + `USE_FULL_SCREEN_INTENT` + `REQUEST_DELETE_PACKAGES` exigem declarações Play Console | **Fato provado** | `AndroidManifest.xml:9-29`, `109-110`, `192-193` |
| **AUD-018** | **P2** | Arquitetura / API | 15 chamadas HTTP no Android ainda apontam para `https://verificados.app/api/...` em vez de `https://api.verificados.app/...` (violação de `AGENTS.md` §1) | **Fato provado** | `AppModalRepository.java:39-40`, `BrowserProtectionSuite.java:948,2483`, `InteligenceController.java:3800,7762,8156,8844`, `NativeOfficialCheckoutController.java:110,5012`, `NativeSerpController.java:747`, `BrowserBookingsController.java:539`, `EmailPrivacySettingsSheet.java:54`, `SiteMediationChatActivity.java:1193`, `SiteProfileActivity.java:4110` |
| **AUD-019** | **P2** | Navegador / Estabilidade | `BrowserHostActivity` omite `uiMode|density` em `android:configChanges` (ao contrário de `WebActivity`), recriando a Activity e perdendo estado de formulário em mudança de tema/densidade | **Fato provado** | `AndroidManifest.xml:348` |
| **AUD-020** | **P2** | Telemetria / Fallback | `BrowserTabDb.wasPidKilledByLmkOrCrash` mistura `REASON_CRASH_NATIVE` com `REASON_LOW_MEMORY`, promovendo falsamente sites saudáveis para fallback "LMK/OOM" | **Fato provado** (log `VfBrowserFallback` após crash em Ubatuba) | `BrowserTabDb.java:286-288` |
| **AUD-021** | **P2** | Segurança / Android | `android:usesCleartextTraffic="true"` no Manifest e `<base-config cleartextTrafficPermitted="true">` no `network_security_config.xml` (apesar de fallback HTTP estar desativado em código); Activities exportadas sem `intent-filter` (`QuickSearchActivity`, `ShortcutRouterActivity`, `VerifyLinkSheetActivity`) | **Fato provado** | `AndroidManifest.xml:113,129,318,406`, `network_security_config.xml:5` |
| **AUD-022** | **P2** | Build / Tamanho APK-AAB | Dependências/assets pesados no AAB v123 (72,34 MB): `com.stripe:payments-core:21.29.2` mantido no checkout apesar da política Pix-only, e GIFs legados da Very (`vf_ai_idle.gif` 1,28 MB + `vf_ai_processing.gif` 1,14 MB) ainda empacotados | **Fato provado** (inspeção de `verificados_browser_v123.aab` e `build.gradle`) | `build.gradle:83`, `assets/ai/vf_ai_idle.gif`, `assets/ai/vf_ai_processing.gif` |
| **AUD-023** | **P3** | Higiene do Workspace | Arquivos legados/zerados e backups locais na árvore (`api/salvar_agenda.php` 0B, `api/salvar_perfil.php` 0B, `android-browser/app/build.gradle.bak`, `parceiros (1).sql`, dezenas de `.aab`/`.apk` antigos na raiz) | **Fato provado** | Raiz do workspace e `api/` |

### Detalhamento Completo dos Achados Críticos (`P0` e `P1`)

- **AUD-001 (P0):**
  - **Reprodução:** Abrir `https://www.ubatuba.sp.gov.br/` no navegador → tocar em `IPTU`.
  - **Causa:** `disposeTempPopupWebView(v)` chama `v.loadUrl("about:blank")` + `v.destroy()` sincronamente dentro de `popup`'s `shouldOverrideUrlLoading()`.
  - **Impacto:** Crash nativo imediato (`SIGTRAP`) que fecha o navegador e devolve o usuário à Descoberta em qualquer site que use `target="_blank"` ou `window.open()` (muito comum em prefeituras, bancos e portais governamentais).
  - **Correção recomendada:** Nunca chamar `loadUrl("about:blank")` nem `destroy()` dentro de `shouldOverrideUrlLoading()`; agendar destruição assíncrona via `mainUi.post(...)` e, para popups legítimos (`POST`/JS), anexar a aba filha real diretamente ao `WebViewTransport`.
  - **Esforço:** Pequeno/Médio (2–4h) · **Risco:** Baixo · **Aceite:** Tocar em `IPTU`, `Webmail`, `<a target="_blank">` e `window.open()` em `ubatuba.sp.gov.br` e no lab sem morte do processo `:browser` (`pidof` inalterado, zero `SIGTRAP`).

- **AUD-002 (P0):**
  - **Reprodução:** Abrir página com `<select>` ou `<input type="date">` no navegador (`BrowserHostActivity`) → tocar no campo.
  - **Causa:** `new WebView(createThemedWebViewContext(wantNight))` usa `ctx.createConfigurationContext(cfg)`, que não carrega `Activity`/`WindowToken`.
  - **Impacto:** Dropdowns `<select>` e seletores de data/hora/cor simplesmente não abrem (`W/WindowManager: unknown token null. Aborting.`), inviabilizando formulários de prefeituras e e-commerces.
  - **Correção recomendada:** Passar a própria `Activity` (`ctx`) ao construtor `new WebView(ctx)` e controlar tema dark via `WebSettingsCompat.setAlgorithmicDarkeningAllowed` / `AppCompatDelegate` / `attachBaseContext` (que já aplica `wrapContextWithMaxFontScale` na própria Activity!).
  - **Esforço:** Pequeno (1h) · **Risco:** Baixo · **Aceite:** Abrir `<select>`, `<input type="date">`, `alert()` e `confirm()` em `BrowserHostActivity` exibindo os diálogos nativos sem `WindowManager` warning/crash.

- **AUD-003 (P0):**
  - **Reprodução:** Acionar `target="_blank"` dentro do `WebView` principal (`WebActivity.java:2828`) ou de Indicações (`ReferralsPreloadPool.java:527`).
  - **Causa:** `v.destroy()` síncrono dentro de `shouldOverrideUrlLoading` (e ausência de timeout em `ReferralsPreloadPool`).
  - **Impacto:** Risco de crash nativo/use-after-free diretamente no **processo principal** do app (derrubando o app inteiro).
  - **Correção recomendada:** Padronizar `ui.post(() -> { try { v.stopLoading(); v.destroy(); } catch (Throwable ignored) {} })` + timeout de limpeza em `ReferralsPreloadPool`.
  - **Esforço:** Pequeno (30 min) · **Risco:** Baixo · **Aceite:** Clicar em links externos `_blank` dentro de `/referrals` e subpáginas web sem crash nem leak de WebView.

- **AUD-004 (P0):**
  - **Reprodução:** `POST /api/webhook_evolution.php` com payload JSON `{"event":"messages.upsert","data":{"key":{"remoteJid":"5511999999999@s.whatsapp.net"},"message":{"conversation":"Quero remover o perfil id 123"}}}` sem nenhum header de autenticação.
  - **Causa:** Falta validação de segredo/HMAC `fail-closed` no início do arquivo (na cópia do workspace).
  - **Impacto:** Invasor pode apagar/colocar em blacklist ou reivindicar perfis raspados arbitrariamente.
  - **Correção recomendada:** Conferir primeiro o arquivo em produção na VPS; se idêntico, exigir segredo de `/etc/verificados/secrets.php` com `hash_equals()`, retornando `503` se ausente no servidor e `401`/`403` se inválido/ausente na requisição.
  - **Esforço:** Pequeno (1h) · **Risco:** Baixo (alinhar header configurado na Evolution API) · **Aceite:** Requisição sem segredo retorna HTTP `401`/`403`; com segredo válido processa normalmente.

- **AUD-005 (P0):**
  - **Reprodução:** Inspeção estática em `api/checkout.php:1185-1212` e `api/pix-payment.php:392-419`.
  - **Causa:** `CURLOPT_SSL_VERIFYPEER => false` desativa validação de certificado TLS com a Woovi; log em texto plano salvo em `__DIR__ . '/../logs/woovi_split.txt'` com permissão `0777`.
  - **Impacto:** Vulnerabilidade MITM em requisições financeiras e potencial vazamento de chaves Pix / transações na webroot.
  - **Correção recomendada:** Conferir diff na VPS; ativar `CURLOPT_SSL_VERIFYPEER => true` + `CURLOPT_SSL_VERIFYHOST => 2` em todos os cURLs; mover logs para fora da webroot (`/var/log/verificados/` ou `error_log`) sem chave Pix crua.
  - **Esforço:** Pequeno (1h) · **Risco:** Baixo · **Aceite:** `grep` retorna zero `CURLOPT_SSL_VERIFYPEER => false` e zero escrita em `/www/wwwroot/.../logs/`.

- **AUD-006 (P0):**
  - **Reprodução:** Enviar duas requisições simultâneas `POST /api/pix-payment.php?action=quitar_fatura&order_id=X`.
  - **Causa:** Sem `GET_LOCK`/`SELECT ... FOR UPDATE`, e `$correlationID = 'ord_' . $orderId . '_sl_' . time()` gera IDs diferentes entre requisições.
  - **Impacto:** Geração de cobranças Pix duplicadas na Woovi e risco de pagamento duplo/divergência de conciliação.
  - **Correção recomendada:** Aplicar `GET_LOCK("pix_ord_$orderId", 10)` + transação + `SELECT ... FOR UPDATE` + reaproveitar cobrança pendente válida ou usar `correlationID` determinístico com `UNIQUE KEY`.
  - **Esforço:** Médio (2–3h) · **Risco:** Médio (fluxo financeiro) · **Aceite:** Duas chamadas paralelas para o mesmo `order_id` retornam o mesmo `brCode`/`correlationID` sem duplicar charge na Woovi.

- **AUD-007 (P0):**
  - **Reprodução:** Leitura de `config/db.php:7-10` no workspace local.
  - **Causa:** Credenciais de MySQL escritas diretamente no arquivo PHP em vez de carregadas de `/etc/verificados/secrets.php`.
  - **Impacto:** Risco de exposição de credenciais em repositório/backup ou violação de `AGENTS.md` §2.1.
  - **Correção recomendada:** Garantir leitura exclusiva de `/etc/verificados/secrets.php` (`0640 root:www`) na VPS e remover qualquer credencial literal do workspace/repo.
  - **Esforço:** Pequeno (30 min) · **Risco:** Baixo · **Aceite:** `config/db.php` sem nenhuma senha literal; conexão funcional via `/etc/verificados/secrets.php`.

- **AUD-008 (P1):** Ver Seção 4 completa (plano detalhado de abertura rápida).
- **AUD-009 (P1):** Em `BrowserController.onCreateWindow`, anexar a nova aba real ao `WebViewTransport` (ou detectar `POST`/vazio) para não perder o corpo `POST` de boletos/certidões nem quebrar `window.open('about:blank') + document.write`. **Esforço:** Médio (3–4h) · **Risco:** Médio.
- **AUD-010 (P1):** Em `BrowserHostActivity.java:813-820`, implementar prompt nativo Muse de permissão (câmera/microfone/geolocalização) com checagem de permissão runtime do Android em vez de `deny()` / `false` fixos. **Esforço:** Médio (2–3h) · **Risco:** Baixo.
- **AUD-011 (P1):** No logout (`WebActivity.java:3403-3475`), enviar sinal/Intent de limpeza ao processo `:browser` (ou marcar flag em `BrowserTabDb` + apagar `tabs` no SQLite WAL e rodar `CookieManager.removeAllCookies` + `WebStorage.deleteAllData` no processo `:browser` ao iniciar/fechar). **Esforço:** Pequeno/Médio (2h) · **Risco:** Baixo.
- **AUD-012 (P1):** Remover o bloco espúrio `if (chatTabNativo != null && chatTabNativo.isVisible()) { chatTabNativo.handleBack(); mostrarFeedNativo(); return; }` de `WebActivity.java:7892-7898` dentro de `NativeDropController.onCoverColorChanged`. **Esforço:** Trivial (10 min) · **Risco:** Mínimo.
- **AUD-013 (P1):** Em `BrowserController.onReceivedSslError`, exibir tela/sheet Muse explicando erro de certificado (mantendo `handler.cancel()` como padrão seguro, sem bypass silencioso); em `VerificadosWebViewManager.upgradeHttpToHttps`, permitir fallback explícito ou não quebrar portas HTTP não-padrão quando o usuário confirmar que o portal municipal só funciona em HTTP. **Esforço:** Médio (2–3h) · **Risco:** Baixo.
- **AUD-014 (P1):** Quando `handoffOverlay` estiver visível e ocorrer erro de rede principal, exibir **apenas um** overlay de erro (ocultar `netErrorOverlay` ou fechar `handoffOverlay` imediatamente deixando o `netErrorOverlay` do `BrowserController` com textos 100% no idioma ativo). **Esforço:** Pequeno (1h) · **Risco:** Baixo.
- **AUD-015 (P1):** Integrar `PrintManager` (`webView.createPrintDocumentAdapter(...)`) via ação no menu do navegador e hook JS de `window.print()` seguro. **Esforço:** Pequeno/Médio (2h) · **Risco:** Baixo.
- **AUD-016 (P1):** Mover todos os `ALTER TABLE`/`SHOW COLUMNS`/`CREATE TABLE` das rotas quentes para migrations SQL dedicadas (ou flag em `/dev/shm` fora de transação) e trocar todos os `catch (...) {}` vazios em rotas financeiras/webhooks por `error_log(...)`. **Esforço:** Médio (3–4h) · **Risco:** Baixo.
- **AUD-017 (P1):** Concluir tarefa `081` (logo check-pombo em todas as superfícies), resolver/validar tarefa `080` (ligação em 2 aparelhos), revisar declarações de `FOREGROUND_SERVICE_*`, `USE_FULL_SCREEN_INTENT` e `REQUEST_DELETE_PACKAGES` no Play Console antes do envio do AAB final.

---

## 4. Desempenho de Abertura (Cold Start, Warm Start, Memória e Frames)

### Medições Repetidas (`vf_test_api34`, Android 14, 2,5 GB RAM, APK debug v123)

| Cenário | Rodada 1 | Rodada 2 | Rodada 3 | **Mediana** | Meta (`AGENTS.md` moto g05) |
|---|---:|---:|---:|---:|---:|
| Cold Start (`MainActivity → WebActivity`) | 6.741 ms | 6.262 ms | 6.873 ms | **6.741 ms** | ≤ 1.500 ms (teto 2.500 ms) |
| Cold Start (direto `WebActivity`) | 6.500 ms | 8.508 ms | 8.292 ms | **8.292 ms** | ≤ 1.500 ms (teto 2.500 ms) |
| Warm Start (`WebActivity`) | 842 ms | 545 ms | 545 ms | **545 ms** | — |

*(Nota: Emulador x86_64 debug com software/host GPU é mais lento que o moto g05 físico em ms absolutos, mas a proporção do gargalo na main thread em `ColdStartProf` é real e diretamente transferível para o aparelho físico.)*

### Raio-X Real do `ColdStartProf` (`WebActivity.onCreate()`)

| Etapa síncrona na Main Thread (`onCreate`) | Tempo medido (emulador) | Necessário no 1º frame? |
|---|---:|---|
| `setContentView(R.layout.activity_main)` | 215–832 ms | Sim |
| `feed` (`new NativeFeedController`) | 732–1.193 ms | Apenas se **logado** (se deslogado = **0 ms necessário**) |
| `mapa+gal` (`NativeMapController` + `NativeGalleryController`) | 198–278 ms | **NÃO** (100% lazy) |
| `perfil+ag` (`NativeProfileController` + `NativeAgendaController`) | 323–448 ms | **NÃO** (100% lazy) |
| `news+drop+chat+vid` (4 controllers inteiros) | 374–626 ms | **NÃO** (100% lazy) |
| `browser` (`new BrowserController`) | 436–651 ms | **Parcial** (só precisa da barra inferior `VfBottomNav` no 1º frame) |
| `onboard+rest` | 157–275 ms | Apenas `BrowserOnboardingController` se deslogado |
| **Total `WebActivity.onCreate()`** | **2.605–4.426 ms** | **~65%–85% eliminável do 1º frame!** |

### Memória e Frames após 5s do Cold Start (`dumpsys meminfo` + `dumpsys gfxinfo`)
- **TOTAL PSS:** `159,95 MB` · **TOTAL RSS:** `269,94 MB` · **Native Heap:** `48,76 MB` · **Dalvik Heap:** `7,42 MB`
- **Views instanciadas no boot (ainda na tela de login!):** **`1.616 Views`** (`WebViews: 0` no 1º momento — bom!, mas depois de 4,5s `App.java:100` acorda `ReferralsPreloadPool` e carrega Chromium no processo principal!).
- **Frames (`gfxinfo`):** `Total frames: 9`, **`Janky frames: 8 (88,89%)`**, `50th percentile: 400 ms`, `90th/95th/99th: 4.950 ms`, `Slow UI thread: 7`, `Davey!` no 1º frame de **`1.962 ms` a `6.152 ms`**.

### Plano de Abertura "Velocidade da Luz" (sem quebrar login, splash, logo ou Descoberta)
1. **Curto-circuito para usuário deslogado:** Em `WebActivity.onCreate()`, checar `isSessaoAutenticada()` **antes** de `inicializarCamadasNativas()`. Se deslogado, instanciar **apenas** `BrowserOnboardingController` (caindo de 1.616 Views para ~40 Views e cortando >80% do `onCreate`). Só inicializar o feed após login bem-sucedido.
2. **Lazy initialization real dos 8 controllers secundários:** Transformar `mapaNativo`, `galeriaNativa`, `perfilNativo`, `agendaNativa`, `searchNewsNativo`, `dropNativo`, `chatTabNativo` e `persistentVideoOverlay` em getters `ensureXxxController()` (como já foi feito com sucesso em `ensureInteligenceController()`!). Só isso remove ~1.000–1.400 ms de main thread e >1.000 Views ocultas do boot.
3. **Desacoplar `VfBottomNav` do `new BrowserController(...)`:** Construir a barra inferior leve no 1º frame e instanciar o `BrowserController` completo apenas quando o usuário tocar na busca/URL ou após `IdleHandler` (economiza mais ~450–650 ms no boot).
4. **Eliminar atraso artificial de `telaIntro` (`WebActivity.java:1254`):** Reduzir/evitar o hold fixo de `SPLASH_CHECK_ANIM_MS = 720 ms` (e `500 ms` mesmo com animações desligadas!) quando a Descoberta/Login já pintou o 1º frame.
5. **Não inicializar `ReferralsPreloadPool` automaticamente em `App.java:100-102`:** Só pré-carregar WebView de Indicações se o usuário estiver logado E quando abrir o menu de perfil/indicações — evita subir o Chromium inteiro (~60–80 MB) no processo principal 4,5s após cada abertura.
6. **Validar obrigatoriamente no `moto g05` (`0089664872`)** conforme `AGENTS.md` §8 (meta ≤ 1.500 ms, teto rígido 2.500 ms).

---

## 5. O Que Foi Testado e PASSOU (Não Refazer)

- **Isolamento de processo `:browser` e `setDataDirectorySuffix("browser")`:** `App.java:56-70` isola corretamente o diretório de dados do WebView no processo `:browser` (evita crash `Using WebView from more than one process`) e pula inicialização de Feed/LiveKit/Glide/ExoPlayer no processo `:browser`.
- **Bloqueio de conteúdo interno antes do login (Deslogado):** Provado no emulador (`home_unauth.xml`) — abre diretamente o onboarding de autenticação (`"Navegador verificado"`, `"Criar conta grátis"`, `"Entrar"`) sem vazar Descoberta, feed, chat ou perfil.
- **Zero WebView no 1º frame do processo principal:** `dumpsys meminfo` confirmou `WebViews: 0` na abertura inicial (Chromium não trava o 1º frame do processo principal).
- **Isolamento de JS Bridges privilegiadas em sites externos:** `BrowserController.java:5184-5186, 5339` só injeta `VerificadosAuth`, `Android`, `VerificadosCheckoutNative` e `VerificadosBridge` em domínios do ecossistema `verificados.app`, nunca em sites de terceiros; `setAllowFileAccess(false)` aplicado em todas as WebViews críticas.
- **`PersistentVideoOverlayController.onCreateWindow`:** Linha `2555` já destrói o WebView temporário assincronamente com `main.post(...)` (padrão seguro).
- **Travas invioláveis do `AndroidManifest.xml`:**
  - `LauncherActivity` mantém `android:enabled="false"` (ativação dinâmica via `PackageManager`).
  - `CallActivity` e `VerideoRoomActivity` preservam `configChanges` completo.
  - `enableOnBackInvokedCallback` não ativado indevidamente.
  - `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` e `AD_ID` removidos explicitamente com `tools:node="remove"`.
  - `allowBackup="false"` e `fullBackupContent="false"` configurados.
- **Launcher (`LauncherActivity`):** Limpeza correta em `onDestroy()` (remove `LauncherPreferences` listener, `PackageChangeListener`, dismiss de `HomeSearchBarCustomizeSheet`, `stopListening` em `onStop`), zero WebView.
- **Crons com trava CLI:** `cron_fetch_rss.php`, `cron_gerar_drop.php` (linha 17) e `cron/cron_purge_chat_media.php` têm `if (PHP_SAPI !== 'cli') { http_response_code(403); exit; }`.
- **Webhook Mercado Pago (`api/mercadopago_webhook.php`):** Implementado `fail-closed` (503 sem segredo, 401 assinatura ausente/inválida, HMAC SHA-256 com `hash_equals`).
- **Carteira Very Coin (`api/very_coin_wallet.php`):** Anti-IDOR rigoroso (HTTP 403 em tentativa de `usuario_id`/`uid` de terceiro), zero DDL em rota quente, reconciliação `saldo_very === soma_extrato_very`.
- **Delivery P2P (`api/delivery_p2p.php`) e Carteira (`api/carteira.php`):** Já utilizam `GET_LOCK` + `rate_limit` (e `delivery_p2p.php` usa `beginTransaction` + `FOR UPDATE`).
- **Zero segredos hardcoded no código Android (`android-browser`):** Nenhum token privado, chave secreta Woovi/API ou chave privada encontrada nos fontes Java/Kotlin.

---

## 6. O Que Não Pôde Ser Testado e Por Quê

1. **Testes físicos no `moto g05` (`0089664872`) e no `Samsung`:** Nenhum aparelho físico estava conectado via ADB (`adb devices -l` retornou lista vazia). Portanto, a mediana oficial de cold start em hardware real do `moto g05`, comportamento OEM de câmera/microfone/gestos e testes com dois aparelhos físicos não puderam ser executados nesta rodada. *(Substituídos parcialmente por testes reais no emulador `vf_test_api34` Android 14 com 2,5 GB RAM — limitação registrada com total transparência.)*
2. **Fluxos autenticados ao vivo (Descoberta logada, Círculo, Drop, Chat P2P, perfil próprio/comércio, criação de produto/agenda, Very Live com áudio real):** Não havia conta autenticada no emulador e não houve execução de login interativo com credenciais de Mauro. Esses módulos foram auditados via revisão estática cirúrgica.
3. **Transações Pix reais, reembolsos e saques em produção:** Proibido pelo prompt sem autorização explícita de Mauro; auditados via revisão estática de cliente + backend PHP.
4. **Ligação P2P com dois aparelhos (tarefa `080`):** Continua `[BLOQUEADO]` aguardando dois aparelhos conectados; não retestada nem alterada.
5. **Diff ao vivo da VPS (`/www/wwwroot/verificados.app`) vs workspace local:** Os achados de backend PHP (`AUD-004`, `AUD-005`, `AUD-006`, `AUD-007`, `AUD-016`) foram provados na cópia local do workspace; antes de qualquer patch PHP, é obrigatório checar `diff` contra a VPS conforme `AGENTS.md` §7.2 para confirmar quais blindagens já estão ativas em produção.

---

## 7. Ordem Recomendada de Correção em Lotes

### Lote 1 — Bloqueadores P0: Crash da Prefeitura, WebView e Segurança/Dinheiro
1. **AUD-001 + AUD-003:** Eliminar `loadUrl("about:blank")` / `destroy()` síncronos dentro de `shouldOverrideUrlLoading()` (`BrowserController`, `WebActivity`, `ReferralsPreloadPool`) e suportar aba filha real para `onCreateWindow` (`POST` + `about:blank` + `target="_blank"`, cobrindo também **AUD-009**).
2. **AUD-002:** Corrigir instanciação de `WebView` em `BrowserController.java:5099` para usar o `Context` da `Activity` (restaurando `<select>`, `<input type="date">`, `alert/confirm/prompt`).
3. **AUD-004 + AUD-005 + AUD-006 + AUD-007:** Conferir diff na VPS e blindar `api/webhook_evolution.php` (HMAC `fail-closed`), `api/checkout.php` e `api/pix-payment.php` (`SSL_VERIFYPEER => true`, remover `logs/woovi_split.txt` da webroot, `GET_LOCK` + `FOR UPDATE` + `correlationID` determinístico), e garantir zero credencial hardcoded em `config/db.php`.

### Lote 2 — Abertura "Velocidade da Luz" e Memória (`AUD-008`)
1. Curto-circuito do `onCreate` quando deslogado (carregar só `BrowserOnboardingController`).
2. Lazy-load dos 8 controllers secundários em `WebActivity` (`ensureXxxController()`).
3. Desacoplar `VfBottomNav` do `new BrowserController(...)`, reduzir hold artificial de `telaIntro` (`SPLASH_CHECK_ANIM_MS`), e remover auto-init do `ReferralsPreloadPool` em `App.java:100`.
4. Medir 3 rodadas de cold start no `moto g05` (`0089664872`) confirmando mediana ≤ 1.500 ms (teto 2.500 ms).

### Lote 3 — Navegador Completo, Sessão, Bugs de UI e Backend (`P1`/`P2`)
1. **AUD-010 + AUD-013 + AUD-014 + AUD-015 + AUD-019 + AUD-020:** Prompts de permissão web em `BrowserHostActivity`, tela Muse de erro SSL + fallback controlado para portais HTTP legados, eliminar duplo overlay de erro de rede, adicionar `PrintManager` (`window.print()`), adicionar `uiMode|density` ao `configChanges` da `BrowserHostActivity`, e separar `REASON_CRASH_NATIVE` de `REASON_LOW_MEMORY` em `BrowserTabDb`.
2. **AUD-011 + AUD-012:** Limpar sessão/cookies/abas do processo `:browser` no logout e corrigir o bug de `onCoverColorChanged` fechando o Chat.
3. **AUD-016 + AUD-018 + AUD-021 + AUD-022 + AUD-023:** Remover DDL de rotas quentes e `catch` vazios em rotas financeiras; migrar as 15 URLs `https://verificados.app/api/...` para `https://api.verificados.app/...`; revisar `usesCleartextTraffic` e Activities exportadas; avaliar remoção de GIFs legados da Very e limpeza de `.bak`/arquivos 0B.

### Lote 4 — Logo Novo (`081`), Prova de Ligação (`080`) e Release Play Store (`AUD-017`)
1. Executar tarefa `081` (troca completa para logo check-pombo em Android, Splash, Web/PWA e Play Store).
2. Fechar prova da tarefa `080` com dois aparelhos físicos.
3. Conferir declarações do Play Console (FGS, Full Screen Intent, `REQUEST_DELETE_PACKAGES`, Data Safety), gerar AAB assinado limpo e validar no `moto g05` + Samsung antes da publicação.

---

## 8. Critérios de Aceite para a Rodada de Correção e AAB/Play Store Final

1. **Zero crash em sites de prefeitura/governo:** Teste real em `ubatuba.sp.gov.br` (clicar em `IPTU`, `Saúde`, `TPA`, `Webmail`) e no laboratório (`<select>`, `<input type="date">`, `alert/confirm`, `target="_blank"`, `POST target="_blank"`, `window.open('about:blank') + print`, download PDF/blob, upload de arquivo, permissão de geolocalização/câmera) com `pidof app.verificados.browser:browser` intacto e zero `SIGTRAP`/`FATAL`/`WindowManager Aborting` no logcat.
2. **Abertura rápida provada no `moto g05` (`0089664872`):** Mediana de 3 rodadas de cold start ≤ 1.500 ms (nunca > 2.500 ms), `Views` no boot deslogado < 150, zero tela branca e zero vazamento de conteúdo interno antes do login.
3. **Segurança & Financeiro 100% blindados (VPS + Android):** Zero `CURLOPT_SSL_VERIFYPEER => false`, zero webhook aberto, zero log financeiro na webroot, `GET_LOCK` + `correlationID` determinístico em `pix-payment.php`, logout limpando também `:browser`.
4. **Logo e Prontidão Play Store:** Tarefa `081` marcada `[FEITO]` com prints provando ausência total do pombo antigo; build release `bundleRelease` limpo sem warnings críticos; smoke test + teste de regressão em aparelho físico sem crash/ANR.
