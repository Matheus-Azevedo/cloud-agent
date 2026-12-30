# pastas

## Purpose

Abrir a run numa pasta do workspace-agent e dizer por que ela não começou.

## Requirements

### Requirement: Abrir run nessa pasta

`Enviar` com prompt, ainda sem `agentId`, SHALL enviar `POST /runs` cujo corpo é `folder` com o nome da pasta e `prompt` com o texto. Resposta `201` SHALL permanecer na tela da conversa, SHALL pedir `GET /runs/{agentId}/{runId}` e SHALL NOT pedir `api.cursor.com` nem abrir a tela da run de nuvem. SHALL NOT ficar só no aviso `Run aberta neste diretório.`

#### Scenario: Run aberta

- **WHEN** a pasta escolhida é `Acme Direct`, o prompt é `acrescente um teste` e o `POST` responde `201` com `agent-1` e `run-1`
- **THEN** o corpo tem esse nome e esse prompt, a tela continua na conversa, o pedido seguinte é `GET /runs/agent-1/run-1`, e não há pedido a `api.cursor.com`

### Requirement: Recusa da run

`400` SHALL mostrar `Informe o prompt.` `404` SHALL mostrar `Esse diretório não está na lista.` `409` SHALL mostrar `Sem chave gravada, uma run local não começa.` `502` SHALL mostrar `A run não começou.` Falha de transporte no `POST` SHALL usar o aviso `O processo desta máquina não respondeu.`

#### Scenario: Sem chave no processo

- **WHEN** o `POST /runs` responde `409`
- **THEN** o aviso é `Sem chave gravada, uma run local não começa.`

#### Scenario: Pasta ausente

- **WHEN** o `POST /runs` responde `404`
- **THEN** o aviso é `Esse diretório não está na lista.`

#### Scenario: Run que não começou

- **WHEN** o `POST /runs` responde `502`
- **THEN** o aviso é `A run não começou.`

### Requirement: Log sem segredo

O log de `GET /pastas` e de `POST /runs` SHALL trazer método, caminho e status, e SHALL NOT trazer o segredo, o prompt nem o header `Authorization`.

#### Scenario: Linha de log

- **WHEN** o processo responde o `POST /runs`
- **THEN** o log tem o método, o caminho e o status, e não contém o segredo nem o prompt

### Requirement: Domínio sem Android

O código da pasta em `dev.remoteagent.domain` SHALL NOT importar Android, HTTP nem Keystore.

#### Scenario: Fonte da pasta

- **WHEN** a fonte da pasta é lida
- **THEN** ela não importa `android`, `okhttp3`, `java.net` nem `javax.crypto`
