# Requisitos

**Data:** 2026-12-01  
**Estado:** primeiro corte

Os requisitos descrevem comportamento. Detalhe de tela está em [04 — telas](04-telas.md). Stack e camadas estão em [03 — arquitetura](03-arquitetura-e-stack.md).

Fonte da API, conferida em 2026-12-01:

- `https://docs.grok.com/build/agents-window/cloud-agent/api/endpoints`
- `https://docs.grok.com/build/agents-window/api`
- `https://docs.grok.com/build/agents-window/security/api-keys`

## Funcionais

### RF-001 — Guardar a chave

A pessoa cola a chave uma vez. O app grava no armazenamento cifrado do aparelho e não mostra o segredo de novo. Trocar a chave passa por apagar a atual.

### RF-002 — Validar a conta

Antes de gravar, o app chama `GET /v1/me`. Com sucesso, mostra o nome da chave e, quando a resposta trouxer, o e-mail. `401` não grava e diz que a chave não serve. `403` não grava e diz que a chave não tem permissão para esta API.

### RF-003 — Lista de agentes

Com chave gravada, `GET /v1/agents` traz a página mais recente. O pedido manda `includeArchived=false`. A pessoa puxa para atualizar e pede a página seguinte enquanto existir `nextCursor`. A ausência de `nextCursor` é o fim da lista. Cada linha mostra nome, estado do agente e data.

### RF-004 — Criar agente

A pessoa informa a URL do repositório e o que o agente deve fazer. A branch é opcional. O modelo é opcional: omitir o campo `model` deixa o padrão da conta. O interruptor de pull request manda `autoCreatePR`. O app chama `POST /v1/agents` com esse texto em `prompt.text` e lista a conversa abaixo da configuração. Entrar nela abre o agente. O prompt escrito nessa tela é a continuação, também em `prompt.text`.

`GET /v1/repositories` lista só GitHub. O app guarda essa lista na memória da sessão e não repete o pedido ao reabrir a tela. Para GitLab, Bitbucket, Azure DevOps e GitHub Enterprise Server, a pessoa cola a URL. Chave de service account pode receber lista vazia; a URL manual continua válida.

### RF-005 — Abrir e acompanhar

A tela do agente lê `GET /v1/agents/{id}` e a run em `latestRunId`. Enquanto a tela está visível, um stream SSE mostra texto do assistente, cada chamada de ferramenta numa linha (nome e estado) e o estado. Branch e URL de PR aparecem quando o campo `git` vier na run. A URL `agent.url` abre no navegador do aparelho.

### RF-006 — Continuação

A pessoa escreve outro prompt no mesmo agente. O app chama `POST /v1/agents/{id}/runs` sem o campo `delivery`. Se a API responder `409 agent_busy`, a tela explica que já existe uma run e oferece cancelar essa run.

### RF-007 — Cancelar

A pessoa cancela a run ativa com `POST /v1/agents/{id}/runs/{runId}/cancel`. A run cancelada não retoma. Outra continuação cria outra run. `409 run_not_cancellable` explica que essa run já não pode ser cancelada.

### RF-008 — Modelos

Na criação, `GET /v1/models` alimenta um seletor fechado. A primeira opção é o padrão da conta e omite `model` no corpo. As outras mandam `model.id`. O seletor e, quando o modelo traz parâmetros, esses parâmetros ficam no mesmo bloco. Os parâmetros saem em `model.params`, começando no valor padrão da API. Fast é um interruptor: ligado manda `true` e desligado manda `false`. Os outros parâmetros seguem em seletores.

### RF-009 — Apagar a chave

Em Configurações, apagar a chave remove o segredo do aparelho e volta para a tela da chave. A lista em memória some junto.

## Não funcionais

### RNF-001 — Segredo no aparelho

A chave fica cifrada com chave do Android Keystore, no espaço privado do app. Backup de nuvem e transferência de aparelho não incluem esse arquivo. Detalhe no [ADR-003](adr/ADR-003-chave-no-keystore.md).

### RNF-002 — Segredo fora do projeto

A chave não entra no repositório, no APK como constante, em `BuildConfig`, em recurso, em teste commitado nem em log. O log de HTTP registra método, caminho e status. O header `Authorization` não entra.

### RNF-003 — Limite de pedidos

Em `429`, o app espera `Retry-After`. Se esse header faltar, espera até `X-RateLimit-Reset`. Uma nova tentativa. A lista de repositórios respeita o teto baixo desse endpoint e não entra em ciclo automático.

### RNF-004 — Idioma

Texto da interface em português. Identificadores de código em inglês. Mensagem de erro da API vira uma frase em português. Código HTTP cru não é o texto principal.

### RNF-005 — O que o app é

Configurações e o README dizem: projeto não oficial, API em beta, chave de quem usa, plano com cloud agents necessário para iniciar agente, sem vínculo com o Remote Control do iOS.

### RNF-006 — Licença e publicação

Licença Apache-2.0. O repositório é público. Não há chave embutida para outras pessoas usarem.

### RNF-007 — Aparelho

`minSdk` 26. O app funciona em retrato. Uma janela estreita empilha os blocos.

### RNF-008 — Segundo plano

Ao sair da tela do agente, o stream fecha. Ao voltar, o app reconecta com `Last-Event-ID` ou lê a run. Não há serviço em primeiro plano nesta versão. Detalhe no [ADR-005](adr/ADR-005-stream-com-leitura-da-run.md).
