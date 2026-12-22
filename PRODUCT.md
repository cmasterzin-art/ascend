# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Users
Uma única pessoa, o próprio autor, usando o celular Android ao longo do dia: de manhã para ver o que precisa ser feito, em pausas curtas para marcar hábitos e iniciar foco, à noite para fechar o dia. O trabalho é manter hábitos, planejar a agenda e sustentar sessões de foco, com o RPG como moldura de motivação.

## Product Purpose
ASCEND é um RPG de hábitos e planejamento pessoal, totalmente offline. Existe para fazer a pessoa cumprir seus hábitos todos os dias. Sucesso na 1.8: o app passa a exigir presença. A pessoa abre o app por obrigação sentida, não por lembrança espontânea, porque abandonar tem custo visível e real.

## Positioning
O mundo de Aetheris e o herói refletem a disciplina real do usuário: o progresso vem de um ledger transacional de registros reais, e a partir da 1.8 a negligência também deixa marca, com podridão no mundo e sangria de XP e moedas no ledger, sem nunca apagar histórico.

## Operating Context
Uso móvel, sessões de segundos a minutos, com uma mão e frequentemente à noite. Notificações locais (AlarmManager), widget de tela inicial e lembretes são o canal fora do app. Sem internet, sem conta.

## Capabilities and Constraints
- Kotlin, Jetpack Compose, Material 3, Room v11 (migrações explícitas, nunca destrutivas), DataStore, backup JSON v13 com leitura de v1–v13.
- Módulos existentes que permanecem: Jornada, Hábitos, Missões/Sagas, Mundo/Atlas/Exploração, Herói/Arsenal/Forja/Heráldica/Codex, Mesa de Odin, Agenda, Caminhos (Gantt/Kanban), Forja do Tempo (foco), Conselho dos Nove, Biblioteca de Mímir/flashcards, diário, widget. O usuário usa hábitos, planejamento, foco e RPG; nenhum módulo é removido nesta versão.
- Decisão do usuário (1.8): cobrança, perda e consequência. Hábitos programados e não cumpridos sangram XP e moedas (o nível pode cair); lembretes escalam ao longo do dia; o mundo apodrece com o abandono. Conquistas e histórico de registros nunca são apagados.
- applicationId `br.com.ascend.aetheris`, certificado oficial preservado via secret do GitHub Actions; versionCode atual 37.
- Sem permissão INTERNET, backend, anúncios ou compras.

## Brand Commitments
Nome ASCEND — Crônicas da Ascensão; mundo Aetheris; vocabulário nórdico (Mesa de Odin, Mímir, Forja, runas Elder Futhark históricas separadas de selos fictícios). Pinturas e retratos existentes são preservados. Fonte de display Cinzel (OFL) já incluída. Direção pedida pelo usuário: nórdico, primitivo e sombrio, inspirado em Hellblade 2 (Senua's Saga) e na série Vikings, com recursos originais e sem copiar assets comerciais. Português do Brasil.

## Evidence on Hand
Capturas reais em `docs/screenshots/1.7.5.9.3/`, conceitos em `docs/art/concepts/`, 109 rasters em `app/src/main/res/drawable-nodpi/`. Não há usuários além do autor, nem métricas de uso.

## Product Principles
1. O dia de hoje vem primeiro: abrir o app e marcar um hábito deve levar um toque.
2. Abandono tem custo real e visível, mas nunca apaga o que foi conquistado nem corrompe o ledger.
3. Toda consequência é explicável: a pessoa sempre vê por que perdeu algo e como recuperar.
4. Offline e privado, sem exceção.

## Accessibility & Inclusion
Tema claro e escuro, modo minimalista, redução de movimento, telas de 320 dp e fonte a 130% são requisitos já validados e preservados.
