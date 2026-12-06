# Code spec — `novo`

Rastreio: RF-004, RF-008, RNF-003 / tasks `1.1` a `4.1`

## 1. Código atual (lido)

- `app/src/main/kotlin/dev/remoteagent/application/Session.kt` — a sessão é Chave, Agentes ou Configurações.
- `app/src/main/kotlin/dev/remoteagent/application/AgentsForm.kt` — frases da lista. `opensCreate` é falso.
- `app/src/main/kotlin/dev/remoteagent/application/AgentListActions.kt` — `create` e `open` devolvem a mesma lista.
- `app/src/main/kotlin/dev/remoteagent/application/ListAgents.kt` — pede a página ao catálogo e não cria agente.
- `app/src/main/kotlin/dev/remoteagent/application/CredentialVault.kt` — `readSecret` entrega o segredo ao caso de uso.
- `app/src/main/kotlin/dev/remoteagent/application/DeleteKey.kt` — apagar volta para a chave e não limpa outra memória.
- `app/src/main/kotlin/dev/remoteagent/domain/Agent.kt` — agente da lista, `Em curso` e `Parado`. Sem run.
- `app/src/main/kotlin/dev/remoteagent/data/api/AgentsClient.kt` — só `GET /v1/agents`.
- `app/src/main/kotlin/dev/remoteagent/data/api/AgentsResponse.kt` — URL, corpo da página e log pelo `httpLogLine`.
- `app/src/main/kotlin/dev/remoteagent/data/api/HttpLog.kt` — a linha é método, caminho e status.
- `app/src/main/kotlin/dev/remoteagent/ui/MainActivity.kt` — o toque em `Novo agente` chama `listActions.create` e fica na lista. O conteúdo já recua a barra de status.
- `app/src/main/kotlin/dev/remoteagent/ui/AgentsScreen.kt` — botão `Novo agente` chama `onCreate`.
- `app/src/main/kotlin/dev/remoteagent/ui/Chrome.kt` — barra com Voltar ou Configurações, aviso no rodapé e botão primário. Sem ícone de abrir na web.
- `app/src/main/kotlin/dev/remoteagent/ui/Theme.kt` — cores já usadas, inclusive `Curso` para o aviso de espera.
- `app/src/test/kotlin/dev/remoteagent/domain/DomainSourcesTest.kt` — o diretório de domínio não importa Android, HTTP nem Keystore.
- `docs/design/novo.html` — formulário, carregamento, lista vazia, criando, validação, limite, plano e criado.
- `docs/design/base.css` — campo, rádio, interruptor, botão em progresso e aviso de erro ou espera.
- `docs/04-telas.md` — estados da seção Novo agente.
- `docs/03-arquitetura-e-stack.md` — a frase do código cita a lista e ainda não cita o `POST`.

## 2. ANTES / DEPOIS

**ANTES (`AgentListActions.kt`):** `create` devolve a lista.
**DEPOIS:** `create` guarda a lista e abre o formulário. `open` continua na lista.

**ANTES (`Session.kt`):** sem formulário nem agente criado.
**DEPOIS:** a sessão também tem Novo agente e o estado criado.

**ANTES (`Chrome.kt`):** a barra não abre a URL do agente.
**DEPOIS:** a barra do criado ganha o ícone `Abrir na web`.

**ANTES (`docs/03-arquitetura-e-stack.md`):** a frase para em `GET /v1/agents`.
**DEPOIS:** a frase cita `POST /v1/agents`.

## 3. Arquivos impactados

