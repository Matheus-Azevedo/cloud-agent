## Why

Num espaço Claude, o celular só lê. O `workspace-agent` passou a aceitar pedidos do celular nesses espaços, quando a pessoa liga `Claude pelo celular` no Início.

**Depende da change `claude-no-celular` do `../workspace-agent`** (issue Matheus-Azevedo/workspace-agent#5), que cria a rota da permissão e o campo `canSend`.

## What Changes

- Espaço Claude com `canSend` verdadeiro mostra `Nova conversa` e a caixa do prompt, e envia, responde e para como um espaço Cursor.
- Pedido de permissão vira um cartão com `Negar` e `Permitir`. Respondido, vira uma linha no lugar em que estava.
- Sem `canSend`, a conversa continua só leitura, e a frase diz como ligar.

## Capabilities

### New Capabilities

- `permissao`: a Conversa mostra o que o Claude quer fazer e devolve a resposta.

### Modified Capabilities

- `conversa`, `espacos` e `pergunta`: o espaço Claude deixa de ser sempre só leitura.

## Impact

- Desenho em `docs/design/conversa.html`, aprovado em 30/12/2026 (`esboco-celular.png` na change do `workspace-agent`).
- Código na Conversa, em Espaço e no cliente HTTP. Nenhuma biblioteca nova.

## Non-goals

- Escolher o modelo do Claude pelo celular. Vale o da conta.
- «Sempre permitir». A resposta vale só para a ação pedida.
- Avisar de um pedido com o app fechado.
