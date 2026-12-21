# Adendo — camadas alinhadas da Very (substitui o aviso de enquadramento)

As expressões 02–05 estavam deslocadas em relação à base 01 (de -17 a +31 px).
Isso já foi corrigido: use as versões `-alinhada.webp` e, principalmente, as
camadas transparentes prontas. Não recorte boca/olhos por conta própria.

## Assets novos (canvas 1024×1024, empilhar em 0,0 sobre a base)
- `very-01-base-ouvindo.webp` — base, boca fechada, olhos abertos.
- `camada-boca-entreaberta.webp` — transparente, só a boca.
- `camada-boca-aberta.webp` — transparente, só a boca.
- `camada-boca-o.webp` — transparente, só a boca.
- `camada-olhos-piscada.webp` — transparente, só os olhos fechados.
- `very-02..05-*-alinhada.webp` — fotos inteiras já alinhadas à base,
  caso prefira crossfade de foto inteira entre expressões vizinhas.
- `prova-falando-piscando.gif` — prova de ritmo/alinhamento, não é asset final.

## Como animar
1. Base sempre visível. Camada de boca por cima, em 0,0, mesmo tamanho.
2. `mouthOpen` 0..1 (RMS do PCM que está tocando no AudioTrack) escolhe a
   camada: <0,18 nenhuma (boca da base); 0,18–0,55 entreaberta; >0,55 aberta.
   Boca "o" só como variação ocasional em vogal arredondada, não no ciclo
   principal. Crossfade de 40–70 ms entre camadas vizinhas, nunca corte seco.
3. Piscada: `camada-olhos-piscada.webp` em 0,0 por ~120 ms, timer aleatório
   de 2,4–5 s, em todos os estados. Independente da boca.
4. Ouvindo: nenhuma camada de boca, mesma pose da base, só respiração e
   olhar desviando de leve. Boca fecha em 80–120 ms ao parar de falar.
5. Cabeça/corpo balançam o conjunto inteiro (base + camadas juntas no mesmo
   `graphicsLayer`), nunca a camada separada da base.

Critério extra de aceite: alternar ouvindo → entreaberta → aberta → "o" →
piscada sem a cabeça, o cabelo ou os ombros pularem 1 px. Se pular, o erro
está no empilhamento (offset/escala diferentes), não nos assets.
