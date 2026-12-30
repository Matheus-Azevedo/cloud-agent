# formatacao-da-resposta

## Why

A Conversa só entende negrito, código curto e lista simples. Uma resposta com tabela, título ou link aparece com `|`, `##` e colchetes. Isso vale para o Cursor e para o Claude.

## What Changes

- Tabela: cada linha vira um bloco com o nome da coluna e o valor.
- Título, itálico, citação, linha divisória e lista com número e recuo.
- Bloco de código em caixa própria, que rola para o lado.
- Link da web com o nome, que abre no navegador. Outro endereço mostra só o nome, sem toque.

## Capabilities

### Modified Capabilities

- `conversa`: o que a resposta mostra formatado.

## Impact

- `application/AnswerText.kt` lê a formatação e `ui/AnswerCard.kt` a desenha. Sem biblioteca nova.
- Fora: imagem, cor no código e endereço solto no texto como link.
