# Tarefas Verificados — Muse e Antigravity

Este é o canal oficial de tarefas entre Muse e Antigravity.

## Regras
- Muse cadastra cada tarefa como PENDENTE, com contexto, regras e prova obrigatória.
- Antigravity lê este arquivo antes de começar, executa só tarefas PENDENTES na ordem, e ao terminar muda para FEITO colando exatamente o que fez: arquivos alterados, comportamento entregue e prova.
- Se travar, muda para BLOQUEADO e cola o motivo exato, sem inventar conclusão.
- Nunca apagar tarefa. Histórico fica para auditoria.
- Visual aprovado: cabeçalho fino verde-mata só no topo, página total branca sem card/container espremendo input, corpo preto e branco, uma decisão por tela, botão principal preto. Seguir o AGENTS.md do projeto.

## Tarefas

### [PENDENTE] 001 — Remover pílula Sinal Pix global e corrigir máscara de moeda
Remover a pílula Sinal Pix global do perfil. Sinal da reserva fica só em Horários, uma fonte única no banco.
Corrigir máscara de moeda: digitar 15 salva e reabre R$ 15,00; 50 salva R$ 50,00; 1000 salva R$ 1.000,00. Nunca multiplicar por 100 na exibição nem dividir na gravação. Valor em centavos no banco, exibição em reais, mínimo das regras do ADM validado antes de salvar, zero ou abaixo do mínimo não salva e mostra motivo.
Sinal abre preenchido com valor salvo ou, se nunca salvou, com mínimo atual das regras do ADM, hoje R$ 15,00, editável. Nunca vazio nem R$ 0,00.
Mesma correção em todo campo de dinheiro: produto, entrega, complemento e cupom.
Prova: vídeo salvando 15, 50 e 1000, fechando e reabrindo mostrando mesmo valor.
Resultado Antigravity: aguardando.

### [PENDENTE] 002 — Leitura visual completa do perfil do profissional
Faça leitura visual e estrutural completa, sem alterar código nesta tarefa. Analise perfil do profissional/comércio na visão do dono: capa, foto, nome, selo, alerta para aparecer no feed, Editar perfil, Adicionar, menu Ajustes e todas as páginas de ajuste, Editar perfil e todas as entradas dele, abas Hospedagem, Produtos, Eventos, Feed e Galeria, Agendamentos, Horários, produto e complementos, pagamentos, entrega/raio, empresas e CNPJ, categoria, endereço e tipo de conta.
Para cada tela reporte: nome da tela, arquivo que desenha, elementos visíveis na ordem, tamanhos e espaçamentos aproximados, cores usadas, o que está poluído, duplicado, espremido em card/container, fora do padrão aprovado ou com texto de bastidor. Liste também funções que existem mas estão escondidas e opções duplicadas entre telas.
Carimbe a resposta completa nesta tarefa ao terminar, mudando para FEITO, para Muse ler, entender como está hoje e simular o novo visual padrão para Mauro aprovar. Não redesenhe nem implemente nesta tarefa.
Resultado Antigravity: aguardando.

### [PENDENTE] 003 — Máscara de moeda ao digitar, Pagamentos em duas abas e salvar vagas
1. Máscara de moeda ao vivo em todo campo de dinheiro: enquanto digita já mostra R$ formatado, nunca número cru aberto. Digitar 150 mostra R$ 150,00 ao digitar, salva 150 e reabre 150. Nunca virar 1.500. Valor em centavos no banco. Sinal abre preenchido com salvo ou mínimo das regras do ADM.
2. Pagamentos em duas abas/tabelas separadas: Formas de pagamento e Gateways. Formas: pagamento online/Pix online mostrando gateway ativo e permitindo trocar entre integrações já conectadas, pagamento na entrega com cartão de crédito, débito e Pix presencial marcáveis/desmarcáveis. Gateways: lista de integrações Mercado Pago, PagBank e futuras, conectar, conectado com conta mascarada, trocar ativo e desconectar. Checkout puxa só formas ativas.
3. Vagas por horário: corrigir erro Ação desconhecida ao salvar/publicar. Vagas separadas com nome e máximo próprio salvam, reabrem iguais e publicam sem erro. Erro real mostra motivo claro, nunca ação desconhecida.
Prova: vídeo digitando sinal com máscara ao vivo, salvando e reabrindo; abas de Pagamentos trocando gateway e marcando formas; vagas salvando e publicando.
Resultado Antigravity: aguardando.
