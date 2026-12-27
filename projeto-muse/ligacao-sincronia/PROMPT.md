# PROMPT SÊNIOR — LIGAÇÃO VERIFICADOS COM SINCRONIA TOTAL
## Para Antigravity com Gemini Neon em esforço alto

Você vai corrigir a ligação P2P do Verificados. Antes de alterar qualquer arquivo, leia e siga o `AGENTS.md` do projeto, inventarie a implementação atual e reproduza o bug com dois aparelhos/contas reais.

Bug relatado por Mauro em 27/12/2026: ele ligou de um celular para outro; a tela de quem ligou mostrou que estava ligando, mas o outro aparelho não chamou. Quando ele desligou, o outro aparelho começou a chamar. Isso é proibido. Ligação tem que ter sincronia total: ligou, toca na hora no outro; desligou, corta para todo mundo; evento atrasado nunca ressuscita chamada encerrada.

## 1. Verdade da interface

A interface nunca mente sobre o estado da ligação.

- `Conectando`: o servidor ainda não recebeu confirmação de que o aparelho destinatário está online e tocando. Vale para internet fraca, app fechado, push a caminho, destinatário sem internet ou sinalização pendente.
- `Conectado · chamando`: somente depois que o aparelho destinatário confirmar ao servidor que recebeu a chamada, está online, abriu a tela/alerta e começou a tocar/vibrar. Nunca mostrar “chamando” só porque quem ligou apertou o botão.
- `Em chamada`: somente depois de aceite e mídia/conexão estabelecida, ou estado equivalente real do provedor WebRTC usado.
- `Encerrada`, `Recusada`, `Ocupado`, `Sem resposta`, `Sem conexão`: estados finais claros, sem tela fantasma.
- Se destinatário estiver sem internet, quem ligou permanece em `Conectando` até timeout e depois vê `Sem conexão` ou `Sem resposta`, conforme o fato. Não fingir toque.

## 2. Inventário obrigatório

Cole no resultado:

- tecnologia atual: WebRTC próprio, provedor, WebSocket, Firebase/FCM, Supabase Realtime, polling ou outro;
- fluxo atual completo de criar, receber, aceitar, recusar, cancelar e encerrar;
- onde nasce o atraso que fez tocar depois de desligar;
- se existe ID único de chamada, estado no servidor, expiração, confirmação de toque e cancelamento propagado;
- comportamento com app aberto, segundo plano, fechado, tela bloqueada, sem internet e troca Wi-Fi/dados;
- logs com horário de cada evento nos dois aparelhos e no servidor durante a reprodução.

## 3. Servidor como fonte única da verdade

Toda chamada tem `call_id` único, chamador, destinatário, estado, versão/sequência, criada em, expira em e motivo final. O servidor decide transições; cliente não inventa estado final sozinho.

Estados mínimos:

`criando -> conectando -> tocando -> aceita -> em_chamada -> encerrada`

Saídas finais de qualquer estado não final:

`cancelada_pelo_chamador`, `recusada`, `ocupado`, `sem_resposta`, `sem_conexao`, `expirada`, `falha`.

Regras duras:

- Transição é atômica e idempotente. Evento repetido não duplica toque, aceite ou encerramento.
- Cada evento carrega `call_id`, sequência crescente e horário do servidor.
- Cliente ignora evento de chamada já final, evento fora de ordem e evento com sequência menor ou igual à última aplicada.
- Cancelar/encerrar grava estado final no servidor antes de responder sucesso a quem desligou, e propaga para todos os aparelhos/sessões dos dois usuários.
- Push, WebSocket ou fila que entregar convite atrasado deve consultar o estado atual antes de tocar. Se a chamada já terminou/expirou, descartar silenciosamente e registrar log. Nunca tocar depois do cancelamento.
- Convite de chamada expira rápido, por exemplo 35 a 45 segundos, e expiração também propaga para os dois lados.
- Se chamador fechar app, perder internet ou processo morrer durante `conectando/tocando`, servidor encerra por heartbeat/timeout e corta o toque do outro lado.
- Se destinatário aceitar e chamador cancelar ao mesmo tempo, servidor escolhe um vencedor atômico. O perdedor recebe estado final e fecha mídia/tela imediatamente, sem áudio fantasma.

## 4. Confirmação real de toque

Fluxo obrigatório:

1. Chamador toca ligar: tela mostra `Conectando`.
2. Servidor cria chamada e envia sinalização por canal em tempo real; se app destinatário estiver fechado, envia push de alta prioridade apropriado para chamada, respeitando regras Android/Play.
3. Destinatário recebe, valida `call_id` e estado no servidor, abre tela de chamada, começa toque/vibração e envia `ringing_ack` ao servidor.
4. Servidor muda para `tocando` e avisa chamador.
5. Só então chamador mostra `Conectado · chamando`.
6. Sem `ringing_ack`, chamador continua `Conectando`, mesmo que push tenha sido enviado. Push enviado não é prova de toque.

