---
version: 1
slug: "ava-br-com-ascend-aetheris-journeyhome-kt-452a3506"
primary_target: "app/src/main/java/br/com/ascend/aetheris/JourneyHome.kt"
related_targets: []
---

# Surface brief — Jornada + sistema visual ASCEND 1.8 "Tecido das Nornas"

Scope: substituição do mundo visual do app inteiro (DESIGN tokens, componentes compartilhados), com a Jornada como primeira superfície. Mode: operate. Audiência: o próprio autor, uso diário no celular. Job: ver o dia, marcar hábitos em um toque, sentir o custo do abandono. Restrições: Material 3 governa navegação/controles; tema claro/escuro, minimalista, movimento reduzido, 320 dp, fonte 130%; pinturas/retratos existentes preservados; sem assets comerciais.

## Direction contract

THESIS: A disciplina é um pano que você tece. Cada dia cumprido é um fio tingido; cada falha, um fio cortado que desfia e apodrece o tecido ao redor. Recusa o padrão "painel de fantasia preto-e-dourado com molduras de metal" que o app usava até a 1.7.5.9.3.

OWN-WORLD: Chão de lã crua escura (carvão-castanho), tintas naturais da era viking como únicos acentos: garança (vermelho-sangue), pastel/woad (azul-ardósia), lírio-dos-tintureiros/weld (ocre), osso para texto. Podridão em preto-esverdeado de mofo. Nada de metal polido, bronze, brilho ou gradiente: superfícies foscas, fio, trama, costura grossa. Cinzel só em display; corpo e controles no tipo do sistema. Rank por peso, caixa e inversão, não por proliferação de tamanhos (ganho do quadro de horários). Mudanças de estado em passos secos, sem fade suave (ganho do manual de acetato).

STORY: Ao abrir, a pessoa vê o tear de hoje: seus hábitos como fios, os últimos 14 dias tecidos à esquerda, hoje aberto à direita. Um toque tece o fio de hoje. Fios cortados e manchas de podridão mostram exatamente onde falhou e quanto XP/moedas sangraram; a linha de rodapé diz quando a névoa chega se o dia não for fechado.

FIRST VIEWPORT: Barra superior compacta (data, fragmentos, nível e barra de XP com a sangria recente em garança). Logo abaixo, ocupando o primeiro viewport (ganho do feed vertical: hoje domina a tela), o Tear: grade fixa hábito × 14 dias (ganho do painel split-flap: estado reestiliza a célula, nunca quebra a grade), coluna de hoje com alvo de toque ≥48 dp por hábito. Rodapé do tear: "n de m · a névoa chega às 22h". Atalhos de Odin/Forja/Planejador descem para baixo do tear. Barra de navegação Material 3 inferior inalterada em função.

FORM: Candidato 7 da lista ordenada (1 bastão de dias/primstav, 2 névoa vulcânica islandesa, 3 pigmento de woad e podridão de Senua, 4 pedra rúnica com ocre, 5 fogueira da casa longa, 6 ossos de seiðr, 7 tecido das Nornas no tear de pesos). seed:5064d6927ede083c

FINISH: "unreviewed and undocumented is unfinished; this build ends with the finish review, the verdict, DESIGN.md, and every shipping raster carrying its provenance"

## Challenger verdicts (todos declined)
- split-flap concourse: declined; mantido: estado reestiliza a célula sem quebrar a grade.
- zoo guide map: declined; mantido: uma área domina cada tela.
- Emigre bitmap: declined; mantido: uma forma (o fio/célula) repetida em várias escalas (widget, tear, histórico).
- vertical feed: declined; mantido: hoje ocupa o primeiro viewport.
- timetable slide rack: declined; mantido: hierarquia por peso/caixa/inversão.
- acetate manual: declined; mantido: transições em passo seco.

## Open decisions for builder
Textura de trama como raster gerado vs desenhada em Canvas; valores exatos de cor/contraste por tema; como o tecido se traduz no tema claro (lã crua clara/linho).
