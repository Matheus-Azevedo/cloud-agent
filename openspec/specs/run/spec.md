# run

## Purpose

Abrir a run, ler o stream enquanto a tela está visível, continuar e cancelar.

## Requirements

### Requirement: Abertura lê o agente e a run

Com segredo no cofre, abrir um agente SHALL pedir `GET /v1/agents/{id}`. Com `latestRunId`, SHALL pedir `GET /v1/agents/{id}/runs/{runId}` dessa run. O estado visível SHALL NOT conter o segredo. Sem `latestRunId`, SHALL NOT abrir stream e o aviso SHALL ser `Este agente ainda não tem run.`

#### Scenario: Agente com run

- **WHEN** a pessoa abre o agente `bc-1` e a resposta traz `name` `Acrescentar health check`, `url` `https://cursor.com/agents/bc-1` e `latestRunId` `run-1`
- **THEN** o pedido seguinte é `GET /v1/agents/bc-1/runs/run-1` e o estado visível não contém o segredo

#### Scenario: Agente sem run

- **WHEN** a resposta do agente não traz `latestRunId`
- **THEN** não há stream e o aviso é `Este agente ainda não tem run.`

### Requirement: Stream só com a tela visível

Run `CREATING`, `RUNNING` ou `WAITING_FOR_BACKGROUND_WORK` SHALL abrir um único `GET /v1/agents/{id}/runs/{runId}/stream` enquanto a tela está visível. Sair da tela SHALL fechar esse stream. Voltar SHALL reconectar com o header `Last-Event-ID` igual ao último id recebido. O leitor SHALL NOT interpretar o formato desse id. Run terminal na leitura inicial SHALL NOT abrir stream.

#### Scenario: Run ativa abre o stream

- **WHEN** a run lida está `RUNNING` e a tela fica visível
- **THEN** há um `GET` do stream dessa run, com `Accept: text/event-stream`, e não há segundo stream

#### Scenario: Sair fecha e voltar manda o id

- **WHEN** o último id recebido é `1713033006000-0`, a pessoa sai da tela e volta
- **THEN** o stream aberto ao sair está fechado e o novo pedido manda `Last-Event-ID` `1713033006000-0`

#### Scenario: Run já terminada não abre stream

- **WHEN** a run lida está `FINISHED`
- **THEN** não há `GET` do stream

### Requirement: Texto e ferramenta

`assistant` SHALL acrescentar `text` ao balão. `tool_call` com o mesmo `callId` SHALL atualizar a mesma linha. `running` SHALL aparecer como `em curso` e `completed` como `concluída`, seguidos do `name`. `thinking`, `heartbeat` e `interaction_update` SHALL NOT criar linha. `result.text`, quando vier, SHALL substituir o balão e SHALL encerrar o ao vivo.

#### Scenario: Delta e ferramenta

- **WHEN** chegam `assistant` com `text` `Vou acrescentar `, outro `assistant` com `text` `o health check.` e dois `tool_call` do `callId` `call-1`, primeiro `read_file` `running` e depois `completed`
- **THEN** o balão é `Vou acrescentar o health check.` e a linha fica `concluída` `read_file`

#### Scenario: Evento ignorado

- **WHEN** chega `thinking`, `heartbeat` ou `interaction_update`
- **THEN** o balão e as linhas de ferramenta continuam iguais

#### Scenario: Resultado substitui o balão

- **WHEN** chega `result` com `status` `FINISHED` e `text` `Health check em /health, com teste.`
- **THEN** o balão é esse texto, a etiqueta é `Concluída` e o stream dessa run fecha

### Requirement: Estado, branch e pull request

`CREATING` SHALL aparecer como `Preparando`, `RUNNING` e `WAITING_FOR_BACKGROUND_WORK` como `Trabalhando`, `FINISHED` como `Concluída`, `CANCELLED` como `Cancelada`, e `ERROR` e `EXPIRED` como `Falhou`. Run ativa SHALL mostrar `Esta run está em curso. Você pode mandar uma continuação quando ela terminar, ou cancelar agora.` O complemento ativo SHALL ser o último segmento de `repos[0].url` e, com `startingRef`, `·` mais esse valor. `git.branches[0].branch` SHALL aparecer na linha monoespaçada. `durationMs` de run terminal SHALL aparecer em minutos inteiros a partir de 60000 e em segundos inteiros abaixo disso. A primeira `prUrl` SHALL aparecer sem `http://` nem `https://`.

#### Scenario: Acompanhando

- **WHEN** a run está `RUNNING`, o repositório é `https://github.com/loja/loja-api` com `startingRef` `main` e `git.branches[0].branch` é `cursor/health-a1b2`
- **THEN** a tela mostra `Trabalhando`, a frase da run em curso, `loja-api · main` e `cursor/health-a1b2`

#### Scenario: Concluída com duração e pull request

- **WHEN** a run está `FINISHED`, `durationMs` é `120000` e `prUrl` é `https://github.com/loja/loja-api/pull/128`
- **THEN** a etiqueta é `Concluída`, o complemento é `2 min` e o link visível é `github.com/loja/loja-api/pull/128`

