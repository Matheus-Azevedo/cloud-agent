## Context

A change `novo` cria o agente e para no estado Criado, sem `GET /v1/agents/{id}` e sem stream. A linha da lista também não abre a run. O desenho em `docs/design/agente.html` e a seção Agente de `docs/04-telas.md` já mostram carregamento, acompanhamento, run terminada, cancelada, falha, agente ocupado, ao vivo expirado e volta sem rede. A issue `05 — run` pede esses três atos juntos: acompanhar, continuar e cancelar.

A API, conferida para esta change em `https://docs.grok.com/build/agents-window/cloud-agent/api/endpoints`, descreve:

- `GET /v1/agents/{id}` devolve `name`, `url`, `repos[]` e `latestRunId`. O estado de execução não mora nesse objeto.
- `GET /v1/agents/{id}/runs/{runId}` devolve `status` (`CREATING`, `RUNNING`, `WAITING_FOR_BACKGROUND_WORK`, `FINISHED`, `ERROR`, `CANCELLED`, `EXPIRED`), `result` e `durationMs` na run terminal, e `git.branches[]` com `repoUrl`, `branch` e `prUrl`.
- `GET /v1/agents/{id}/runs/{runId}/stream` é SSE daquela run. Eventos usados: `status`, `assistant` (`text`), `tool_call` (`callId`, `name`, `status` `running` ou `completed`) e `result` (`status`, `text`, `durationMs`, `git`). O `id` do evento é opaco. Reconectar manda `Last-Event-ID`. `410` com `stream_expired` manda ler a run e não repetir o stream. `400` com `invalid_last_event_id` recusa um id que não é dessa run.
- `POST /v1/agents/{id}/runs` com só `prompt.text` abre outra run. Sem `delivery`. `409` com `agent_busy` quando já há run ativa. A resposta traz `run.id` e `run.status`.
- `POST /v1/agents/{id}/runs/{runId}/cancel` termina a run. `409` com `run_not_cancellable` quando ela já não pode ser cancelada.

O domínio não importa Android, HTTP nem Keystore (ADR-004). Um único stream da run que está na tela, fechado ao sair (ADR-005, RNF-008). O log continua só com método, caminho e status (RNF-002). `thinking`, `heartbeat` e `interaction_update` não entram na tela. O stream do agente fica de fora.

## Goals / Non-Goals

**Goals:**

- Abrir a tela de `docs/design/agente.html` pela linha da lista e pelo sucesso da criação.
- Ler o agente e a run, e manter um stream SSE só enquanto a tela está visível.
- Mostrar texto do assistente, cada ferramenta numa linha, o estado, a branch e o pull request quando `git` vier.
- Reconectar com `Last-Event-ID`. Em `410`, ler a run e parar o ao vivo.
- Continuar sem `delivery` e cancelar a run ativa.
- Testar o leitor de SSE, a espera de `429` e os cenários na JVM, sem rede e sem aparelho.

**Non-Goals:**

- Steer, `prompt.images`, MCP, modo plan e `GET /v1/agents/{id}/stream`.
- Serviço em primeiro plano, notificação e stream com a tela fechada.
- Lista de runs, uso de tokens e diff.
- Pastas, `workspace-agent` e Remote Control.
- Biblioteca nova e Navigation Compose. A sessão troca as telas.

## Decisions

