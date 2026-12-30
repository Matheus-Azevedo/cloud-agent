# Workspace agent

**Data:** 2026-12-01, revista em 2026-12-25  
**Estado:** aceite  
**Projeto:** [`../../workspace-agent`](../../workspace-agent/README.md)  
**Decisão:** [ADR-006](adr/ADR-006-programa-local.md), [ADR-007](adr/ADR-007-so-workspace-agent.md)

O processo que executa na pasta desta máquina é outro repositório, `workspace-agent`, irmão deste. Os dois andam juntos. Este app não contém o código dele.

O app fala só com esse processo. No cabo, em `http://127.0.0.1:8765`. Em casa, no endereço da rede local, por HTTPS ([ADR-008](adr/ADR-008-wifi-cifrado.md)). Fora de casa, no endereço do túnel que o processo ligou. O segredo é o da página Celular. A chave da plataforma fica lá. A conversa já aberta no editor continua no Cursor daqui.

O app usa `GET /pastas`, `GET /conversas`, `POST /runs`, `GET /runs/{agentId}/{runId}`, `POST /runs/{agentId}`, `POST /runs/{agentId}/{runId}/cancel`, `GET` e `POST /runs/{agentId}/pergunta`, `GET` e `POST /runs/{agentId}/permissao`, `GET /comandos`, `GET /modelos` e `POST /modelos`, todas com o prefixo `/v1`. O erro vem em JSON, com `code` e `message`. Cada pedido diz a versão do app em `User-Agent: cloud-agent/0.1.0`. O caderno do processo, o fluxo e os requisitos estão em `workspace-agent/docs/`.