#### Scenario: Duração em segundos

- **WHEN** a run terminal tem `durationMs` `12357`
- **THEN** o complemento é `12 s`

#### Scenario: Espera de fundo continua ativa

- **WHEN** a run está `WAITING_FOR_BACKGROUND_WORK`
- **THEN** a etiqueta é `Trabalhando` e `Cancelar run` está visível

### Requirement: Ao vivo expirado e sem rede

`410` ou código `stream_expired` SHALL ler a run, SHALL mostrar `O ao vivo expirou. Mostrando o resultado já gravado.` e SHALL NOT abrir outro stream. `400` com `invalid_last_event_id` SHALL reconectar uma vez sem `Last-Event-ID`. Queda de transporte SHALL reconectar uma vez com o último id. Se essa tentativa falhar, o conteúdo já mostrado SHALL permanecer e o aviso SHALL ser `Sem rede. Ao voltar a conexão, a tela busca de novo.` A tentativa seguinte SHALL esperar a tela voltar a ficar visível.

#### Scenario: Retenção vencida

- **WHEN** o stream responde `410` com código `stream_expired` e a run lida está `FINISHED` com `result` `Health check em /health, com teste.`
- **THEN** o balão é esse texto, o aviso é `O ao vivo expirou. Mostrando o resultado já gravado.` e não há outro stream

#### Scenario: Id recusado

- **WHEN** a reconexão responde `400` com código `invalid_last_event_id`
- **THEN** há um novo `GET` do stream sem `Last-Event-ID` e não há terceiro pedido por causa desse código

#### Scenario: Volta sem rede

- **WHEN** a tela já mostra `Trabalhando` e um balão, a pessoa sai e a volta falha por transporte
- **THEN** o balão permanece e o aviso é `Sem rede. Ao voltar a conexão, a tela busca de novo.`

### Requirement: Continuação

Prompt em branco, só com espaços, ou run ativa SHALL NOT gerar `POST /v1/agents/{id}/runs`. Prompt preenchido com run terminal SHALL mandar só `prompt.text`, sem `delivery` e sem outro campo. Esse texto é a mensagem escrita na conversa. Sucesso SHALL passar a acompanhar `run.id` da resposta, sem `Last-Event-ID`. `409` com `agent_busy` SHALL manter a run atual e SHALL mostrar `Este agente já está numa run. Cancele essa run para mandar outro prompt.`

#### Scenario: Enviar em run concluída

- **WHEN** a run está `FINISHED` e a pessoa envia `Cubra também o caso sem banco.`
- **THEN** o corpo tem `prompt.text` com esse texto, não tem outro campo, e a tela acompanha a run devolvida

#### Scenario: Campo vazio

- **WHEN** a run está `FINISHED` e o campo está em branco
- **THEN** não há `POST` e `Enviar` permanece desabilitado

#### Scenario: Run ativa não envia

- **WHEN** a run está `RUNNING` e o campo tem texto
- **THEN** não há `POST` e `Enviar` permanece desabilitado

#### Scenario: Agente ocupado

- **WHEN** o `POST` responde `409` com código `agent_busy`
- **THEN** a run na tela é a mesma e o aviso é `Este agente já está numa run. Cancele essa run para mandar outro prompt.`

### Requirement: Cancelar

`Cancelar run` SHALL aparecer só com run `CREATING`, `RUNNING` ou `WAITING_FOR_BACKGROUND_WORK` e SHALL chamar `POST /v1/agents/{id}/runs/{runId}/cancel`. Sucesso SHALL marcar `Cancelada`, SHALL fechar o stream e SHALL mostrar `Run cancelada.` A run cancelada SHALL NOT retomar. `409` com `run_not_cancellable` SHALL mostrar `Essa run já não pode ser cancelada.`

#### Scenario: Cancelar run ativa

- **WHEN** a run `run-1` do agente `bc-1` está `RUNNING` e a pessoa cancela
- **THEN** o pedido é `POST /v1/agents/bc-1/runs/run-1/cancel`, a etiqueta fica `Cancelada`, o aviso é `Run cancelada.` e o stream fecha

#### Scenario: Run terminal não cancela

- **WHEN** a run está `FINISHED`
- **THEN** `Cancelar run` não está visível e não há `POST` de cancelamento

#### Scenario: Já não pode cancelar

- **WHEN** o cancelamento responde `409` com código `run_not_cancellable`
- **THEN** o aviso é `Essa run já não pode ser cancelada.` e não há outro cancelamento

### Requirement: Limite nos dois POST

`429` no `POST` de continuação e no `POST` de cancelamento SHALL esperar `Retry-After` quando for um inteiro de segundos. Sem ele, SHALL esperar até `X-RateLimit-Reset` em unix, com o relógio injetado. SHALL haver uma segunda tentativa. A segunda `429`, ou um `429` sem os dois headers, SHALL NOT gerar terceiro pedido e o aviso SHALL ser `Muitos pedidos. Tentamos de novo em alguns segundos.` `GET` do agente, `GET` da run e o stream SHALL NOT repetir por `429`.

