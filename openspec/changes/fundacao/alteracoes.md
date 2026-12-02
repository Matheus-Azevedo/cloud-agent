# Alterações durante a construção

## 2026-12-02

O AGP 9.4.1 só cria a tarefa `test` na avaliação do projeto. `tasks.named("test")` no corpo do script falha. O vínculo com `ktlintCheck` passou para `afterEvaluate`. O requisito não mudou: `./gradlew test` continua dependendo do formatador.

## 2026-12-02 — função Compose

O `./gradlew test` parou no ktlint: `OpeningScreen` começa com maiúscula. Função `@Composable` usa esse formato. `app/.editorconfig` isenta a regra `function-naming` quando a anotação é `Composable`. A frase da tela permanece a mesma.