| Path                                                                  | Alteração                                        |
| --------------------------------------------------------------------- | ------------------------------------------------ |
| `app/src/main/kotlin/dev/remoteagent/domain/Create.kt`                | criar — pedido, repositório e agente criado      |
| `app/src/main/kotlin/dev/remoteagent/application/CreateForm.kt`       | criar — frases e fases do formulário e do criado |
| `app/src/main/kotlin/dev/remoteagent/application/CreateCatalog.kt`    | criar — portas de repositório, modelo e criação  |
| `app/src/main/kotlin/dev/remoteagent/application/RepositoryMemory.kt` | criar — lista de repositórios da sessão          |
| `app/src/main/kotlin/dev/remoteagent/application/OpenCreate.kt`       | criar — abrir o formulário e ler listas          |
| `app/src/main/kotlin/dev/remoteagent/application/CreateAgent.kt`      | criar — validar, postar e esperar `429`          |
| `app/src/main/kotlin/dev/remoteagent/application/Session.kt`          | editar — Novo agente e criado                    |
| `app/src/main/kotlin/dev/remoteagent/application/AgentListActions.kt` | editar — o botão abre o formulário               |
| `app/src/main/kotlin/dev/remoteagent/application/DeleteKey.kt`        | editar — apagar limpa a memória dos repositórios |
| `app/src/main/kotlin/dev/remoteagent/data/api/CreateResponse.kt`      | criar — corpos e o `POST`                        |
| `app/src/main/kotlin/dev/remoteagent/data/api/CreateClient.kt`        | criar — os três pedidos                          |
| `app/src/main/kotlin/dev/remoteagent/ui/CreateScreen.kt`              | criar — a tela do mockup                         |
| `app/src/main/kotlin/dev/remoteagent/ui/MainActivity.kt`              | editar — ligar o formulário, Voltar e a URL      |
| `app/src/main/kotlin/dev/remoteagent/ui/Chrome.kt`                    | editar — ícone de abrir na web                   |
| `app/src/test/kotlin/dev/remoteagent/application/CreateAgentTest.kt`  | criar — cenários do formulário e do `POST`       |
| `app/src/test/kotlin/dev/remoteagent/data/api/CreateResponseTest.kt`  | criar — corpos e log                             |
| `docs/03-arquitetura-e-stack.md`                                      | editar — a criação passa a existir               |

## 4. Testes

| Task | Setup                                                                                             | Ação                                | Esperado                                                                                                                                                        |
| ---- | ------------------------------------------------------------------------------------------------- | ----------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 1.1  | fonte novo em `domain/`                                                                           | ler imports                         | sem `android`, `okhttp3` e `java.security`                                                                                                                      |
| 1.2  | catálogo com dois GitHub; segunda abertura; vazio; falha; modelos                                 | abrir o formulário                  | rótulos sem esquema; sem segundo `GET` de repositórios; ajuda de vazio; só `Padrão da conta` se modelos falharem                                                |
| 1.3  | URL, branch, prompt e modelo                                                                      | criar                               | corpo sem `model` no padrão; sem `startingRef` em branco; `model.id` `composer-2`; `autoCreatePR` false; URL `loja-api` sem `POST`; prompt em branco sem `POST` |
| 1.4  | `POST` pendente, `400`, `403 plan_required`, `429` com `Retry-After` 2 e depois `201`, dois `429` | criar                               | campos desabilitados; avisos do mockup; uma espera e um segundo `POST`; sem terceiro                                                                            |
| 1.5  | `201` com run `CREATING`; cofre vazio; lista guardada                                             | criar, abrir na web e voltar        | nome, `Preparando`, `loja-api`, aviso `Agente criado.`, sem stream; chave com o aviso de entrar; lista igual e sem outro `GET /v1/agents`                       |
| 1.6  | lista pronta                                                                                      | tocar em `Novo agente` e numa linha | formulário sem `POST`; linha permanece na lista                                                                                                                 |
| 2.1  | JSON de criação                                                                                   | ler o corpo                         | nome, URL e `CREATING`                                                                                                                                          |
| 2.2  | segredo de teste                                                                                  | montar e registrar o `POST`         | caminho `/v1/agents`, sem segredo e sem `Authorization`                                                                                                         |
| 3.1  | repositórios e modelos já lidos                                                                   | ler o formulário pronto             | título, frase, rótulos, ajudas, `Criar` e interruptor ligado                                                                                                    |

## 5. Riscos

- O estado criado não lê a run → a frase é a do mockup e o stream fica na change seguinte.
- `429` sem os dois headers não espera → o aviso de limite aparece sem atraso inventado.
- A lista de repositórios pode demorar → a URL manual não espera esse pedido.

## 6. TBD

- nenhum
