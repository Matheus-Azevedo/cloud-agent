# Code spec — `pastas`

Rastreio: issue `06 — pastas` / tasks `1.1`–`4.1`, incluindo `3.3`. Desenho: `docs/design/pastas.html` e a seção Pastas de `docs/04-telas.md`.

## 1. Código atual (lido)

- `app/src/main/kotlin/dev/remoteagent/application/Session.kt` — sessões Key, Agents, Settings, Create e Run. Não há Pastas.
- `app/src/main/kotlin/dev/remoteagent/application/AgentsForm.kt` — lista com `Novo agente` em pronta ou vazia. Sem `Esta máquina`.
- `app/src/main/kotlin/dev/remoteagent/application/AgentListActions.kt` — `create` abre o formulário e `open` abre a run de nuvem.
- `app/src/main/kotlin/dev/remoteagent/ui/AgentsScreen.kt` — desenha a lista, `Novo agente` e o aviso. Sem botão de destino local.
- `app/src/main/kotlin/dev/remoteagent/ui/MainActivity.kt` — troca a sessão e liga lista, criação e run. O cofre é `credential.bin`.
- `app/src/main/kotlin/dev/remoteagent/ui/Chrome.kt` — `AppBar` com `Voltar`, `Phrase` e `Notice`.
- `app/src/main/kotlin/dev/remoteagent/data/api/CreateClient.kt` — OkHttp, log por `httpLogLine`, `IOException` vira transporte.
- `app/src/main/kotlin/dev/remoteagent/data/api/HttpLog.kt` — a linha é método, caminho e status.
- `app/src/main/kotlin/dev/remoteagent/data/credencial/FileCredentialVault.kt` — cifra a chave da plataforma em `credential.bin`.
- `app/src/main/res/xml/backup_rules.xml` e `data_extraction_rules.xml` — excluem `credential.bin`.
- `app/src/main/AndroidManifest.xml` — internet e retrato. Sem `usesCleartextTraffic`.
- `app/src/test/kotlin/dev/remoteagent/domain/DomainSourcesTest.kt` — o domínio não importa `android`, `okhttp3` nem `java.security`. `Run.kt` também recusa `java.net` e `javax.crypto`.
- `docs/03-arquitetura-e-stack.md` — a frase do código para na change `run`.

## 2. ANTES / DEPOIS

**ANTES (`Session.kt`):** cinco sessões, nenhuma fala com o `workspace-agent`.
**DEPOIS:** `Session.Folders` guarda a lista de agentes para o `Voltar`.

**ANTES (`AgentsScreen.kt`):** o botão de baixo é `Novo agente`.
**DEPOIS:** lista pronta ou vazia também mostra `Esta máquina`.

**ANTES (`MainActivity.kt`):** não há arquivo `machine.bin` nem chamada a `/pastas`.
**DEPOIS:** grava o endereço e o segredo cifrados, pede `GET /pastas` e `POST /runs`, e não abre `Session.Run` no `201`.

## 3. Arquivos impactados

