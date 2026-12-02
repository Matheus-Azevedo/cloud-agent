# Code spec — `fundacao`

Rastreio: RNF-007 / tasks `1.1` a `4.1`

## 1. Código atual (lido)

Leitura feita antes do apply. O apply criou os caminhos da secção 3.

- A raiz do repositório não tem `app/`, `settings.gradle.kts`, `build.gradle.kts` nem `gradlew`. Há caderno, Husky e Prettier.
- `docs/03-arquitetura-e-stack.md` — descreve as camadas e diz que `app/src/main/kotlin/dev/remoteagent/` ainda não existe.
- `docs/adr/ADR-002-kotlin-compose.md` — Kotlin, Compose, `minSdk` 26, pacote `dev.remoteagent`, módulo `app/`.
- `docs/adr/ADR-004-camadas-testes-e-review.md` — domínio sem Android, teste na JVM, formatador Kotlin nesta change.
- `docs/CONVENCOES-APP.md` — o código, quando existir, fica em `app/`.
- `AGENTS.md` e `README.md` — ainda dizem que o código da aplicação não entrou.
- `.gitignore` — já ignora `.gradle/`, `build/`, `local.properties` e keystore.
- `openspec/changes/fundacao/proposal.md`, `design.md`, `tasks.md` e `specs/modulo/spec.md` — o contrato desta change.

## 2. ANTES / DEPOIS

**ANTES (`app/`):** o diretório não existe.

**DEPOIS:** um módulo Android com a frase de abertura vinda de `ReadOpening`, testes JUnit na JVM e o ktlint ligado à tarefa `test`. Sem cliente HTTP, sem Keystore e sem permissão de internet.

## 3. Arquivos impactados

| Path                                                                 | Alteração                                                                                                                                 |
| -------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------- |
| `gradle/wrapper/gradle-wrapper.properties`                           | criar — Gradle 9.8.1                                                                                                                      |
| `gradle/wrapper/gradle-wrapper.jar`                                  | criar — jar do wrapper                                                                                                                    |
| `gradlew`                                                            | criar — script do wrapper                                                                                                                 |
| `gradlew.bat`                                                        | criar — script do wrapper no Windows                                                                                                      |
| `settings.gradle.kts`                                                | criar — inclui `:app` e os repositórios                                                                                                   |
| `build.gradle.kts`                                                   | criar — AGP 9.4.1, Compose plugin 2.5.0, ktlint plugin 14.2.0, sem `kotlin-android`                                                       |
| `gradle.properties`                                                  | criar — AndroidX                                                                                                                          |
| `app/build.gradle.kts`                                               | criar — `minSdk` 26, pacote `dev.remoteagent`, BOM `2026.11.01`, `activity-compose` 1.13.0, JUnit 4.13.2, `test` depende de `ktlintCheck` |
| `app/.editorconfig`                                                  | criar — função `@Composable` pode começar com maiúscula                                                                                   |
| `app/src/main/AndroidManifest.xml`                                   | criar — activity em retrato, sem `INTERNET`, ícone `@mipmap/ic_launcher`                                                                  |
| `app/src/main/res/drawable/ic_launcher_foreground.xml`               | criar — marca clara do lançador                                                                                                           |
| `app/src/main/res/drawable/ic_launcher_monochrome.xml`               | criar — a mesma marca para o tema do aparelho                                                                                             |
| `app/src/main/res/mipmap-anydpi/ic_launcher.xml`                     | criar — ícone adaptativo                                                                                                                  |
| `app/src/main/res/mipmap-anydpi/ic_launcher_round.xml`               | criar — ícone adaptativo redondo                                                                                                          |
| `app/src/main/res/values/colors.xml`                                 | criar — fundo `#18181b` do ícone                                                                                                          |
| `app/src/main/res/values/strings.xml`                                | criar — nome visível Remote-Agent                                                                                                         |
| `app/src/main/res/values/themes.xml`                                 | criar — tema sem barra de ação                                                                                                            |
| `app/src/main/kotlin/dev/remoteagent/domain/Opening.kt`              | criar — frase e os três sinais de produto                                                                                                 |
| `app/src/main/kotlin/dev/remoteagent/application/ReadOpening.kt`     | criar — caso de uso sem dependência                                                                                                       |
| `app/src/main/kotlin/dev/remoteagent/ui/MainActivity.kt`             | criar — Compose mostra só a frase                                                                                                         |
| `app/src/test/kotlin/dev/remoteagent/ModuleConfigTest.kt`            | criar — identidade do módulo e tarefa `test`                                                                                              |
| `app/src/test/kotlin/dev/remoteagent/domain/DomainSourcesTest.kt`    | criar — importações do domínio                                                                                                            |
| `app/src/test/kotlin/dev/remoteagent/application/ReadOpeningTest.kt` | criar — frase e superfície vazia                                                                                                          |
| `app/src/test/kotlin/dev/remoteagent/ui/OpeningManifestTest.kt`      | criar — retrato, ausência de `INTERNET` e ícone próprio                                                                                   |
| `docs/03-arquitetura-e-stack.md`                                     | editar — versões e o módulo já criado                                                                                                     |
| `docs/adr/ADR-002-kotlin-compose.md`                                 | editar — a fundação já gravou as versões                                                                                                  |
| `docs/CONVENCOES-APP.md`                                             | editar — a frase que ainda trata `app/` como futuro                                                                                       |
| `AGENTS.md`                                                          | editar — o módulo está em `app/`                                                                                                          |
| `README.md`                                                          | editar — o módulo está em `app/`                                                                                                          |
| `openspec/config.yaml`                                               | editar — já há código de aplicação                                                                                                        |

