# Prompt para o Antigravity — Very viva (avatar animado no Android)

Os arquivos chegam em DOIS zips (`very-1.zip` e `very-2.zip`, limite de
upload). Trate os dois como UM pacote só: descompacte os dois na mesma
pasta antes de começar. Não existe asset fora dos caminhos abaixo —
se um caminho não estiver na sua pasta, você não descompactou os dois.

Objetivo: a Very parecer viva sem pulo de pose, sem trocar de identidade
e sem mexer a boca sem áudio. Nada de GIF/WebP em loop como solução
final: a animação é no código, dirigida por estado e pelo áudio real.

## Regra de precedência (leia antes de animar)

1. **Fala e piscada na conversa**: use SÓ `assets/camadas_alinhadas/`. A base é
   `assets/camadas_alinhadas/very-01-base-ouvindo.webp` e as camadas
   transparentes empilham em 0,0 sobre ela, mesmo canvas 1024x1024.
   Não recorte boca/olhos por conta própria e não misture essa base com
   imagens de outras pastas (enquadramentos diferentes = pulo).
2. As pastas `assets/fala_boca/`, `assets/olhos_piscada/`, `assets/cabelo_vento/`,
   `assets/escuta_idle/` e `assets/gestos_mao/` são variações consistentes DENTRO de
   cada pasta. Servem como repertório/estado próprio; nunca alterne
   foto inteira entre pastas diferentes a cada sílaba.
3. `assets/referencias_notebook/` é só a cena de espera/processando.

## Assets reais do pacote

Conversa — núcleo alinhado (`very-1.zip`):
- `assets/camadas_alinhadas/very-01-base-ouvindo.webp` — base, boca fechada.
- `assets/camadas_alinhadas/camada-boca-entreaberta.webp` — transparente, só boca.
- `assets/camadas_alinhadas/camada-boca-aberta.webp` — transparente, só boca.
- `assets/camadas_alinhadas/camada-boca-o.webp` — transparente, só boca "o".
- `assets/camadas_alinhadas/camada-olhos-piscada.webp` — transparente, olhos fechados.
- `assets/camadas_alinhadas/very-02-boca-entreaberta-alinhada.webp`,
  `very-03-boca-aberta-alinhada.webp`, `very-04-boca-o-alinhada.webp`,
  `very-05-piscada-alinhada.webp` — fotos inteiras já alinhadas à base.
- `assets/camadas_alinhadas/prova-falando-piscando.gif` — prova de ritmo, não asset.

Variações de conversa (`very-1.zip`, salvo gestos):
- `assets/fala_boca/01_fechada_sorriso_confirmacao.webp`,
  `02_entreaberta_suave.webp`, `03_vogal_curta_o.webp`, `04_aberta_media_a.webp`
  (+ `fala_previa.webp`, só referência de ritmo).
- `assets/olhos_piscada/01_piscada_meio_fechado.webp`, `02_piscada_fechado.webp`,
  `03_piscada_abrindo.webp`, `04_olhar_lateral_atencao.webp`
  (+ `piscada.webp`, só referência).
- `assets/cabelo_vento/01_vento_0_parado.webp`, `02_vento_1_pontinhas.webp`,
  `03_vento_2_ondinhas.webp`, `04_vento_3_brisa.webp`
  (+ `brisa_continua.webp`, só referência).
- `assets/escuta_idle/01_base_ouvindo.webp`, `02_sorriso_confirmacao.webp`,
  `03_olhar_lateral_atencao.webp`, `04_piscada_serena.webp`.
- `assets/gestos_mao/01_maos_neutras.webp`, `02_palma_aberta_explicando.webp`,
  `03_apontar_discreto.webp`, `04_pausa_sorriso.webp` (`very-2.zip`;
  enquadramento de busto — gesto raro, transição suave, nunca no ciclo
  de sílabas).

Espera/processando (`very-2.zip`, três quartos, tela visível, copo na mesa):
- `assets/referencias_notebook/01_digitando_tela.webp` — pose padrão de espera.
- `assets/referencias_notebook/02_pegando_agua.webp`, `03_bebendo_agua.webp`,
  `04_voltando_digitar.webp` — sequência do gole raro.
