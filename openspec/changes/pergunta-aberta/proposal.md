## Why

O `workspace-agent` passa a aceitar pergunta sem alternativas e alternativa com descrição, na change `chat-transparente`. O cartão do app só tem alternativas. Uma pergunta aberta apareceria sem nada para marcar, com `Continuar` desligado, e a pessoa só poderia pular.

## What Changes

- Pergunta sem alternativas mostra um campo de texto.
- Alternativa pode mostrar descrição e a marca `Recomendada`.
- `Continuar` liga quando cada pergunta tem opção marcada ou texto escrito.

## Capabilities

### New Capabilities

Nenhuma.

### Modified Capabilities

- `pergunta`: o cartão passa a ter campo de texto, descrição e recomendação.

## Impact

- `domain/Question.kt`, `application/QuestionForm.kt`, `application/OpenConversation.kt`, `data/api/FoldersResponse.kt`, `ui/QuestionCard.kt` e `ui/MainActivity.kt`.
- `docs/design/conversa.html` e `docs/04-telas.md`.
- Contrato: lê `details`, opcional, em `GET /runs/{agentId}/pergunta`. O `POST` não muda.
- Computador de versão anterior continua a funcionar: sem `details`, o cartão é o de hoje.
- Nenhuma biblioteca nova.

## Non-goals

- Campo `Outro` nas perguntas com alternativas.
- Enviar com pergunta em branco. No celular, `Continuar` continua a exigir todas.
- Mostrar no celular o termo, o resultado ou o motivo da falha das ferramentas.
- Guardar o texto escrito depois de fechar a conversa.
