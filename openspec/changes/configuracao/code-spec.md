# Code spec — `configuracao`

Rastreio: issue `10 — configuracao` / tasks `1.1`–`3.3`. Desenho: `docs/design/novo.html`, `docs/design/agente.html` e a seção Repositório remoto de `docs/04-telas.md`.

## 1. Código atual (lido)

- `app/src/main/kotlin/dev/remoteagent/application/CreateForm.kt` — título `Repositório remoto`, frase da nuvem, rótulos `Repositório`, `Branch`, `O que fazer` e `Abrir pull request ao terminar`, interruptor ligado, seletor com `Padrão da conta`. Não há lista de conversas.
- `app/src/main/kotlin/dev/remoteagent/application/OpenCreate.kt` — `CreateAgent` no `201` devolve `Session.Run`.
- `app/src/main/kotlin/dev/remoteagent/application/CreateCatalog.kt` — `CreateOutcome.Created` já traz `agentId` e `name`. `CreateCommand.prompt` é o texto do objetivo.
- `app/src/main/kotlin/dev/remoteagent/data/api/CreateResponse.kt` — `createJson` grava `prompt.text`, `repos` e `autoCreatePR`. `model` só entra quando há id.
- `app/src/main/kotlin/dev/remoteagent/application/RunForm.kt` — campo `Continuação`. `opening` não guarda a tela de origem.
- `app/src/main/kotlin/dev/remoteagent/application/OpenRun.kt` — `close` volta para `Session.Agents`. `execute` manda `continuation` no follow.
- `app/src/main/kotlin/dev/remoteagent/data/api/RunResponse.kt` — `followJson` serializa só `prompt.text`.
- `app/src/main/kotlin/dev/remoteagent/ui/CreateScreen.kt` — desenha a configuração e o botão `Criar`. Não desenha conversas.
- `app/src/main/kotlin/dev/remoteagent/ui/MainActivity.kt` — `submitCreate` trata o sucesso como `Session.Run` e chama `loadRun`.
- `app/src/main/kotlin/dev/remoteagent/ui/FoldersScreen.kt` — o rótulo de seção é um `Text` de 14sp. A linha de conversa local não entra nesta change.
- `app/src/test/kotlin/dev/remoteagent/application/CreateAgentTest.kt` — `successOpensTheRun` espera `Session.Run`. `readyFormMatchesTheMockup` não afirma `Conversas`.
- `app/src/test/kotlin/dev/remoteagent/application/RunTest.kt` — `createSuccessOpensTheRunAndReadsIt` lê o agente no sucesso. `backRestoresTheList` volta para `Agentes`. `followUpOnFinishedRunOmitsDelivery` confere o texto e a ausência de `delivery`.
- `docs/design/novo.html` — o estado Criado abre o agente. A tela pronta não tem lista embaixo.
- `docs/04-telas.md` — Repositório remoto termina em criada, que abre o agente.
- `docs/02-requisitos.md` — RF-004 diz que o `POST` abre o agente criado.

## 2. ANTES / DEPOIS

**ANTES (`OpenCreate.kt`):** `201` abre `Session.Run`.
**DEPOIS:** `201` permanece em `Session.Create` e acrescenta `agentId` e `name` no fim da lista. Os campos preenchidos ficam.

**ANTES (`CreateScreen.kt`):** a configuração termina no botão.
**DEPOIS:** abaixo do botão, `Conversas`. Sem linha, `Nenhuma conversa ainda.` A linha mostra o nome e abre a run.

**ANTES (`RunForm` / `OpenRun.close`):** voltar restaura `Agentes`.
**DEPOIS:** a run aberta pela conversa guarda o formulário e voltar restaura esse formulário. A run aberta pela lista continua em `Agentes`.

**ANTES (`followJson`):** o corpo é `prompt.text`.
**DEPOIS:** continua sendo só `prompt.text`. Sem campo novo.

**ANTES (`novo.html`):** sucesso mostra a tela do agente.
**DEPOIS:** sucesso mostra a configuração e a conversa embaixo. O prompt escrito continua em `agente.html`.

## 3. Arquivos impactados

