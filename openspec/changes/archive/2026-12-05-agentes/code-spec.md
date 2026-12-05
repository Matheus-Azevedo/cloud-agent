# Code spec — `agentes`

Rastreio: RF-003 / tasks `1.1` a `4.1`

## 1. Código atual (lido)

- `app/src/main/kotlin/dev/remoteagent/application/Session.kt` — a sessão é só Chave ou Ajustes.
- `app/src/main/kotlin/dev/remoteagent/application/ValidateKey.kt` — no aceite abre Ajustes com o aviso de chave gravada.
- `app/src/main/kotlin/dev/remoteagent/application/ReadInstallation.kt` — com credencial abre Ajustes; sem credencial abre a chave ociosa.
- `app/src/main/kotlin/dev/remoteagent/application/DeleteKey.kt` — apagar volta para a chave ociosa, sem o aviso de entrar de novo.
- `app/src/main/kotlin/dev/remoteagent/application/CredentialVault.kt` — guarda, lê a conta e apaga. Não entrega o segredo.
- `app/src/main/kotlin/dev/remoteagent/application/KeyForm.kt` — frases da chave. O aviso, quando existe, é tratado como erro.
- `app/src/main/kotlin/dev/remoteagent/application/SettingsForm.kt` — frases de Ajustes. `showsBack` é falso.
- `app/src/main/kotlin/dev/remoteagent/data/credencial/FileCredentialVault.kt` — `credential.bin` cifrado. `load` devolve só a conta.
- `app/src/main/kotlin/dev/remoteagent/data/api/MeClient.kt` — `GET /v1/me` com Bearer e log de método, caminho e status.
- `app/src/main/kotlin/dev/remoteagent/data/api/MeResponse.kt` — leitura do JSON de `/v1/me` fora do cliente.
- `app/src/main/kotlin/dev/remoteagent/data/api/HttpLog.kt` — a linha de log é método, caminho e status.
- `app/src/main/kotlin/dev/remoteagent/ui/MainActivity.kt` — monta validar, apagar e a sessão. Não há lista.
- `app/src/main/kotlin/dev/remoteagent/ui/Chrome.kt` — barra só com título, frase e aviso.
- `app/src/main/kotlin/dev/remoteagent/ui/SettingsScreen.kt` — Ajustes sem Voltar.
- `app/src/main/kotlin/dev/remoteagent/ui/Theme.kt` — cores já usadas. Sem as cores Em curso e Parado.
- `app/build.gradle.kts` — Material 3 pelo BOM `2026.11.01`, OkHttp `4.12.0`, serialization `1.9.0`. Sem dependência nova.
- `app/src/test/kotlin/dev/remoteagent/application/ValidateKeyTest.kt` — o aceite espera Ajustes e `listsAgents` falso.
- `app/src/test/kotlin/dev/remoteagent/domain/DomainSourcesTest.kt` — o domínio não importa Android, HTTP nem Keystore.
- `docs/design/agentes.html` — lista, carregando, vazia, erro e sem chave.
- `docs/design/chave.html` — o estado Gravada é a lista com o aviso de chave gravada.
- `docs/design/base.css` — cartão, etiquetas, blocos de carregamento e aviso no rodapé.
- `docs/04-telas.md` — frases e estados da lista.
- `docs/03-arquitetura-e-stack.md` — ainda diz que a lista de agentes não existe.

## 2. ANTES / DEPOIS

**ANTES (`Session.kt`):** Chave ou Ajustes.
**DEPOIS:** também Agentes. O aceite e a reabertura com credencial caem em Agentes carregando.

**ANTES (`CredentialVault.kt`):** sem leitura do segredo.
**DEPOIS:** `readSecret` para o caso de uso repassar ao catálogo. A tela não recebe esse valor.

**ANTES (`docs/03-arquitetura-e-stack.md`):** a lista não existe.
**DEPOIS:** a frase cita `GET /v1/agents`.

## 3. Arquivos impactados