## 4. Testes

| Task                            | Setup                                                                   | Ação                                            | Esperado                                                                                                                                 |
| ------------------------------- | ----------------------------------------------------------------------- | ----------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------- |
| 1.2 Identidade do módulo        | `ModuleConfigTest`, lendo `app/build.gradle.kts`                        | `moduleDeclaresMinSdk26AndPackage`              | o arquivo tem `minSdk` 26 e `dev.remoteagent`                                                                                            |
| 1.2 Tarefa de teste             | o mesmo arquivo                                                         | `testTaskDependsOnKtlintCheck`                  | a tarefa `test` depende de `ktlintCheck`                                                                                                 |
| 2.1 Fontes do domínio           | `DomainSourcesTest`, lendo `app/src/main/kotlin/dev/remoteagent/domain` | `domainSourcesDoNotImportAndroidHttpOrKeystore` | nenhuma fonte importa `android`, `okhttp3` nem `java.security`                                                                           |
| 2.2 Frase de abertura           | `ReadOpening()` sem colaborador                                         | `readOpeningReturnsTheRemoteAgentSentence`      | a frase é `Remote-Agent é o cliente Android da Cloud Agents API.`                                                                        |
| 2.2 Superfície vazia de produto | o mesmo caso de uso                                                     | `readOpeningDoesNotOfferProduct`                | não pede chave, não lista agente e não oferece pareamento                                                                                |
| 3.1 Manifesto da abertura       | `OpeningManifestTest`, lendo `app/src/main/AndroidManifest.xml`         | `manifestIsPortraitWithoutInternet`             | a activity pede retrato, declara `PROPERTY_COMPAT_ALLOW_RESTRICTED_RESIZABILITY` e o manifesto não declara `android.permission.INTERNET` |
| 3.3 Ícone do lançador           | o mesmo manifesto                                                       | `manifestUsesTheAppIcon`                        | o ícone é `@mipmap/ic_launcher` e o manifesto não usa `sym_def_app_icon`                                                                 |

A tarefa 3.2 não ganha teste de tela. O desenho deixa o teste de tela fora desta change. A activity só lê `ReadOpening.execute().sentence`.

## 5. Riscos

- Plataforma Android 37.1 ausente na máquina → `testar` não compila até o SDK existir. Esta change não baixa o SDK.
- ktlint 1.8.0 não entende sintaxe nova do Kotlin 2.5 → as fontes ficam na sintaxe já aceita pelo 1.8.0.
- A tarefa `test` nasce na avaliação do AGP. O vínculo com `ktlintCheck` fica em `afterEvaluate`, e o teste procura esse vínculo no `app/build.gradle.kts`.

## 6. TBD

- Nenhum. Os caminhos da secção 3 foram criados no apply.