- `assets/referencias_notebook/05_espera_olhar_lado.webp`,
  `06_espera_piscando.webp` — olhar lateral e piscada na espera.

`manifest.json` traz duração/peso sugeridos e âncoras aproximadas por
categoria (calibrar com overlay). PNGs têm alpha derivado de fundo
branco: conferir halo sobre o tema escuro `#09090B`.

## Estados e regras

1. **Falando**: boca dirigida pela amplitude do áudio que está tocando.
   Voz do Gemini Live, PCM 16-bit little-endian 24 kHz no AudioTrack.
   Medir RMS em janelas de 20–30 ms do que está **soando** (relógio de
   playback), nunca da chegada dos chunks na rede.
   `nivel = clamp((rms - 0.02) * 3.5, 0, 1)`; suavização assimétrica:
   `boca += (nivel - boca) * (if (nivel > boca) 0.55f else 0.22f)`.
   Publicar `mouthOpen: StateFlow<Float>` 0..1 a ~30 fps; só a camada da
   boca observa. Camada por faixa: <0,18 nenhuma (boca da base);
   0,18–0,55 entreaberta; >0,55 aberta; "o" só como variação ocasional.
   Crossfade de 40–70 ms entre camadas vizinhas, nunca corte seco.
   Boca nunca mexe sem áudio. No barge-in, limpar a fila e fechar a boca
   em ~80 ms.
2. **Ouvindo**: congela na mesma posição, sem reset de pose. Boca fecha
   em 80–120 ms, balanço de fala para, respiração continua, olhar desvia
   de leve (~600 ms) e volta à câmera ao falar.
3. **Piscada**: timer aleatório de 2,4–5 s, olhos fechados por ~120 ms,
   em todos os estados, como camada — sem trocar a foto inteira.
4. **Vida corporal**: respiração leve sempre (escala 1,000–1,008, ~4 s).
   Falando, micro-balanço ±1,5° / ±2 dp proporcional ao volume médio.
   Base + camadas balançam juntas no mesmo `graphicsLayer`.
5. **Cabelo ao vento**: estágios de `assets/cabelo_vento/` como pontos de uma
   curva; força oscila devagar (seno de 3–4 s, com calmarias) e mistura
   só estágios vizinhos. Nunca saltar do parado para a brisa forte.
6. **Espera/processando**: transição conversa → computador por **zoom
   out** (imagem diminui e desce, notebook entra por baixo), nunca
   crossfade entre poses diferentes (gera fantasma de duas Verys).
   Padrão: digitando. Olhar lateral, piscada e cabelo sem sair do lugar.
7. **Copo de água**: gole é evento raro, nunca loop: só em espera longa
   (>~8 s) ou a cada ~5 processamentos, intervalo mínimo ~2 min, com
   variação aleatória. Sequência 01 → 02 → 03 → 04 de
   `assets/referencias_notebook/`. Nunca beber falando nem ouvindo.
8. **Identidade única**: uma Very, uma pose de conversa, uma de espera.

## Implementação sugerida (Compose)

- `Box` com camadas base/boca/olhos; `graphicsLayer` para
  rotação/escala; crossfade entre estágios vizinhos.
- Estado único `VeryMode { Speaking, Listening, Waiting, Drinking }` +
  `mouthOpen`, `blinking`, `windStrength`, `gazeSide` separados.
- Interface pronta para Rive depois: expor `mouthOpen`, `mode`, `blink`,
  `wind` como inputs.
- Performance: só camadas pequenas recompondo; testar no moto g05.

## Critério de aceite

Gravar 30–60 s no moto g05: falar com pausas, ouvir, processar
digitando, espera longa com um gole e volta à conversa. Aprova se:
boca abre nas sílabas e fecha nas pausas sem antecipar o som; piscada
em todos os estados; cabelo em ondinhas sem voar de uma vez; ouvindo
mantém a posição só fechando a boca e desviando o olhar; sem fantasma
de duas Verys; nenhum pulo de pose; gole raro, nunca em loop.
