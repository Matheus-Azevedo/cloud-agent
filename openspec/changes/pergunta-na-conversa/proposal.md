## Why

Durante uma run, o agente pode perguntar com alternativas, como `Qual banco? Postgres / SQLite`. A run espera a resposta sem prazo. O chat do editor mostra um cartão com as opções. A Conversa do celular não mostra nada além de `Ao vivo`, e a run fica parada até alguém responder no computador.

**Depende da change `skills-na-run` do `../workspace-agent`**, que cria as rotas da pergunta. Em 30/12/2026 elas estão especificadas lá e ainda não estão no código.

## What Changes

- Enquanto a run está `running`, a Conversa também pede `GET /runs/{agentId}/pergunta` e mostra a pergunta pendente num cartão, com as opções que o processo enviou.
- A pessoa marca a opção e toca em `Continuar`, ou toca em `Pular`. O app envia `POST /runs/{agentId}/pergunta` e a run segue.
- A pergunta é a mesma do editor. Vale a primeira resposta. Se o editor respondeu antes, o cartão some e o app avisa.
- Com um `workspace-agent` sem essas rotas, a Conversa fica como está.

## Capabilities

### New Capabilities

- `pergunta`: a Conversa mostra a pergunta pendente da run e devolve a resposta.

### Modified Capabilities

Nenhuma.

## Impact

- Desenho: estados novos em `docs/design/conversa.html` e em `docs/04-telas.md`.
- Código em `app/`: a Conversa, `OpenConversation` e o cliente HTTP. Nenhuma biblioteca nova.
- O `workspace-agent` não muda nesta change.
- Não se implementa código até que seja pedido.

## Non-goals

- Criar as rotas da pergunta. Isso é da `skills-na-run`.
- Campo `Outro`, para escrever uma resposta fora das opções. O editor tem. No celular, a pessoa pula e escreve no prompt seguinte.
- Avisar da pergunta com o app fechado ou em Espaços e Espaço.
- Pergunta em conversa do Claude (`ext-`), que no celular é só leitura.
- Gravar no log a pergunta, as opções, a resposta ou o segredo.
