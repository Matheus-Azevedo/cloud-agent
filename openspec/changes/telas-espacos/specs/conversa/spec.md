## ADDED Requirements

### Requirement: Barra com título e espaço

A barra da Conversa SHALL mostrar o título da conversa e, embaixo, o espaço e a conta. Sem `title`, o título SHALL ser o primeiro prompt, numa linha. Conversa nova SHALL mostrar `Nova conversa`. `Voltar` SHALL voltar para Espaço com a mesma lista, sem outro pedido.

#### Scenario: Conversa com título

- **WHEN** a conversa `Remover a Cloud Agents API do app` de `Projetos` (Cursor Pessoal) abre
- **THEN** a barra mostra esse título e `Projetos · Cursor Pessoal`

### Requirement: Ferramentas recolhidas

As linhas `tool` seguidas SHALL virar uma linha `▸ N ferramentas`. Tocar nela SHALL mostrar cada ferramenta com o nome e o estado em português. Tocar de novo SHALL recolher.

#### Scenario: Doze ferramentas

- **WHEN** a resposta tem doze linhas `tool` seguidas
- **THEN** a tela mostra `▸ 12 ferramentas` e não mostra os nomes até o toque

### Requirement: Modelo no prompt

A caixa do prompt SHALL ter um chip com o modelo escolhido. Tocar no chip SHALL abrir a folha Modelo com a lista de `GET /modelos`. Escolher SHALL pedir `POST /modelos` e SHALL mudar o chip. Sem `GET /modelos`, o chip SHALL mostrar `Auto`.

#### Scenario: Trocar o modelo

- **WHEN** a pessoa toca no chip `Auto` e escolhe `Opus`
- **THEN** o pedido é `POST /modelos` com `Opus` e o chip mostra `Opus`

### Requirement: Ao vivo

Enquanto a run está `running` e a tela está visível, a tela SHALL mostrar `Ao vivo` com o ponto azul e SHALL repetir o `GET /runs/{agentId}/{runId}` a cada 2 segundos. Sair da tela SHALL parar.

#### Scenario: Run em andamento

- **WHEN** a última linha de estado é `running`
- **THEN** a tela mostra `Ao vivo` e repete o `GET`

## REMOVED Requirements

### Requirement: Lista abaixo das pastas

**Reason**: As conversas saem de Diretório local e vão para Espaço.
**Migration**: Requisito Espaço lista as conversas, em `espacos`.

### Requirement: Linha abre a conversa

**Reason**: A linha está em Espaço.
**Migration**: Cenário Linha abre a conversa do requisito Espaço lista as conversas, em `espacos`.
