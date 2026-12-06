## MODIFIED Requirements

### Requirement: Agente criado

Resposta `200` ou `201` com `agent.id` SHALL abrir a tela da run desse agente. Essa abertura SHALL pedir `GET /v1/agents/{id}`. O estado criado SHALL NOT permanecer: a frase `A run vai instalar o ambiente antes de editar o repositório.` e o aviso `Agente criado.` SHALL NOT aparecer.

#### Scenario: Sucesso abre a run

- **WHEN** o `POST` responde `201` com `agent.id` `bc-1` e `agent.name` `Acrescentar health check`
- **THEN** a tela é a da run `bc-1`, há `GET /v1/agents/bc-1` e não há a frase nem o aviso do estado criado

### Requirement: Voltar restaura a lista

Voltar do formulário SHALL restaurar a mesma lista e SHALL NOT pedir `GET /v1/agents` de novo.

#### Scenario: Volta do formulário

- **WHEN** a pessoa abre `Novo agente` e volta
- **THEN** a lista restaurada é a mesma e não há outro pedido da lista
