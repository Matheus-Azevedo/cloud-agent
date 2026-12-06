## MODIFIED Requirements

### Requirement: Novo agente abre o formulário

O botão `Novo agente` SHALL aparecer com a lista pronta ou vazia e SHALL abrir o formulário de criação. A linha SHALL abrir a run desse agente e SHALL pedir `GET /v1/agents/{id}` só nessa abertura, não no toque do botão.

#### Scenario: Botão abre o formulário

- **WHEN** a pessoa toca em `Novo agente` numa lista pronta
- **THEN** a tela é o formulário e não há `POST /v1/agents` nem `GET /v1/agents/{id}` nesse toque

#### Scenario: Linha abre a run

- **WHEN** a pessoa toca na linha do agente `bc-1`
- **THEN** a tela é a da run desse id e o pedido é `GET /v1/agents/bc-1`
