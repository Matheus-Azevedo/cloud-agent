# Code spec — `telas-espacos`

Rastreio: tasks 2.1 a 5.3. Caminhos relativos a `app/src/main/kotlin/dev/remoteagent/`, lidos em 30/12/2026 no commit `fd5a240`.

## 1. Código atual (lido)

- `domain/Folder.kt` — `Folder(name, path)` e `FolderCommand`
- `domain/Conversation.kt` — `Conversation(agentId, runId, folder, status)` e `ConversationLine(kind, text, name, state)`
- `application/Session.kt` — `Folders(form)` e `Conversation(form)`
- `application/MachineStore.kt` — `MachinePath`, `MachineTarget(address, secret, path)` e a porta `load`, `save`, `clear`
- `application/FoldersCatalog.kt` — porta HTTP e os resultados `FolderRead`, `LocalRunOutcome`, `LocalCancel`, `LocalModels`, `Transcript`
- `application/FoldersForm.kt`, `application/OpenFolders.kt` — estado e casos de uso de Diretório local, com as constantes de aviso e o modelo
- `application/ConversationForm.kt`, `application/OpenConversation.kt` — estado e casos de uso da Conversa; o form guarda `FoldersForm` para o `Voltar`
- `application/AnswerText.kt` — texto da resposta e `toolStateLabel`
- `data/credencial/FileMachineStore.kt` — grava `StoredMachine{address, secret, path}` cifrado em `machine.bin`
- `data/api/FoldersClient.kt` — OkHttp, prazo de 10 s para conectar e 20 s no total
- `data/api/FoldersResponse.kt` — monta pedidos e lê respostas. Todo status diferente de 200 em `/pastas` vira `Unreachable`, inclusive `401`. `409` em `POST /runs` vira `NoPlatformKey` e em `POST /runs/{agentId}` vira `Busy`
- `ui/MainActivity.kt` — monta tudo, uma `thread` por pedido, releitura a cada 2 s com `watchToken`
- `ui/FoldersScreen.kt`, `ui/ConversationScreen.kt`, `ui/Chrome.kt`, `ui/Selectors.kt` — telas e peças. `ToolStrip` junta ferramentas pelo nome

No `../workspace-agent`, só leitura: `guide.py` (`_folders`, `_conversations`, `_create`), `runs.py` (`send` com `own_model`), `extension_runs.py` (`READ_ONLY`, prefixo `ext-`).

## 2. ANTES / DEPOIS

**ANTES (`MachineStore.kt`, `FileMachineStore.kt`):** um endereço por máquina.
**DEPOIS:** `Machine(secret, addresses, active)` em `domain/Machine.kt`, junto com `MachinePath`. `save(machine)` no lugar dos três argumentos. O formato antigo é lido e convertido em memória. O arquivo só muda na próxima gravação.

**ANTES (`FoldersResponse.kt`):** `401` é igual a processo fora do ar, e só `name` e `path` são lidos.
**DEPOIS:** `FolderRead.Refused` para `401`. Campos opcionais de espaço e conversa. Data inválida vira ausência de data. `409` com o corpo `READ_ONLY` do `workspace-agent` vira `LocalRunOutcome.ReadOnly`; outro corpo segue como hoje.

**ANTES (`FoldersClient.kt`):** um prazo só.
**DEPOIS:** `probe(address, secret)` com prazo total de 3 s, para o teste de caminho.

**ANTES (`Session.kt`):** duas telas.
**DEPOIS:** `Connect`, `Spaces`, `Space` e `Conversation`. As três últimas guardam `machineSheet`. `Space` guarda o `SpacesForm`, e `Conversation` guarda o `SpaceForm`, para o `Voltar` não pedir de novo.

**ANTES (`ConversationForm.kt`):** título é a pasta, e `running` aparece como `Em andamento`.
**DEPOIS:** título da conversa, subtítulo com espaço e conta, `Rodando`, `readOnly` pelo prefixo `ext-`, modelo só com `agentId` nulo, e itens da tela já agrupados.

**ANTES (`ConversationScreen.kt`):** `ToolStrip` funde ferramentas de mesmo nome.
**DEPOIS:** `▸ N ferramentas`, com início e fim da mesma ferramenta contados uma vez.

## 3. Arquivos impactados

