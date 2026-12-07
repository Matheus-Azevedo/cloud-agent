## MODIFIED Requirements

### Requirement: Lista abaixo das pastas

Com pastas na tela, o app SHALL pedir `GET /conversas` e SHALL mostrar cada item abaixo das pastas, com a pasta e o estado. A lista de pastas SHALL levar o rótulo `Diretórios`. A lista de conversas SHALL levar o rótulo `Conversas`. Lista vazia SHALL mostrar `Nenhuma conversa ainda.` Runs em andamento e as que já terminaram SHALL aparecer. O pedido SHALL usar o segredo da máquina e SHALL NOT pedir `api.cursor.com`.

#### Scenario: Duas conversas

- **WHEN** `GET /conversas` responde `200` com `Neoron Direct` em andamento e `Neoron Direct` terminada
- **THEN** a tela mostra o rótulo `Diretórios`, as pastas, o rótulo `Conversas` e as duas linhas, cada uma com a pasta e o estado, e não há pedido a `api.cursor.com`

#### Scenario: Nenhuma conversa

- **WHEN** `GET /conversas` responde `200` com `conversations` vazio
- **THEN** a tela mostra o rótulo `Conversas` e `Nenhuma conversa ainda.`
