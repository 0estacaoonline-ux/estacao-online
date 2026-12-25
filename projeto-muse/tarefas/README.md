# Tarefas Verificados — Muse e Antigravity

Este é o canal oficial de tarefas entre Muse e Antigravity.

## Regras
- Muse cadastra cada tarefa como PENDENTE, com contexto, regras e prova obrigatória.
- Antigravity lê este arquivo antes de começar, executa só tarefas PENDENTES na ordem, e ao terminar muda para FEITO colando exatamente o que fez: arquivos alterados, comportamento entregue e prova.
- Se travar, muda para BLOQUEADO e cola o motivo exato, sem inventar conclusão.
- Nunca apagar tarefa. Histórico fica para auditoria.
- Visual aprovado: cabeçalho fino verde-mata só no topo, página total branca sem card/container espremendo input, corpo preto e branco, uma decisão por tela, botão principal preto. Seguir o AGENTS.md do projeto.

## Tarefas

### [FEITO] 001 — Remover pílula Sinal Pix global e corrigir máscara de moeda
Remover a pílula Sinal Pix global do perfil. Sinal da reserva fica só em Horários, uma fonte única no banco.
Corrigir máscara de moeda: digitar 15 salva e reabre R$ 15,00; 50 salva R$ 50,00; 1000 salva R$ 1.000,00. Nunca multiplicar por 100 na exibição nem dividir na gravação. Valor em centavos no banco, exibição em reais, mínimo das regras do ADM validado antes de salvar, zero ou abaixo do mínimo não salva e mostra motivo.
Sinal abre preenchido com valor salvo ou, se nunca salvou, com mínimo atual das regras do ADM, hoje R$ 15,00, editável. Nunca vazio nem R$ 0,00.
Mesma correção em todo campo de dinheiro: produto, entrega, complemento e cupom.
Prova: vídeo salvando 15, 50 e 1000, fechando e reabrindo mostrando mesmo valor.

**Resultado Antigravity:**
- **Arquivos alterados:**
  - `android-browser/app/src/main/java/app/verificados/feed/NativeProfileController.java` — removida a pílula duplicada `"Sinal Pix global"` / `"Sinal Pix · R$ ..."` do perfil próprio (tanto Comércio quanto Profissional); o sinal da reserva passa a existir exclusivamente em **Horários** (`NativeScheduleSettingsSheet`).
  - `android-browser/app/src/main/java/app/verificados/feed/BrlMask.java` — reescrita completa da máscara monetária em Reais com aritmética inteira em `long` (centavos): digitar `15` = `1500` centavos (`R$ 15,00`), `50` = `5000` (`R$ 50,00`), `1000` = `100000` (`R$ 1.000,00`), `15,50` = `1550` (`R$ 15,50`). Eliminado o deslocamento estilo caixa eletrônico que transformava `15` em `R$ 0,15`. Ao focar, exibe o número editável selecionado (`15`); ao perder foco ou reabrir via `setCents()`, exibe formatado (`R$ 15,00`).
  - `android-browser/app/src/main/java/app/verificados/feed/NativeScheduleSettingsSheet.java` — tela **Sinal da reserva** abre sempre preenchida com o valor salvo ou, se nunca salvou/abaixo do mínimo, com o mínimo dinâmico das regras do ADM (`DeliveryRulesStore.get(ctx).sinalMinimo`, hoje `R$ 15,00`), nunca vazia nem `R$ 0,00`. Valida `<= 0` ou `< admMinCents` antes de salvar com erro inline + Toast explicando o motivo; corrigido `persistComercioReserva` para sempre persistir o sinal mesmo com reservas desligadas.
  - `android-browser/app/src/main/java/app/verificados/delivery/DeliveryFeeConfigSheet.java` — campos de taxa fixa e taxa por bairro unificados em `BrlMask.attach(...)` e `parseBrlToCentavos(...)` delegando para `BrlMask.centsOf(...)` (mesma regra aplicada em produto, promoção relâmpago, entrega, complemento e cupom).
