# Verificados — logo oficial check-pombo · 28/12/2026

Este é o pacote oficial aprovado por Mauro em 28/12/2026 para substituir o
logo do aplicativo, da Play Store e do favicon. O símbolo é o check-pombo
branco, sem borda verde, sobre degradê preto no topo para verde-mata embaixo,
aprovado por Mauro com nota dez depois do teste na grade: o check comunica
verificação de imediato e o pássaro entra como segunda leitura. Não use as
versões anteriores com borda verde nem fundo preto azulado.

**Precedência:** este README e a tarefa 081 vencem qualquer instrução antiga
de logo. O pombo origami frontal anterior fica apenas como emblema/histórico
e reversão; ele não deve continuar como ícone do app, Play Store, favicon,
splash ou topo depois desta troca.

## Primeiro passo do Antigravity

Na raiz do repositório, rode:

```bash
python3 projeto-muse/logo-verificados/check-pombo-2026-12-28/decode_assets.py
```

O script reconstrói `assets/` a partir de `assets_b64/` e confere tamanho e
SHA-256 de cada arquivo contra `assets-manifest.json`. Os SVG já estão
prontos em `svg/` e não dependem do decode.

Não redesenhe o símbolo, não gere variação por IA, não mude proporção, cor,
inclinação, respiro interno nem o degradê preto para verde-mata. Redimensione somente a partir
dos SVG ou use os PNG prontos.

## Arquivos principais

### Vetor profissional — banner, outdoor e qualquer tamanho

- `svg/logo-verificados-simbolo-transparente.svg` — símbolo branco transparente para fundo escuro. É o arquivo principal para banner/outdoor.
- `svg/logo-verificados-simbolo-fundo-claro.svg` — símbolo verde-mata escuro transparente para fundo claro.
- `svg/logo-verificados-horizontal-escuro.svg` — assinatura horizontal com
  nome, texto já convertido em curvas, para fundo escuro.
- `svg/logo-verificados-horizontal-claro.svg` — assinatura horizontal com
  nome, texto já convertido em curvas, para fundo claro.
- `svg/logo-verificados-horizontal-transparente-fundo-escuro.svg` e
  `svg/logo-verificados-horizontal-transparente-fundo-claro.svg` — lockups
  transparentes.
- `assets/print/logo-verificados-simbolo-vetor.pdf` — PDF vetorial do símbolo.
- `assets/print/logo-verificados-horizontal-escuro-vetor.pdf` e
  `assets/print/logo-verificados-horizontal-claro-vetor.pdf` — PDFs vetoriais
  da assinatura horizontal.

O símbolo vetorial tem um único caminho principal, sem borda/contorno. Ele pode ser ampliado para banner e outdoor sem pixelar. Para
impressão, envie o SVG/PDF à gráfica e peça prova de cor; as referências CMYK
estão em `GUIA-DE-MARCA.md`.

### Aplicativo Android

- Ícone principal: `svg/logo-verificados-icone.svg`.
- PNGs do ícone: `assets/png/logo-verificados-icone-{2048,1024,512,256,192,180,144,128,96,72,64,48,32,16}.png`.
- Adaptive icon:
  - `assets/android/adaptive-foreground-1024.png`
  - `assets/android/adaptive-background-1024.png`
  - `assets/android/adaptive-monochrome-1024.png`
  - equivalentes vetoriais em `svg/android-adaptive-*.svg`
- Launcher legado e redondo por densidade:
  `assets/android/ic_launcher-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}-*.png` e
  `assets/android/ic_launcher_round-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}-*.png`.
- Splash: `assets/android/splash-simbolo-transparente-2048.png`, somente o
  símbolo transparente sobre o fundo escuro do app, sem quadrado, canto ou
  moldura. `assets/android/splash-icone-1024.png` é a alternativa quadrada
  para o ícone de splash do Android 12+ quando o sistema pedir esse formato.
- Dentro do app, topo, login e onboarding: use o símbolo transparente
  adequado ao fundo, nunca o ícone quadrado com cantos aparecendo.

### Play Store

- Ícone da ficha: `assets/play-store/play-store-icon-512.png` — 512×512.
- Feature graphic: `assets/play-store/feature-graphic-1024x500.png` —
  1024×500.
- Fonte vetorial do feature graphic: `svg/play-store-feature-graphic.svg`.

### Web, favicon e PWA

- `svg/favicon.svg`
- `assets/web/favicon.ico` — multirresolução 16, 24, 32, 48, 64, 128 e 256.
- `assets/web/favicon-{16x16,32x32,48x48,64x64,128x128,180x180,192x192,512x512}.png`
- `assets/web/apple-touch-icon-180x180.png`
- `assets/web/pwa-192x192.png`
- `assets/web/pwa-512x512.png`
- `assets/web/pwa-maskable-512x512.png`
- Cor de tema/fundo recomendada: `#0A2318` (verde-mata escuro do degradê).

### PNG transparente e monocromático

- Fundo escuro: `assets/png/logo-verificados-transparente-{4096,2048,1024,512,256}.png`.
- Fundo claro: `assets/png/logo-verificados-fundo-claro-{4096,2048,1024,512,256}.png`.
- Monocromáticos 2048:
  `assets/png/logo-verificados-simbolo-{branco,preto,verde}-2048.png` e os
  SVG equivalentes em `svg/`.
- Assinaturas horizontais PNG 2600×900 em `assets/png/logo-verificados-horizontal-*.png`.
- Avatar social: `assets/social/avatar-1024.png`.
- Conveniência: JPG e WebP em `assets/jpg/` e `assets/webp/`.

## Cores oficiais

| Uso | Cor |
|---|---|
| Gradiente oficial | preto `#050A08` no topo → verde-mata `#0A2318` no meio → `#17452F` embaixo |
| Símbolo sobre o degradê | branco `#FFFFFF`, sem borda verde |
| Símbolo sobre fundo claro | verde-mata escuro `#0A2318`, sem borda verde |
| Verde vivo | `#00C96B`, apenas acento de interface, não borda do logo |

## Regras de aplicação

- Fundo do ícone sempre cheio, de ponta a ponta, sem canto branco aparecendo
  em máscara circular, arredondada, squircle ou gota.
- No adaptive icon, use foreground/background separados; o símbolo já está na
  zona segura e não pode cortar ponta do check, asa, bico ou base.
- Não coloque o símbolo branco sobre fundo claro; use a versão de fundo claro.
- Não aplique sombra, contorno, brilho, chanfro, rotação ou borda verde.
- Não separe a asa do corpo nem feche o respiro preto/transparente entre eles.
- Não use o pombo origami antigo em superfície nova depois da troca.
- Preview e teste de redução: `preview.svg` e
  `assets/preview/preview-pacote.png`.

## Inventário

`assets-manifest.json` lista todos os SVG e arquivos binários, uso, tamanho,
dimensões quando aplicável e SHA-256. Se um caminho citado aqui não existir
depois do decode, pare e reporte o caminho exato em vez de improvisar outro
logo.
