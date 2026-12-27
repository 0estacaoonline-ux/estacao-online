# PROMPT SÊNIOR — AVATAR VERY VIVA 2D/2.5D
## Para Antigravity com Gemini Neon em esforço alto

Você vai trabalhar no projeto Verificados. Antes de alterar qualquer arquivo, leia e siga o `AGENTS.md` do projeto e leia as tarefas 071 a 077 em `projeto-muse/tarefas/README.md`. Este prompt consolida essas tarefas a partir de dois vídeos reais gravados por Mauro em 27/12/2026: um da Very atual e um do avatar ao vivo do Muse como referência de vida. Não copie o personagem, a identidade nem assets do Muse. Copie somente os princípios de movimento: corpo inteiro responde, cabeça avança, ombros acompanham, escuta com micro movimentos e processamento só aparece durante trabalho real.

Não entregue animação genérica, GIF solto, troca de fotos ou promessa visual. Entregue sistema de estados dirigido por eventos reais, rig em camadas, prova em vídeo no moto g05 e medição de desempenho.

## 1. Leitura obrigatória dos vídeos e falhas atuais

A Very atual está “meia morta” por estes motivos observáveis:

1. De frente, praticamente só a boca mexe. Cabeça, pescoço, ombros, tronco, cabelo e olhar ficam travados.
2. A expressão fica neutra/triste quase o tempo todo, com sobrancelha caída e nenhum sorriso leve conforme o tom da fala.
3. O olhar fica fixo, sem micro desvios, sem atenção viva e sem reação ao usuário.
4. Ouvindo, ela fica paradona, só piscando de vez em quando.
5. Quando os resultados/JSON já chegaram e ela está falando a lista de pousadas, ela continua de lado mexendo no computador. Isso está errado: resultado chegou, ela fala de frente.
6. O rodapé continua dizendo “Buscando na cidade...” enquanto ela já apresenta resultados. Estado visual, estado de áudio e texto de status estão dessincronizados.
7. Há piscada de estado: ela volta de frente por um instante no meio da apresentação e retorna para digitando, sem motivo narrativo.
8. A transição frente/digitando troca escala e enquadramento de forma brusca: de frente é cabeça/ombros grandes; digitando vira corpo menor dentro do círculo.
9. A pose digitando repete o mesmo movimento, com cabeça travada de perfil e pouca variação de olhar/mãos.
10. Entrada e saída da tela mudam tamanho do avatar de forma seca.
11. O fundo branco do círculo destoa da identidade escura aprovada da Very e achata cabelo/rosto. Conferir o padrão atual do projeto antes de trocar; não inventar fundo novo sem comparar com a tela real.
12. Os cards avançam/destacam enquanto ela fala, o que é bom, mas o avatar não acompanha a apresentação. O destaque do card deve sincronizar com a menção falada sem roubar foco nem ficar pulando sozinho depois que a fala termina.

O avatar de referência parece vivo porque o corpo inteiro participa: inclina para o lado, avança para frente, recua, respira, sorri, pisca, muda escala com mola e, ouvindo, dá micro inclinações. Não há mão detalhada em cena; ombros e parte superior do corpo bastam.

## 2. Inventário antes de codar

Cole no resultado, antes da implementação ou junto dela:

- arquivos atuais do avatar, rig, estados, driver de boca, áudio PCM/RMS, Gemini Live, cards e status;
- quais assets existem em camadas e quais são imagens únicas;
- onde o estado muda hoje e qual evento dispara cada mudança;
- por que ela continua digitando depois que o resultado chega;
- por que o status continua “Buscando” durante a fala;
- fps e tempo de quadro atuais no moto g05;
- vídeo curto do estado atual, se ainda não existir prova equivalente.

Se faltar asset em camada, reconstrua com sobra escondida mantendo exatamente a mesma Very: mesma cara, cabelo loiro ondulado, camiseta preta com escudo verde, idade aparente, enquadramento e identidade. Sempre avatar, nunca humana. Mostre antes/depois dos assets.

## 3. Arquitetura do rig

Separar, no mínimo:

