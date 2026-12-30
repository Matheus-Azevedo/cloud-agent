# ADR-007 — Só o workspace-agent

**Estado:** aceite  
**Data:** 2026-12-25

## Contexto

O app tinha dois destinos. Repositório remoto falava com a Cloud Agents API, em `https://api.cursor.com`, com a chave colada pela pessoa e guardada em `credential.bin`. Diretório local falava com o `workspace-agent`, pelo endereço e segredo guardados em `machine.bin`. A abertura pedia a chave antes de qualquer outra tela.

O próximo passo do produto é listar no celular as conversas do `workspace-agent` por espaço e conta, nas runs do Cursor e na extensão do Claude, abrir uma delas, mandar prompt e acompanhar ao vivo. A conexão direta com a nuvem não entra nesse caminho e prendia a abertura a uma chave do Cursor.

## Decisão

1. Por enquanto o app fala só com o processo irmão `../workspace-agent`. Não há pedido a `https://api.cursor.com`.
2. Este ADR substitui o [ADR-001](ADR-001-cliente-cloud-agents.md), o [ADR-003](ADR-003-chave-no-keystore.md) e o [ADR-005](ADR-005-stream-com-leitura-da-run.md). Ajusta o [ADR-006](ADR-006-programa-local.md): sai a decisão dos dois destinos.
3. A chave da plataforma fica só no `workspace-agent`, gravada na janela dele. O app não pede, não recebe e não guarda essa chave.
4. A abertura vai direto para Diretório local. Sem endereço gravado, mostra a escolha de `Cabo`, `Wi-Fi` e `Túnel`. Com endereço gravado, lista os diretórios. Diretório local é a tela raiz e não tem `Voltar`.

   > **Nota de 30/12/2026:** a change [`telas-espacos`](../../openspec/changes/archive/2026-12-30-telas-espacos/proposal.md) substituiu este item. Sem máquina gravada, a abertura é Conectar. Com máquina gravada, é Espaços, a tela raiz. O app continua falando só com o `workspace-agent`.

5. O Android Keystore cifra só `machine.bin`, com o endereço e o segredo da máquina. O alias continua `dev.remoteagent.api-key`, porque trocar o nome tornaria ilegível o `machine.bin` de quem já usa o app.
6. O arquivo `credential.bin` de uma instalação anterior é apagado na abertura. `machine.bin` fica.
7. A conversa da pasta continua lendo `GET /runs/{agentId}/{runId}` a cada 2 segundos. Acompanhar ao vivo fica para uma change futura, com outro ADR.
8. O pareamento do Remote Control, do app de iOS e do `/remote` continua fora.

## Consequências

- Saem as telas Chave, Agentes, Repositório remoto, Agente e Configurações, com os casos de uso, os clientes HTTP, o leitor de SSE e o cofre da chave.
- Quem já usava perde a lista de agentes de nuvem no celular. A conta continua acessível em cursor.com.
- Sem o `workspace-agent` rodando, o app não tem o que mostrar além da escolha do caminho e do aviso de processo sem resposta.
- Os requisitos RF-001 a RF-009 e os RNF da chave, do limite e do stream deixam de valer. O [02 — requisitos](../02-requisitos.md) marca essa retirada.

## Referências

- [01 — visão e escopo](../01-visao-e-escopo.md)
- [04 — telas](../04-telas.md)
- [05 — workspace agent](../05-programa-local.md)
- Change `openspec/changes/archive/2026-12-30-remover-nuvem/`