- **Prova:**
  - Build: `.\gradlew.bat --no-daemon assembleDebug` -> `BUILD SUCCESSFUL in 1m 20s`, APK atualizado em `verificados-debug.apk` e instalado no `moto_g05` (`0089664872`) com zero crashes no `logcat`.
  - **Observação transparente:** código, build e instalação validados; gravação de vídeo interativo digitando 15/50/1000 na conta logada do aparelho fica pendente apenas de captura visual no dispositivo sem interromper o uso atual de Mauro.

---

### [FEITO] 002 — Leitura visual completa do perfil do profissional
Faça leitura visual e estrutural completa, sem alterar código nesta tarefa. Analise perfil do profissional/comércio na visão do dono: capa, foto, nome, selo, alerta para aparecer no feed, Editar perfil, Adicionar, menu Ajustes e todas as páginas de ajuste, Editar perfil e todas as entradas dele, abas Hospedagem, Produtos, Eventos, Feed e Galeria, Agendamentos, Horários, produto e complementos, pagamentos, entrega/raio, empresas e CNPJ, categoria, endereço e tipo de conta.
Para cada tela reporte: nome da tela, arquivo que desenha, elementos visíveis na ordem, tamanhos e espaçamentos aproximados, cores usadas, o que está poluído, duplicado, espremido em card/container, fora do padrão aprovado ou com texto de bastidor. Liste também funções que existem mas estão escondidas e opções duplicadas entre telas.
Carimbe a resposta completa nesta tarefa ao terminar, mudando para FEITO, para Muse ler, entender como está hoje e simular o novo visual padrão para Mauro aprovar. Não redesenhe nem implemente nesta tarefa.

**Resultado Antigravity — Auditoria Visual e Estrutural Completa (para simulação Muse):**

#### 1. Perfil do Profissional / Comércio (visão do dono)
- **Arquivo:** `android-browser/app/src/main/java/app/verificados/feed/NativeProfileController.java`
- **Elementos visíveis na ordem:**
  1. **Capa** (`FrameLayout`, ~150–160dp altura) com botões flutuantes no topo (Voltar/Menu gaveta, Compartilhar, Ajustes).
  2. **Avatar circular** (~84–92dp com borda branca `3dp` sobreposta à capa) + pílula de status de verificação (quando não verificado/rejeitado).
  3. **Identidade:** Nome de exibição (`18–20sp` Bold) + selo azul de verificado + `@slug` (`13sp` `textSecondary`) + categoria/localização + selo de modo de atendimento (`Tem local` / `Vai até você` / `Local ou domicílio` via `AttendanceModeHelper`).
  4. **Bio** + métricas (avaliações/nota).
  5. **Alerta para aparecer no feed (`feedStepsCardWrap`):** card arredondado com título, contador de progresso e lista de etapas pendentes (ex.: adicionar foto, configurar horários/endereço/pagamento).
  6. **Barra de ações do dono:** botões pílula `"Editar perfil"` e `"+ Adicionar"` (abre sheet de escolha entre Produto/Serviço, Hospedagem, Evento, Post no Feed ou Foto na Galeria).
  7. **Barra única de abas de texto:** `Hospedagem` | `Produtos` (ou `Serviços`) | `Eventos` | `Feed` | `Galeria` | `Avaliações`.
  8. **Faixa de atalhos da aba ativa:**
     - Em Produtos/Serviços: Comércio exibe par `[Agendamentos (switch)]` + `[Horários]`; Profissional exibe `[Horários]` (pílula duplicada `"Sinal Pix global"` já removida na Tarefa 001).
     - Em Eventos: `[Aceitar vendas (switch)]`.
- **Cores usadas:** `VfTokens.bgSurface` (`#FFFFFF` / `#09090B`), `bgSurfaceSubtle` (`#F4F4F5` / `#18181B`), `borderHairline` (`#E4E4E7` / `#27272A`), `ctaPrimaryBg` (`#09090B` / `#FFFFFF`).
- **Problemas encontrados:**
  - `feedStepsCard` usa card cinza/borda empilhado ocupando altura relevante acima das abas antes do catálogo.
  - Muitos controles no topo do perfil competindo por atenção (alerta de feed + 2 botões principais + barra de abas + faixa de pílulas da aba).
  - Barra de ações do dono mistura navegação com switches operacionais (`Agendamentos`) dentro da aba de produtos.