- fundo do círculo;
- cabelo de trás;
- tronco e ombros;
- parte superior dos braços, sem mostrar mãos como gesto;
- pescoço alongado por baixo do queixo e da gola;
- cabeça com cabelo da frente;
- sobrancelhas;
- olhos, pálpebras e direção do olhar;
- bochechas;
- boca e formas/visemas existentes.

Regras duras:

- Cabeça, pescoço e cabelo da frente formam grupo principal rígido. Rosto não deforma.
- Pivô de inclinação na base do pescoço, perto dos ombros, nunca no centro da cabeça.
- Malha/warp somente para suavizar pescoço e transição de ombro, com peso em degradê até zero no tronco. Nada de pixel descolando, pescoço quebrado, buraco na gola ou cabelo rasgando.
- Cabelo de trás acompanha com atraso elástico pequeno.
- Ombros sobem, descem e alternam discretamente. Mãos ficam fora do foco; não criar rig de dedos, palma, apontar com mão, mão no queixo ou aceno.
- Profundidade para frente por escala discreta, deslocamento vertical e parallax entre cabelo, tronco e cabeça. Aproxima em ênfase/acolhimento/pergunta e recua ao ouvir/pensar, sem estourar o círculo.
- Todas as camadas têm sobra escondida e borda alfa suave para os extremos do movimento.

## 4. Máquina de estados por evento real

Implemente estados explícitos, com uma única fonte de verdade. Avatar, status inferior, cards e áudio leem o mesmo estado. Proibido cada tela inventar seu próprio estado.

Estados mínimos:

1. `ouvindo`: usuário falando ou aguardando usuário. Boca fechada, olhar atento, respiração, ombros vivos, micro inclinação lateral de cabeça, micro aceno em pausas/ênfases quando houver sinal confiável de atividade de voz. Nunca paradona só piscando. Nunca mexer boca como se falasse.
2. `confirmando`: frase curta de frente, por exemplo “Ok, vou buscar pra você e já trago os resultados”, somente quando houver consulta real em seguida.
3. `consultando`: somente enquanto ferramenta, API, banco, busca ou processamento real estiver rodando. Pose digitando no notebook, olhar no teclado/tela, movimento relaxado e variado. Sem fala longa e sem fingir sincronização labial de perfil.
4. `falando`: resultado/JSON já chegou ou resposta comum já está pronta. Avatar de frente, boca sincronizada, pescoço, ombros, expressão e olhar vivos. Nunca digitando neste estado.
5. `apresentando_resultado`: variação de `falando` com cards. Card mencionado é destacado em sincronia com a fala; ao terminar, destaque para de avançar sozinho.
6. `pensando_sem_consulta`: somente se houver espera real sem ferramenta; olhar desvia curto, cabeça inclina leve, sem computador e sem loop.
7. `erro_ou_vazio`: sai de digitando, volta de frente e explica com expressão contida.
8. `interrompido`: usuário interrompe; boca fecha na hora, gesto para, volta para `ouvindo`.

Transições:

- Consulta começou: pode entrar em `consultando`.
- Resultado chegou: sai de `consultando` antes da primeira sílaba do resultado.
- Se áudio chegar durante a transição, bufferize só o necessário para não cortar a primeira palavra, sem atraso perceptível.
- Várias consultas em sequência: continua digitando enquanto houver trabalho real pendente, sem piscar entre poses.
- Resultado parcial para falar: vira de frente; só volta a digitar se nova consulta real começar.
- Conversa normal sem consulta nunca mostra digitando.
- Exibição mínima da pose digitando: cerca de 900 a 1.400 ms somente se consulta real começou, para não piscar. Nunca segurar resultado pronto por 3 a 4 segundos só para encenar esforço.
- Status inferior acompanha o estado real: “Ouvindo...”, “Buscando...” só consultando, “Very falando...” falando/apresentando, erro/vazio com texto próprio. Nunca “Buscando” durante apresentação.
- Transição frente/digitando em cerca de 200 a 350 ms, mesmo círculo, mesma posição e escala percebida compatível, sem salto, sem fundo piscando e sem trocar de pessoa.

## 5. Vida durante a fala

Dirija movimento pela fala real que está tocando:

