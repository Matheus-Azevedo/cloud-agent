## ADDED Requirements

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

## MODIFIED Requirements

### Requirement: Leitura mostra o texto

A resposta `200` do `GET /runs/{agentId}/{runId}` SHALL mostrar cada linha `user` como o prompt enviado e cada linha `assistant` num cartão, com negrito, código e lista aplicados. As linhas `tool` seguem o requisito Ferramentas recolhidas, e o estado `running` segue o requisito Ao vivo. Não há serviço em primeiro plano.

#### Scenario: Texto e ferramenta

- **WHEN** o `GET` traz uma linha `user` com `explica o teste`, uma linha `assistant` com `olha o teste` e uma linha `tool` com nome `Shell` e estado `done`
- **THEN** a tela mostra `explica o teste`, `olha o teste` e uma linha de ferramentas que, ao toque, mostra `Shell` com `concluída`

#### Scenario: Sair para

- **WHEN** a pessoa sai da conversa enquanto o estado é `running`
- **THEN** o app não repete o `GET`

## REMOVED Requirements

### Requirement: Lista abaixo das pastas

**Reason**: As conversas saem de Diretório local e vão para Espaço.
**Migration**: Requisito Espaço lista as conversas, em `espacos`.

### Requirement: Linha abre a conversa

**Reason**: A linha está em Espaço.
**Migration**: Cenário Linha abre a conversa do requisito Espaço lista as conversas, em `espacos`.
