# Code spec — `nomes`

Rastreio: issue `09 — nomes` / tasks `1.1`–`2.1`. Desenho: `docs/design/agentes.html`, `docs/design/novo.html`, `docs/design/pastas.html` e as seções Agentes, Novo agente e Pastas de `docs/04-telas.md`.

## 1. Código atual (lido)

- `app/src/main/kotlin/dev/remoteagent/application/AgentsForm.kt` — título `Agentes`, botão `Novo agente` e botão `Esta máquina` na lista pronta ou vazia.
- `app/src/main/kotlin/dev/remoteagent/application/CreateForm.kt` — título `Novo agente` e a frase de que a run acontece na nuvem.
- `app/src/main/kotlin/dev/remoteagent/application/FoldersForm.kt` — título `Esta máquina`, rótulo `Pastas`, frases de pasta, `Usar esta máquina` e `O processo desta máquina não respondeu.`
- `app/src/main/kotlin/dev/remoteagent/application/AgentListActions.kt` — `create` abre o formulário e `machine` abre a tela local, sem pedido.
- `app/src/main/kotlin/dev/remoteagent/application/OpenFolders.kt` — `201` de `open` grava `Run aberta nesta pasta.`; `404` grava `Essa pasta não está na lista.`
- `app/src/main/kotlin/dev/remoteagent/application/OpenConversation.kt` — o `404` da conversa usa `FoldersForm.MISSING`. O `201` fica na conversa e não usa esse aviso.
- `app/src/main/kotlin/dev/remoteagent/ui/AgentsScreen.kt` — desenha `createLabel` e, em seguida, `machineLabel`.
- `app/src/main/kotlin/dev/remoteagent/ui/CreateScreen.kt` — a barra usa `form.title` e a frase usa `form.phrase`.
- `app/src/main/kotlin/dev/remoteagent/ui/FoldersScreen.kt` — a barra usa `form.title`, a frase usa `form.phrase` e o rótulo usa `foldersLabel`.
- `app/src/main/kotlin/dev/remoteagent/data/api/FoldersResponse.kt` — `GET` no caminho `pastas` e `POST` no caminho `runs`, com o campo `folder`.
- `app/src/test/kotlin/dev/remoteagent/application/ListAgentsTest.kt` — a lista vazia não afirma o texto do botão; a abertura afirma o título `Novo agente`.
- `app/src/test/kotlin/dev/remoteagent/application/CreateAgentTest.kt` — o formulário pronto afirma título, frase da nuvem e `Criar`.
- `app/src/test/kotlin/dev/remoteagent/application/FoldersTest.kt` — afirma `Esta máquina` no título e no botão da lista. O `404` compara com a constante.
- `app/src/test/kotlin/dev/remoteagent/application/ConversationTest.kt` — afirma o rótulo `Pastas` e o rótulo `Conversas`.
- `docs/design/agentes.html` — o telefone mostra `Novo agente` e não mostra o botão da máquina.
- `docs/design/novo.html` — o título do telefone é `Novo agente` e a frase da nuvem já está escrita.
- `docs/design/pastas.html` — o título do telefone é `Esta máquina` e a lista usa `Pastas`.
- `docs/04-telas.md` — as seções se chamam Novo agente e Pastas.

## 2. ANTES / DEPOIS

**ANTES (`AgentsForm.kt`):** `Novo agente` e `Esta máquina`.
**DEPOIS:** `Repositório remoto` e `Diretório local`. O título continua `Agentes`.

**ANTES (`CreateForm.kt`):** título `Novo agente`.
**DEPOIS:** título `Repositório remoto`. A frase da nuvem fica.

**ANTES (`FoldersForm.kt`):** título, frase, rótulo, vazio, aviso de run e recusa `404` falam em pasta ou em esta máquina.
**DEPOIS:** título `Diretório local`, frase dos diretórios cadastrados, rótulo `Diretórios`, `Nenhum diretório ainda.`, `Run aberta neste diretório.` e `Esse diretório não está na lista.` `Usar esta máquina`, `Conversas` e o aviso de processo sem resposta ficam.

**ANTES (`FoldersResponse.kt`):** caminho `pastas`, caminho `runs` e campo `folder`.
**DEPOIS:** os três ficam.