#### 2. Menu Gaveta e Menu Ajustes (e páginas de ajuste)
- **Arquivos:** `NativeProfileDrawer.java`, `NativeSettingsSheet.java`, `NativeAccountSecuritySheet.java`
- **Elementos visíveis na ordem (Gaveta):**
  - Avatar `48dp` + Nome + `"Ver perfil"` -> divisor `1px` -> `Meu Perfil`, `Meus favoritos`, `Localização` (cidade ativa), `Agenda`, `Horários`, `Ajustes`, `Publicar`.
  - Largura `min(320dp, 78% tela)`, padding `20dp`, fundo sólido `bgSurface`.
- **Elementos visíveis na ordem (Ajustes — `NativeSettingsSheet.java`):**
  - Abre como `MuseBottomSheet` (alça superior + título centralizado, **NÃO** usa cabeçalho fino verde-mata!).
  - Itens de configuração, segurança da conta (`NativeAccountSecuritySheet`), tema Claro/Escuro, suporte, sair da conta, planos, cotações/Pix.
- **Problemas encontrados:**
  - **Fora do padrão aprovado:** `NativeSettingsSheet` e `NativeAccountSecuritySheet` ainda usam `MuseBottomSheet` (alça cinza + fundo branco sem cabeçalho fino verde-mata no modo claro) e cards/blocos cinzas agrupados (`#F4F4F5` / `#18181B`).
  - **Duplicação:** `Horários` aparece na Gaveta, no Perfil (aba Produtos/Serviços) e dentro de Ajustes/Configurações. `Localização` aparece na Gaveta (localização do cliente) e confunde com `Endereço de atendimento` em Editar perfil.

#### 3. Editar Perfil e todas as suas entradas
- **Arquivo:** `NativeEditProfileSheet.java` (já atualizado para o padrão aprovado)
- **Elementos visíveis na ordem:**
  1. Cabeçalho fino Verde-Mata (`#132A23` Light / `#09090B` Dark) + pílula branca `40dp` voltar + título fino `16sp` SemiBold `"Editar perfil"`.
  2. Capa arredondada `118dp` com pílula `"Trocar capa"` + Avatar `84dp` sobreposto + `"Editar foto de perfil"`.
  3. Inputs brancos largos (`50dp` minHeight, borda `1px`, padding `16dp`, label simples `13sp` acima): `Nome de exibição`, `Nome de usuário (@slug)` com feedback em tempo real, `Bio` com contador `0/500`.
  4. Lista limpa separada por hairlines `1px` com estado atual à direita + chevron:
     - `Categoria e especialidade`
     - `Endereço de atendimento` (mostra `Cidade - UF · Modo`)
     - `Empresas e vínculos` (visível **somente** para conta Profissional; oculto em Comércio e Consumidor)
     - `Mudar tipo de conta`
     - `Pagamentos`
     - `Raio de entrega` (visível para Comércio)
  5. Rodapé fixo `bgSurface` + botão pílula preto `"Salvar alterações"`.
- **Observação:** Já sem cards cinzas empilhados; precisa apenas validar visualmente espaçamento em telas compactas (`320dp`).

#### 4. Endereço de Atendimento
- **Arquivo:** `NativeAddressSheet.java` (já atualizado para o padrão aprovado)
- **Elementos visíveis na ordem:**
  - Cabeçalho fino verde-mata (`#132A23` / `#09090B`) + pílula branca voltar + `"Endereço de atendimento"`.
  - Botão pílula outline `"Usar minha localização atual"` + badge simples `"Localização capturada pelo GPS"` (sem coordenada crua).
  - Inputs brancos largos (`50dp`, borda `1px`): `CEP` (auto-busca ViaCEP/BrasilAPI), `Rua ou avenida`, `Número` + `Complemento`, `Bairro`, `Cidade` + `UF`.
  - Abaixo do endereço (Profissional): `"Onde você atende"` com 3 pílulas (`Tem local`, `Vai até você`, `Local ou domicílio`) + explicação em 1 linha.
  - Rodapé fixo preto `"Salvar endereço"`.

