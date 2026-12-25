# ADR-005 — Stream na tela aberta e leitura da run

**Estado:** substituído pelo [ADR-007](ADR-007-so-workspace-agent.md)  
**Data:** 2026-12-01

## Contexto

A API entrega o andamento da run por Server-Sent Events. O stream do agente está em beta, fecha quando o app vai para o segundo plano e expira (`410 stream_expired`). Há também teto de streams abertos por chamador. Polling contínuo da lista gastaria o limite sem a pessoa estar olhando.

## Decisão

1. A tela do agente abre um único stream, `GET /v1/agents/{id}/runs/{runId}/stream`, da run que está na tela.
2. O leitor guarda o último `id` opaco e, ao reconectar, manda `Last-Event-ID`. Não interpreta o formato desse id.
3. `410` ou janela de retenção vencida faz o caso de uso ler `GET /v1/agents/{id}/runs/{runId}` e mostrar o estado terminal. Não fica repetindo o stream.
4. Fora dessa tela, não há stream. A lista só lê quando a pessoa abre ou puxa para atualizar.
5. Não há serviço em primeiro plano nem notificação nesta versão.

## Consequências

- Com a tela fechada, o texto não avança no aparelho. Ao voltar, a tela alcança o que a API ainda tiver.
- Steer e o stream longo do agente (`GET /v1/agents/{id}/stream`, que atravessa runs) ficam para um corte com requisito próprio.
- Um segundo stream na mesma tela pede outro ADR.

## Referências

- [02 — requisitos](../02-requisitos.md) (RF-005, RNF-003, RNF-008)
- [04 — telas](../04-telas.md)
