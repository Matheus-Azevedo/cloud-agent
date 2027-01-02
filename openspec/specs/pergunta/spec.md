# pergunta

## Purpose

Mostrar na Conversa a pergunta pendente da run e devolver a resposta ao computador.

## Requirements

### Requirement: Pergunta pendente na Conversa

Enquanto a run está `running` e a tela está visível, a Conversa SHALL pedir `GET /runs/{agentId}/pergunta` junto com cada leitura da run. `200` SHALL mostrar um cartão no fim da conversa, com o texto de cada pergunta, as opções que o processo enviou, `Pular` e `Continuar`. Com mais de uma pergunta, o cartão SHALL mostrar também o `title`. A tela SHALL NOT mostrar opção que o processo não enviou. `204` SHALL deixar a Conversa sem cartão. `404` SHALL deixar a Conversa sem cartão e sem aviso, e o app SHALL NOT repetir esse pedido enquanto a conversa está aberta. Conversa cujo `agentId` começa com `ext-` SHALL NOT fazer esse pedido.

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

- **WHEN** a conversa `ext-1` está aberta e `running`
- **THEN** não há `GET /runs/ext-1/pergunta`

### Requirement: Escolha no cartão

Tocar numa opção SHALL marcar essa opção e SHALL NOT enviar pedido. Pergunta com `multiple` falso SHALL aceitar uma opção. Com `multiple` verdadeiro, SHALL aceitar várias. `Continuar` SHALL ficar desligado enquanto alguma pergunta não tem opção marcada. Reler a mesma pergunta SHALL manter a marcação. Pergunta com outro `id` SHALL aparecer sem marcação.

#### Scenario: Uma opção só

- **WHEN** a pessoa toca em `Postgres` e depois em `SQLite` numa pergunta com `multiple` falso
- **THEN** só `SQLite` fica marcada, `Continuar` fica ligado e não há `POST`

#### Scenario: Duas perguntas

- **WHEN** o cartão tem duas perguntas e só a primeira tem opção marcada
- **THEN** `Continuar` fica desligado

#### Scenario: Releitura mantém a marcação

- **WHEN** `SQLite` está marcada e o `GET` seguinte traz o mesmo `id`
- **THEN** `SQLite` continua marcada

### Requirement: Responder e pular

`Continuar` SHALL pedir `POST /runs/{agentId}/pergunta` com o `id` e `answers`, uma resposta por pergunta e na ordem. Várias opções da mesma pergunta SHALL ir num texto só, separadas por vírgula. `Pular` SHALL pedir o mesmo `POST` com o `id` e `skip` verdadeiro. Durante o envio, o botão tocado SHALL ficar em progresso e o cartão SHALL NOT aceitar outro toque. `200` SHALL trocar o cartão por uma linha com a pergunta e a resposta, ou `Pulada`, que fica enquanto a conversa está aberta.

#### Scenario: A pessoa escolhe

- **WHEN** a pergunta `pergunta-3` tem `SQLite` marcada e a pessoa toca em `Continuar`
- **THEN** o pedido é `POST /runs/agent-1/pergunta` com `id` `pergunta-3` e `answers` `["SQLite"]`
- **THEN** com `200`, o cartão some e a tela mostra `Qual banco?` com `SQLite`

#### Scenario: Várias opções

- **WHEN** a pergunta tem `multiple` verdadeiro, com `Testes` e `Lint` marcadas nessa ordem da lista, e a pessoa toca em `Continuar`
- **THEN** `answers` é `["Testes, Lint"]`

#### Scenario: Pular

- **WHEN** a pessoa toca em `Pular` sem marcar opção
- **THEN** o pedido leva `id` `pergunta-3` e `skip` verdadeiro
- **THEN** com `200`, o cartão some e a tela mostra `Qual banco?` com `Pulada`

### Requirement: Resposta que não valeu

`409` SHALL tirar o cartão e mostrar o aviso `Essa pergunta já foi respondida.` `400` SHALL manter o cartão e a marcação e mostrar `Responda todas as perguntas.` Falha de transporte no `POST` SHALL manter o cartão e a marcação e mostrar `O processo desta máquina não respondeu.` Cartão na tela cujo `GET` seguinte responde `204` SHALL sumir sem aviso.

