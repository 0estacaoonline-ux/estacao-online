# Instrucoes — Very viva com GIFs (ler junto do PROMPT-ANTIGRAVITY.md)

Rode `python3 decode_assets.py` nesta pasta primeiro: ele reconstroi
`assets/` (WebP com alpha) e confere o sha256. Ignore qualquer mencao a
zip: nao ha zip neste fluxo. Todos os caminhos sao relativos a
`projeto-muse/` e so existem depois do decode.

## Estados e arquivos (assets/gifs/, WebP animado com alpha, loop vai-e-volta)
- Processando/buscando: `very-digitando.webp` — dedos digitando, piscando,
  cabelo no ventinho. Substitui a foto parada no notebook.
- Processamento intenso/urgente: `very-digitando-rapido-relaxada.webp` — digitando rapido
  mas relaxada e confiante (substitui o frenetico duro/nerd). Usar em
  tarefa pesada ou espera longa, alternando com o digitando normal.
- Digitando com lata preta na mesa: `very-digitando-lata.webp` — mesmo
  cenario do gole, para a lata nao aparecer do nada.
- Ouvindo/esperando: `very-respirando.webp` — respiracao leve, piscada,
  cabelo suave. Nao muda de posicao.
- Falando: alternar entre `very-fala-base.webp`,
  `very-fala-mao-esquerda.webp`, `very-fala-duas-maos.webp` e
  `very-fala-apontando.webp`. Mesma pose, rosto de frente quase parado,
  so a mao muda. Trocar em ordem aleatoria, somente no momento em que a
  mao abaixa e sai do quadro, com crossfade curto (~150 ms). Nunca repetir
  o mesmo gesto duas vezes seguidas.

## Boca sincronizada (por codigo, sobre o GIF de fala)
- O GIF de fala ja traz corpo, cabelo, piscada e gesto. A boca NAO vem do
  GIF: anime a camada de boca por cima, dirigida pela amplitude (RMS) do
  audio PCM do Gemini Live no momento da reproducao (AudioTrack), com
  ataque rapido e soltura lenta. Boca nunca mexe sem audio; interrupcao
  fecha a boca em ~80 ms.
- Camadas alinhadas em `assets/camadas_alinhadas/` empilham em 0,0 sobre a
  base. Ancore a boca no rosto do GIF de fala e confira o alinhamento em
  todos os frames: o rosto fica praticamente parado, entao um unico
  ancoramento serve. Se desalinhar, ajuste a ancora, nao deforme o rosto.
- Nada de trocar foto inteira a cada silaba (bochecha estranha). So a boca.

## Regras
- Fundo transparente: usar o WebP com alpha sobre o tema escuro #09090B.
  Conferir halo nas bordas do cabelo.
- Transicao entre estados por zoom/crossfade curto, sem fantasma de duas
  poses sobrepostas.
- Gole de energetico: evento isolado, a cada 5 mensagens dela, nunca em
  todo processamento. Asset: `very-gole-lata.webp` (lata preta sem marca). Tocar uma vez
  (digita, gole, olhadinha pra camera, volta a digitar) e retornar ao
  estado anterior, de preferencia `very-digitando-lata.webp`.

## Entrega
Monte no aplicativo demo separado que voce criou para testar a Very (sem
compilar o app grande), compile e solte o link de download do APK demo no
chat para o Mauro baixar e testar no moto g05. Junto do link, diga o que
foi implementado e o que ficou pendente, sem fingir conclusao.

## Pendencia de estilo (2026-12-21)
Os assets `very-digitando-lata.webp` e `very-gole-lata.webp` ficaram
fotorrealistas demais e foram REPROVADOS pelo Mauro. Nao usar no demo.
A referencia de estilo aprovada e `very-digitando-rapido-relaxada.webp`:
avatar 3D estilizado, personalidade da foto original da Very. As versoes
corrigidas da lata e do gole serao entregues nesta pasta depois; ate la,
manter digitando/respirando/fala aprovados.