#### Scenario: Continuação espera e consegue

- **WHEN** o `POST` da continuação responde `429` com `Retry-After` `2` e a tentativa seguinte responde `200`
- **THEN** a espera é de 2 segundos, há um segundo `POST` e a tela acompanha a run nova

#### Scenario: Cancelamento sem header

- **WHEN** o `POST` de cancelamento responde `429` sem `Retry-After` e sem `X-RateLimit-Reset`
- **THEN** não há espera, não há segundo `POST` e o aviso é `Muitos pedidos. Tentamos de novo em alguns segundos.`

### Requirement: Abrir na web e voltar

Pedir para abrir na web SHALL expor `agent.url` e SHALL NOT fazer outro pedido. Voltar de uma run aberta pela linha da lista `Agentes` SHALL restaurar essa mesma lista e SHALL NOT pedir `GET /v1/agents`. Voltar de uma run aberta por uma conversa da tela `Repositório remoto` SHALL restaurar essa mesma configuração e essas mesmas conversas, e SHALL NOT pedir `GET /v1/agents`.

#### Scenario: Abrir na web

- **WHEN** a pessoa pede para abrir na web um agente cuja `url` é `https://cursor.com/agents/bc-1`
- **THEN** a ação expõe essa URL e não há outro pedido

#### Scenario: Volta para a lista

- **WHEN** a pessoa volta da run aberta pela linha da lista `Agentes`
- **THEN** a lista restaurada é a mesma e não há outro pedido da lista

#### Scenario: Volta para a configuração

- **WHEN** a pessoa volta da run aberta pela conversa `Acrescentar health check` na tela `Repositório remoto`
- **THEN** a tela é `Repositório remoto`, a configuração e essa conversa permanecem, e não há `GET /v1/agents`

### Requirement: Sem credencial e falha ao abrir

Abrir a run sem segredo no cofre SHALL abrir a tela da chave com o aviso `Entre com a sua chave para ver os agentes.` e SHALL NOT chamar a API. Status que não seja `200` na abertura, corpo ilegível ou falha de transporte SHALL mostrar `Não foi possível abrir o agente.` e SHALL NOT abrir stream.

#### Scenario: Sem chave

- **WHEN** a run é pedida com o cofre vazio
- **THEN** não há consulta, a tela pede a chave e o aviso é `Entre com a sua chave para ver os agentes.`

#### Scenario: Abertura falha

- **WHEN** `GET /v1/agents/{id}` responde `500`
- **THEN** não há stream e o aviso é `Não foi possível abrir o agente.`

### Requirement: Tela da run

O carregamento SHALL mostrar o título `Agente` e dois blocos. Com o agente lido, o título SHALL ser `agent.name`. O campo SHALL ter o rótulo `Continuação` e o placeholder `O que falta`. O botão SHALL ser `Enviar`, e `Enviar continuação` quando a etiqueta for `Falhou`. Run `CANCELLED` sem texto da API SHALL mostrar `A run parou no meio. Outra continuação abre uma run nova.` O aviso SHALL ficar no rodapé. O ícone `Abrir na web` SHALL aparecer quando `agent.url` existir.

#### Scenario: Carregando

- **WHEN** o agente ainda não chegou
- **THEN** o título é `Agente` e há dois blocos no lugar do texto

#### Scenario: Falha com o campo

- **WHEN** a etiqueta é `Falhou` e a API não trouxe texto
- **THEN** o balão é `A run terminou com erro antes de abrir o pull request.`, o campo `Continuação` está visível e o botão é `Enviar continuação`

#### Scenario: Cancelada sem texto

- **WHEN** a run está `CANCELLED` e a API não trouxe texto
- **THEN** o balão é `A run parou no meio. Outra continuação abre uma run nova.` e o botão é `Enviar`

### Requirement: Leitura do stream

O leitor SHALL aceitar um evento partido em mais de um pedaço. A linha de log SHALL ter método, caminho e status, e SHALL NOT ter o segredo, `Authorization` nem o corpo do evento.

#### Scenario: Evento partido

- **WHEN** o primeiro pedaço termina no meio de `data:` e o segundo completa `{"text":"health"}` de um `assistant`
- **THEN** o texto entregue é `health` e não há evento na junção incompleta

#### Scenario: Log do stream

- **WHEN** o stream responde `200` e a chave é `crsr_segredo`
- **THEN** a linha tem método, caminho e status, e não tem o segredo, `Authorization` nem `data:`

### Requirement: Domínio sem Android

O arquivo de domínio da run e do leitor SHALL NOT importar `android`, `okhttp3`, `java.net` nem `javax.crypto`.

#### Scenario: Fonte da run

- **WHEN** o teste lê o fonte do domínio da run
- **THEN** o texto não contém esses quatro imports
