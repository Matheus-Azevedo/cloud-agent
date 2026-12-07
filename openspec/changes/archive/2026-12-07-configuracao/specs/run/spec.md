## MODIFIED Requirements

### Requirement: Continuação

Prompt em branco, só com espaços, ou run ativa SHALL NOT gerar `POST /v1/agents/{id}/runs`. Prompt preenchido com run terminal SHALL mandar só `prompt.text`, sem `delivery` e sem outro campo. Esse texto é a mensagem escrita na conversa. Sucesso SHALL passar a acompanhar `run.id` da resposta, sem `Last-Event-ID`. `409` com `agent_busy` SHALL manter a run atual e SHALL mostrar `Este agente já está numa run. Cancele essa run para mandar outro prompt.`

#### Scenario: Enviar em run concluída

- **WHEN** a run está `FINISHED` e a pessoa envia `Cubra também o caso sem banco.`
- **THEN** o corpo tem `prompt.text` com esse texto, não tem outro campo, e a tela acompanha a run devolvida

#### Scenario: Campo vazio

- **WHEN** a run está `FINISHED` e o campo está em branco
- **THEN** não há `POST` e `Enviar` permanece desabilitado

#### Scenario: Run ativa não envia

- **WHEN** a run está `RUNNING` e o campo tem texto
- **THEN** não há `POST` e `Enviar` permanece desabilitado

#### Scenario: Agente ocupado

- **WHEN** o `POST` responde `409` com código `agent_busy`
- **THEN** a run na tela é a mesma e o aviso é `Este agente já está numa run. Cancele essa run para mandar outro prompt.`

### Requirement: Abrir na web e voltar

Pedir para abrir na web SHALL expor `agent.url` e SHALL NOT fazer outro pedido. Voltar de uma run aberta pela linha da lista `Agentes` SHALL restaurar essa mesma lista e SHALL NOT pedir `GET /v1/agents`. Voltar de uma run aberta por uma conversa da tela `Repositório remoto` SHALL restaurar essa mesma configuração e essas mesmas conversas, e SHALL NOT pedir `GET /v1/agents`.

#### Scenario: Abrir na web

- **WHEN** a pessoa pede para abrir na web um agente cuja `url` é `https://cursor.com/agents/bc-1`
- **THEN** a ação expõe essa URL e não há outro pedido

#### Scenario: Volta para a lista

- **WHEN** a pessoa volta da run aberta pela linha da lista `Agentes`
- **THEN** a lista restaurada é a mesma e não há outro pedido da lista

#### Scenario: Volta para a configuração

- **WHEN** a pessoa volta da run aberta pela conversa `Acrescentar health check` na tela `Repositório remoto`
- **THEN** a tela é `Repositório remoto`, a configuração e essa conversa permanecem, e não há `GET /v1/agents`
