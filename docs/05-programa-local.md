# Workspace agent

**Data:** 2026-12-01  
**Estado:** aceite  
**Projeto:** [`../../workspace-agent`](../../workspace-agent/README.md)  
**Decisão:** [ADR-006](adr/ADR-006-programa-local.md)

O processo que executa na pasta desta máquina é outro repositório, `workspace-agent`, irmão deste. Os dois andam juntos. Este app não contém o código dele.

Quando o app oferecer o destino desta máquina, fala só com esse processo. Em casa, no endereço da rede local. Fora de casa, no endereço do túnel que o processo ligou. A chave da plataforma fica lá. A conversa já aberta no editor continua no Grok Build daqui.

O caderno do processo, o fluxo e os requisitos estão em `workspace-agent/docs/`.