| Path                                                                      | Alteração                           |
| ------------------------------------------------------------------------- | ----------------------------------- |
| `app/src/main/kotlin/dev/remoteagent/domain/Folder.kt`                    | criar — nome e caminho              |
| `app/src/main/kotlin/dev/remoteagent/application/FoldersForm.kt`          | criar — estados da tela             |
| `app/src/main/kotlin/dev/remoteagent/application/FoldersCatalog.kt`       | criar — leitura e abertura          |
| `app/src/main/kotlin/dev/remoteagent/application/MachineStore.kt`         | criar — endereço, segredo e caminho |
| `app/src/main/kotlin/dev/remoteagent/application/OpenFolders.kt`          | criar — caso de uso                 |
| `app/src/main/kotlin/dev/remoteagent/application/Session.kt`              | editar — `Session.Folders`          |
| `app/src/main/kotlin/dev/remoteagent/application/AgentsForm.kt`           | editar — rótulo `Esta máquina`      |
| `app/src/main/kotlin/dev/remoteagent/application/AgentListActions.kt`     | editar — abrir Pastas               |
| `app/src/main/kotlin/dev/remoteagent/data/api/FoldersResponse.kt`         | criar — JSON e pedidos              |
| `app/src/main/kotlin/dev/remoteagent/data/api/FoldersClient.kt`           | criar — HTTP do processo            |
| `app/src/main/kotlin/dev/remoteagent/data/credencial/FileMachineStore.kt` | criar — `machine.bin` cifrado       |
| `app/src/main/kotlin/dev/remoteagent/ui/FoldersScreen.kt`                 | criar — tela do desenho             |
| `app/src/main/kotlin/dev/remoteagent/ui/AgentsScreen.kt`                  | editar — botão                      |
| `app/src/main/kotlin/dev/remoteagent/ui/MainActivity.kt`                  | editar — ligar a tela               |
| `app/src/main/AndroidManifest.xml`                                        | editar — cleartext                  |
| `app/src/main/res/xml/backup_rules.xml`                                   | editar — excluir `machine.bin`      |
| `app/src/main/res/xml/data_extraction_rules.xml`                          | editar — excluir `machine.bin`      |
| `app/src/test/kotlin/dev/remoteagent/application/FoldersTest.kt`          | criar — um teste por cenário        |
| `app/src/test/kotlin/dev/remoteagent/data/api/FoldersResponseTest.kt`     | criar — corpo e log                 |
| `app/src/test/kotlin/dev/remoteagent/domain/DomainSourcesTest.kt`         | editar — `Folder.kt`                |
| `docs/03-arquitetura-e-stack.md`                                          | editar — frase da change            |

## 4. Testes

| Task | Setup                           | Ação                  | Esperado                                               |
| ---- | ------------------------------- | --------------------- | ------------------------------------------------------ |
| 1.1  | fonte `Folder.kt`               | ler imports           | sem `android`, `okhttp3`, `java.net`, `javax.crypto`   |
| 1.2  | loja vazia                      | abrir                 | campos e nenhum `GET`                                  |
| 1.2  | endereço e segredo              | gravar                | `GET /pastas` com Bearer, campo vazio, log sem segredo |
| 1.3  | `200` com duas pastas           | listar                | nomes e caminhos                                       |
| 1.3  | `200` vazio                     | listar                | `Nenhuma pasta ainda.` e sem `Tentar de novo`          |
| 1.3  | transporte                      | listar                | aviso e `Tentar de novo`                               |
| 1.3  | falha já mostrada               | tocar de novo         | outro `GET`                                            |
| 1.4  | lista pronta                    | tocar `Neoron Direct` | prompt, sem `POST`                                     |
| 1.4  | prompt em branco                | `Abrir run`           | sem `POST`                                             |
| 1.4  | `201`                           | `Abrir run`           | aviso, continua em Pastas, sem `api.cursor.com`        |
| 1.5  | `409`, `404`, `502`, transporte | `Abrir run`           | aviso de cada um                                       |
| 1.5  | lista guardada                  | voltar                | a mesma lista, sem outro `GET /v1/agents`              |
| 1.6  | lista pronta                    | `Esta máquina`        | sessão Pastas, sem pedido de nuvem                     |
| 3.3  | primeira visita                 | abrir                 | `Cabo`, `Wi-Fi` e `Túnel`; cabo preenche `127.0.0.1`   |
| 3.3  | lista pronta                    | `Atualizar`           | outro `GET /pastas`                                    |
| 3.3  | lista por Wi-Fi sem resposta    | pedido seguinte       | caminho permanece, `Tentar de novo`, sem voltar só     |
| 3.3  | caminho gravado                 | `Desconectar`         | volta à escolha, sem outro `GET`                       |
| 2.2  | pedido `POST /runs`             | linha de log          | método, caminho, status, sem segredo nem prompt        |

## 5. Riscos

- Cleartext na casa → só o endereço que a pessoa gravou; o túnel pode ser `https`.
- `201` não abre a run de nuvem → o aviso fica na própria tela. O stream local não entra nesta change.
- Segredo do celular no mesmo aparelho da chave → arquivo `machine.bin`, cifrado, fora de backup, separado de `credential.bin`.
- Queda breve → o caminho gravado fica; só `Desconectar` volta à escolha de Cabo, Wi-Fi ou Túnel.

## 6. TBD

- nenhum
