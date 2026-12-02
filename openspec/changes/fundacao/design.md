## Context

`app/` ainda não existe. O caderno já fixou um módulo, Kotlin, Jetpack Compose, Material 3, `minSdk` 26 e o pacote `dev.remoteagent` (ADR-002, ADR-004). OkHttp, Navigation Compose, kotlinx.serialization e o Keystore ficam para a change que tiver requisito. O processo da máquina já mora em `../workspace-agent` e esta change não o altera.

As versões abaixo são as estáveis em 2026-12-02 que se encaixam: o Kotlin 2.5.0 lista o Android Gradle Plugin até 9.4.1 e o Gradle até 9.8.1 como faixa plenamente suportada. O Compose BOM `2026.11.01` exige `compileSdk` 37.1, e o AGP 9.4.1 compila essa API.

## Goals / Non-Goals

**Goals:**

- Módulo `app/` que instala e abre uma tela em retrato.
- Frase de abertura vinda do caso de uso, testada na JVM, sem rede e sem aparelho.
- Formatador Kotlin executado pela mesma tarefa `test`.
- Versões gravadas em `docs/03-arquitetura-e-stack.md`.

**Non-Goals:**

- Chave, lista, criação, stream, continuação, cancelamento e Pastas.
- Cliente HTTP, cofre e permissão `INTERNET`.
- Biblioteca de injeção, Navigation Compose e teste de tela.
- Código no repositório irmão.

## Decisions

1. Um módulo `app/`. O AGP 9.4.1 traz o Kotlin embutido, então o plugin `org.jetbrains.kotlin.android` não entra. O plugin `org.jetbrains.kotlin.plugin.compose` 2.5.0 alinha o Kotlin em 2.5.0. O wrapper usa o Gradle 9.8.1.
2. `minSdk` 26, `targetSdk` 36, `compileSdk` 37.1 (`release(37)` com `minorApiLevel = 1`). O pacote e o `applicationId` são `dev.remoteagent`. O nome visível é Remote-Agent. O `compileSdk` sobe de 36 porque o BOM do Compose recusa 37.0.
3. Dependências de runtime: BOM `androidx.compose:compose-bom:2026.11.01`, `material3`, `ui` e `androidx.activity:activity-compose:1.13.0`. Teste: `junit:junit:4.13.2` em `src/test`. Sem OkHttp, sem Navigation, sem Keystore.
4. Camadas desta change: `dev.remoteagent.domain` guarda a abertura; `dev.remoteagent.application.ReadOpening` a devolve; `dev.remoteagent.ui` só desenha a frase. Não há adaptador. A Activity monta o caso de uso no `onCreate`, sem biblioteca de injeção.
5. A frase é `Remote-Agent é o cliente Android da Cloud Agents API.` A tela não tem campo, lista nem botão. O manifesto pede retrato e não declara `INTERNET`. No `targetSdk` 36 o Android 16 ignora esse retrato em tela grande. A activity declara `PROPERTY_COMPAT_ALLOW_RESTRICTED_RESIZABILITY` para o tablet manter o modo anterior. O ícone é adaptativo, plano, fundo `#18181b` e marca `#fafafa`, no mesmo preto e branco do mockup. Sem o ícone genérico do Android.
6. O formatador é o plugin `org.jlleitschuh.gradle.ktlint` 14.2.0, com o ktlint 1.8.0. O AGP cria a tarefa `test` na avaliação do projeto; o vínculo com `ktlintCheck` entra em `afterEvaluate`. O Husky da raiz continua só no texto já coberto pelo Prettier. O código desta change evita sintaxe que o ktlint 1.8.0 não reconhece. Função anotada com `Composable` pode começar com maiúscula: `app/.editorconfig` isenta essa regra.
7. Fontes em `app/src/main/kotlin/` e testes em `app/src/test/kotlin/`, como o caderno descreve. O teste de configuração lê `app/build.gradle.kts` e `AndroidManifest.xml` a partir do diretório de trabalho, subindo até achar o arquivo.

## Risks / Trade-offs

- [A máquina de teste não tem a plataforma Android 37.1] → `testar` precisa do SDK Platform 37.1. A change não baixa SDK.
- [O ktlint 1.8.0 é anterior ao Kotlin 2.5.0] → As fontes ficam na sintaxe que o 1.8.0 formata. O alfa 2.x do ktlint não entra.
- [A frase de abertura dura só até a tela da chave] → A change seguinte modifica este requisito. Aqui a tela não antecipa o formulário.
- [Ler o Gradle e o manifesto no teste acopla o texto do arquivo] → O cenário é a configuração, e o arquivo é a fonte. O teste procura o valor, não a linha inteira.
