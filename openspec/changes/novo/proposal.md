## Why

A lista já mostra os agentes e o botão `Novo agente`, mas o toque não abre o formulário nem chama `POST /v1/agents` (RF-004, RF-008). A issue da lista deixou a criação para a change `novo`.

## What Changes

- `Novo agente` abre o formulário de `docs/design/novo.html`: URL, lista do GitHub, branch opcional, prompt, modelo e o interruptor de pull request. **BREAKING** para o requisito da lista em que esse botão não saía da tela.
- A lista de repositórios vem de `GET /v1/repositories`, uma vez por sessão, e não bloqueia a URL manual.
- Os modelos vêm de `GET /v1/models`. A primeira opção é o padrão da conta e omite `model`.
- `Criar` chama `POST /v1/agents` e, no sucesso, abre o estado Criado desse mockup. A run completa, o stream e a continuação ficam de fora.
- Validação da URL, recusa da API, limite e plano sem cloud agents aparecem no formulário, como no desenho.

## Capabilities

### New Capabilities

- `novo`: montar o pedido de criação, guardar a lista de repositórios na sessão e mostrar os estados do formulário e do agente criado.

### Modified Capabilities

- `agentes`: o botão `Novo agente` abre o formulário. A linha continua sem pedir o agente.

## Impact

- Código em `app/`: domínio do pedido, casos de uso de repositórios, modelos e criação, adaptadores de `GET /v1/repositories`, `GET /v1/models` e `POST /v1/agents`, e a tela Novo agente. A lista passa a abrir esse formulário.
- Nenhuma biblioteca nova. OkHttp e Compose já estão no módulo.
- `openspec/specs/agentes/spec.md` muda no archive. O repositório irmão não muda.

## Non-goals

- Acompanhar a run, stream, continuação, cancelamento e `GET /v1/agents/{id}` (RF-005 a RF-007, RNF-008).
- Imagens no prompt, parâmetros de modelo, vários repositórios, `env`, MCP, segredos, modo plan e nome enviado no corpo.
- Espera de `429` na lista de agentes. Nesta change a espera vale para o `POST` de criação. A lista de repositórios não entra em ciclo automático (RNF-003).
- Remote Control, pareamento do iOS e o comando `/remote`.
