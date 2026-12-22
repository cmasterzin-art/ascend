---
name: ASCEND — Crônicas da Ascensão
description: RPG de hábitos offline para Android; mundo visual "Tecido das Nornas" (1.8.0, A Lei do Norte).
colors:
  la-carvao: "#15120F"
  feltro-escuro: "#1C1814"
  la-batida: "#252019"
  couro-curtido: "#201B15"
  osso: "#E6DDCB"
  linho-cinza: "#A89E8C"
  cinza-de-cinzas: "#857A6A"
  fio-de-trama: "#2B251E"
  costura: "#3E352B"
  garanca: "#B5432F"
  woad: "#6F8FAE"
  weld: "#C49A45"
  weld-claro: "#E0C27E"
  liquen: "#7E9A6A"
  mofo: "#1E2A1C"
  on-accent: "#14110D"
  linho-cru: "#EFE8DA"
  linho-alvejado: "#F7F2E7"
  tinta-de-galha: "#231E17"
  fuligem: "#5A5044"
  fio-de-trama-claro: "#DDD3C2"
  costura-clara: "#BDB09C"
  garanca-profunda: "#8E2B1E"
  woad-profundo: "#2F4A63"
  weld-profundo: "#7A5A1C"
  liquen-profundo: "#3F5A2E"
  mofo-claro: "#4A5A3A"
typography:
  display:
    fontFamily: "Cinzel (SagaFont), serif"
    fontSize: "34sp"
    fontWeight: 500
    lineHeight: "40sp"
    letterSpacing: "0.4sp"
  headline:
    fontFamily: "Cinzel (SagaFont), serif"
    fontSize: "24sp"
    fontWeight: 500
    lineHeight: "31sp"
    letterSpacing: "0.2sp"
  title:
    fontFamily: "Cinzel (SagaFont), serif"
    fontSize: "19sp"
    fontWeight: 500
    lineHeight: "25sp"
  title-sans:
    fontFamily: "sans-serif (Roboto)"
    fontSize: "14sp"
    fontWeight: 600
    lineHeight: "20sp"
  body:
    fontFamily: "sans-serif (Roboto)"
    fontSize: "14sp"
    fontWeight: 400
    lineHeight: "21sp"
  label:
    fontFamily: "sans-serif (Roboto)"
    fontSize: "12sp"
    fontWeight: 500
    lineHeight: "16sp"
rounded:
  xs: "3dp cut"
  sm: "4dp cut"
  pill: "5dp cut"
  md: "6dp cut"
  lg: "8dp cut"
spacing:
  xs: "4dp"
  sm: "8dp"
  md: "12dp"
  lg: "16dp"
  page: "20dp"
  xl: "24dp"
  xxl: "32dp"
  touch: "48dp"
components:
  button-primary:
    backgroundColor: "{colors.garanca}"
    textColor: "#FAF5EA"
    rounded: "{rounded.md}"
    padding: "11dp 20dp"
    height: "48dp"
  button-secondary:
    backgroundColor: "#241F19"
    textColor: "{colors.osso}"
    rounded: "{rounded.md}"
    padding: "11dp 20dp"
    height: "48dp"
  button-tertiary:
    backgroundColor: "transparent"
    textColor: "{colors.linho-cinza}"
    rounded: "{rounded.md}"
    padding: "11dp 12dp"
    height: "48dp"
  button-confirm:
    backgroundColor: "#3D4D33"
    textColor: "#EEF4E6"
    rounded: "{rounded.md}"
    height: "48dp"
  loom:
    backgroundColor: "{colors.feltro-escuro}"
    textColor: "{colors.osso}"
    rounded: "{rounded.md}"
    padding: "10dp 12dp"
  loom-today-target:
    size: "48dp"
    rounded: "{rounded.sm}"
  dialog:
    backgroundColor: "{colors.la-batida}"
    textColor: "{colors.osso}"
    rounded: "{rounded.lg}"
---

# Design System: ASCEND

## Overview

**Creative North Star: "Tecido das Nornas"**

O app é um pano tecido pelas Nornas: cada hábito é um fio, cada dia um ponto da trama, e a negligência corta o fio em garança e deixa mofo subir pelas bordas. A matéria é lã crua e tinta de planta da era viking, não metal: fundo de lã carvão (ou linho cru no claro) com trama fina, controles foscos com costura tracejada, cores que vêm da garança, do woad, do weld e do líquen.

A austeridade vem de Hellblade/Senua: muito espaço negativo, uma hierarquia por tela, luz fria. A cobrança da Lei do Norte é visível, mas nunca encobre a função: perda é texto em garança e cortes na trama; podridão é desenho atrás do conteúdo, estático, e some no nível 0. Pinturas e retratos herdados (cena do fiorde, retrato do herói) continuam como a única imagem figurativa.

**Key Characteristics:**
- Lã e costura no lugar de placas metálicas; trama de 3dp no fundo das páginas.
- Garança é ao mesmo tempo perda e ação primária; woad informa; weld premia; líquen marca dia tecido.
- O Tear (14 dias por hábito) é o objeto central do primeiro viewport da Jornada.
- Cinzel só em títulos, nível e números cerimoniais; sans-serif em todo o resto.
- Cantos chanfrados (CutCornerShape), nunca arredondados.