Meta de experiência em rede normal: toque no destinatário em até cerca de 1 a 2 segundos; se passar disso, interface continua honesta em `Conectando` e logs mostram onde travou.

## 5. Cancelar e encerrar cortam todo mundo

- Chamador cancela em `conectando` ou `tocando`: servidor finaliza, destinatário para de tocar na hora, fecha tela, cancela notificação e descarta convite pendente.
- Destinatário recusa: chamador sai de `Conectado · chamando` na hora e vê `Recusada`.
- Qualquer lado encerra em chamada: mídia fecha, microfone/câmera desligam, tela fecha e o outro lado recebe final.
- Botão desligar responde visualmente na hora, mas estado final continua vindo do servidor; se rede falhar, mostrar encerramento local e reconciliar assim que voltar, sem manter outro tocando por evento velho.
- Nenhuma notificação, tela cheia, vibração ou som pode sobreviver ao estado final.

## 6. Presença, ocupado e múltiplos aparelhos

- Presença online é sinal recente de heartbeat/canal conectado, não apenas usuário cadastrado.
- Destinatário em outra chamada: servidor responde `ocupado` sem tocar por cima, salvo regra futura explícita de chamada em espera.
- Se usuário tiver mais de um aparelho/sessão, todos recebem; primeiro `ringing_ack` válido marca tocando; aceite/recusa em um aparelho cancela toque nos demais.
- Troca de conta limpa chamadas, tokens e telas da conta anterior.
- Bloqueio, código de chat e permissões existentes continuam valendo; ligação não fura privacidade.

## 7. Rede ruim e recuperação

- Reconexão de WebSocket/sinalização busca estado atual da chamada antes de mostrar qualquer tela.
- Troca Wi-Fi/dados durante toque ou chamada não cria segunda chamada nem ressuscita final.
- Fila offline não guarda convite de chamada para entregar minutos depois. Chamada é tempo real ou expira.
- Relógio do aparelho não decide expiração; horário do servidor decide.
- Logs estruturados por `call_id`: criada, sinalização enviada, push enviado, recebida, `ringing_ack`, aceita, recusada, cancelada, expirada, mídia conectada, encerrada e motivo.

## 8. Interface

- Quem liga: foto/nome, `Conectando` com animação discreta; depois `Conectado · chamando`; depois cronômetro somente em chamada real.
- Quem recebe: tela de chamada imediata, nome/foto, aceitar/recusar grandes e claros.
- Sem texto técnico, sem ID, sem erro cru.
- Estados finais voltam ao chat/perfil sem deixar modal preso.
- Histórico registra chamada perdida/recusada/cancelada conforme fato, sem duplicar.

## 9. Testes obrigatórios com dois aparelhos

Não carimbe FEITO sem prova. Entregue vídeos/logs sincronizados de:

1. App aberto nos dois: ligou, tocou em 1–2s, chamador só mostrou `Conectado · chamando` após toque real.
2. Destinatário em segundo plano e tela bloqueada.
3. Destinatário com app fechado.
4. Destinatário sem internet: chamador fica `Conectando`, nunca `chamando`, e termina em estado honesto.
5. Chamador cancela antes do toque: destinatário nunca toca depois.
6. Chamador cancela enquanto toca: toque corta na hora.
7. Destinatário recusa: chamador atualiza na hora.
8. Aceite e cancelamento simultâneos: um vencedor, sem áudio/tela fantasma.
9. Destinatário ocupado em outra chamada.
10. Chamador mata app durante toque: outro para de tocar por timeout/heartbeat.
11. Troca Wi-Fi/dados durante toque e durante chamada.
12. Evento atrasado/duplicado injetado ou simulado: descartado sem tocar.
13. Encerrar em chamada por cada lado: mídia e tela fecham nos dois.

Cole arquivos alterados, build identificado, tempos medidos de toque/cancelamento e logs por `call_id` sem dados sensíveis.

Critérios de reprovação imediata:

- tocar depois de cancelar;
- mostrar `chamando` sem `ringing_ack`;
- desligar e outro continuar tocando;
- chamada final ressuscitar por push/evento atrasado;
- dois estados diferentes nos aparelhos por mais de um instante de propagação;
- microfone/câmera continuarem ativos após encerrar.

Ao terminar, atualize a tarefa 080 somente com o que foi realmente feito e provado. Se travar, BLOQUEADO com motivo exato. Nunca apague histórico.