#### Scenario: Editor respondeu antes

- **WHEN** a pessoa toca em `Continuar` e o `POST` responde `409`
- **THEN** o cartão some e o aviso é `Essa pergunta já foi respondida.`

#### Scenario: Computador não responde

- **WHEN** o `POST` não obtém resposta
- **THEN** o cartão continua com `SQLite` marcada e o aviso é `O processo desta máquina não respondeu.`

#### Scenario: Cartão respondido no editor

- **WHEN** o cartão está na tela e o `GET` seguinte responde `204`
- **THEN** o cartão some, sem aviso

### Requirement: Log sem segredo

O log de `GET` e `POST /runs/{agentId}/pergunta` SHALL trazer método, caminho e status, e SHALL NOT trazer o segredo, a pergunta, as opções, a resposta nem o header `Authorization`.

#### Scenario: Linha de log

- **WHEN** o processo responde o `POST` com `SQLite` à pergunta `Qual banco?`
- **THEN** o log tem o método, o caminho e o status, e não contém o segredo, `Qual banco?` nem `SQLite`

### Requirement: Domínio sem Android

O código da pergunta em `dev.remoteagent.domain` SHALL NOT importar Android, HTTP nem Keystore.

#### Scenario: Fonte da pergunta

- **WHEN** a fonte da pergunta é lida
- **THEN** ela não importa `android`, `okhttp3`, `java.net` nem `javax.crypto`

### Requirement: Pergunta aberta no cartão

Pergunta com `options` vazia SHALL mostrar um campo de texto no lugar das opções. Escrever SHALL NOT enviar pedido. `Continuar` SHALL ficar desligado enquanto alguma pergunta não tem opção marcada nem texto. Texto só com espaço SHALL contar como vazio. A resposta SHALL ir em `answers`, na posição da pergunta, sem espaço nas pontas. Reler a mesma pergunta SHALL manter o texto. Pergunta com outro `id` SHALL aparecer com o campo vazio. Durante o envio, o campo SHALL NOT aceitar escrita. Falha no envio SHALL manter o texto.

#### Scenario: Responder com texto

- **WHEN** a pergunta `pergunta-4` é `Quem vai usar o cadastro?`, sem opções, e a pessoa escreve `A recepção` e toca em `Continuar`
- **THEN** o pedido é `POST /runs/agent-1/pergunta` com `id` `pergunta-4` e `answers` `["A recepção"]`
- **THEN** com `200`, o cartão some e a tela mostra a pergunta com `A recepção`

#### Scenario: Só espaço

- **WHEN** o campo tem só espaços
- **THEN** `Continuar` fica desligado

#### Scenario: Junto com alternativas

- **WHEN** o cartão tem uma pergunta com `SQLite` marcada e uma aberta vazia
- **THEN** `Continuar` fica desligado
- **WHEN** a pessoa escreve `A recepção` na aberta e toca em `Continuar`
- **THEN** `answers` é `["SQLite", "A recepção"]`

#### Scenario: Releitura mantém o texto

- **WHEN** a pessoa escreveu parte da resposta e o `GET` seguinte traz o mesmo `id`
- **THEN** o texto continua no campo

#### Scenario: Falha no envio

- **WHEN** o `POST` não obtém resposta
- **THEN** o cartão continua com o texto escrito

### Requirement: Descrição e recomendação da opção

Com `details` do mesmo tamanho de `options`, a opção SHALL mostrar a `description` abaixo do nome e a marca `Recomendada` quando `recommended` é verdadeiro. A marca SHALL NOT deixar a opção marcada. `answers` SHALL levar só o nome da opção. `details` ausente ou de outro tamanho SHALL mostrar as opções como antes.

#### Scenario: Opção recomendada

- **WHEN** `SQLite` vem com a descrição `Sem servidor` e `recommended` verdadeiro
- **THEN** o cartão mostra a descrição e `Recomendada`, sem opção marcada

#### Scenario: Computador anterior

- **WHEN** a resposta não tem `details`
- **THEN** o cartão mostra só os nomes das opções

#### Scenario: Tamanho diferente

- **WHEN** `options` tem duas entradas e `details` tem uma
- **THEN** nenhuma opção mostra descrição nem `Recomendada`
