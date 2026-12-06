## Why

Criar o agente para no estado Criado e a linha da lista não abre a run (RF-005, RF-006, RF-007, RNF-008). A issue `05 — run` deixou acompanhar, continuar e cancelar para esta change.

## What Changes

- A linha da lista e o sucesso de `POST /v1/agents` abrem a tela de `docs/design/agente.html`. **BREAKING** para o requisito em que a linha não pedia `GET /v1/agents/{id}` e para o estado Criado, que não chamava stream.
- A tela lê o agente e a run em `latestRunId`. Enquanto está visível, um stream SSE da run mostra o texto do assistente, cada ferramenta numa linha e o estado. Branch e pull request aparecem quando a run trouxer `git`.
- Sair fecha o stream. Voltar reconecta com `Last-Event-ID`. `410` lê a run e para de tentar o ao vivo. Sem rede, o que já estava na tela permanece.
- Continuação chama `POST /v1/agents/{id}/runs` sem `delivery`. `409 agent_busy` oferece cancelar a run que já existe.
- Cancelar chama `POST /v1/agents/{id}/runs/{runId}/cancel`. A run cancelada não retoma. `409 run_not_cancellable` explica que essa run já não pode ser cancelada.
- `agent.url` abre no navegador do aparelho.

## Capabilities

### New Capabilities

- `run`: abrir a run, ler o stream enquanto a tela está visível, continuar e cancelar.

### Modified Capabilities

- `agentes`: tocar numa linha abre a run. O botão `Novo agente` continua abrindo o formulário.
- `novo`: o sucesso da criação abre a tela da run em vez do estado Criado que não pedia o agente.

## Impact

- Código em `app/`: domínio da run e dos eventos, casos de uso de abrir, acompanhar, continuar e cancelar, adaptadores de `GET /v1/agents/{id}`, `GET /v1/agents/{id}/runs/{runId}`, o stream SSE, `POST /v1/agents/{id}/runs` e o cancelamento, e a tela Agente. A lista e o sucesso da criação passam a abrir essa tela.
- Nenhuma biblioteca nova. OkHttp e Compose já estão no módulo.
- `openspec/specs/agentes/spec.md` e `openspec/specs/novo/spec.md` mudam no archive. O repositório irmão não muda.

## Non-goals

- Steer (`delivery: "steer"`) e o stream do agente `GET /v1/agents/{id}/stream`.
- Serviço em primeiro plano, notificação e stream com a tela fechada (RNF-008).
- Imagens no prompt, diff, merge, artefatos, editor e terminal.
- Pastas desta máquina e o `workspace-agent`.
- Remote Control, pareamento do iOS e o comando `/remote`.