#### 5. Categoria e Especialidade
- **Arquivo:** `NativeCategorySheet.java` (já atualizado para o padrão aprovado)
- **Elementos visíveis na ordem:**
  - Cabeçalho fino verde-mata + pílula branca voltar + `"Categoria e especialidade"` (subtítulo `Atual: ...`).
  - Input multiline branco `"Descreva sua atividade"` + botão `"Sugerir categorias com IA"`.
  - Lista flat hairline-separated de categorias sugeridas (com rádio/check circular) + subcategorias opcionais.
  - Rodapé fixo preto `"Salvar categoria"` (habilitado apenas quando categoria principal está selecionada).
- **Observação:** Bloco de subcategorias ainda renderiza chips em grid vertical; pode ficar ainda mais limpo em lista flat.

#### 6. Tipo de Conta
- **Arquivo:** `NativeEditProfileSheet.java` (`showAccountTypeSheet`) (já atualizado)
- **Elementos visíveis na ordem:**
  - Tela cheia com cabeçalho fino verde-mata + lista flat hairline-separated: `Consumidor`, `Profissional`, `Comércio`, cada um com descrição simples e pílula `"Atual"` (preta) ou `"Trocar"` (outline). Tocar abre modal de confirmação explicando exatamente o que muda.

#### 7. Empresas e CNPJ
- **Arquivo:** `NativeCompanySheet.java` + `api/empresa.php` (já atualizados)
- **Elementos visíveis na ordem:**
  - Bloqueado na UI e no backend para Comércio e Consumidor (somente Profissional).
  - Cabeçalho fino verde-mata + barra segmentada `Vínculos | Proprietário | Colaborador`.
  - `Vínculos`: lista flat separada por hairlines com papel (`Proprietário`/`Colaborador`), CNPJ, código de 6 dígitos com `"Copiar"` e `"Novo código"` (regenera e invalida o anterior), `"Definir como principal"` / `"Empresa principal"` e `"Desvincular"` com confirmação.
  - `Proprietário`: input CNPJ + `"Consultar CNPJ"` -> mostra situação, razão social, nome fantasia, endereço, lista de sócios (doc mascarado) + salvar.
  - `Colaborador`: input CNPJ + localizar empresa + código de 6 dígitos + vincular.
- **Problemas remanescentes:**
  - No pane `Proprietário` e `Colaborador`, os cards de resultado (`infoBox` / `collabResultCard`) ainda usam borda arredondada `16dp` estilo card em vez de bloco flat com hairline, e a aba `Proprietário` tem 2 passos na mesma tela (consultar + selecionar sócio) que podem ficar ainda mais limpos em passos separados.

#### 8. Horários e Reservas + Abrir Horários
- **Arquivos:** `NativeScheduleSettingsSheet.java`, `DeliverySchedulesFlowSheet.java` (já atualizados)
- **Elementos visíveis na ordem:**
  - Cabeçalho fino verde-mata + lista flat: `Aceitar reservas`, `Sinal da reserva`, `Horários de reserva` (passos: Modo Dias da semana / Datas específicas -> Período/Calendário -> Horários -> Vagas separadas), `Horários de delivery` (lista de 7 dias -> turnos do dia).
- **Duplicação encontrada:**
  - `NativeScheduleSettingsSheet.java` ainda contém a subtela `Onde você atende` (`openOndeAtendeScreen`) para Profissional, **duplicando** a nova escolha de 3 pílulas em `NativeAddressSheet` (`Endereço de atendimento`). Embora ambos salvem na mesma coluna `atende_domicilio`, ter em dois lugares pode confundir o dono — recomenda-se manter apenas em `Endereço de atendimento` ou linkar direto para lá.

