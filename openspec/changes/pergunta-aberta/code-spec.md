# Code spec — `pergunta-aberta`

Rastreio: tasks 2.1 a 2.4. Caminhos relativos a `app/src/main/kotlin/dev/remoteagent/`, lidos em 02/01/2027 no commit `99002a3`.

## 1. Código atual (lido)

- `domain/Question.kt` — pergunta, com `options` como lista de textos
- `application/QuestionForm.kt` — opções marcadas, `canAnswer` e `answers`
- `application/ConversationForm.kt` — `pick`, parado durante o envio; `application/OpenConversation.kt` — a releitura com o mesmo `id` mantém o formulário
- `data/api/FoldersResponse.kt` — leitura da pergunta, que ignora campo desconhecido
- `ui/QuestionCard.kt`, `ui/Selectors.kt`, `ui/ConversationScreen.kt`, `ui/MainActivity.kt` — cartão, linha de escolha e ligação

## 2. ANTES / DEPOIS

**ANTES (`QuestionForm`):** só opção marcada conta como resposta.
**DEPOIS:** sem opções, conta o texto de `written`, sem espaço nas pontas.

**ANTES (`QuestionItemBody`):** `prompt`, `options` e `multiple`.
**DEPOIS:** lê `details`; tamanho diferente de `options` descarta a lista.

**ANTES (`ModelRow`):** nome e `detail`.
**DEPOIS:** aceita também `tag` ao lado do nome e `note` abaixo. Quem não passa os dois fica igual.

## 3. Arquivos impactados

| Path                                                                                | Alteração                         |
| ----------------------------------------------------------------------------------- | --------------------------------- |
| `domain/Question.kt`                                                                | editar — `OptionDetail` e `open`  |
| `application/QuestionForm.kt`, `application/ConversationForm.kt`                    | editar — `written` e `write`      |
| `data/api/FoldersResponse.kt`                                                       | editar — `details`                |
| `ui/QuestionCard.kt`, `ui/Selectors.kt`, `ui/ConversationScreen.kt`, `MainActivity` | editar — campo, descrição e marca |

`OpenConversation.kt` não muda: já mantém o formulário da mesma pergunta.

## 4. Testes

Em `QuestionTest`, salvo indicação.

| Cenário                  | Teste                                                                                                |
| ------------------------ | ---------------------------------------------------------------------------------------------------- |
| Responder com texto      | `writtenAnswerIsSentAndStaysOnScreen`, `QuestionResponseTest.questionWithoutOptionsIsOpen`           |
| Só espaço                | `blankTextDoesNotAnswer`                                                                             |
| Junto com alternativas   | `optionAndTextAreBothRequired`                                                                       |
| Releitura mantém o texto | `readingTheSameQuestionKeepsTheText`                                                                 |
| Falha no envio           | `lostAnswerKeepsTheTextAndSendingLocksIt`                                                            |
| Opção recomendada        | `recommendedOptionStartsUnmarkedAndSendsOnlyItsName`, `QuestionResponseTest.detailsFollowTheOptions` |
| Computador anterior      | `QuestionResponseTest.detailsFollowTheOptions`                                                       |
| Tamanho diferente        | `QuestionResponseTest.detailsOfAnotherSizeAreIgnored`                                                |

## 5. Riscos

- teclado sobre o cartão → a tela já usa `imePadding` e rola; conferir no aparelho (3.1)

## 6. TBD

Nenhum.
