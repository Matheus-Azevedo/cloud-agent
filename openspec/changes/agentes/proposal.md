## Why

Com a chave gravada, o app ainda abre Ajustes e não mostra os agentes da conta (RF-003). A issue da chave deixou essa lista para a change `agentes`.

## What Changes

- Com credencial, a abertura pede `GET /v1/agents?includeArchived=false` e mostra nome, estado e data, os mais recentes primeiro.
- Puxar atualiza a primeira página. `Mostrar mais` pede a seguinte enquanto existir `nextCursor`. A ausência de `nextCursor` é o fim.
- A lista tem os estados do mockup: carregando, com itens, vazia, erro com a lista que já estava e sem chave.
- Gravar a chave passa a abrir essa lista, com o aviso `Chave gravada neste aparelho.` **BREAKING** para o requisito da chave que abria Ajustes.
- Configurações continua acessível pelo ícone de engrenagem e ganha Voltar. Apagar a chave volta para a tela da chave.

## Capabilities

### New Capabilities

- `agentes`: listar a página atual da conta, atualizar, pedir a seguinte e mostrar os estados da tela.

### Modified Capabilities

- `chave`: o sucesso da validação abre a lista; apagar a chave avisa que é preciso entrar de novo para ver os agentes.

## Impact

- Código em `app/`: domínio do agente, caso de uso de listar, adaptador de `GET /v1/agents` e a tela Agentes. Configurações e a sessão passam a conviver com essa tela.
- Nenhuma biblioteca nova. OkHttp e Compose já estão no módulo.
- `openspec/specs/chave/spec.md` muda no archive. O repositório irmão não muda.

## Non-goals

- Criar agente, modelos, repositórios, acompanhamento, continuação, cancelamento e espera de `429` (RF-004 a RF-008, RNF-003, RNF-008).
- O botão `Novo agente` e a linha não abrem outra tela e não chamam outro endpoint.
- Remote Control, pareamento do iOS e o comando `/remote`.
