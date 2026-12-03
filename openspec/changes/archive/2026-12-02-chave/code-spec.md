# Code spec — `chave`

Rastreio: RF-001, RF-002, RF-009, RNF-001, RNF-002 / tasks `1.1` a `5.1`

Desenhos lidos: `docs/design/chave.html`, `docs/design/ajustes.html`, `docs/design/base.css`, `docs/04-telas.md`. O telefone «Gravada» é a lista e fica fora desta change.

## 1. Código atual (lido)

- `app/build.gradle.kts` — módulo Compose, sem OkHttp e sem serialization
- `build.gradle.kts` — AGP 9.4.1, Compose 2.5.0 e ktlint, sem o plugin de serialization
- `settings.gradle.kts` — inclui só `:app`
- `app/src/main/AndroidManifest.xml` — retrato, sem `INTERNET` e sem regra de backup
- `app/src/main/kotlin/dev/remoteagent/domain/Opening.kt` — frase da fundação, sem pedir chave
- `app/src/main/kotlin/dev/remoteagent/application/ReadOpening.kt` — devolve essa frase
- `app/src/main/kotlin/dev/remoteagent/ui/MainActivity.kt` — desenha só a frase
- `app/src/main/res/values/strings.xml` — nome Remote-Agent
- `app/src/main/res/values/themes.xml` — tema sem action bar
- `app/src/main/res/values/colors.xml` — fundo do ícone `#18181b`
- `app/.editorconfig` — composable pode começar com maiúscula
- `app/src/test/kotlin/dev/remoteagent/domain/DomainSourcesTest.kt` — domínio sem Android, HTTP e Keystore
- `app/src/test/kotlin/dev/remoteagent/application/ReadOpeningTest.kt` — frase e superfície vazia
- `app/src/test/kotlin/dev/remoteagent/ui/OpeningManifestTest.kt` — retrato sem internet, ícone próprio
- `app/src/test/kotlin/dev/remoteagent/ModuleConfigTest.kt` — minSdk 26 e ktlint na tarefa `test`
- `app/src/test/kotlin/dev/remoteagent/RepositoryFiles.kt` — acha arquivo subindo diretórios
- `docs/03-arquitetura-e-stack.md` — versões da fundação; adaptadores ainda descritos como futuros

## 2. ANTES / DEPOIS

**ANTES (`Opening.kt`):** a abertura não pede chave e não lista agente.
**DEPOIS:** a abertura sai. Sem credencial, o caso de uso pede a chave e não lista agente.

**ANTES (`AndroidManifest.xml`):** sem permissão de internet e sem `allowBackup`.
**DEPOIS:** declara `INTERNET`, desliga o backup e aponta as regras que excluem `credential.bin`.

**ANTES (`MainActivity.kt`):** mostra a frase da fundação.
**DEPOIS:** mostra a tela da chave ou Ajustes, conforme a sessão. Sem lista e sem botão Voltar.

**ANTES (`app/build.gradle.kts`):** sem cliente HTTP.
**DEPOIS:** OkHttp `4.12.0`, serialization `1.9.0` e o plugin `2.5.0`.

## 3. Arquivos impactados

| Path                                                                         | Alteração                              |
| ---------------------------------------------------------------------------- | -------------------------------------- |
| `app/src/main/kotlin/dev/remoteagent/domain/Account.kt`                      | criar — conta e resultado da validação |
| `app/src/main/kotlin/dev/remoteagent/domain/Opening.kt`                      | apagar                                 |
| `app/src/main/kotlin/dev/remoteagent/application/ValidateKey.kt`             | criar — validar e gravar               |
| `app/src/main/kotlin/dev/remoteagent/application/ReadInstallation.kt`        | criar — sessão sem o segredo           |
| `app/src/main/kotlin/dev/remoteagent/application/DeleteKey.kt`               | criar — apagar                         |
| `app/src/main/kotlin/dev/remoteagent/application/KeyForm.kt`                 | criar — frases da chave                |
| `app/src/main/kotlin/dev/remoteagent/application/SettingsForm.kt`            | criar — frases de Ajustes              |
| `app/src/main/kotlin/dev/remoteagent/application/ReadOpening.kt`             | apagar                                 |
| `app/src/main/kotlin/dev/remoteagent/data/api/MeClient.kt`                   | criar — `GET /v1/me`                   |
| `app/src/main/kotlin/dev/remoteagent/data/credencial/FileCredentialVault.kt` | criar — arquivo AES-GCM                |
| `app/src/main/kotlin/dev/remoteagent/data/credencial/AndroidKeystoreKeys.kt` | criar — chave no Keystore              |
| `app/src/main/kotlin/dev/remoteagent/ui/MainActivity.kt`                     | editar — chave ou Ajustes              |
| `app/src/main/AndroidManifest.xml`                                           | editar — internet e backup             |
| `app/src/main/res/xml/backup_rules.xml`                                      | criar                                  |
| `app/src/main/res/xml/data_extraction_rules.xml`                             | criar                                  |
| `app/build.gradle.kts`                                                       | editar — OkHttp e serialization        |
| `build.gradle.kts`                                                           | editar — plugin de serialization       |
| `docs/03-arquitetura-e-stack.md`                                             | editar — versões e adaptadores         |
| `app/src/test/kotlin/dev/remoteagent/application/ReadOpeningTest.kt`         | apagar                                 |

