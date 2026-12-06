# Code spec — `run`

Rastreio: RF-005, RF-006, RF-007, RNF-002, RNF-003, RNF-008 / tasks `1.1` a `4.1`

Telas lidas: `docs/design/agente.html` e a seção Agente de `docs/04-telas.md`.

## 1. Código atual (lido)

- `app/src/main/kotlin/dev/remoteagent/domain/Agent.kt` — agente da lista, com id, nome e estado `ACTIVE` ou `IDLE`.
- `app/src/main/kotlin/dev/remoteagent/domain/Create.kt` — rótulos `Preparando`, `Trabalhando`, `Concluída`, `Cancelada` e `Falhou`, e o último segmento da URL.
- `app/src/main/kotlin/dev/remoteagent/application/Session.kt` — telas `Key`, `Agents`, `Settings`, `Create` e `Created`.
- `app/src/main/kotlin/dev/remoteagent/application/AgentsForm.kt` — linha com id; `opensRun` é false.
- `app/src/main/kotlin/dev/remoteagent/application/AgentListActions.kt` — `create` abre o formulário; `open` devolve a mesma lista.
- `app/src/main/kotlin/dev/remoteagent/application/CreateCatalog.kt` — `CreateOutcome.Created` guarda nome, URL da web, status da run e URL do repositório. Não guarda o id do agente. `Elapsed` já espera milissegundos.
- `app/src/main/kotlin/dev/remoteagent/application/OpenCreate.kt` — sucesso devolve `Session.Created`. `CloseCreate.fromForm` e `fromCreated` restauram a lista.
- `app/src/main/kotlin/dev/remoteagent/data/api/CreateResponse.kt` — o corpo criado lê `agent.name`, `agent.url` e `run.status`. Não lê `agent.id`.
- `app/src/main/kotlin/dev/remoteagent/data/api/CreateClient.kt` — OkHttp, log de método, caminho e status, headers `Retry-After` e `X-RateLimit-Reset`.
- `app/src/main/kotlin/dev/remoteagent/data/api/HttpLog.kt` — a linha é método, caminho e status.
- `app/src/main/kotlin/dev/remoteagent/ui/MainActivity.kt` — o toque na linha chama `open` com o formulário inteiro, sem o id. `Session.Created` mostra `CreatedScreen`.
- `app/src/main/kotlin/dev/remoteagent/ui/AgentsScreen.kt` — o cartão recebe a linha e devolve essa linha no clique.
- `app/src/main/kotlin/dev/remoteagent/ui/Chrome.kt` — a barra já aceita `onWeb`. O aviso aceita espera.
- `app/src/main/kotlin/dev/remoteagent/ui/Theme.kt` — `Run` e `RunBg` já existem.
- `app/src/test/kotlin/dev/remoteagent/application/ListAgentsTest.kt` — `openStaysOnTheListAndCreateOpensTheForm` espera `opensRun` false.
- `app/src/test/kotlin/dev/remoteagent/application/CreateAgentTest.kt` — `createdRunShowsPreparing` espera o estado criado.
- `app/src/test/kotlin/dev/remoteagent/domain/DomainSourcesTest.kt` — percorre o domínio e recusa `android.`, `okhttp3.` e `java.security.`.
- `docs/03-arquitetura-e-stack.md` — a frase do código cita a lista e o `POST`, e ainda não cita a run.

## 2. ANTES / DEPOIS

**ANTES (`AgentListActions.open`):** devolve `Session.Agents` com o mesmo formulário.
**DEPOIS:** recebe a linha e devolve a sessão da run com o id dela e a lista guardada.

**ANTES (`OpenCreate.presented` no sucesso):** monta `Session.Created` com nome, etiqueta, segmento e URL da web.
**DEPOIS:** o sucesso exige `agent.id` e devolve a mesma sessão da run. Some a frase `A run vai instalar o ambiente antes de editar o repositório.` e o aviso `Agente criado.`

**ANTES (`CreateOutcome.Created` e `CreatedAgentBody`):** sem id do agente.
**DEPOIS:** os dois passam a carregar `agent.id`. Sem id, a resposta deixa de ser sucesso.

**ANTES (`MainActivity` no clique da linha):** ignora a linha e chama `open` com o formulário.
**DEPOIS:** passa a linha. `Session.Created` sai da atividade. A sessão da run liga carregar, enviar, cancelar, voltar e abrir na web. Sair da tela fecha o stream. Voltar para ela reconecta.

**ANTES (`docs/03-arquitetura-e-stack.md`):** a frase termina na criação com `POST /v1/agents`.
**DEPOIS:** a mesma frase cita a run, o stream, a continuação e o cancelamento.

## 3. Arquivos impactados

