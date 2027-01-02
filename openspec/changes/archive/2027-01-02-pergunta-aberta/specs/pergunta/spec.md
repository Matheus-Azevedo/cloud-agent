## ADDED Requirements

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
