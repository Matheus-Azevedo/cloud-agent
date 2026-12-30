# espacos

## Purpose

Mostrar os espaços do computador e as conversas de cada um, e começar uma conversa nova.

## Requirements

### Requirement: Espaços é a raiz

Com máquina gravada, a primeira tela SHALL ser Espaços, SHALL pedir `GET /pastas` e `GET /conversas` e SHALL NOT mostrar `Voltar`. Espaços SHALL mostrar um cartão por espaço, com o nome, a cor numa faixa à esquerda, o provedor, a conta e quantas conversas há. Um espaço com conversa `running` SHALL mostrar `Rodando`. Puxar a lista para baixo SHALL repetir os dois pedidos.

#### Scenario: Dois espaços

- **WHEN** `GET /pastas` traz `Projetos` (Cursor, Cursor Pessoal) e `Orion` (Claude, Claude Orion), e `GET /conversas` traz duas conversas de `Projetos`, uma delas `running`
- **THEN** a tela mostra o cartão `Projetos` com `Cursor`, `Cursor Pessoal`, `2 conversas` e `Rodando`, e o cartão `Orion` com `Claude`, `Claude Orion` e `Nenhuma conversa`

#### Scenario: Campos ausentes

- **WHEN** `GET /pastas` traz só `name` e `path` de `Estudos`
- **THEN** o cartão mostra `Estudos` com a cor padrão, sem provedor nem conta

### Requirement: Espaços vazios e carregando

Enquanto os pedidos não respondem, a tela SHALL mostrar cartões vazios no lugar da lista. `folders` vazio SHALL mostrar `Nenhum espaço ainda.` e a frase que manda criar o espaço no computador.

#### Scenario: Nenhum espaço

- **WHEN** `GET /pastas` responde `200` com `folders` vazio
- **THEN** a tela mostra `Nenhum espaço ainda.` e não mostra `Tentar de novo`

### Requirement: Espaço lista as conversas

Tocar num cartão SHALL abrir Espaço, com o nome do espaço na barra, `Voltar`, o provedor, a conta e a raiz. A lista SHALL ter as conversas desse espaço, as `running` primeiro e depois da mais recente para a mais antiga, agrupadas em `Hoje`, `Ontem`, `Esta semana` e `Antes`. Cada linha SHALL mostrar o título, a hora (ou a data, fora de hoje e ontem) e o estado: `Rodando`, `Erro` ou, nos outros casos, `Aberta` ou `Fechada`, conforme a conversa esteja ou não aberta no computador. Se o computador não diz se ela está aberta, a linha SHALL mostrar como a run terminou. Sem `title`, a linha SHALL mostrar o nome do diretório. Sem `updatedAt`, a lista SHALL ficar na ordem recebida, sem grupos. `Voltar` SHALL voltar a Espaços com a mesma lista, sem outro pedido.

#### Scenario: Conversas de hoje e de ontem

- **WHEN** `Projetos` tem `Remover a Cloud Agents API do app` `running` às 03:18 de hoje e `Instalar o postgres no docker` com erro às 22:40 de ontem
- **THEN** a tela mostra `Hoje` com a primeira linha, `03:18` e `Rodando`, e `Ontem` com a segunda, `22:40` e `Erro`

#### Scenario: Aberta no computador

- **WHEN** uma conversa terminada está aberta numa janela do computador e outra não está
- **THEN** a primeira mostra `Aberta` e a segunda mostra `Fechada`

#### Scenario: Linha abre a conversa

- **WHEN** a pessoa toca na conversa `agent-1` / `run-1`
- **THEN** a tela é a Conversa e o pedido é `GET /runs/agent-1/run-1`, sem `POST /runs`

#### Scenario: Espaço sem conversa

- **WHEN** o espaço não tem conversa
- **THEN** a tela mostra `Nenhuma conversa neste espaço.` e `Nova conversa`

### Requirement: Nova conversa

Espaço SHALL mostrar o botão `Nova conversa` numa faixa própria no rodapé, sem cobrir a lista. Com um diretório só, o toque SHALL abrir a Conversa vazia desse espaço, com o prompt pronto, e SHALL NOT enviar `POST /runs`. Com mais de um diretório em `dirs`, o toque SHALL abrir a folha `Onde começar` com o espaço inteiro, cada diretório e `Abrir conversa`. O primeiro `Enviar` SHALL pedir `POST /runs` com `folder` igual ao nome do espaço ou do diretório escolhido e `prompt` com o texto.

#### Scenario: Espaço com um diretório

- **WHEN** a pessoa toca em `Nova conversa` em `Estudos` e envia `explica o teste`
- **THEN** o pedido é `POST /runs` com `folder` `Estudos` e esse prompt

#### Scenario: Espaço com dois diretórios

- **WHEN** `Projetos` traz `dirs` com `Remote-Agent` e `workspace-agent` e a pessoa toca em `Nova conversa`
- **THEN** a folha `Onde começar` mostra `Projetos inteiro`, `Remote-Agent` e `workspace-agent`

### Requirement: Espaço só leitura

Um espaço com `provider` `claude-extension`, ou com uma conversa cujo `agentId` começa com `ext-`, SHALL NOT mostrar `Nova conversa`.

#### Scenario: Espaço do Claude sem provedor na resposta

- **WHEN** `GET /pastas` traz `Orion` só com `name` e `path`, e `GET /conversas` traz `ext-1` em `Orion`
- **THEN** Espaço lista a conversa e não mostra `Nova conversa`

### Requirement: Log sem segredo

O log de `GET /pastas` e `GET /conversas` SHALL trazer método, caminho e status, e SHALL NOT trazer o segredo nem o header `Authorization`.

#### Scenario: Linha de log

- **WHEN** o processo responde `GET /conversas`
- **THEN** o log tem o método, o caminho e o status, e não contém o segredo

### Requirement: Domínio sem Android

O código de espaço em `dev.remoteagent.domain` SHALL NOT importar Android, HTTP nem Keystore.

#### Scenario: Fonte do espaço

- **WHEN** a fonte do espaço é lida
- **THEN** ela não importa `android`, `okhttp3`, `java.net` nem `javax.crypto`
