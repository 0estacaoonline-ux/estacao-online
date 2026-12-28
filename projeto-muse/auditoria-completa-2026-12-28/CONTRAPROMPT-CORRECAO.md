# CONTRAPROMPT SÊNIOR — CORREÇÃO TOTAL PÓS-AUDITORIA 082
## Para Antigravity com Gemini Neon em esforço alto

Você vai corrigir o Verificados a partir do relatório `projeto-muse/auditoria-completa-2026-12-28/RELATORIO.md`. Leia o `AGENTS.md` do projeto, o relatório inteiro e as tarefas 080, 081 e 082 antes de alterar qualquer arquivo. O relatório é bom porque reproduziu o bug da prefeitura com tombstone, mas tem limites que você deve respeitar: testes ao vivo foram em emulador, não no moto g05/Samsung; achados PHP foram provados no workspace e precisam de diff contra a VPS antes de patch; fluxos autenticados, Pix real e ligação em dois aparelhos não foram provados. Não transforme hipótese em fato e não carimbe FEITO sem prova física quando a prova física for exigida abaixo.

Objetivo final desta rodada: corrigir P0/P1 e P2 que afetam lançamento, aplicar o logo check-pombo da tarefa 081, provar em aparelho físico, gerar AAB assinado limpo e subir na Play Store com ficha/logo novos, somente se todos os gates de aceite passarem. Se aparelho físico, acesso ao Play Console ou declaração obrigatória faltar, pare antes de publicar, marque BLOQUEADO com motivo exato e entregue o AAB/relatório prontos. Nunca publique versão quebrada para cumprir prazo.

## Lote 1 — Crash da prefeitura e navegador de verdade

Corrija AUD-001, AUD-002, AUD-003, AUD-009, AUD-010, AUD-013, AUD-014, AUD-015, AUD-019 e AUD-020 como um sistema só:

- Nunca chamar `loadUrl("about:blank")`, `destroy()` ou limpeza destrutiva sincronamente dentro de `shouldOverrideUrlLoading`, `onCreateWindow` ou callback reentrante do Chromium. Padronize descarte assíncrono seguro em todos os lugares, incluindo `BrowserController`, `WebActivity` e `ReferralsPreloadPool`, com timeout para não vazar WebView.
- `target="_blank"` e `window.open()` com gesto do usuário devem abrir aba filha real anexada ao `WebViewTransport` quando houver POST, `window.opener`, `about:blank + document.write` ou impressão. Não descarte corpo POST de boleto, guia, certidão ou formulário de prefeitura.
- WebView do navegador externo deve ser criado com contexto da Activity para restaurar `<select>`, `<input type="date">`, `alert`, `confirm` e `prompt`. Tema escuro se resolve sem quebrar WindowToken.
- Permissões web de câmera, microfone e geolocalização: prompt nativo claro, permissão runtime Android, decisão por origem quando aplicável e negação sem travar a página. Nada de negar tudo silenciosamente.
- Erro SSL: manter cancelamento seguro por padrão, mostrar tela/sheet em português explicando certificado inválido e domínio. Sem bypass escondido. Portal municipal HTTP legado só com confirmação explícita do usuário e aviso de risco, sem quebrar porta não padrão.
- Um único overlay de erro de rede, textos no idioma ativo, botão tentar novamente funcionando.
- `window.print()` e ação imprimir/salvar PDF via `PrintManager`.
- `BrowserHostActivity` não perde formulário em mudança de tema/densidade.
- Separar telemetria de crash nativo, renderer morto e low memory. Site saudável não vira “pesado/LMK” porque o app crashou.

Prova obrigatória no moto g05 físico: abrir `https://www.ubatuba.sp.gov.br/`, tocar IPTU e outros atalhos `_blank`, formulário com select/data/alert/confirm, POST `_blank`, `window.open('about:blank') + print`, download PDF/blob, upload de arquivo, geolocalização/câmera quando o site pedir. Logcat sem `SIGTRAP`, `FATAL`, `WindowManager Aborting`, processo `:browser` vivo e retorno correto à Descoberta.

## Lote 2 — Segurança, dinheiro e backend

Corrija AUD-004 a AUD-007, AUD-011, AUD-016, AUD-018 e AUD-021. Antes de patch PHP, faça diff arquivo a arquivo contra a VPS e registre no resultado o que já estava blindado em produção e o que realmente mudou.

