# Alterações durante a construção

## 2026-12-02

O AGP 9.4.1 só cria a tarefa `test` na avaliação do projeto. `tasks.named("test")` no corpo do script falha. O vínculo com `ktlintCheck` passou para `afterEvaluate`. O requisito não mudou: `./gradlew test` continua dependendo do formatador.

## 2026-12-02 — função Compose

O `./gradlew test` parou no ktlint: `OpeningScreen` começa com maiúscula. Função `@Composable` usa esse formato. `app/.editorconfig` isenta a regra `function-naming` quando a anotação é `Composable`. A frase da tela permanece a mesma.

## 2026-12-02 — ícone

O lançador usava o ícone genérico do Android. Passa a usar um ícone adaptativo próprio, plano, nas cores do mockup. O cenário Ícone do lançador ainda não rodou no Gradle.

## 2026-12-02 — retrato no tablet

No SM-X236B, com Android 16 e `targetSdk` 36, a abertura ficou em paisagem. O sistema ignora `screenOrientation` em tela com largura mínima de 600 dp. A activity declara `PROPERTY_COMPAT_ALLOW_RESTRICTED_RESIZABILITY` para voltar ao modo anterior.

## 2026-12-02 — retrato no tablet, segunda passagem

A propriedade foi instalada e a janela continuou em 1920×1200. Ela saiu do manifesto. O pedido de retrato permanece para o aparelho estreito. Neste tablet a abertura fica em paisagem.
