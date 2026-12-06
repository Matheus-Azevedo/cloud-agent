## ADDED Requirements

### Requirement: Esta máquina abre as pastas

A lista pronta ou vazia SHALL mostrar `Esta máquina`. O toque SHALL abrir a tela Pastas e SHALL NOT pedir `GET /v1/agents` nem `POST /v1/agents`.

#### Scenario: Botão abre esta máquina

- **WHEN** a pessoa toca em `Esta máquina` numa lista pronta
- **THEN** a tela é a de Pastas e não há `GET /v1/agents` nem `POST /v1/agents` nesse toque
