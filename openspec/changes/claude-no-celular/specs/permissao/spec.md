## ADDED Requirements

### Requirement: Pedido de permissão na Conversa

Enquanto a run de um espaço Claude com `canSend` está `running`, a Conversa SHALL pedir `GET /runs/{agentId}/permissao` junto com cada leitura. `200` SHALL mostrar um cartão com o título, o lugar, o começo do que será feito, `Negar` e `Permitir`, e SHALL dizer quando o texto foi cortado. `204` e `404` SHALL deixar a Conversa sem cartão. Conversa do Cursor SHALL NOT fazer esse pedido.

#### Scenario: Pedido pendente

- **WHEN** o `GET /runs/ext-1/permissao` responde `200` com `Rodar este comando?` e `npm test`
- **THEN** a tela mostra o cartão com o comando, `Negar` e `Permitir`, e `Parar` continua disponível

### Requirement: Permitir ou negar

Tocar em `Permitir` ou `Negar` SHALL enviar `POST /runs/{agentId}/permissao` com `id` e `allow`. Aceita, a resposta SHALL virar uma linha no lugar em que o cartão estava. `409` SHALL fechar o cartão e avisar. Falha de transporte SHALL manter o cartão. O log SHALL NOT trazer o texto do pedido.

#### Scenario: Permitir

- **WHEN** a pessoa toca em `Permitir` e o computador responde `200`
- **THEN** o cartão vira `Permitido: npm test`, antes da resposta do Claude

#### Scenario: Respondido no computador

- **WHEN** a pessoa toca em `Permitir` e o computador responde `409`
- **THEN** o cartão some e o aviso diz `Esse pedido já foi respondido.`
