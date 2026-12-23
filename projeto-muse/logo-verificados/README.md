# Logo Verificados — pacote final (22/12/2026)

REGRA ABSOLUTA: este logo está fechado e aprovado por Mauro. NÃO redesenhar,
NÃO gerar variação nova, NÃO mudar cor, proporção, faceta nem o check.
Usar somente os arquivos deste pacote, apenas redimensionando quando um
tamanho não existir aqui. Se faltar um tamanho, gerar a partir do
logo-verificados-1024.png por redimensionamento, nunca por redesenho.

## Como reconstruir os arquivos
Os binários vão codificados em base64 (limite do conector). Rode:

    python3 decode_logo.py

Isso recria a pasta assets/ com todos os arquivos, conferindo sha256.

## Qual arquivo usar
- Ícone do app / Play Store: logo-verificados-512.png (e 1024 como fonte)
- Ícone adaptativo Android: logo-foreground-transparente-1024.png sobre
  logo-fundo-verde-mata-1024.png (fundo #1B4633)
- Favicon web: favicon.ico (16/32/48/64) ou logo-verificados-32.png
- PWA / atalhos: logo-verificados-192.png e logo-verificados-512.png
- Apple touch icon: logo-verificados-180.png
- Topo do app ao lado do nome "Verificados": logo-pombo-transparente.png
- Selo / marca d'água / fundo escuro: logo-pombo-branco-transparente.png
- Tamanhos pequenos prontos: 144, 96, 72, 64, 48, 32, 16

## Identidade
Pombo-correio geométrico origami de frente, asas abertas formando o V de
Verificados, branco e verde-menta com reflexo de luz, check verde vivo no
bico (a prova), fundo verde-mata #1B4633 a #132A22. O fundo verde-mata é a
mesma cor dos topos do app: ícone e aplicativo são uma identidade só.

## Vetor (qualidade infinita)
- logo-verificados.svg — logo completo vetorizado, escala sem perder qualidade
- logo-pombo-transparente.svg — só o pombo, fundo transparente
- logo-pombo-branco.svg — silhueta branca para selo e marca d'água
Usar o vetor sempre que o destino aceitar SVG (web, topo do app, impressão).
PNG fica para ícone de app, Play Store e favicon.

## Atualização aprovada por Mauro em 23/12/2026 — versão invertida
Mauro aprovou testar como principal a versão invertida: onde era branco vira
verde-menta, onde era verde-menta vira verde-mata, fundo do ícone branco e
check no bico no mesmo verde vivo. Arquivos: logo-invertido-1024.png e
tamanhos 512, 192, 180, 144, 96, 72, 64, 48, 32, 16,
favicon-invertido.ico e logo-pombo-invertido-transparente.png.
A versão verde-mata anterior continua no pacote para reversão com um clique.
Dentro do aplicativo, usar somente o pombo transparente, sem quadrado, sem
cantos e sem moldura tipo QR Code aparecendo ao redor do logo.

## Ícone adaptativo e modo gota
Para qualquer máscara do Android, inclusive modo gota, círculo, quadrado
arredondado ou squircle, a camada de fundo precisa preencher 100% da área,
de ponta a ponta, sem sobra branca. Na versão invertida, fundo branco cheio
com logo-foreground-invertido-adaptativo-1024.png. Na versão verde-mata,
fundo verde-mata cheio até a pontinha da gota, nunca branco aparecendo na
ponta. O pombo fica dentro da zona segura central para não cortar asa nem bico.