## Colors

Paleta de tinturaria natural sobre lã escura (ou linho claro): neutros quentes de baixa saturação e quatro tintas de planta de papel fixo.

### Primary
- **Garança** (#B5432F escuro / #8E2B1E claro): perda (sangria de XP e moedas, ✕ de fio cortado, Livro de Perdas) e o botão Primary. Campo histórico `accentEmber`.

### Secondary
- **Woad** (#6F8FAE / #2F4A63): informação, medidores de missão, capítulos Strategy e World. Campo `accentFjord`.
- **Weld** (#C49A45 / #7A5A1C): ganho de XP na JourneyBar, moedas, conquista, seleção; **Weld claro** (#E0C27E / #6A4E16) para foco e cerimônia. Campos `accentBronze` e `accentPaleGold`.

### Tertiary
- **Líquen** (#7E9A6A / #3F5A2E): dia tecido, missão resgatada, botão Confirm. Campo `accentPatina`.
- **Mofo** (#1E2A1C / #4A5A3A): exclusivo da podridão (aglomerados de `rotVeil` e manchas sob pontos cortados do Tear). Campo `rot`.

### Neutral
- **Lã carvão / Linho cru** (#15120F / #EFE8DA): canvas.
- **Feltro escuro / Linho alvejado** (#1C1814 / #F7F2E7): superfície base, fundo do Tear.
- **Lã batida** (#252019 / #E9E1D2): superfície elevada, diálogos.
- **Osso / Tinta de galha** (#E6DDCB / #231E17): texto principal.
- **Linho cinza / Fuligem** (#A89E8C / #5A5044): texto secundário, rodapés.
- **Cinza de cinzas** (#857A6A / #6F6456): texto terciário, ponto de descanso.
- **Fio de trama** (#2B251E / #DDD3C2) e **Costura** (#3E352B / #BDB09C): divisores, trilhos, costuras.

### Named Rules
**The Garança Rule.** Garança significa custo: só aparece em perda, corte de fio e na ação primária que a pessoa assume; nunca como decoração.

**The Rot Behind Rule.** Mofo é desenhado atrás do conteúdo, só no corpo da Jornada, a partir do nível 2, estático e com alfa pela metade no modo minimalista; nunca cobre o Tear, texto ou navegação.

## Typography

**Display Font:** Cinzel (`SagaFont`, `R.font.saga`, OFL), serif de inscrição, peso 500.
**Body Font:** sans-serif do sistema (Roboto), para leitura operacional.

### Hierarchy
- **Display** (500, 34/40sp, 0.4sp): cenas cerimoniais.
- **Headline** (500, 30/38 · 24/31 · 20/27sp): nome do herói, títulos de página.
- **Title** (Cinzel 500, 19/25sp): títulos de seção e de diálogo; Cinzel 16sp para "Nível N" e 24sp para o total do Livro de Perdas.
- **Title sans** (600, 15.5/22 · 14/20sp): títulos operacionais, como "A Lei do Norte" na faixa de apresentação.
- **Body** (400, 15/23 · 14/21 · 12.5/18sp): nomes de hábitos no Tear, textos de regra (13/19sp).
- **Label** (500, 14/20 · 12/16 · 11/15sp): data, moedas, XP, rodapé do Tear (12.5sp).

**The Cinzel for Weight Rule.** Cinzel marca o que pesa (nível, totais, títulos); números de rotina e todo texto corrido ficam em sans-serif.

## Layout

Coluna única rolável: margem de página 20dp, topo 12dp, base 24dp, intervalo vertical de 16dp entre blocos. Escala 4/8/12/16/24/32dp. Toda área tocável tem no mínimo 48dp (botões, coluna de hoje do Tear, "−N XP · 7 dias", linhas do Livro de Perdas). Primeiro viewport da Jornada: JourneyBar compacta (data, moedas, nível, trilho de XP de 6dp), o Tear, a fala do Cronista, depois a cena do fiorde. O Tear calcula a célula como `(largura − 52dp) / 13`, limitada a 12–20dp, e precisa caber em 320dp com fonte a 130%.

## Elevation & Depth

Plano, sem sombras. Profundidade vem de camadas tonais (canvas → base → elevada), da trama de fundo (`wovenGround`: linhas de 0.6dp a cada 3dp, alfa 0.07 escuro / 0.06 claro, só urdidura completa e trama em linhas alternadas; desligada no minimalista) e de materiais de capítulo em baixa opacidade (0.08–0.12). Pressionar escurece o controle com preto a 15% (`craftPress`).

**The Flat Wool Rule.** Nenhum `elevation` ou sombra projetada: o que se destaca é costurado ou tingido, não levantado.

## Shapes

Cantos chanfrados (`CutCornerShape`) em toda parte: 3dp (xs), 4dp (sm, faixa da Lei, alvo de hoje 28dp), 5dp (chips contextuais), 6dp (botões, Tear, superfícies), 8dp (diálogos, superfícies cerimoniais). A costura (`Modifier.stitched`) é um retângulo tracejado interno de 1dp, traço 4dp e vão 3dp, recuo 3dp (1dp no alvo de hoje), raio 2dp. `StitchRule` é o divisor equivalente: linha tracejada de 1dp em `costura` numa faixa de 13dp. Pontos do Tear: quadrado cheio com raio 12% da célula (tecido), contorno a 55% com metade inferior cheia (parcial), ✕ e fio interrompido em garança (cortado), ponto de raio 12% (descanso), ponto de raio 7% (aberto).

## Components

### Botões (`NorthbornButton`)
Controles foscos de lã, mínimo 48dp, chanfro 6dp (chips contextuais 5dp, 12sp), padding 11×20dp (Tertiary 12dp, Ceremonial 24dp). Papéis: Primary garança com texto #FAF5EA; Secondary #241F19 / #EDE6D8; Tertiary transparente em linho cinza, sem costura; Confirm líquen escuro #3D4D33; Destructive #5A1E16; Ceremonial #1A1612 com Cinzel e borda weld. Todos, exceto Tertiary, levam costura na cor do texto a 28% (desligada no minimalista). Foco: borda de 2dp em weld claro; selecionado: borda de 2dp em weld. Desabilitado: #1A1714 / #E6DFD2 com texto terciário. Carregando: spinner de 16dp, ou "…" com movimento reduzido.

### O Tear (`Loom`)
Componente assinatura. Superfície base, chanfro 6dp, costura em `costura` (borda de 1dp em `fio-de-trama` no minimalista), padding 10×12dp. Um fio por hábito de hoje: nome em body 14sp/500, 13 células passadas na cor do hábito, e a coluna de hoje como alvo de 48dp com um quadrado de 28dp (cheio quando tecido, costurado quando aberto, meio cheio quando parcial). Hábitos simples são tecidos com um toque; cronometrados e quantitativos abrem o editor. Linhas separadas por fio de 1dp em `costura`. Rodapé em label 12.5sp ("1 de 2 · a névoa chega às HH:MM"). Com a Lei ativa, pontos cortados ganham mancha de mofo proporcional à podridão. `LoomStrip` (10dp por célula) repete o vocabulário nas linhas do Livro de Perdas, e `loomBitmap` no widget.

### JourneyBar
Data e moedas em label, "Nível N" em Cinzel 16sp, trilho de 6dp em `fio-de-trama` com ganho em weld e sangria dos 7 dias em garança tracejada (3dp/2dp, até 30% do trilho). Abaixo, "−N XP · 7 dias" em garança, alvo de 48dp que abre o Livro de Perdas.

### Livro de Perdas
Página com título de capítulo; total em Cinzel 24sp garança; entradas agrupadas por semana, cada uma com nome, linha em garança 12.5sp ("data · −XP · −◈"), `LoomStrip` e botão Tertiary "Corrigir". Vazio: "Nenhum fio cortado. O tecido segue inteiro."

### Faixa e diálogos da Lei
`LawIntro`: faixa de no mínimo 56dp, base com chanfro 4dp e costura em garança a 55%, título sans 14sp e botão Tertiary "Ler a Lei". `AetherDialog`: AlertDialog nativo em lã batida (velino em Parchment), chanfro 8dp, borda de 1dp no acento a 55%, título em Cinzel 19sp seguido de `StitchRule`; confirmação Primary, recusa Tertiary.

### Podridão (`rotVeil`)
Níveis 0–4; desenha só a partir do 2: 6 aglomerados por nível, de 12 a 30 pontos de 0.8–3.5dp em mofo (alfa 0.25–0.60), no rodapé e nas laterais até 18/28/40% da altura. Semente fixa por nível, sem animação. A fala do Cronista (`rotLine`) acompanha o nível abaixo do Tear.

### Widget
`loomBitmap` desenha o Tear em Canvas Android (14 colunas, nome truncado com reticências, rótulo de podridão `rotLabel`), com as paletas escura e clara do app.

## Do's and Don'ts

### Do:
- **Do** usar garança (#B5432F / #8E2B1E) para toda perda e para a ação primária, e nada mais.
- **Do** costurar controles com `Modifier.stitched` (traço 4dp, vão 3dp, recuo 3dp) e separar blocos com `StitchRule`.
- **Do** manter alvos de 48dp e testar o Tear em 320dp com fonte a 130%.
- **Do** desligar trama e costura no modo minimalista e zerar animações com movimento reduzido.
- **Do** desenhar podridão atrás do conteúdo, nunca no nível 0 nem 1.

### Don't:
- **Don't** reintroduzir placas metálicas, bronze forjado ou trilhos de bronze nos controles compartilhados (`plateResource` devolve null).
- **Don't** usar sombras ou elevação; a hierarquia é tonal.
- **Don't** usar cantos arredondados em superfícies; o chanfro é a forma.
- **Don't** usar mofo (#1E2A1C / #4A5A3A) fora da podridão, nem garança como ornamento.
- **Don't** cobrir o Tear, textos ou a barra de navegação com mofo, névoa ou imagem.
- **Don't** substituir UI funcional por imagens estáticas nem remover pinturas e retratos existentes.