| Path                                                                 | Alteração                                                   |
| -------------------------------------------------------------------- | ----------------------------------------------------------- |
| `app/src/main/kotlin/dev/remoteagent/application/CreateForm.kt`      | editar — lista, rótulos e entrada na run                    |
| `app/src/main/kotlin/dev/remoteagent/application/OpenCreate.kt`      | editar — sucesso permanece na tela                          |
| `app/src/main/kotlin/dev/remoteagent/application/RunForm.kt`         | editar — formulário de volta                                |
| `app/src/main/kotlin/dev/remoteagent/application/OpenRun.kt`         | editar — voltar para a configuração quando ela foi a origem |
| `app/src/main/kotlin/dev/remoteagent/ui/CreateScreen.kt`             | editar — lista abaixo da configuração                       |
| `app/src/main/kotlin/dev/remoteagent/ui/MainActivity.kt`             | editar — sucesso não chama `loadRun`; o toque abre a run    |
| `app/src/test/kotlin/dev/remoteagent/application/CreateAgentTest.kt` | editar — lista, corpo e toque                               |
| `app/src/test/kotlin/dev/remoteagent/application/RunTest.kt`         | editar — sucesso, volta e corpo da continuação              |
| `docs/design/novo.html`                                              | editar — configuração, lista e sucesso                      |
| `docs/design/README.md`                                              | editar — o que a tela mostra                                |
| `docs/04-telas.md`                                                   | editar — seção Repositório remoto                           |
| `docs/02-requisitos.md`                                              | editar — RF-004                                             |

## 4. Testes

| Cenário                       | Setup                                         | Ação           | Esperado                                                                                           |
| ----------------------------- | --------------------------------------------- | -------------- | -------------------------------------------------------------------------------------------------- |
| Padrão da conta e branch      | URL, `main`, objetivo e interruptor ligado    | criar          | `prompt.text` com o objetivo, URL, `startingRef`, `autoCreatePR` true, sem `model` e sem o segredo |
| Modelo sem parâmetros         | id `composer-2` sem parâmetros                | criar          | `model.id` `composer-2` e sem `params`                                                             |
| Modelo com parâmetros         | `Esforço` padrão `Alto`, trocado para `Baixo` | criar          | seletor fechado, `model.params` com `reasoning` `low`                                              |
| Fast como interruptor         | `fast` padrão `true`, desligado               | criar          | `model.params` com `fast` `false`                                                                  |
| Branch em branco              | branch só com espaços                         | criar          | sem `startingRef`                                                                                  |
| Modelo escolhido              | id `composer-2`                               | criar          | `model.id` `composer-2`                                                                            |
| Interruptor desligado         | interruptor off                               | criar          | `autoCreatePR` false                                                                               |
| Sucesso lista a conversa      | `201` com `bc-1`                              | criar          | continua em `Repositório remoto`, mostra o nome, sem `GET` e sem as frases do estado criado        |
| Limite com uma nova tentativa | `429` com `Retry-After` `2` e depois `201`    | criar          | espera 2 segundos, segundo `POST`, continua na tela com a conversa na lista                        |
| Segunda conversa              | segundo `201` com `bc-2`                      | criar de novo  | os dois nomes, nessa ordem                                                                         |
| Formulário pronto             | repositórios e modelos prontos                | abrir          | rótulos atuais, `Conversas` e `Nenhuma conversa ainda.`                                            |
| Toque abre a run              | conversa `bc-1` na lista                      | tocar          | run `bc-1` e `GET /v1/agents/bc-1`, sem outro `POST`                                               |
| Enviar em run concluída       | run `FINISHED`                                | enviar o texto | só `prompt.text`, sem outro campo, acompanha a run nova                                            |
| Campo vazio                   | run `FINISHED` e campo em branco              | enviar         | sem `POST` e `Enviar` desabilitado                                                                 |
| Run ativa não envia           | run `RUNNING` com texto                       | enviar         | sem `POST` e `Enviar` desabilitado                                                                 |
| Agente ocupado                | `409` `agent_busy`                            | enviar         | a mesma run e o aviso atual                                                                        |
| Abrir na web                  | `agent.url` preenchida                        | abrir          | expõe a URL e não pede de novo                                                                     |
| Volta para a lista            | run aberta pela linha de `Agentes`            | voltar         | a mesma lista, sem outro pedido                                                                    |
| Volta para a configuração     | run aberta pela conversa                      | voltar         | a mesma configuração e a conversa, sem `GET /v1/agents`                                            |

## 5. Riscos

- O `201` deixa de abrir a run → os testes `successOpensTheRun` e `createSuccessOpensTheRunAndReadsIt` passam a afirmar a lista e o `GET` só no toque.
- Sair para `Agentes` cria o formulário de novo → a lista de baixo começa vazia. Não há persistência nesta change.

## 6. TBD

- Nenhum.
