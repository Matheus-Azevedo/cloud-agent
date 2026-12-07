## MODIFIED Requirements

### Requirement: Escolher pasta pede o prompt

Tocar numa pasta SHALL abrir a tela da conversa dessa pasta, com `Prompt` e `Enviar`, e SHALL NOT enviar `POST /runs` nesse toque. Prompt em branco SHALL NOT enviar o `POST`.

#### Scenario: Toque na linha

- **WHEN** a pessoa toca em `Neoron Direct`
- **THEN** a tela é a conversa dessa pasta, mostra `Prompt` e `Enviar`, e não há `POST /runs`

#### Scenario: Prompt em branco

- **WHEN** o prompt está em branco e a pessoa toca em `Enviar`
- **THEN** não há `POST /runs`

### Requirement: Abrir run nessa pasta

`Enviar` com prompt, ainda sem `agentId`, SHALL enviar `POST /runs` cujo corpo é `folder` com o nome da pasta e `prompt` com o texto. Resposta `201` SHALL permanecer na tela da conversa, SHALL pedir `GET /runs/{agentId}/{runId}` e SHALL NOT pedir `api.cursor.com` nem abrir a tela da run de nuvem. SHALL NOT ficar só no aviso `Run aberta nesta pasta.`

#### Scenario: Run aberta

- **WHEN** a pasta escolhida é `Neoron Direct`, o prompt é `acrescente um teste` e o `POST` responde `201` com `agent-1` e `run-1`
- **THEN** o corpo tem esse nome e esse prompt, a tela continua na conversa, o pedido seguinte é `GET /runs/agent-1/run-1`, e não há pedido a `api.cursor.com`
