## REMOVED Requirements

### Requirement: Novo agente e a linha não navegam

**Reason**: O formulário de criação passou a existir. O botão do mockup `docs/design/agentes.html` abre `docs/design/novo.html`.
**Migration**: `Novo agente` abre o formulário. A linha continua sem pedir `GET /v1/agents/{id}`.

## ADDED Requirements

### Requirement: Novo agente abre o formulário

O botão `Novo agente` SHALL aparecer com a lista pronta ou vazia e SHALL abrir o formulário de criação. A linha SHALL NOT pedir `GET /v1/agents/{id}`.

#### Scenario: Botão abre o formulário

- **WHEN** a pessoa toca em `Novo agente` numa lista pronta
- **THEN** a tela é o formulário e não há `POST /v1/agents` nesse toque

#### Scenario: Linha não abre a run

- **WHEN** a pessoa toca numa linha
- **THEN** a tela continua na lista e não há `GET /v1/agents/{id}`