| Path                                                                  | Alteração                                                     |
| --------------------------------------------------------------------- | ------------------------------------------------------------- |
| `app/src/main/kotlin/dev/remoteagent/domain/Run.kt`                   | criar — run aberta, etiquetas, duração, leitor de SSE         |
| `app/src/main/kotlin/dev/remoteagent/application/RunForm.kt`          | criar — frases, fases e o que a tela mostra                   |
| `app/src/main/kotlin/dev/remoteagent/application/OpenRun.kt`          | criar — `OpenRun`, `ContinueRun`, `CancelRun` e fechar a tela |
| `app/src/main/kotlin/dev/remoteagent/application/RunCatalog.kt`       | criar — leitura, stream, continuação e cancelamento           |
| `app/src/main/kotlin/dev/remoteagent/data/api/RunResponse.kt`         | criar — corpos e pedidos, sem OkHttp                          |
| `app/src/main/kotlin/dev/remoteagent/data/api/RunClient.kt`           | criar — OkHttp e o corpo do stream                            |
| `app/src/main/kotlin/dev/remoteagent/ui/RunScreen.kt`                 | criar — a tela de `docs/design/agente.html`                   |
| `app/src/main/kotlin/dev/remoteagent/application/Session.kt`          | editar — acrescentar a sessão da run e retirar `Created`      |
| `app/src/main/kotlin/dev/remoteagent/application/AgentListActions.kt` | editar — a linha abre a run                                   |
| `app/src/main/kotlin/dev/remoteagent/application/AgentsForm.kt`       | editar — `opensRun` passa a ser true                          |
| `app/src/main/kotlin/dev/remoteagent/application/CreateCatalog.kt`    | editar — o sucesso guarda o id do agente                      |
| `app/src/main/kotlin/dev/remoteagent/application/OpenCreate.kt`       | editar — o sucesso abre a run; `fromCreated` sai              |
| `app/src/main/kotlin/dev/remoteagent/application/CreateForm.kt`       | editar — retirar `CreatedForm` se ficar sem uso               |
| `app/src/main/kotlin/dev/remoteagent/data/api/CreateResponse.kt`      | editar — ler `agent.id`                                       |
| `app/src/main/kotlin/dev/remoteagent/ui/MainActivity.kt`              | editar — ligar a run e desligar `CreatedScreen`               |
| `app/src/main/kotlin/dev/remoteagent/ui/CreateScreen.kt`              | editar — retirar `CreatedScreen` se ficar sem uso             |
| `app/src/test/kotlin/dev/remoteagent/application/RunTest.kt`          | criar — um teste por cenário da spec `run`                    |
| `app/src/test/kotlin/dev/remoteagent/data/api/RunResponseTest.kt`     | criar — evento partido e log                                  |
| `app/src/test/kotlin/dev/remoteagent/domain/DomainSourcesTest.kt`     | editar — o fonte da run recusa `java.net` e `javax.crypto`    |
| `app/src/test/kotlin/dev/remoteagent/application/ListAgentsTest.kt`   | editar — a linha abre a run                                   |
| `app/src/test/kotlin/dev/remoteagent/application/CreateAgentTest.kt`  | editar — o sucesso abre a run                                 |
| `app/src/test/kotlin/dev/remoteagent/data/api/CreateResponseTest.kt`  | editar — o corpo criado traz o id                             |
| `docs/03-arquitetura-e-stack.md`                                      | editar — a frase passa a citar a run                          |

## 4. Testes

A API é falsa em memória. O relógio é o `Elapsed` já usado na criação. O leitor recebe texto, sem socket.