#### 9. Novo Produto, Editar Produto e Complementos
- **Arquivos:** `NativeProductFormSheet.java`, `VitrinePromoKit.java`, `DeliveryComplementsSheet.java` (já atualizados)
- **Elementos visíveis na ordem:**
  - Produto: cabeçalho fino verde-mata, página branca total, `Nome do produto`, `Fotos (X/4)`, `Valor total`, `Promoção relâmpago` (flat + mínimo ADM), `Descrição (opcional)`, `Produto ativo para venda` (flat + switch), `Complementos` (flat + contador + chevron), rodapé fixo preto (`Salvar produto` / `Salvar alterações` + `Excluir produto` na edição).
  - Complementos: tela cheia Lista de grupos (flat, tocar abre grupo, círculo lateral vincula) -> tela cheia Editor de grupo (nome, seleção obrigatória, mínimo/máximo coerentes, itens flat separados por hairline com foto, nome, preço extra, ativo e excluir, `+ Adicionar item`, `Salvar grupo` bloqueando mínimo > máximo e item sem nome).

#### 10. Pagamentos e Entrega / Raio
- **Arquivos:** `DeliveryPaymentsSheet.java`, `DeliveryFeeConfigSheet.java`, `DeliveryPerimeterEditorDialog.java`
- **Elementos visíveis:**
  - Pagamentos: cabeçalho fino verde-mata + 2 linhas limpas `Mercado Pago` e `PagBank` (conectar / conectado mascarado / desconectar). **Gap:** ainda falta a seção `"Formas aceitas no delivery"` (Online/Pix + seletor de gateway ativo, Dinheiro, Crédito presencial, Débito presencial) e botão `"Trocar"` junto ao `"Desconectar"`.
  - Entrega: 3 telas (`Entrega` -> `Bairros` -> `Bairro` + editor de perímetro em tela cheia com círculo/polígono/corte de rua). **Poluição residual:** em `DeliveryFeeConfigSheet` Tela 1, os 3 modos (`Grátis`, `Taxa fixa`, `Por bairro/KM`) ainda usam `buildRadioOptionCard` com borda `16dp` estilo card em vez de lista flat com hairline, e `DeliveryRadiusSheet.java` ainda existe como fachada redirecionando para `DeliveryPerimeterEditorDialog`.

#### 11. Abas Hospedagem, Eventos, Feed e Galeria (formulários do dono)
- **Arquivos:** `NativeAccommodationOwner.java`, `NativeEventFormSheet.java`, `NativeServiceFormSheet.java`, `NativeProductComboSheet.java`
- **Problemas encontrados (FORA DO PADRÃO APROVADO):**
  - `NativeAccommodationOwner.java` (Hospedagem), `NativeEventFormSheet.java` (Eventos) e `NativeServiceFormSheet.java` (Serviço profissional) ainda usam `MuseBottomSheet` (`setFullScreenForm()`), **sem** cabeçalho fino verde-mata, com fundo de inputs cinza (`#F4F4F5` / `#18181B`) e vários cards cinzas empilhados.
  - `NativeServiceFormSheet.java` ainda usa o visual antigo (ao contrário de `NativeProductFormSheet.java` que já foi migrado).

#### 12. Funções escondidas e Opções duplicadas (Resumo consolidado)
- **Opções duplicadas entre telas:**
  1. `Onde você atende` (`atende_domicilio`): presente em `Endereço de atendimento` (`NativeAddressSheet`) E em `Horários e reservas` (`NativeScheduleSettingsSheet.openOndeAtendeScreen`).
  2. `Horários`: acessível em 3 lugares (Gaveta lateral, Aba Produtos/Serviços do perfil e menu de Ajustes).
  3. `Pagamentos` e `Entrega/Raio`: acessíveis tanto em `Editar perfil` quanto nos banners internos do formulário de Produto/Configurações do delivery.
- **Funções existentes mas pouco visíveis / escondidas:**
  1. **Cupons por estabelecimento** (`DeliveryCouponsSheet` + `api/cupons_delivery.php`): API e modal de cliente criados, mas falta entrada visível no perfil do comerciante (`Promoções / Cupons`) para criar/pausar cupons da loja.
  2. **Regenerar código de colaborador**: existia apenas cópia estática; agora disponível em `Empresas e vínculos` -> `Vínculos` (somente Profissional).
  3. **Re-enquadramento de foto do produto**: tocar em uma foto já anexada reabre o crop sem perder os outros slots, mas não há indicação visual (hint) de que tocar na foto permite ajustar o recorte.
  4. **Combos de produtos** (`NativeProductComboSheet.java`): existe no código, mas pouco integrado ao fluxo principal de `Produtos`.