1. O domínio ganha a run aberta (id do agente, id da run, nome, URL da web, status, texto, ferramentas, branch, URL de PR, duração e último id de evento) e o leitor de SSE. O leitor recebe texto, inclusive cortado no meio de uma linha, e devolve eventos. Não interpreta o formato do `id`. Não importa Android, HTTP nem Keystore. `thinking`, `heartbeat` e `interaction_update` são ignorados.
2. O vocabulário de `docs/design/README.md` continua valendo. `WAITING_FOR_BACKGROUND_WORK` usa `Trabalhando` e conta como run ativa. `EXPIRED` usa `Falhou`. `CREATING` é `Preparando`, `RUNNING` é `Trabalhando`, `FINISHED` é `Concluída`, `CANCELLED` é `Cancelada`, `ERROR` é `Falhou`. Ferramenta `running` é `em curso` e `completed` é `concluída`. A linha mostra essa etiqueta e o `name` público da API. O mesmo `callId` atualiza a mesma linha. Argumento e resultado da ferramenta não viram frase: a API não manda o verbo do mockup.
3. Um caso de uso, `OpenRun`, lê o cofre. Sem segredo, devolve a chave com `Entre com a sua chave para ver os agentes.` Com segredo, devolve a tela carregando e pede `GET /v1/agents/{id}`. Sem `latestRunId`, o título é `name` e o aviso é `Este agente ainda não tem run.` Não há stream. Com run, pede `GET` dessa run e, se o status ainda for ativo, abre o stream. Status terminal mostra a run lida e não abre stream.
4. Sair da tela fecha o stream. Voltar para ela reconecta com `Last-Event-ID` quando houver id guardado. `410` ou `stream_expired` lê `GET` da run, mostra o aviso `O ao vivo expirou. Mostrando o resultado já gravado.` e não abre outro stream. `400` com `invalid_last_event_id` esquece o id e reconecta uma vez sem o header. Outra falha dessa reconexão lê a run como no `410`. Queda de transporte com a tela visível reconecta uma vez com o último id. Se essa tentativa falhar, o texto que já estava fica e o aviso é `Sem rede. Ao voltar a conexão, a tela busca de novo.` Não há ciclo. A busca seguinte acontece ao voltar para a tela.
5. `assistant.text` acrescenta ao balão. `result.text`, quando vier, substitui o balão. `result` também atualiza status, duração e `git`, e encerra o ao vivo. Sem texto da API, run `CANCELLED` mostra `A run parou no meio. Outra continuação abre uma run nova.` e run `ERROR` ou `EXPIRED` mostra `A run terminou com erro antes de abrir o pull request.`
6. Run ativa mostra a frase `Esta run está em curso. Você pode mandar uma continuação quando ela terminar, ou cancelar agora.` O complemento é o último segmento de `repos[0].url` e, se houver `startingRef`, `·` mais esse valor. A branch empurrada em `git.branches[0].branch` aparece na linha monoespaçada. `durationMs` vira complemento só na run terminal: abaixo de 60000 ms, os segundos inteiros e ` s`; a partir disso, os minutos inteiros e ` min`. A primeira `prUrl` aparece sem o esquema `http://` ou `https://`.
7. `ContinueRun` recusa, sem `POST`, prompt em branco ou só com espaços, e também recusa enquanto o status for `CREATING`, `RUNNING` ou `WAITING_FOR_BACKGROUND_WORK`. O corpo válido é só `prompt.text`, sem `delivery`. Sucesso troca para a run nova e abre o stream dela sem `Last-Event-ID`. `409` com `agent_busy` mantém a run na tela e mostra `Este agente já está numa run. Cancele essa run para mandar outro prompt.` `CancelRun` só existe com run ativa. Sucesso marca `Cancelada`, fecha o stream e mostra `Run cancelada.` `409` com `run_not_cancellable` mostra `Essa run já não pode ser cancelada.`
8. `429` no `POST` de continuação e no `POST` de cancelamento espera `Retry-After` quando o valor é um inteiro de segundos. Sem ele, espera a diferença até `X-RateLimit-Reset` em unix, com o relógio já injetado na criação. Uma segunda tentativa. A segunda `429`, ou um `429` sem os dois headers, mostra `Muitos pedidos. Tentamos de novo em alguns segundos.` e para. `GET` do agente, `GET` da run e o stream não entram em ciclo de `429`.
9. O adaptador é o único que monta `https://api.cursor.com/v1/agents/{id}`, a run, o stream, o `POST` da continuação e o cancelamento. Manda `Authorization: Bearer`. O stream pede `Accept: text/event-stream` e, ao reconectar, `Last-Event-ID`. O log reutiliza a linha já existente e não inclui o corpo do evento. Outro status, corpo ilegível ou falha na abertura mostram `Não foi possível abrir o agente.` e não deixam o segredo no estado.
10. A tela repete `docs/design/agente.html`. Carregando: título `Agente` e dois blocos. Depois: título `agent.name`. Campo `Continuação`, placeholder `O que falta`. Botão `Enviar`, trocado por `Enviar continuação` quando a etiqueta é `Falhou`. `Enviar` fica desabilitado com a run ativa ou com o campo em branco. `Cancelar run` só com run ativa. No progresso o botão troca o rótulo por um indicador e mantém a largura. O aviso fica no rodapé. O ícone `Abrir na web` aparece quando `agent.url` já chegou, também nos estados em que a galeria do mockup o omite: o texto de abertura desse arquivo diz que o ícone de canto abre o agente. O telefone de falha ganha o mesmo campo `Continuação` da run cancelada, porque sem ele não há prompt para enviar. Voltar restaura a lista guardada e não chama `GET /v1/agents`.
11. `AgentListActions.open` passa a abrir esta tela com o id da linha. O sucesso de `CreateAgent` deixa de usar `Session.Created` e abre a mesma tela com o id devolvido. A frase de `docs/03-arquitetura-e-stack.md` passa a citar a run e o stream.

## Risks / Trade-offs

- [A linha da ferramenta não repete «leu README.md»] → Esse texto é exemplo do mockup. A API manda `name` e `status`. A linha usa os dois, sem traduzir o argumento.
- [O telefone de falha não desenha o campo] → O requisito pede um prompt escrito. O campo é o mesmo da run cancelada.
- [Voltar não relê a lista] → A lista guardada permanece. Puxar para atualizar lê a conta de novo.
- [`WAITING_FOR_BACKGROUND_WORK` e `EXPIRED` não estão na tabela do vocabulário] → Usam `Trabalhando` e `Falhou`, que já existem na tela. Cancelar continua só na run ativa.
- [`429` no `GET` e no stream não espera] → Uma espera automática nesses pedidos reabriria o stream. O aviso de limite aparece e a próxima busca é ao voltar para a tela.
- [O balão pode crescer com o delta] → A tela mostra o texto acumulado. Não há outro pedido para buscar o miolo da run enquanto o stream segue.
