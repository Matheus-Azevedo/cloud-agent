# Code spec — `pergunta-na-conversa`

Rastreio: tasks 2.1 a 4.1. Caminhos relativos a `app/src/main/kotlin/dev/remoteagent/`, lidos em 30/12/2026 no commit `4ba0979`. As rotas foram lidas no código do `../workspace-agent` (`runs.py`, `http.py`, `guide.py`).

## 1. Código atual (lido)

- `application/OpenConversation.kt` — `read` pede a run e `received` aplica a leitura ao que está na tela
- `application/ConversationForm.kt` — estado da Conversa; `application/ConversationItems.kt` ignora a linha `question`
- `application/FoldersCatalog.kt`, `data/api/FoldersClient.kt`, `data/api/FoldersResponse.kt` — porta HTTP, pedidos e respostas
- `ui/MainActivity.kt` — releitura a cada 2 s com `watch`; `ui/ConversationScreen.kt`, `ui/Selectors.kt` — tela e linha de escolha

## 2. ANTES / DEPOIS

**ANTES (`OpenConversation.read`):** só `GET /runs/{a}/{r}`.
**DEPOIS:** com a run `running`, pede também a pergunta. `404` desliga o pedido nessa conversa.

**ANTES (`ConversationItems.kt`):** a linha `question` some.
**DEPOIS:** vira uma linha com a pergunta e, se a resposta foi dada nesta visita, a resposta.

**ANTES (`ModelRow`):** só bolinha.
**DEPOIS:** caixa quadrada com `square`, e o estado marcado chega ao leitor de tela.

## 3. Arquivos impactados

| Path                                                                                           | Alteração                           |
| ---------------------------------------------------------------------------------------------- | ----------------------------------- |
| `domain/Question.kt`, `application/QuestionForm.kt`, `ui/QuestionCard.kt`                      | criar — pergunta, marcação e cartão |
| `application/OpenConversation.kt`, `ConversationForm.kt`, `ConversationItems.kt`, `Notices.kt` | editar — leitura, resposta e avisos |
| `application/FoldersCatalog.kt`, `data/api/FoldersClient.kt`, `data/api/FoldersResponse.kt`    | editar — as duas rotas              |
| `ui/MainActivity.kt`, `ui/ConversationScreen.kt`, `ui/Selectors.kt`                            | editar — ligar o cartão             |

## 4. Testes

Em `QuestionTest`, salvo indicação.

| Cenário                     | Teste                                                                      |
| --------------------------- | -------------------------------------------------------------------------- |
| Pergunta pendente           | `pendingQuestionShowsTheCard`, `QuestionResponseTest.questionIsRead`       |
| Sem pergunta                | `withoutQuestionThereIsNoCard`                                             |
| Computador sem a rota       | `computerWithoutTheRouteIsAskedOnce`                                       |
| Conversa do Claude          | `claudeConversationDoesNotAsk`                                             |
| Uma opção só                | `singleChoiceKeepsOneOptionAndDoesNotSend`                                 |
| Duas perguntas              | `continueWaitsForEveryQuestion`                                            |
| Releitura mantém a marcação | `readingTheSameQuestionKeepsTheMarks`                                      |
| A pessoa escolhe            | `answerIsSentAndStaysOnScreen`, `QuestionResponseTest.answerAndSkipBodies` |
| Várias opções               | `severalOptionsGoInListOrder`                                              |
| Pular                       | `skipSendsWithoutAnyMark`                                                  |
| Editor respondeu antes      | `lateAnswerClosesTheCard`                                                  |
| Computador não responde     | `refusedOrLostAnswerKeepsTheMarks`                                         |
| Cartão respondido no editor | `questionAnsweredInTheEditorLeavesWithoutNotice`                           |
| Linha de log                | `QuestionResponseTest.questionLogHidesTheSecretAndTheTexts`                |
| Fonte da pergunta           | `DomainSourcesTest.domainSourcesDoNotImportAndroidHttpOrKeystore`          |
