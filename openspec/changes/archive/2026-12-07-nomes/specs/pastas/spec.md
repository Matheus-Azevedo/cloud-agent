## MODIFIED Requirements

### Requirement: Lista com pastas

Resposta `200` com pastas SHALL mostrar o título `Diretório local`, a frase `Diretórios cadastrados neste computador. Para incluir outra, use a página aberta nele.` e uma linha por pasta, com o nome e o caminho.

#### Scenario: Duas pastas

- **WHEN** `GET /pastas` responde `200` com `Neoron Direct` em `/home/ana/dev/Neoron/neoron-direct` e `Farmácia digital` em `/home/ana/dev/Inova/farmacia_digital_do_brasil`
- **THEN** a tela mostra esses dois nomes e esses dois caminhos, e não mostra `Nenhum diretório ainda.`

### Requirement: Lista vazia

Resposta `200` com `folders` vazio SHALL mostrar `Nenhum diretório ainda.` e SHALL NOT mostrar `Tentar de novo`.

#### Scenario: Processo no ar sem pasta

- **WHEN** `GET /pastas` responde `200` com `folders` vazio
- **THEN** a tela mostra `Nenhum diretório ainda.` e não mostra `Tentar de novo`

### Requirement: Abrir run nessa pasta

`Enviar` com prompt, ainda sem `agentId`, SHALL enviar `POST /runs` cujo corpo é `folder` com o nome da pasta e `prompt` com o texto. Resposta `201` SHALL permanecer na tela da conversa, SHALL pedir `GET /runs/{agentId}/{runId}` e SHALL NOT pedir `api.cursor.com` nem abrir a tela da run de nuvem. SHALL NOT ficar só no aviso `Run aberta neste diretório.`

#### Scenario: Run aberta

- **WHEN** a pasta escolhida é `Neoron Direct`, o prompt é `acrescente um teste` e o `POST` responde `201` com `agent-1` e `run-1`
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

### Requirement: Voltar restaura a lista de agentes

`Voltar` SHALL restaurar a mesma lista de agentes e SHALL NOT pedir `GET /v1/agents` de novo.

#### Scenario: Volta da tela

- **WHEN** a pessoa volta de Diretório local
- **THEN** a lista restaurada é a mesma e não há outro pedido da lista
