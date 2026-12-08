# conversa

## Purpose

Abrir, ler, continuar e listar a conversa local de uma pasta.

## Requirements

### Requirement: Lista abaixo das pastas

Com pastas na tela, o app SHALL pedir `GET /conversas` e SHALL mostrar cada item abaixo das pastas, com a pasta e o estado. A lista de pastas SHALL levar o rótulo `Diretórios`. A lista de conversas SHALL levar o rótulo `Conversas`. Lista vazia SHALL mostrar `Nenhuma conversa ainda.` Runs em andamento e as que já terminaram SHALL aparecer. O pedido SHALL usar o segredo da máquina e SHALL NOT pedir `api.cursor.com`.

#### Scenario: Duas conversas

- **WHEN** `GET /conversas` responde `200` com `Neoron Direct` em andamento e `Neoron Direct` terminada
- **THEN** a tela mostra o rótulo `Diretórios`, as pastas, o rótulo `Conversas` e as duas linhas, cada uma com a pasta e o estado, e não há pedido a `api.cursor.com`

#### Scenario: Nenhuma conversa

- **WHEN** `GET /conversas` responde `200` com `conversations` vazio
- **THEN** a tela mostra o rótulo `Conversas` e `Nenhuma conversa ainda.`

### Requirement: Linha abre a conversa

Tocar numa conversa SHALL abrir a tela dessa run e SHALL pedir `GET /runs/{agentId}/{runId}`. O toque SHALL NOT enviar `POST /runs`.

#### Scenario: Abrir a linha

- **WHEN** a pessoa toca na conversa `agent-1` / `run-1` da pasta `Neoron Direct`
- **THEN** a tela é a conversa dessa pasta e o pedido é `GET /runs/agent-1/run-1`, sem `POST /runs`

### Requirement: Leitura mostra o texto

A resposta `200` do `GET /runs/{agentId}/{runId}` SHALL mostrar cada linha `user` como o prompt enviado e cada linha `assistant` num cartão, com negrito, código e lista aplicados. Linhas `tool` seguidas SHALL aparecer uma vez por nome, com o estado em português. Estado `running` SHALL mostrar `Processando.` A tela visível com estado `running` SHALL repetir o `GET`. Sair da tela SHALL parar. Não há serviço em primeiro plano.

#### Scenario: Texto e ferramenta

- **WHEN** o `GET` traz uma linha `user` com `explica o teste`, uma linha `assistant` com `olha o teste` e uma linha `tool` com nome `Shell` e estado `done`
- **THEN** a tela mostra `explica o teste`, `olha o teste` e `Shell` com `concluída`

#### Scenario: Processando

- **WHEN** a última linha de estado é `running` e a tela continua visível
- **THEN** a tela mostra `Processando.` e repete o `GET`

#### Scenario: Sair para

- **WHEN** a pessoa sai da conversa enquanto o estado é `running`
- **THEN** o app não repete o `GET`

### Requirement: Continuar na mesma conversa

Com `agentId`, `Enviar` e um prompt SHALL pedir `POST /runs/{agentId}` cujo corpo é `prompt`. `201` SHALL permanecer na conversa e SHALL ler o `GET` da run nova. `409` SHALL mostrar `Já existe uma run.`

#### Scenario: Prompt seguinte

- **WHEN** a conversa é `agent-1` e o prompt é `explica o teste`
- **THEN** o pedido é `POST /runs/agent-1` com esse prompt e a tela continua na conversa

#### Scenario: Run já em andamento

- **WHEN** o `POST /runs/agent-1` responde `409`
- **THEN** o aviso é `Já existe uma run.`

### Requirement: Comandos da pasta

Com a lista de comandos da pasta já lida, um prompt que começa com `/` e ainda não escolheu um comando SHALL mostrar os nomes que combinam. Tocar num nome SHALL colocar esse comando no prompt. A lista vazia SHALL dizer `Nenhum comando nesta pasta.`

#### Scenario: Barra abre a lista

- **WHEN** a pasta tem `/opsx-fluxo` e `/opsx-apply` e o prompt é `/ops`
- **THEN** a tela mostra os dois nomes

#### Scenario: Escolha

- **WHEN** a pessoa toca em `/opsx-fluxo`
- **THEN** o prompt fica `/opsx-fluxo` e a lista fecha

### Requirement: Parar a run

Enquanto a conversa está em `running` e já tem `agentId` e `runId`, o mesmo controle de enviar SHALL se chamar `Parar` e SHALL pedir `POST /runs/{agentId}/{runId}/cancel`. `200` SHALL mostrar a conversa como `cancelled`.

#### Scenario: Controle para a run

- **WHEN** a conversa `agent-1` / `run-1` está em `running` e a pessoa toca no controle
- **THEN** o pedido é `POST /runs/agent-1/run-1/cancel` e o estado passa a `cancelled`

### Requirement: Log sem segredo

O log de `GET /conversas`, `GET /runs/{agentId}/{runId}` e `POST /runs/{agentId}` SHALL trazer método, caminho e status, e SHALL NOT trazer o segredo, o prompt nem o header `Authorization`.

#### Scenario: Linha de log

- **WHEN** o processo responde `GET /conversas`
- **THEN** o log tem o método, o caminho e o status, e não contém o segredo nem o prompt

### Requirement: Domínio sem Android

O código da conversa em `dev.remoteagent.domain` SHALL NOT importar Android, HTTP nem Keystore.

#### Scenario: Fonte da conversa

- **WHEN** a fonte da conversa é lida
- **THEN** ela não importa `android`, `okhttp3`, `java.net` nem `javax.crypto`
