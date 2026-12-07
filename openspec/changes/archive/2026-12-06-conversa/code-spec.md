# Code spec — `conversa`

Rastreio: issue `08 — conversa` / tasks `1.1`–`4.1`. Desenho: `docs/design/pastas.html` e a seção Pastas de `docs/04-telas.md`.

## 1. Código atual (lido)

- `app/src/main/kotlin/dev/remoteagent/application/Session.kt` — sessões até `Folders`. Sem conversa.
- `app/src/main/kotlin/dev/remoteagent/application/FoldersForm.kt` — prompt e `Abrir run` na lista. Sem conversas.
- `app/src/main/kotlin/dev/remoteagent/application/FoldersCatalog.kt` — `list` e `open`. `Opened` não traz identificadores.
- `app/src/main/kotlin/dev/remoteagent/application/OpenFolders.kt` — `201` vira o aviso `Run aberta nesta pasta.`
- `app/src/main/kotlin/dev/remoteagent/data/api/FoldersResponse.kt` — `GET /pastas` e `POST /runs`. Sem lista nem continuação.
- `app/src/main/kotlin/dev/remoteagent/data/api/FoldersClient.kt` — OkHttp do processo, log por `httpLogLine`.
- `app/src/main/kotlin/dev/remoteagent/ui/FoldersScreen.kt` — pastas, prompt e `Abrir run`.
- `app/src/main/kotlin/dev/remoteagent/ui/MainActivity.kt` — liga Pastas e, no `201`, fica nessa lista.
- `app/src/test/kotlin/dev/remoteagent/domain/DomainSourcesTest.kt` — o domínio recusa `android`, `okhttp3` e `java.security`. `Folder.kt` também recusa `java.net` e `javax.crypto`.
- `docs/03-arquitetura-e-stack.md` — a frase para na change `pastas`.

## 2. ANTES / DEPOIS

**ANTES (`FoldersScreen.kt`):** o toque mostra o prompt na própria lista.
**DEPOIS:** o toque abre a conversa. A lista de conversas fica abaixo das pastas.

**ANTES (`OpenFolders.kt`):** `201` só grava o aviso.
**DEPOIS:** `Enviar` sem `agentId` abre a run e permanece na conversa, pedindo o `GET` da run. Com `agentId`, continua. `409` mostra `Já existe uma run.`

**ANTES (`MainActivity.kt`):** não repete leitura.
**DEPOIS:** enquanto a conversa está visível e o estado é `running`, repete o `GET` a cada 2 segundos. Sair incrementa o token e para.

## 3. Arquivos impactados

| Path                                                                  | Alteração                                               |
| --------------------------------------------------------------------- | ------------------------------------------------------- |
| `app/src/main/kotlin/dev/remoteagent/domain/Conversation.kt`          | criar — conversa e linha                                |
| `app/src/main/kotlin/dev/remoteagent/application/ConversationForm.kt` | criar — estados e `Processando.`                        |
| `app/src/main/kotlin/dev/remoteagent/application/OpenConversation.kt` | criar — abrir, ler, enviar e fechar                     |
| `app/src/main/kotlin/dev/remoteagent/application/FoldersCatalog.kt`   | editar — `Opened` com ids, lista, leitura e continuação |
| `app/src/main/kotlin/dev/remoteagent/application/FoldersForm.kt`      | editar — lista de conversas, sem prompt                 |
| `app/src/main/kotlin/dev/remoteagent/application/OpenFolders.kt`      | editar — `GET /conversas` depois das pastas             |
| `app/src/main/kotlin/dev/remoteagent/application/Session.kt`          | editar — `Session.Conversation`                         |
| `app/src/main/kotlin/dev/remoteagent/data/api/FoldersResponse.kt`     | editar — conversas, transcrição e continuação           |
| `app/src/main/kotlin/dev/remoteagent/data/api/FoldersClient.kt`       | editar — os três pedidos                                |
| `app/src/main/kotlin/dev/remoteagent/ui/ConversationScreen.kt`        | criar — tela da conversa                                |
| `app/src/main/kotlin/dev/remoteagent/ui/FoldersScreen.kt`             | editar — linhas abaixo das pastas                       |
| `app/src/main/kotlin/dev/remoteagent/ui/MainActivity.kt`              | editar — toques, envio e repetição                      |
| `app/src/test/kotlin/dev/remoteagent/application/ConversationTest.kt` | criar — lista, leitura e continuação                    |
| `app/src/test/kotlin/dev/remoteagent/application/FoldersTest.kt`      | editar — toque abre a conversa                          |
| `app/src/test/kotlin/dev/remoteagent/domain/DomainSourcesTest.kt`     | editar — `Conversation.kt`                              |
| `docs/design/pastas.html`                                             | editar — lista e tela da conversa                       |
| `docs/04-telas.md`                                                    | editar — seção Pastas                                   |
| `docs/03-arquitetura-e-stack.md`                                      | editar — frase da change                                |

## 4. Testes

| Task | Setup                       | Ação                       | Esperado                                    |
| ---- | --------------------------- | -------------------------- | ------------------------------------------- |
| 1.1  | fonte de `Conversation.kt`  | procurar imports proibidos | sem Android, HTTP, rede nem cifra           |
| 1.2  | pastas prontas              | ler conversas              | linhas com pasta e estado, ou lista vazia   |
| 1.3  | pasta escolhida             | tocar e enviar             | sem `POST` no toque; `201` fica na conversa |
| 1.4  | conversa listada            | abrir e sair               | lê o `GET`; fechar volta às pastas          |
| 1.5  | conversa com `agentId`      | enviar                     | `POST /runs/{agentId}`; `409` avisa         |
| 2.2  | pedido de conversa e de run | montar a linha de log      | método, caminho e status, sem segredo       |

## 5. Riscos

- O processo sem `GET /conversas` devolve lista vazia. O `POST /runs` e a leitura da run aberta continuam.
- A lista vive na memória do processo. Reiniciar esvazia.
- A leitura não é token a token. A tela repete o `GET` enquanto está visível.

## 6. TBD

- Nenhum.
