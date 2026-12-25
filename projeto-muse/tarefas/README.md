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
