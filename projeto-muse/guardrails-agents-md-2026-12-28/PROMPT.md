# PROMPT — TRAVAS ANTI-REGRESSÃO NO AGENTS.md DO VERIFICADOS

Atualize o `AGENTS.md` do projeto para impedir que função nova quebre navegador, abertura, login, Pix, chat, ligação ou lançamento. Não apague coordenadas boas que já existem. Reorganize só onde estiver repetido ou contraditório, preserve regras de Mauro e transforme conselho solto em regra verificável com prova obrigatória. Se alguma regra antiga conflitar com auditoria 082/contraprompt 083, a regra mais segura e recente vence e a contradição deve ser removida.

## Diagnóstico que deve virar regra

O Chrome/WebView não quebrou porque “modificação sempre quebra”. Quebrou porque o app cresceu com muitos controllers acoplados na abertura, callbacks do Chromium chamando código destrutivo de forma reentrante, WebView criado sem contexto de Activity, popup descartando POST, backend com padrões diferentes por rota e falta de portão automático de regressão. AGENTS.md em texto ajuda, mas não segura sozinho: precisa checklist obrigatório, teste repetível e proibição de carimbar FEITO sem evidência.

## Regras obrigatórias para inserir

### 1. Antes de mexer
- Ler AGENTS.md, tarefa atual e arquivos do caminho afetado.
- Declarar mapa de impacto: telas, controllers, processo Android, backend, banco, permissões, Play Store e tarefas vizinhas que podem quebrar.
- Se a mudança tocar WebView, abertura, login, Pix, chat, ligação, launcher ou backend financeiro, tratar como área crítica e rodar matriz completa da área, não só teste da função nova.
- Mudança grande entra em lotes pequenos, compilando e testando ao fim de cada lote. Nada de empilhar dez funções e descobrir no final qual quebrou.

### 2. WebView/Chromium
- Nunca chamar `loadUrl`, `destroy`, `stopLoading` destrutivo ou troca de aba de forma síncrona dentro de `shouldOverrideUrlLoading`, `onCreateWindow` ou callback reentrante sem provar segurança. Descarte de WebView temporário é assíncrono, com timeout e sem `loadUrl("about:blank")` desnecessário.
- WebView visível nasce com contexto de Activity. Contexto de configuração sem WindowToken é proibido para navegador que precisa select, data, diálogo, permissão, upload ou print.
- `target="_blank"`, `window.open`, POST em nova aba, `window.opener`, `about:blank + document.write` e print são casos obrigatórios de teste.
- Permissão web, SSL, erro de rede, download, upload, geolocalização, câmera e microfone têm estado honesto em português. Negar tudo silenciosamente é bug.
- Crash nativo, renderer morto e low memory são telemetrias separadas. Nunca culpar RAM/site por crash do próprio app.

### 3. Abertura e desempenho
- Primeiro frame útil manda. Controller secundário nasce preguiçoso no uso ou em idle depois da tela interativa.
- Deslogado não instancia feed, mapa, chat, Drop, perfil, agenda, vídeo nem navegador completo.
- Splash não segura tela pronta. Logo/animação não pode atrasar abertura.
- Toda mudança na abertura mede cold/warm start no moto g05 físico, Views, memória e jank. Emulador ajuda a caçar, não fecha prova de desempenho.

### 4. Backend, dinheiro e segurança
- Antes de patch PHP, diff contra VPS. Workspace não é produção.
- Webhook fail-closed, TLS sempre verificado, segredo fora de código/webroot, log sem Pix/CPF/token cru, Pix idempotente com lock/transação/correlationID determinístico.
- DDL fora de rota quente. Catch financeiro registra erro sem segredo e responde honestamente.
- Credencial que já apareceu em código/backup compartilhado é tratada como exposta e rotacionada, sem imprimir valor.

### 5. Sessão e privacidade
- Logout/troca de conta limpa processo principal e `:browser`: cookies, WebStorage, abas, cache de papel e dados da conta anterior.
- Conteúdo interno nunca aparece antes de login confirmado, nem por um frame.

### 6. Prova antes de FEITO
Toda tarefa crítica termina com bloco de evidência contendo:
- arquivos alterados;
- build/commit;
- aparelho e Android usados;
- testes executados e resultado;
- logcat sem FATAL/SIGTRAP/ANR quando aplicável;
- prints/vídeo antes/depois em mudança visual;
- tempos de abertura quando tocar boot;
- limitações e o que não foi provado.
Sem evidência, não carimba FEITO. Se faltar aparelho, acesso ou declaração, BLOQUEADO com motivo exato.

### 7. Matriz mínima de regressão
Criar ou atualizar roteiro repetível, preferencialmente com página laboratório local e testes automatizados onde der, cobrindo:
- prefeitura/governo: link `_blank`, IPTU/serviço, select, data, alert/confirm, POST `_blank`, print/PDF, download, upload;
- abertura deslogado/logado, voltar, troca de aba, rotação/fonte grande;
- Descoberta cidade/filtros, Círculo, Drop, Chat, perfil;
- comércio, reserva, sinal Pix sem Pix real não autorizado, Pagar Online, Very Coin;
- Very ouvindo/consultando/falando, ligação dois aparelhos quando disponível;
- launcher/barra de busca;
- logout/troca de conta;
- backend webhook/Pix idempotência em teste controlado.
Se teste automatizado não cobrir, checklist manual assinado no resultado da tarefa. “Compilei” não é teste.

### 8. Lançamento
- AAB/Play Store só depois de P0/P1 fechados, logo conferido, permissões/declarações revisadas, smoke test físico e versão incrementada.
- Publicação bloqueada por aparelho/declaração/acesso deve ser dita como bloqueada, nunca maquiada como feita.

## Entrega
- Atualizar AGENTS.md do projeto sem apagar histórico de tarefas.
- Se houver arquivo de checklist/teste, criar ou atualizar no lugar padrão do projeto e referenciar no AGENTS.md.
- Rodar uma verificação rápida provando que as regras novas não contradizem tarefas 080, 081, 082 e 083.
- No resultado da tarefa 084, listar seções alteradas do AGENTS.md, checklist criado/atualizado e qualquer regra antiga removida por contradição.