| Path                                                                             | Alteração                                       |
| -------------------------------------------------------------------------------- | ----------------------------------------------- |
| `app/src/main/kotlin/dev/remoteagent/domain/Agent.kt`                            | criar — agente, rótulo e data                   |
| `app/src/main/kotlin/dev/remoteagent/application/AgentsForm.kt`                  | criar — estado e frases da lista                |
| `app/src/main/kotlin/dev/remoteagent/application/AgentCatalog.kt`                | criar — porta da página                         |
| `app/src/main/kotlin/dev/remoteagent/application/ListAgents.kt`                  | criar — listar, atualizar e página seguinte     |
| `app/src/main/kotlin/dev/remoteagent/application/OpenSettings.kt`                | criar — Ajustes a partir da lista               |
| `app/src/main/kotlin/dev/remoteagent/application/CloseSettings.kt`               | criar — Voltar sem outro pedido                 |
| `app/src/main/kotlin/dev/remoteagent/application/AgentListActions.kt`            | criar — Novo agente e a linha não navegam       |
| `app/src/main/kotlin/dev/remoteagent/data/api/AgentsResponse.kt`                 | criar — URL, corpo e falha                      |
| `app/src/main/kotlin/dev/remoteagent/data/api/AgentsClient.kt`                   | criar — `GET /v1/agents`                        |
| `app/src/main/kotlin/dev/remoteagent/ui/AgentsScreen.kt`                         | criar — a tela do mockup                        |
| `app/src/main/kotlin/dev/remoteagent/application/Session.kt`                     | editar — sessão Agentes                         |
| `app/src/main/kotlin/dev/remoteagent/application/ValidateKey.kt`                 | editar — sucesso abre a lista                   |
| `app/src/main/kotlin/dev/remoteagent/application/ReadInstallation.kt`            | editar — credencial abre a lista                |
| `app/src/main/kotlin/dev/remoteagent/application/DeleteKey.kt`                   | editar — aviso ao apagar                        |
| `app/src/main/kotlin/dev/remoteagent/application/KeyForm.kt`                     | editar — aviso sem erro                         |
| `app/src/main/kotlin/dev/remoteagent/application/SettingsForm.kt`                | editar — Voltar e a lista guardada              |
| `app/src/main/kotlin/dev/remoteagent/application/CredentialVault.kt`             | editar — `readSecret`                           |
| `app/src/main/kotlin/dev/remoteagent/data/credencial/FileCredentialVault.kt`     | editar — ler o segredo do arquivo               |
| `app/src/main/kotlin/dev/remoteagent/ui/MainActivity.kt`                         | editar — ligar a lista                          |
| `app/src/main/kotlin/dev/remoteagent/ui/Chrome.kt`                               | editar — Voltar e a engrenagem de Configurações |
| `app/src/main/kotlin/dev/remoteagent/ui/SettingsScreen.kt`                       | editar — botão Voltar                           |
| `app/src/main/kotlin/dev/remoteagent/ui/Theme.kt`                                | editar — cores das etiquetas                    |
| `app/src/test/kotlin/dev/remoteagent/application/ListAgentsTest.kt`              | criar — cenários da lista                       |
| `app/src/test/kotlin/dev/remoteagent/data/api/AgentsResponseTest.kt`             | criar — corpo e URL                             |
| `app/src/test/kotlin/dev/remoteagent/application/ValidateKeyTest.kt`             | editar — destino da chave                       |
| `app/src/test/kotlin/dev/remoteagent/data/credencial/FileCredentialVaultTest.kt` | editar — `readSecret`                           |
| `docs/03-arquitetura-e-stack.md`                                                 | editar — a lista passa a existir                |

## 4. Testes

| Task | Setup                                                                    | Ação                                                         | Esperado                                                                                                   |
| ---- | ------------------------------------------------------------------------ | ------------------------------------------------------------ | ---------------------------------------------------------------------------------------------------------- |
| 1.1  | catálogo com `ACTIVE` e `IDLE` e fuso `America/Sao_Paulo`                | primeira página                                              | linhas `Em curso` / `1 dez, 16:40` e `Parado` / `30 nov, 11:02`, sem `cursor`                              |
| 1.2  | página sem `nextCursor`; outra com `pagina-2`; atualização; vazia; falha | pedir mais, atualizar e falhar                               | sem `Mostrar mais`; cursor na seguinte; lista substituída; frase vazia; linhas mantidas e `Tentar de novo` |
| 1.3  | cofre vazio; leitura em curso; cofre com segredo                         | pedir a lista                                                | aviso de entrar de novo e zero pedidos; três blocos; segredo fora do estado                                |
| 1.4  | lista pronta                                                             | tocar em Novo agente, na linha, em Configurações e em Voltar | mesma lista, sem outro pedido, Configurações com `Voltar`                                                  |
| 1.5  | validação aceita; apagar confirmado                                      | executar                                                     | lista carregando com aviso de chave gravada; chave com aviso de entrar de novo                             |
| 2.1  | JSON com cursor, sem cursor e com `ARCHIVED`                             | ler o corpo                                                  | cursor preservado; fim sem cursor; só o `ACTIVE`                                                           |
| 2.2  | segredo de teste                                                         | montar o pedido                                              | `includeArchived=false`, `cursor` só na seguinte, log sem segredo                                          |

## 5. Riscos

- O toque em Novo agente e na linha não chama a API → a criação e a run ficam nas changes seguintes.
- Puxar para atualizar usa o `PullToRefreshBox` do Material 3 já declarado no módulo → sem biblioteca nova.

## 6. TBD

- nenhum
