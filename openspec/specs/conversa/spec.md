# conversa

## Purpose

Ler, continuar e parar uma conversa, com as ferramentas recolhidas, a escolha do modelo e a conversa só leitura.

## Requirements

### Requirement: Leitura mostra o texto

A resposta `200` do `GET /runs/{agentId}/{runId}` SHALL mostrar cada linha `user` como o prompt enviado e cada linha `assistant` num cartão, com negrito, código e lista aplicados. As linhas `tool` seguem o requisito Ferramentas recolhidas, e o estado `running` segue o requisito Ao vivo. Não há serviço em primeiro plano.

#### Scenario: Texto e ferramenta

- **WHEN** o `GET` traz uma linha `user` com `explica o teste`, uma linha `assistant` com `olha o teste` e uma linha `tool` com nome `Shell` e estado `done`
- **THEN** a tela mostra `explica o teste`, `olha o teste` e uma linha de ferramentas que, ao toque, mostra `Shell` com `concluída`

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

### Requirement: Barra com título e espaço

A barra da Conversa SHALL mostrar o título da conversa e, embaixo, o espaço e a conta. Sem `title`, o título SHALL ser o primeiro prompt, numa linha. Conversa nova SHALL mostrar `Nova conversa`. `Voltar` SHALL voltar para Espaço com a mesma lista, sem outro pedido.

#### Scenario: Conversa com título

- **WHEN** a conversa `Remover a Cloud Agents API do app` de `Projetos` (Cursor Pessoal) abre
- **THEN** a barra mostra esse título e `Projetos · Cursor Pessoal`

### Requirement: Ferramentas recolhidas

As linhas `tool` seguidas SHALL virar uma linha `▸ N ferramentas`. Tocar nela SHALL mostrar cada ferramenta com o nome e o estado em português. Tocar de novo SHALL recolher. A linha de fim de uma ferramenta SHALL fechar a linha `running` aberta com o mesmo nome, e as duas SHALL contar como uma. Linhas que a tela não mostra, como `thinking`, SHALL NOT separar o grupo.

#### Scenario: Início e fim da mesma ferramenta

- **WHEN** chegam `shell` `running`, `thinking`, `shell` `completed` e `edit` `completed`
- **THEN** a tela mostra `▸ 2 ferramentas`

#### Scenario: Doze ferramentas

- **WHEN** a resposta tem doze linhas `tool` seguidas
- **THEN** a tela mostra `▸ 12 ferramentas` e não mostra os nomes até o toque

### Requirement: Modelo no prompt

A caixa do prompt de uma conversa nova SHALL ter um chip com o modelo escolhido. Conversa com `agentId` SHALL NOT mostrar o chip. Tocar no chip SHALL abrir a folha Modelo com a lista de `GET /modelos` e a frase `Vale para as novas conversas deste celular.` Escolher SHALL pedir `POST /modelos` e SHALL mudar o chip. Sem `GET /modelos`, o chip SHALL mostrar `Auto`.

#### Scenario: Trocar o modelo

- **WHEN** a conversa é nova e a pessoa toca no chip `Auto` e escolhe `Opus`
- **THEN** o pedido é `POST /modelos` com `Opus` e o chip mostra `Opus`

#### Scenario: Conversa já aberta

- **WHEN** a conversa `agent-1` abre
- **THEN** a caixa do prompt não mostra o chip do modelo

### Requirement: Conversa só leitura

Conversa cujo `agentId` começa com `ext-` SHALL mostrar `Este espaço ainda não recebe mensagens pelo celular.` no lugar da caixa do prompt e SHALL NOT pedir `POST`. Envio que recebe `409` de só leitura SHALL mostrar o mesmo texto no aviso e SHALL manter o prompt no campo.

#### Scenario: Conversa do Claude

- **WHEN** a conversa `ext-1` abre
- **THEN** a tela mostra a resposta e `Este espaço ainda não recebe mensagens pelo celular.`, sem a caixa do prompt

#### Scenario: Envio recusado

- **WHEN** a pessoa envia `revise o contrato` numa conversa nova e o `POST /runs` responde `409` de só leitura
- **THEN** o aviso mostra `Este espaço ainda não recebe mensagens pelo celular.` e o campo continua com `revise o contrato`

### Requirement: Ao vivo

Enquanto a run está `running` e a tela está visível, a tela SHALL mostrar `Ao vivo` com o ponto azul e SHALL repetir o `GET /runs/{agentId}/{runId}` a cada 2 segundos. Sair da tela SHALL parar.

#### Scenario: Run em andamento

- **WHEN** a última linha de estado é `running`
- **THEN** a tela mostra `Ao vivo` e repete o `GET`

### Requirement: Envio com id

Cada envio SHALL levar um `sendId`. Enviar de novo o mesmo texto depois de uma falha SHALL usar o mesmo id. Texto diferente ou envio depois de um sucesso SHALL usar outro.

#### Scenario: Repetir depois de uma falha

- **WHEN** o envio fica sem resposta e a pessoa toca em `Enviar` com o mesmo texto
- **THEN** o segundo pedido leva o mesmo `sendId`

### Requirement: Motivo da recusa

O app SHALL escolher o aviso pelo código do erro. Um código sem frase própria SHALL mostrar o texto do computador.

#### Scenario: Limite de uso

- **WHEN** o envio é recusado com o texto `Limite de uso atingido.`
- **THEN** o aviso é `Limite de uso atingido.`, e não o de processo sem resposta
