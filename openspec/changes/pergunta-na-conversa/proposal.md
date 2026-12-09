## Why

A conversa de Diretório local mostra o texto da run e uma linha quando uma ferramenta termina. Quando a run faz uma pergunta com opções, o app não mostra as alternativas nem devolve a escolha. O editor já tem esse cartão. A escuta que entrega a pergunta fica no workspace, em `skills-na-run`. Esta change é a tela.

## What Changes

- Na conversa de Diretório local, a pergunta chega com o texto e as opções que o processo enviou.
- A pessoa toca numa opção. O app devolve essa escolha ao processo, com o segredo. A run segue.
- Sem a pergunta, a tela continua como está. O app não inventa opções.

## Capabilities

### New Capabilities

- `pergunta`: a conversa local mostra a pergunta com opções e devolve a escolha.

### Modified Capabilities

## Impact

- Código em `app/`, na tela da conversa de Diretório local. Nenhuma biblioteca nova.
- O processo irmão entrega a pergunta e recebe a escolha. Este repositório não contém essa escuta.
- Não se implementa código até que seja pedido.

## Non-goals

- Não implementar enquanto a pessoa não pedir.
- Não desenhar de novo o chat do editor. O cartão de lá já está em `chat-do-editor` no workspace.
- Não carregar skills. Isso fica na run do workspace.
- Não gravar o segredo nem o texto da skill no log.