## 4. Testes

| Task                         | Setup                               | Ação                       | Esperado                                                                                |
| ---------------------------- | ----------------------------------- | -------------------------- | --------------------------------------------------------------------------------------- |
| 1.1 Fontes do domínio        | fontes em `domain/`                 | ler os imports             | sem `android.`, `okhttp3.` e `java.security.`                                           |
| 1.2 Conta aceita             | consulta devolve nome e e-mail      | `ValidateKey.execute`      | cofre guarda conta e segredo; a tela não contém o segredo                               |
| 1.2 Chave recusada           | consulta recusada                   | `ValidateKey.execute`      | cofre vazio, campo vazio, ajuda `Esta chave não serve.`, aviso `Não gravamos a chave.`  |
| 1.2 Chave sem permissão      | consulta sem permissão              | `ValidateKey.execute`      | cofre vazio, campo vazio, ajuda `Esta chave não tem permissão para a API.`              |
| 1.2 Conferência sem rede     | consulta sem rede                   | `ValidateKey.execute`      | cofre vazio, aviso `Sem rede. A chave não foi gravada.`, campo mascarado                |
| 1.2 Resposta inesperada      | consulta inesperada                 | `ValidateKey.execute`      | cofre vazio, aviso `Não gravamos a chave.`                                              |
| 1.2 Validar sem colar        | campo em branco                     | `ValidateKey.execute`      | consulta não roda e cofre continua vazio                                                |
| 1.3 Conta com e-mail         | cofre com nome e e-mail             | `ReadInstallation.execute` | Ajustes mostra os dois e a frase de projeto não oficial, sem o segredo                  |
| 1.3 Chave sem e-mail         | cofre sem e-mail                    | `ReadInstallation.execute` | mostra `Sem e-mail nesta chave.`                                                        |
| 1.3 Apagar confirmado        | cofre com conta                     | `DeleteKey.confirm`        | cofre vazio e a tela pede a chave                                                       |
| 1.3 Apagar cancelado         | confirmação aberta                  | `DeleteKey.cancel`         | cofre conserva a conta e a confirmação fecha                                            |
| 1.4 Chave ociosa             | sem credencial                      | ler `KeyForm.idle`         | frase, rótulo, ajuda e botão `Validar`                                                  |
| 1.4 Consulta em curso        | rascunho preenchido                 | `KeyForm.validating`       | campo desabilitado e mascarado, ajuda `Conferindo a conta.`, rótulo `Validar` reservado |
| 1.4 Chave gravada            | consulta aceita                     | `ValidateKey.execute`      | tela Ajustes, aviso `Chave gravada neste aparelho.`, sem lista                          |
| 1.4 Primeira tela            | cofre vazio                         | `ReadInstallation.execute` | pede a chave e não lista agente                                                         |
| 2.1 Corpo com e-mail         | JSON com `apiKeyName` e `userEmail` | ler o corpo                | conta com os dois                                                                       |
| 2.1 Corpo sem e-mail         | JSON só com `apiKeyName`            | ler o corpo                | nome sem e-mail                                                                         |
| 2.2 Status                   | códigos `200`, `401`, `403` e outro | mapear a resposta          | aceita, recusada, sem permissão ou inesperada, sem rede no teste                        |
| 2.3 Linha de log             | método, caminho e status            | `httpLogLine`              | a linha é só esses três e o fonte não cita `Authorization`                              |
| 3.1 Cifra e apaga            | chave AES gerada no teste           | gravar e apagar            | bytes sem o segredo; arquivo some                                                       |
| 3.2 Keystore                 | fonte do adaptador                  | ler o arquivo              | cita `AndroidKeyStore` e o alias `dev.remoteagent.api-key`                              |
| 3.3 Regras de backup         | manifesto e XML                     | ler os arquivos            | `allowBackup` desligado e `credential.bin` fora do backup e da transferência            |
| 4.1 Manifesto com rede       | manifesto                           | ler o arquivo              | retrato e `android.permission.INTERNET`                                                 |
| 4.4 Barra inferior escondida | fonte da activity                   | ler o arquivo              | esconde `navigationBars` e aplica o recuo                                               |

## 5. Riscos

- O Keystore não roda na JVM → o teste da cifra usa chave AES efêmera; o teste do fonte amarra o alias.
- A lista desenhada depois de gravar não entra → o aviso fica em Ajustes.
- Teste commitado não usa chave da plataforma → o valor nasce no teste, sem o prefixo do glossário.
- A barra do tablet cobria o aviso → a activity esconde `navigationBars` e recua o conteúdo.

## 6. TBD

- Nenhum. O apply pode criar os arquivos da secção 3.