| Path                                                                              | Alteração                                                             |
| --------------------------------------------------------------------------------- | --------------------------------------------------------------------- |
| `domain/Machine.kt`                                                               | criar — `MachinePath` e `Machine`                                     |
| `domain/Folder.kt`, `domain/Conversation.kt`                                      | editar — campos opcionais                                             |
| `domain/ConversationGroups.kt`                                                    | criar — filtro, ordem e grupos por dia, com data e fuso por parâmetro |
| `application/MachineStore.kt`                                                     | editar — `save(machine)`                                              |
| `application/ConnectForm.kt`, `application/MachineSheet.kt`                       | criar — estado de Conectar e da folha                                 |
| `application/OpenMachine.kt`                                                      | criar — conectar, testar, trocar, editar, esquecer e caminho caiu     |
| `application/SpacesForm.kt`, `application/SpaceForm.kt`                           | criar — estado de Espaços e Espaço                                    |
| `application/OpenSpaces.kt`                                                       | criar — abrir, recarregar, entrar no espaço e nova conversa           |
| `application/ModelSheet.kt`                                                       | criar — o que `FoldersForm` faz hoje com o modelo                     |
| `application/ToolGroups.kt`                                                       | criar — agrupamento das ferramentas                                   |
| `application/Session.kt`, `ConversationForm.kt`, `OpenConversation.kt`            | editar — telas novas, barra, modelo e só leitura                      |
| `application/FoldersCatalog.kt`                                                   | editar — `Refused`, `ReadOnly` e `probe`                              |
| `data/api/FoldersClient.kt`, `data/api/FoldersResponse.kt`                        | editar — idem                                                         |
| `data/credencial/FileMachineStore.kt`                                             | editar — formato novo e conversão                                     |
| `ui/ConnectScreen.kt`, `ui/SpacesScreen.kt`, `ui/SpaceScreen.kt`                  | criar — telas                                                         |
| `ui/MachineSheet.kt`, `ui/ModelSheet.kt`                                          | criar — folhas                                                        |
| `ui/ConversationScreen.kt`, `ui/Chrome.kt`, `ui/MainActivity.kt`                  | editar — barra com chip, folhas e montagem                            |
| `ui/FoldersScreen.kt`, `application/FoldersForm.kt`, `application/OpenFolders.kt` | apagar — só na tarefa 5.1                                             |

## 4. Testes

| Task | Setup                                         | Ação                 | Esperado                                                        |
| ---- | --------------------------------------------- | -------------------- | --------------------------------------------------------------- |
| 2.1  | JSON antigo pelo cabo                         | `load`               | `Cabo` em uso, mesmo segredo, outros sem endereço               |
| 2.1  | máquina com dois endereços                    | `save` e `load`      | igual; bytes do arquivo sem o segredo                           |
| 2.2  | Cabo responde, Wi-Fi não                      | abrir a folha        | `Cabo` `No ar`, `Wi-Fi` `Em uso`                                |
| 2.3  | sem máquina                                   | abrir o app          | Conectar, nenhum pedido                                         |
| 2.3  | `200` e depois `401`                          | `Conectar`           | grava e abre Espaços; `Segredo recusado.` sem gravar            |
| 2.4  | Wi-Fi em uso                                  | tocar em Cabo        | troca gravada, mesmo segredo, recarrega                         |
| 2.4  | Túnel sem endereço                            | `Salvar e usar`      | endereço gravado sem pedir o segredo                            |
| 2.4  | máquina gravada                               | `Esquecer`           | arquivo apagado, Conectar                                       |
| 2.5  | Wi-Fi cai, Túnel responde                     | carregar             | pergunta; caminho gravado continua Wi-Fi                        |
| 2.5  | nenhum responde                               | carregar             | `Tentar de novo` e `Trocar de caminho`                          |
| 3.1  | JSON com e sem os campos, e data inválida     | ler                  | campos lidos; ausentes viram nulos                              |
| 3.2  | dois espaços, duas conversas, uma rodando     | carregar             | contagem e `Rodando` no cartão certo; sem `Voltar`              |
| 3.2  | `folders` vazio                               | carregar             | `Nenhum espaço ainda.` sem `Tentar de novo`                     |
| 3.3  | conversas de hoje, ontem e antes              | agrupar com dia fixo | grupos e hora do cenário; rodando primeiro                      |
| 3.3  | sem data                                      | agrupar              | ordem recebida, sem grupos                                      |
| 3.3  | Espaço aberto                                 | `Voltar`             | mesma lista, nenhum pedido                                      |
| 3.4  | um diretório; dois diretórios                 | `Nova conversa`      | conversa vazia sem `POST`; folha `Onde começar`                 |
| 4.1  | com título; sem título                        | abrir                | título e `espaço · conta`; primeiro prompt                      |
| 4.2  | doze ferramentas; início, `thinking` e fim    | agrupar              | `▸ 12 ferramentas`; par contado uma vez                         |
| 4.3  | conversa nova; conversa aberta                | escolher `Opus`      | `POST /modelos` e chip `Opus`; sem chip                         |
| 4.4  | run `running`                                 | abrir e parar        | `Ao vivo`; `POST …/cancel`                                      |
| 4.5  | `ext-1`; `409` de só leitura; `409` sem chave | abrir; enviar        | sem caixa do prompt; aviso com o prompt mantido; aviso da chave |
| 5.1  | fontes em `domain/`                           | ler                  | nenhum import de Android, HTTP ou Keystore                      |

Aparelho: percurso da tarefa 5.2, só com a palavra `testar`.

## 5. Riscos

- Resposta de uma leitura antiga chega depois de trocar de tela ou de caminho → um número de pedido por carga; resposta velha é descartada.
- `java.time` com `minSdk` 26 → nativo a partir da API 26, sem desugaring.
- `POST /runs` com nome de diretório ainda dá `404` → a folha só abre com `dirs`, que o `workspace-agent` ainda não manda.
- O título cortado em telas estreitas → uma linha com reticências, como no mockup.
- A change `pergunta-na-conversa` (issue #12) mexe na mesma tela → continua parada até ser pedida.

## 6. TBD

- nenhum