| Cenário                              | Setup                                                    | Ação                   | Esperado                                                                 |
| ------------------------------------ | -------------------------------------------------------- | ---------------------- | ------------------------------------------------------------------------ |
| Agente com run                       | cofre com segredo, agente `bc-1` e `latestRunId` `run-1` | abrir                  | pede a run e o estado não contém o segredo                               |
| Agente sem run                       | agente sem `latestRunId`                                 | abrir                  | não há stream e o aviso é o da run ausente                               |
| Run ativa abre o stream              | run `RUNNING`                                            | tela visível           | um stream com `Accept: text/event-stream`                                |
| Sair fecha e voltar manda o id       | último id `1713033006000-0`                              | sair e voltar          | o stream anterior fecha e o novo manda `Last-Event-ID`                   |
| Run já terminada não abre stream     | run `FINISHED`                                           | abrir                  | não há stream                                                            |
| Delta e ferramenta                   | dois `assistant` e o mesmo `callId`                      | aplicar                | o balão junta o texto e a linha fica `concluída` `read_file`             |
| Evento ignorado                      | `thinking`, `heartbeat`, `interaction_update`            | aplicar                | balão e ferramentas iguais                                               |
| Resultado substitui o balão          | `result` `FINISHED`                                      | aplicar                | o balão é o texto final e o stream fecha                                 |
| Acompanhando                         | `RUNNING`, repo e branch                                 | mostrar                | `Trabalhando`, a frase, `loja-api · main` e a branch                     |
| Concluída com duração e pull request | `120000` ms e `prUrl`                                    | mostrar                | `2 min` e o link sem esquema                                             |
| Duração em segundos                  | `12357` ms                                               | mostrar                | `12 s`                                                                   |
| Espera de fundo continua ativa       | `WAITING_FOR_BACKGROUND_WORK`                            | mostrar                | `Trabalhando` e `Cancelar run` visível                                   |
| Retenção vencida                     | `410` `stream_expired` e run `FINISHED`                  | reconectar             | aviso de ao vivo expirado e sem outro stream                             |
| Id recusado                          | `400` `invalid_last_event_id`                            | reconectar             | um stream sem o header e sem terceiro pedido                             |
| Volta sem rede                       | balão já visível                                         | a volta falha          | o balão fica e o aviso é o de sem rede                                   |
| Enviar em run concluída              | `FINISHED` e texto                                       | enviar                 | corpo sem `delivery` e a tela acompanha a run nova                       |
| Campo vazio                          | `FINISHED` e campo em branco                             | enviar                 | não há `POST` e o botão fica desabilitado                                |
| Run ativa não envia                  | `RUNNING` e texto                                        | enviar                 | não há `POST`                                                            |
| Agente ocupado                       | `409` `agent_busy`                                       | enviar                 | a run é a mesma e o aviso é o de ocupado                                 |
| Cancelar run ativa                   | `RUNNING`                                                | cancelar               | o `POST` do cancelamento, `Cancelada` e stream fechado                   |
| Run terminal não cancela             | `FINISHED`                                               | mostrar                | `Cancelar run` ausente e sem `POST`                                      |
| Já não pode cancelar                 | `409` `run_not_cancellable`                              | cancelar               | o aviso e sem outro cancelamento                                         |
| Continuação espera e consegue        | `429` com `Retry-After` `2`, depois `200`                | enviar                 | espera 2 segundos e acompanha a run nova                                 |
| Cancelamento sem header              | `429` sem os dois headers                                | cancelar               | sem espera, sem segundo `POST` e aviso de limite                         |
| Abrir na web                         | `url` do agente                                          | pedir a web            | expõe a URL e não há outro pedido                                        |
| Volta para a lista                   | lista guardada                                           | voltar                 | a mesma lista e sem `GET /v1/agents`                                     |
| Sem chave                            | cofre vazio                                              | abrir                  | tela da chave e sem consulta                                             |
| Abertura falha                       | `GET` do agente `500`                                    | abrir                  | sem stream e aviso de falha                                              |
| Carregando                           | agente ainda não chegou                                  | mostrar                | título `Agente` e dois blocos                                            |
| Falha com o campo                    | `Falhou` sem texto                                       | mostrar                | a frase de erro, o campo e `Enviar continuação`                          |
| Cancelada sem texto                  | `CANCELLED` sem texto                                    | mostrar                | a frase de cancelada e o botão `Enviar`                                  |
| Evento partido                       | `data:` cortado no meio                                  | completar o pedaço     | o texto `health` e nenhum evento na junção                               |
| Log do stream                        | status `200` e chave `crsr_segredo`                      | registrar              | método, caminho e status, sem segredo, sem `Authorization` e sem `data:` |
| Fonte da run                         | fonte `domain/Run.kt`                                    | ler imports            | sem `android`, `okhttp3`, `java.net` e `javax.crypto`                    |
| Botão abre o formulário              | lista pronta                                             | tocar em `Novo agente` | formulário, sem `POST` e sem `GET` do agente                             |
| Linha abre a run                     | linha `bc-1`                                             | tocar                  | tela da run e `GET /v1/agents/bc-1`                                      |
| Sucesso abre a run                   | `POST` `201` com `agent.id` `bc-1`                       | criar                  | tela da run, `GET` desse id, sem a frase nem o aviso do estado criado    |
| Volta do formulário                  | formulário aberto                                        | voltar                 | a mesma lista e sem outro pedido                                         |

## 5. Riscos

- A linha da ferramenta usa `name` e a etiqueta, não o verbo do mockup. A spec já diz isso.
- O telefone de falha ganha o campo `Continuação`. Sem ele o prompt não existe.
- `Session.Created` e `CreatedScreen` saem juntos. O teste `createdRunShowsPreparing` muda de expectativa.
- O stream fica numa chamada OkHttp por leitura, fechada ao sair. Não entra biblioteca de SSE.

## 6. TBD

- nenhum
