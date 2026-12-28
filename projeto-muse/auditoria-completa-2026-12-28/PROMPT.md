# PROMPT SÊNIOR — AUDITORIA COMPLETA DO VERIFICADOS
## Somente auditoria nesta rodada: não corrigir código ainda

Você vai fazer uma vistoria profunda no aplicativo Verificados inteiro. Antes de qualquer coisa, leia e siga o `AGENTS.md` do projeto. Esta tarefa é **auditoria e diagnóstico**, não correção. Não altere código de produção, não gere AAB, não suba nada para a Play Store e não mexa no logo nesta tarefa. A troca do logo continua na tarefa 081. Depois que este relatório estiver salvo no GitHub, Mauro vai chamar o Muse para analisar, priorizar e escrever o contraprompt de correção. Só então você corrige, gera o AAB e sobe a versão final com o logo novo.

## Bug que disparou a auditoria

Mauro relatou em 28/12/2026: pesquisou um site da prefeitura dentro do navegador do Verificados, clicou em uma função do site e o navegador fechou na hora, voltando para a Descoberta. Não está claro ainda se foi crash do processo, morte do renderer da WebView, exceção Java/Kotlin, falta de memória, navegação externa mal tratada ou retorno de pilha. Descubra com prova. Não chute causa.

Reproduza o padrão de sites de prefeitura/governo e serviços públicos: formulários longos, login, captcha, popup, nova aba, redirecionamento, download de PDF/boleto, upload de documento, seletor de arquivo, impressão, geolocalização, links `tel:`, `mailto:`, WhatsApp, intent externo, JavaScript dialog, iframe, certificado, página pesada e função que abre janela nova. Capture logcat completo, stack trace, `onRenderProcessGone`, `onReceivedError`, `onReceivedHttpError`, erro SSL, memória antes/depois e estado da navegação.

## Escopo obrigatório da vistoria

Audite o aplicativo inteiro, não só o navegador:

1. **Abertura e desempenho:** cold start, warm start, splash, primeiro frame útil, tempo até Descoberta interativa, travamentos, ANR, jank, frames perdidos, uso de CPU/memória/bateria, inicialização preguiçosa, trabalho na main thread, imagens pesadas, cache e rede na abertura. Meta: abertura percebida “velocidade da luz” sem tela branca, salto de layout ou conteúdo interno vazando antes do login.
2. **Navegador/WebView:** crash, renderer morto, tela branca, voltar, abas/janelas, popup, download/upload, arquivo, câmera, microfone, geolocalização, permissões, cookies, sessão, cache, modo desktop, zoom, texto, links externos, deep links, Custom Tabs, folha de confiança, selo/avaliação, histórico, favoritos, busca, VeriLink e recuperação após processo morto.
3. **Navegação e estado:** pilha de telas, botão voltar Android, gestos, troca de aba, rotação, fonte grande, tela pequena, teclado, modal preso, estado perdido, duplicação de tela, logout/login, troca de conta e vazamento de dados entre contas.
4. **Descoberta, Círculo, Drop, Chat e perfil:** carregamento, cidade/coordenada, filtros, vazio dinâmico, mapa, posts, mídia, código de chat, mensagens, áudio, foto, vídeo, notificações e deep links.
5. **Comércio e transação:** cadastro, configuração, delivery por perímetro, produto, complementos, cupom, reserva, agenda, sinal Pix, checkout, recebedor real, QR Code, reembolso, cancelamento, extrato, Pagar Online, Very Coin, saldo real, saque e reconciliação. Nenhum teste com Pix real sem autorização explícita de Mauro.
6. **Very e Veri-Call:** estados ouvindo/confirmando/consultando/falando, avatar, boca, áudio, interrupção, busca, cards, agendamento, créditos/recarga, ligação P2P, sincronia Conectando/Conectado chamando, cancelamento e notificação de chamada. A tarefa 080 continua BLOQUEADO aguardando prova com dois aparelhos; não apague nem reescreva esse estado.
7. **Launcher/Home:** virar tela inicial, barra de busca personalizável, gestos, gaveta, temas, ícones, papel de parede, voltar, desempenho e reversibilidade.
8. **Backend, API e dados:** erros silenciosos, timeout, retry, idempotência, concorrência, webhook duplicado, cache velho, sincronização entre aparelhos, fila offline, migração, backup, logs e observabilidade.
9. **Segurança e privacidade:** segredo no cliente, token, sessão, permissão excessiva, dado pessoal em log, CPF exposto, link inseguro, WebView JavaScript bridge, upload/download, autenticação, aparelho novo e superfície de fraude. Não cole segredo, senha, token, código Pix ou dado pessoal no relatório.
10. **Play Store e lançamento:** versão, AAB, assinatura, permissões, política de dados, conta de teste, ícone/logo, splash, ficha, crash em Android recente e aparelho fraco. Nesta rodada só auditar prontidão; não subir.

## Método obrigatório

- Inventarie versão do app, commit/build, aparelhos disponíveis, Android de cada um e estado das tarefas 080 e 081.
- Rode testes reais no moto g05 e, se estiver conectado, no Samsung. Se um aparelho não estiver disponível, registre a limitação sem fingir prova.
- Colete logcat, stack traces, tempos de abertura repetidos, memória, frames e vídeos/prints dos bugs P0/P1.
- Faça revisão estática dos caminhos críticos e cruze com comportamento real. Código bonito não prova que funciona; print sem log também não prova causa.
- Separe fato provado, hipótese forte e suspeita. Nunca apresente hipótese como causa raiz.
- Não corrija nada nesta rodada, mesmo bug fácil. Se encontrar risco imediato de perda de dinheiro, vazamento de dado ou crash total, destaque como P0 no topo.

## Relatório que deve ser salvo no GitHub

Salve em `projeto-muse/auditoria-completa-2026-12-28/RELATORIO.md`. Se houver evidências grandes, salve arquivos pequenos e referencie nomes; respeite o limite de 20 MB do Antigravity e não suba vídeo pesado sem necessidade.

Estrutura obrigatória:

1. Resumo executivo: estado geral, maiores riscos e se o app está pronto ou não para AAB/Play Store.
2. Bug da prefeitura: reprodução, evidência, causa provada ou hipótese, impacto e correção recomendada.
3. Tabela de achados com ID `AUD-001`, severidade P0/P1/P2/P3, área, título, evidência, arquivo/linha quando houver, passos de reprodução, causa, impacto no usuário, correção recomendada, esforço, risco da correção e teste de aceitação.
4. Desempenho de abertura: medições repetidas, gargalos e plano para deixar rápido sem quebrar login, splash, logo ou Descoberta.
5. Lista do que foi testado e passou, para o Muse não mandar refazer o que já está bom.
6. Lista do que não pôde ser testado e por quê.
7. Ordem recomendada de correção em lotes: primeiro crash/segurança/dinheiro, depois abertura/desempenho, depois experiência e polimento.
8. Critérios de aceite para a rodada de correção e para gerar AAB/subir Play Store com logo novo.

Ao terminar, atualize somente a tarefa 082 no arquivo oficial com o caminho do relatório, resumo dos P0/P1 e limitações. Não marque correção como feita. Não apague histórico. Se não conseguir auditar algo essencial, marque BLOQUEADO com motivo exato e entregue o relatório parcial do que foi provado.
