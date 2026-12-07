## MODIFIED Requirements

### Requirement: Lista vazia

Uma resposta `200` sem itens e sem `nextCursor` SHALL mostrar `Nenhum agente ainda. Crie um com o repositório e o que ele deve fazer.` e o botão `Repositório remoto`, e SHALL NOT mostrar `Mostrar mais`.

#### Scenario: Conta sem agente

- **WHEN** a primeira página vem sem itens e sem `nextCursor`
- **THEN** a tela mostra essa frase e o botão `Repositório remoto`, e não mostra `Mostrar mais`

### Requirement: Novo agente abre o formulário

O botão `Repositório remoto` SHALL aparecer com a lista pronta ou vazia e SHALL abrir o formulário de criação. A linha SHALL abrir a run desse agente e SHALL pedir `GET /v1/agents/{id}` só nessa abertura, não no toque do botão.

#### Scenario: Botão abre o formulário

- **WHEN** a pessoa toca em `Repositório remoto` numa lista pronta
- **THEN** a tela é o formulário e não há `POST /v1/agents` nem `GET /v1/agents/{id}` nesse toque

#### Scenario: Linha abre a run

- **WHEN** a pessoa toca na linha do agente `bc-1`
- **THEN** a tela é a da run desse id e o pedido é `GET /v1/agents/bc-1`

### Requirement: Esta máquina abre as pastas

A lista pronta ou vazia SHALL mostrar `Diretório local`. O toque SHALL abrir a tela Diretório local e SHALL NOT pedir `GET /v1/agents` nem `POST /v1/agents`.

#### Scenario: Botão abre esta máquina

- **WHEN** a pessoa toca em `Diretório local` numa lista pronta
- **THEN** a tela é a de Diretório local e não há `GET /v1/agents` nem `POST /v1/agents` nesse toque
