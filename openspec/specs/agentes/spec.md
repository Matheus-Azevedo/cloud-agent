# agentes

## Purpose

Listar os agentes da conta em `GET /v1/agents`, abrir o formulário de criação, abrir a run pela linha e abrir as pastas desta máquina.
## Requirements
### Requirement: Primeira página sem arquivados

O pedido da primeira página SHALL usar `GET /v1/agents` com `includeArchived=false` e SHALL NOT enviar `cursor`. A ordem SHALL ser a da resposta. `ACTIVE` SHALL aparecer como `Em curso` e `IDLE` SHALL aparecer como `Parado`. Item `ARCHIVED` ou com outro status SHALL NOT entrar.

#### Scenario: Página com em curso e parado

- **WHEN** a resposta traz um agente `ACTIVE` chamado `Acrescentar health check` com `updatedAt` `2026-12-01T19:40:00Z` e depois um `IDLE` chamado `README de instalação` com `updatedAt` `2026-11-30T14:02:00Z`, no fuso `America/Sao_Paulo`
- **THEN** a lista mostra essas duas linhas, nessa ordem, com `Em curso`, `1 dez, 16:40`, `Parado` e `30 nov, 11:02`, e o pedido não tem `cursor`

#### Scenario: Arquivado fica de fora

- **WHEN** a resposta traz um item `ARCHIVED` e um item `ACTIVE`
- **THEN** a lista mostra só o `ACTIVE`

### Requirement: Fim da lista e página seguinte

A ausência de `nextCursor` SHALL ser o fim e SHALL NOT mostrar `Mostrar mais`. Com `nextCursor`, `Mostrar mais` SHALL pedir a página seguinte com esse `cursor` e `includeArchived=false`, e SHALL acrescentar as linhas sem apagar as anteriores.

#### Scenario: Última página

- **WHEN** a resposta não traz `nextCursor`
- **THEN** a lista não oferece `Mostrar mais`

#### Scenario: Página seguinte

- **WHEN** a lista tem `nextCursor` `pagina-2` e a pessoa pede mais
- **THEN** o pedido manda `cursor` `pagina-2` e `includeArchived=false`, e as linhas novas ficam depois das que já estavam

### Requirement: Atualizar substitui a página

Puxar para atualizar SHALL pedir a primeira página de novo e SHALL substituir as linhas.

#### Scenario: Lista atualizada

- **WHEN** a pessoa atualiza uma lista que já tinha uma linha e a resposta traz outra
- **THEN** a lista fica só com a linha nova e o pedido não tem `cursor`

### Requirement: Lista vazia

Uma resposta `200` sem itens e sem `nextCursor` SHALL mostrar `Nenhum agente ainda. Crie um com o repositório e o que ele deve fazer.` e o botão `Repositório remoto`, e SHALL NOT mostrar `Mostrar mais`.

#### Scenario: Conta sem agente

- **WHEN** a primeira página vem sem itens e sem `nextCursor`
- **THEN** a tela mostra essa frase e o botão `Repositório remoto`, e não mostra `Mostrar mais`

### Requirement: Falha mantém a lista

Status que não seja `200`, e falha de transporte, SHALL NOT apagar as linhas já mostradas. O aviso SHALL ser `Não foi possível atualizar os agentes.` e a ação SHALL ser `Tentar de novo`. Na primeira leitura, sem linha, a tela SHALL mostrar esse aviso e esse botão.

#### Scenario: Atualização falha

- **WHEN** a lista já mostra uma linha e a atualização falha
- **THEN** a linha permanece, o aviso é `Não foi possível atualizar os agentes.` e a ação é `Tentar de novo`

#### Scenario: Primeira leitura falha

- **WHEN** a primeira leitura falha
- **THEN** não há linha, o aviso é `Não foi possível atualizar os agentes.` e a ação é `Tentar de novo`

### Requirement: Sem credencial volta para a chave

Pedir a lista sem segredo no cofre SHALL abrir a tela da chave com o aviso `Entre com a sua chave para ver os agentes.` e SHALL NOT chamar a API.

#### Scenario: Lista sem chave

- **WHEN** a lista é pedida com o cofre vazio
- **THEN** não há consulta, a tela pede a chave e o aviso é `Entre com a sua chave para ver os agentes.`

### Requirement: Tela da lista

A lista SHALL mostrar o título `Agentes`, a frase `Agentes de nuvem desta conta. Puxe a lista para atualizar.` e o ícone `Configurações`. No carregamento da primeira leitura SHALL mostrar três blocos no lugar das linhas. O estado SHALL NOT conter o segredo.

#### Scenario: Lista carregando

- **WHEN** a primeira leitura ainda não voltou
- **THEN** a tela mostra esse título, essa frase e o ícone `Configurações`, e reserva três blocos

#### Scenario: Segredo fora da lista

- **WHEN** a lista é lida com um segredo no cofre
- **THEN** o estado visível não contém o segredo

### Requirement: Novo agente abre o formulário

O botão `Repositório remoto` SHALL aparecer com a lista pronta ou vazia e SHALL abrir o formulário de criação. A linha SHALL abrir a run desse agente e SHALL pedir `GET /v1/agents/{id}` só nessa abertura, não no toque do botão.

#### Scenario: Botão abre o formulário

- **WHEN** a pessoa toca em `Repositório remoto` numa lista pronta
- **THEN** a tela é o formulário e não há `POST /v1/agents` nem `GET /v1/agents/{id}` nesse toque

#### Scenario: Linha abre a run

- **WHEN** a pessoa toca na linha do agente `bc-1`
- **THEN** a tela é a da run desse id e o pedido é `GET /v1/agents/bc-1`

### Requirement: Configurações a partir da lista

O ícone `Configurações` SHALL abrir Configurações com `Voltar`. `Voltar` SHALL restaurar a mesma lista sem outro pedido. O ícone SHALL ser uma engrenagem, não um sol de traços.

#### Scenario: Ida e volta

- **WHEN** a pessoa abre Configurações na lista e depois volta
- **THEN** Configurações mostra `Voltar` e a lista restaurada é a mesma, sem outro pedido

### Requirement: Barra de status não cobre o app

A barra de status SHALL continuar visível. O conteúdo SHALL começar abaixo dela, para a bateria não cobrir o ícone.

#### Scenario: Recuo da barra de status

- **WHEN** o fonte da activity é lido
- **THEN** ele aplica o recuo de `statusBars` e não esconde essa barra

### Requirement: Leitura do corpo

O adaptador SHALL ler `id`, `name`, `status` e a data de cada item, e SHALL tratar `nextCursor` ausente como fim.

#### Scenario: Corpo com cursor

- **WHEN** o corpo traz um item `ACTIVE` e `nextCursor`
- **THEN** a página fica com esse agente e com o cursor

#### Scenario: Corpo sem cursor

- **WHEN** o corpo traz itens e omite `nextCursor`
- **THEN** a página fica com os agentes e sem cursor

### Requirement: Esta máquina abre as pastas

A lista pronta ou vazia SHALL mostrar `Diretório local`. O toque SHALL abrir a tela Diretório local e SHALL NOT pedir `GET /v1/agents` nem `POST /v1/agents`.

#### Scenario: Botão abre esta máquina

- **WHEN** a pessoa toca em `Diretório local` numa lista pronta
- **THEN** a tela é a de Diretório local e não há `GET /v1/agents` nem `POST /v1/agents` nesse toque