- energia/RMS suavizada do PCM, pausas, ênfase e fim de frase;
- boca com ataque rápido, liberação suave e fechamento imediato em interrupção;
- se houver visema/fonema real no fluxo, use; se não houver, não invente que tem;
- inclinação lateral pequena, aproximadamente 1,5 a 3 graus;
- avanço para frente em ênfase/acolhimento/pergunta importante;
- ombros acompanhando respiração e intenção;
- sorriso leve de canto de boca e bochecha em trechos positivos/acolhedores;
- sobrancelha sobe discreto em pergunta/surpresa leve;
- olhar mantém contato com micro desvios naturais;
- piscar irregular humano, sem exagero;
- pausa natural entre gestos. Nada de balançar sem parar, tremer a cada sílaba, dançar ou repetir o mesmo gesto em toda frase.
- Em assunto sério, erro, cobrança ou reclamação, sem sorriso automático.

## 6. Vida ouvindo

Ouvindo não é congelada:

- boca fechada;
- micro inclinação lateral e retorno com mola;
- micro aceno em pausa/ênfase do usuário quando houver sinal;
- respiração e ombros discretos;
- olhar atento com leve desvio;
- leve avanço de atenção sem gesto de quem vai falar;
- ritmo variado, sem padrão mecânico repetido.

## 7. Pose digitando

- Só durante consulta/processamento real.
- Mãos no teclado podem existir nesta pose porque ela está trabalhando no notebook; a proibição de mão é para gestos de conversa de frente.
- Movimento relaxado, variado e contido, nunca rígido/frético.
- Olhar alterna teclado/tela de forma sutil.
- Sem lata, gole, troca de fotos ou pose nova que mude identidade.
- Ao terminar consulta, sai da pose antes de falar.

## 8. Cards e apresentação

- Card destacado acompanha a pousada/profissional/comércio mencionado na fala.
- Rolagem do carrossel suave, sem pulo e sem passar do item mencionado.
- Usuário tocar/arrastar card pausa o avanço automático até nova menção ou nova busca.
- Fim da fala não continua rolando cards sozinho.
- Avatar de frente durante toda apresentação.

## 9. Desempenho e fallback

- Mirar 60 fps no moto g05 de Mauro, medindo fps e tempo de quadro em conversa real.
- Animação não pode atrasar áudio, travar chat, reiniciar conversa, aquecer o aparelho ou drenar bateria em chamada longa.
- Aparelho fraco, economia de bateria ou movimento reduzido: manter boca, piscar, respiração e micro inclinação; desligar profundidade/gestos maiores.
- Nenhum custo, token ou número interno aparece na interface.

## 10. Testes e prova obrigatória

Não carimbe FEITO sem vídeos no aparelho real. Entregue:

1. Conversa normal de frente, sem digitando, com pescoço, ombros, avanço, sorriso leve e olhar vivos.
2. Usuário falando por 20 a 30 segundos e Very ouvindo viva, com micro inclinações e acenos naturais.
3. Pedido de pousadas: confirmação curta, digitando só durante consulta real, resultado chega, ela vira de frente antes de falar e apresenta cards sincronizados.
4. Busca rápida sem espera artificial longa e sem piscar pose.
5. Busca lenta com progresso honesto e específico, somente etapas reais.
6. Resultado vazio e erro saindo de digitando para explicação de frente.
7. Interrupção no meio da fala fechando boca e voltando para ouvindo.
8. Várias consultas em sequência sem piscar entre frente/digitando.
9. Comparação antes/depois de identidade e assets.
10. FPS, tempo de quadro, arquivos alterados e build identificado.

Critérios de reprovação imediata:

- falar resultado digitando;
- status “Buscando” durante apresentação;
- pescoço descolando ou rosto deformando;
- ouvindo paradona só piscando;
- gesto de mão de frente;
- sorriso fixo ou careta;
- troca de identidade;
- card avançando sozinho após fala;
- queda perceptível de fps ou atraso de áudio.

Ao terminar, atualize as tarefas 071 a 077 no arquivo oficial somente com o que foi realmente feito e provado. Se algo travar, marque BLOQUEADO com motivo exato. Nunca apague histórico.