- `webhook_evolution.php`: fail-closed com segredo/HMAC de `/etc/verificados/secrets.php`, `hash_equals`, 503 se segredo ausente no servidor, 401/403 se requisição inválida. Alinhar header na Evolution API sem derrubar integração legítima.
- Todo cURL financeiro e externo: `CURLOPT_SSL_VERIFYPEER => true` e `CURLOPT_SSL_VERIFYHOST => 2`. Zero exceção escondida.
- Remover log financeiro da webroot, apagar/rotacionar log exposto conforme procedimento seguro, permissão mínima e nenhum Pix/CPF/token cru em log.
- Pix idempotente: lock/transação, `SELECT ... FOR UPDATE` ou equivalente, `correlationID` determinístico com unicidade, reaproveitar cobrança pendente válida e provar duas chamadas paralelas retornando a mesma cobrança sem duplicar na Woovi. Não fazer Pix real sem autorização explícita de Mauro; use ambiente/teste ou prova controlada aprovada.
- Credencial hardcoded: remover do workspace/repo e ler só de segredo fora da webroot. Se a credencial já esteve em repositório, backup compartilhado ou arquivo exposto, trate como comprometida: rotacione a senha do banco e atualize segredos sem imprimir valor em log, tarefa ou chat.
- Logout limpa sessão, cookies, WebStorage e abas do processo `:browser`; troca de conta não vaza dado da conta anterior.
- DDL fora de rota quente, migrations dedicadas, `catch` financeiro com log estruturado sem segredo e resposta de erro honesta.
- Migrar chamadas Android para `https://api.verificados.app/...` conforme padrão do projeto, sem quebrar compatibilidade.
- Cleartext desligado por padrão, exceção só onde houver necessidade provada e documentada. Activities exportadas revisadas uma a uma.

## Lote 3 — Abertura velocidade da luz

Corrija AUD-008 e AUD-012 sem redesenhar a alma do app:

- Deslogado abre só onboarding/login, sem instanciar feed, mapa, perfil, agenda, news, Drop, chat, vídeo ou navegador completo antes do primeiro frame. Zero vazamento de conteúdo interno.
- Logado abre Descoberta interativa primeiro; controllers secundários nascem preguiçosos no primeiro uso ou em idle depois do primeiro frame, sem salto visual.
- Barra inferior leve separada do `BrowserController` completo.
- Sem hold artificial de splash quando a tela já pintou. Splash novo do logo não pode atrasar abertura.
- `ReferralsPreloadPool` não sobe Chromium sozinho segundos depois de abrir; só quando houver intenção real de uso.
- Corrigir `onCoverColorChanged` fechando Chat.
- Medir no moto g05 físico, build release ou equivalente fiel: 3 cold starts, mediana alvo até 1.500 ms e teto 2.500 ms para primeiro frame útil/interativo conforme `AGENTS.md`; warm start, PSS, Views no boot, frames/jank e vídeo de abertura. Emulador não substitui essa prova.

## Lote 4 — Logo, ligação, Play Store e AAB

- Executar tarefa 081 inteira: logo check-pombo branco sem borda verde, asa suavizada, fundo preto no topo degradando para verde-mata embaixo, em ícone Android/adaptativo/monocromático, splash, topo/login/onboarding com símbolo transparente, favicon/PWA, Play Store 512 e feature graphic. Nenhum pombo antigo em superfície de usuário.
- Fechar tarefa 080 com dois aparelhos físicos se estiverem conectados: Conectando, Conectado chamando só após toque real, cancelar antes/durante, recusar, ocupado, sem internet, app fechado/tela bloqueada e encerrar por cada lado. Se os dois aparelhos não estiverem disponíveis, não finja prova e não publique como se estivesse fechado; registre bloqueio exato.
- Revisar permissões e declarações Play Console: foreground services, `USE_FULL_SCREEN_INTENT`, `REQUEST_DELETE_PACKAGES`, Data Safety, conta de teste, política de privacidade e justificativas. Remover permissão que não for indispensável.
- Limpar peso morto que afete lançamento sem quebrar função: dependência/asset legado só sai com prova de não uso e regressão.
- Gerar AAB assinado limpo, versão incrementada, instalar e fazer smoke test físico: abertura, login/deslogado, Descoberta, navegador prefeitura, chat, Pagar Online, Very, launcher e logo.
- Subir AAB e ficha/logo novos na Play Store somente após gates acima. Use liberação gradual se o Play Console permitir e for o caminho seguro; informe faixa, percentual, versão, commit, arquivos alterados e provas. Se acesso/declaração faltar, BLOQUEADO exato sem fingir publicação.

## Regras de execução

- Trabalhe em lotes, compile e teste ao fim de cada lote. Não empilhe correção sem prova.
- Não apague histórico das tarefas. Atualize 080, 081 e 083 somente com o que foi realmente feito e provado.
- Não cole segredo, senha, token, código Pix, CPF ou dado pessoal em tarefa, log ou relatório.
- Não faça Pix real, compra, saque ou publicação irreversível fora do escopo autorizado por Mauro nesta rodada.
- Resultado final deve listar: achados corrigidos por ID, arquivos alterados, diff VPS relevante, testes físicos, tempos de abertura, estado da ligação, estado do logo, AAB gerado, Play Store publicada ou bloqueio exato.
