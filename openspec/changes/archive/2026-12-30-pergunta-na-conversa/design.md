## Context

A change `telas-espacos` trocou Diretório local por Máquina, Espaços, Espaço e Conversa. A Conversa lê `GET /runs/{agentId}/{runId}` a cada 2 segundos enquanto a run está `running`, mostra `Ao vivo`, recolhe as ferramentas e troca a seta de enviar por `Parar`.

O formato da pergunta está em `../workspace-agent/openspec/changes/skills-na-run/` (`design.md`, D1 a D3). `GET /runs/{agentId}/pergunta` responde:

```json
{
  "id": "pergunta-3",
  "title": "Antes de seguir",
  "questions": [{ "prompt": "Qual banco?", "options": ["Postgres", "SQLite"], "multiple": false }]
}
```

ou `204` sem pergunta, ou `404` para agente desconhecido. `POST` na mesma rota recebe `{"id", "answers"}`, com uma resposta por pergunta e na ordem, ou `{"id", "skip": true}`. Responde `200`, `409` quando o `id` já não é o pendente e `400` quando falta resposta.

## Goals / Non-Goals

**Goals:**

- A pessoa responde ou pula a pergunta pelo celular, e a run segue.
- Uma resposta do editor tira o cartão do celular.

**Non-Goals:**

- Os itens de Non-goals da `proposal.md`.

## Decisions

1. **Leitura.** O pedido da pergunta acompanha cada leitura da run, no mesmo intervalo de 2 segundos, e para junto com ela: ao sair da tela, com o app fora da tela ou quando a run termina.
2. **Versão antiga.** Um `workspace-agent` sem a rota responde `404`. O app trata como falta de pergunta, sem aviso, e não pede de novo enquanto essa conversa está aberta.
3. **Cartão.** Fica no fim da conversa, depois da última linha. Cada pergunta mostra o texto e as opções: uma escolha só, ou várias com `multiple`. O `title` aparece quando há mais de uma pergunta, como no editor.
4. **`Continuar` e `Pular`.** Marcar uma opção não envia. `Continuar` fica desligado até todas as perguntas terem escolha, o que evita envio por toque sem querer e serve igual para várias perguntas. `Pular` sempre pode ser tocado, para a run não ficar presa se nenhuma opção servir.
5. **Várias opções.** As escolhidas vão num texto só, separadas por vírgula e na ordem da lista, como a `skills-na-run` pede.
6. **Marcação.** As opções marcadas são ligadas ao `id`. A mesma pergunta relida mantém a marcação. Um `id` novo começa sem marcação.
7. **Resposta dada.** Depois do `200`, o cartão vira uma linha com a pergunta e a resposta. A linha `question` que o computador manda em `GET /runs/{agentId}/{runId}` traz só o texto, sem a resposta. Por isso o app guarda a resposta dada enquanto a conversa está aberta. Ao reabrir, mostra só a pergunta.
8. **`Parar`.** Continua disponível com o cartão na tela, menos durante o envio da resposta. Cancelar a run já pula a pergunta no computador.

## Risks / Trade-offs

- [`skills-na-run` mudar o formato antes de ser construída] → reler a change e o código dela antes do `code-spec.md`.
- [Editor e celular respondem ao mesmo tempo] → o `id` deixa só uma resposta valer. O celular recebe `409` e avisa.
- [A pessoa sai antes de responder] → a run continua esperando. Reabrir a conversa mostra a mesma pergunta, sem a marcação.
- [Um pedido a mais a cada 2 segundos] → só enquanto a run anda e a tela está visível.

## Migration Plan

Nada migra. Conversas sem pergunta permanecem como estão.

## Open Questions

Nenhuma.
