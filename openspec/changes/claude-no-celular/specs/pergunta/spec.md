## MODIFIED Requirements

### Requirement: Pergunta pendente na Conversa

Enquanto a run está `running` e a tela está visível, a Conversa SHALL pedir `GET /runs/{agentId}/pergunta` junto com cada leitura da run. `200` SHALL mostrar um cartão no fim da conversa, com o texto de cada pergunta, as opções que o processo enviou, `Pular` e `Continuar`. Com mais de uma pergunta, o cartão SHALL mostrar também o `title`. A tela SHALL NOT mostrar opção que o processo não enviou. `204` SHALL deixar a Conversa sem cartão. `404` SHALL deixar a Conversa sem cartão e sem aviso, e o app SHALL NOT repetir esse pedido enquanto a conversa está aberta. Conversa só leitura SHALL NOT fazer esse pedido.

#### Scenario: Pergunta pendente

- **WHEN** a run de `agent-1` está `running` e o `GET /runs/agent-1/pergunta` responde `200` com `Qual banco?`, `Postgres` e `SQLite`
- **THEN** a tela mostra o cartão com `Qual banco?`, as duas opções, `Pular` e `Continuar`

#### Scenario: Sem pergunta

- **WHEN** o `GET /runs/agent-1/pergunta` responde `204`
- **THEN** a tela não mostra o cartão

#### Scenario: Computador sem a rota

- **WHEN** o `GET /runs/agent-1/pergunta` responde `404` e a run continua `running`
- **THEN** a tela não mostra cartão nem aviso, a leitura da run continua e não há outro `GET /runs/agent-1/pergunta`

#### Scenario: Conversa do Claude

- **WHEN** a conversa `ext-1` está aberta e `running` num espaço com `canSend` falso
- **THEN** não há `GET /runs/ext-1/pergunta`
