<!-- github-issue: Matheus-Azevedo/cloud-agent#6 -->

## 1. Domínio e casos de uso

- [x] 1.1 Gravar a run aberta, as etiquetas e o leitor de SSE em `dev.remoteagent.domain`, sem Android, HTTP nem Keystore. Cobre os requisitos Estado, branch e pull request, Leitura do stream e Domínio sem Android, com um teste por cenário do leitor e o teste Fonte da run.
- [x] 1.2 Implementar `OpenRun` para ler o agente, a run, a ausência de `latestRunId`, a run terminal sem stream e a run ativa com um único stream. Cobre o requisito Abertura lê o agente e a run e o requisito Stream só com a tela visível, com um teste por cenário.
- [x] 1.3 Acumular `assistant`, atualizar `tool_call` pelo `callId`, ignorar `thinking`, `heartbeat` e `interaction_update`, e substituir o balão no `result`. Cobre o requisito Texto e ferramenta, com um teste por cenário.
- [x] 1.4 Fechar o stream ao sair, reconectar com `Last-Event-ID`, tratar `410`, `invalid_last_event_id` e a queda de transporte. Cobre o requisito Ao vivo expirado e sem rede, com um teste por cenário.
- [x] 1.5 Implementar `ContinueRun` e `CancelRun`: prompt vazio, run ativa, corpo sem `delivery`, `409 agent_busy`, cancelamento, run terminal e `409 run_not_cancellable`. Cobre os requisitos Continuação e Cancelar, com um teste por cenário.
- [x] 1.6 Esperar `Retry-After` ou `X-RateLimit-Reset` uma vez nos dois `POST`. `429` no `GET` e no stream não repete. Sem chave, voltar para a tela da chave. Abertura com falha não abre stream. Voltar restaura a lista e a web expõe `agent.url`. Cobre os requisitos Limite nos dois POST, Sem credencial e falha ao abrir e Abrir na web e voltar, com um teste por cenário.

## 2. Adaptador

- [x] 2.1 Ler o agente, a run e os eventos SSE, inclusive o evento partido. Cobre o requisito Leitura do stream, com o teste do cenário Evento partido.
- [x] 2.2 Montar `GET /v1/agents/{id}`, `GET` da run, o stream com `Accept: text/event-stream` e `Last-Event-ID`, `POST /v1/agents/{id}/runs` e o `POST` de cancelamento. O log continua método, caminho e status, sem o segredo e sem o corpo do evento. Cobre o cenário Log do stream.

## 3. Telas

- [x] 3.1 Desenhar a run com carregando, acompanhando, concluída, cancelada, falha, ocupado, ao vivo expirado e sem rede, repetindo `docs/design/agente.html` e a seção Agente de `docs/04-telas.md`. Cobre o requisito Tela da run, com um teste por cenário.
- [x] 3.2 A linha da lista abre a run. O sucesso de `POST /v1/agents` abre a mesma tela e deixa o estado criado. Voltar restaura a lista. O ícone abre `agent.url`. Cobre os requisitos modificados de `agentes` e de `novo`, com um teste por cenário.

## 4. Caderno

- [x] 4.1 Atualizar a frase de `docs/03-arquitetura-e-stack.md` para citar a run e o stream desta change.
