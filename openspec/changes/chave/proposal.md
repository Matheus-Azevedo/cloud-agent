## Why

A fundação abre o app e não guarda credencial. Sem colar, validar e apagar a chave, a lista e a run não têm conta (RF-001, RF-002, RF-009, ADR-003). A issue `02 — chave` já reservou este corte e deixou a lista de fora.

## What Changes

- A primeira tela sem credencial pede a chave, confirma em `GET /v1/me` e só então grava.
- `401`, `403` e falha de rede não gravam. O segredo sai do campo depois do sucesso e não volta a aparecer.
- A chave fica cifrada com o Android Keystore, no espaço privado, fora de backup e de transferência (RNF-001, RNF-002).
- Ajustes mostra o nome da chave e o e-mail quando a resposta trouxer, e apagar remove o arquivo e volta para a tela da chave.
- O manifesto passa a declarar `INTERNET` e desliga o backup. **BREAKING** para o requisito da fundação que proibia essa permissão e o pedido de chave.

## Capabilities

### New Capabilities

- `chave`: colar, validar em `GET /v1/me`, guardar cifrada e apagar em Ajustes.

### Modified Capabilities

- `modulo`: sem credencial, a abertura pede a chave; o manifesto declara `INTERNET` e exclui o segredo do backup.

## Impact

- Código em `app/`: domínio da conta, casos de uso de validar e apagar, adaptador HTTP e adaptador de credencial, telas Chave e Ajustes.
- Dependências novas com requisito nesta change: OkHttp e kotlinx.serialization. Sem cliente da lista de agentes.
- `openspec/specs/modulo/spec.md` muda no archive. O repositório irmão não muda.

## Non-goals

- Lista, criação, acompanhamento, continuação e cancelamento (RF-003 a RF-008, RNF-003, RNF-008).
- A tela da lista que o mockup da chave mostra depois de gravar. Ela entra na change `agentes`.
- A chave do `workspace-agent` (ADR-006).
- Remote Control, pareamento do iOS e o comando `/remote`.
