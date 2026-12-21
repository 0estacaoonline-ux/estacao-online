# projeto-muse

Diretorio de entregas do Muse para o Verificados, separado do restante do
repositorio. O Antigravity deve ler tudo daqui.

## Como usar
1. Leia `PROMPT-ANTIGRAVITY.md` e `ADENDO-CAMADAS.md`.
2. As imagens estao codificadas em `assets_b64/` porque o conector do GitHub
   so aceita texto UTF-8. Rode `python3 decode_assets.py` nesta pasta: ele
   reconstroi `assets/` (WebP com alpha, qualidade 90) e confere o sha256 de
   cada arquivo contra `assets-manifest.json`.
3. `manifest.json` traz categoria, duracao/peso sugeridos e ancoras.

Conteudo atual: pacote da Very viva (conversa/falando, piscada, cabelo ao
vento, gestos, escuta, referencias de notebook e camadas alinhadas).

Atualizacao 2026-12-21: GIFs/WebP animados da Very (digitando,
respirando e 4 bases de fala com maos diferentes) em `assets/gifs/`
depois do decode. Leia `INSTRUCOES-GIF-VERY.md` antes de montar.