**ANTES (`agentes.html`):** um botão `Novo agente`.
**DEPOIS:** `Repositório remoto` e, abaixo, `Diretório local`, na lista pronta e na vazia.

## 3. Arquivos impactados

| Path                                                                  | Alteração                                    |
| --------------------------------------------------------------------- | -------------------------------------------- |
| `app/src/main/kotlin/dev/remoteagent/application/AgentsForm.kt`       | editar — dois rótulos                        |
| `app/src/main/kotlin/dev/remoteagent/application/CreateForm.kt`       | editar — título                              |
| `app/src/main/kotlin/dev/remoteagent/application/FoldersForm.kt`      | editar — título, frase, rótulo e três avisos |
| `app/src/test/kotlin/dev/remoteagent/application/ListAgentsTest.kt`   | editar — botões e título                     |
| `app/src/test/kotlin/dev/remoteagent/application/CreateAgentTest.kt`  | editar — título                              |
| `app/src/test/kotlin/dev/remoteagent/application/FoldersTest.kt`      | editar — título, botão e textos              |
| `app/src/test/kotlin/dev/remoteagent/application/ConversationTest.kt` | editar — rótulo `Diretórios`                 |
| `docs/design/agentes.html`                                            | editar — os dois botões                      |
| `docs/design/novo.html`                                               | editar — título                              |
| `docs/design/pastas.html`                                             | editar — título, frase, rótulo e vazio       |
| `docs/design/index.html`                                              | editar — nomes no índice                     |
| `docs/design/README.md`                                               | editar — nomes das telas                     |
| `docs/design/chave.html`                                              | editar — nomes na navegação                  |
| `docs/design/agente.html`                                             | editar — nomes na navegação                  |
| `docs/design/ajustes.html`                                            | editar — nome na navegação                   |
| `docs/04-telas.md`                                                    | editar — seções e frases                     |

## 4. Testes

| Cenário                  | Setup                          | Ação           | Esperado                                                       |
| ------------------------ | ------------------------------ | -------------- | -------------------------------------------------------------- |
| Conta sem agente         | página vazia                   | listar         | frase atual, botão `Repositório remoto`, sem `Mostrar mais`    |
| Botão abre o formulário  | lista pronta                   | tocar no botão | título `Repositório remoto`, sem pedido novo                   |
| Linha abre a run         | lista com `bc-1`               | tocar na linha | tela da run e o id `bc-1`                                      |
| Botão abre esta máquina  | lista pronta                   | tocar no outro | título `Diretório local`, sem pedido de nuvem                  |
| Volta do formulário      | formulário aberto              | voltar         | a mesma lista, sem outro pedido                                |
| Formulário pronto        | repositórios e modelos prontos | abrir          | título novo e a frase da nuvem                                 |
| Duas pastas              | `GET /pastas` com duas         | listar         | título, frase dos diretórios e os dois caminhos                |
| Processo no ar sem pasta | `folders` vazio                | listar         | `Nenhum diretório ainda.` e sem `Tentar de novo`               |
| Run aberta               | conversa sem `agentId`         | enviar         | corpo com `folder`, continua na conversa, sem `api.cursor.com` |
| Sem chave no processo    | `POST /runs` `409`             | enviar         | `Sem chave gravada, uma run local não começa.`                 |
| Pasta ausente            | `POST /runs` `404`             | enviar         | `Esse diretório não está na lista.`                            |
| Run que não começou      | `POST /runs` `502`             | enviar         | `A run não começou.`                                           |
| Volta da tela            | tela local aberta              | voltar         | a mesma lista de agentes                                       |
| Duas conversas           | `GET /conversas` com duas      | listar         | rótulos `Diretórios` e `Conversas`                             |
| Nenhuma conversa         | `conversations` vazio          | listar         | `Conversas` e `Nenhuma conversa ainda.`                        |

## 5. Riscos

- O mockup de agentes não desenha o botão que o app já mostra. O desenho passa a mostrá-lo com o nome novo, na mesma ordem da tela.
- A constante `OPENED` continua no `open` antigo da lista. O texto muda mesmo que a conversa atual não o exiba.

## 6. TBD

- Nenhum.
