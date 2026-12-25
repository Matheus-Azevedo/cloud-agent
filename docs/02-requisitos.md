# Requisitos

**Data:** 2026-12-01, revista em 2026-12-25 ([ADR-007](adr/ADR-007-so-workspace-agent.md))  
**Estado:** primeiro corte

Os requisitos descrevem comportamento. Detalhe de tela está em [04 — telas](04-telas.md). Stack e camadas estão em [03 — arquitetura](03-arquitetura-e-stack.md). O contrato do processo está em `workspace-agent/docs/`.

O app fala só com o `workspace-agent`. Todo pedido leva o segredo da máquina no header `Authorization: Bearer`.

## Funcionais

### RF-001 a RF-009 — Retirados

Chave, validação da conta, lista de agentes, criação na nuvem, acompanhamento por stream, continuação, cancelamento, modelos da nuvem e apagar a chave. Retirados pelo [ADR-007](adr/ADR-007-so-workspace-agent.md). Os números não são reaproveitados.

### RF-010 — Abertura em Diretório local

A primeira tela é Diretório local. Sem endereço gravado, mostra a escolha de `Cabo`, `Wi-Fi` e `Túnel` e não faz pedido. Com endereço gravado, pede `GET /pastas` com o segredo gravado. Na abertura, o arquivo `credential.bin` de uma instalação anterior é apagado e `machine.bin` fica.

### RF-011 — Endereço da máquina

A pessoa escolhe `Cabo`, `Wi-Fi` ou `Túnel`, informa o endereço e o segredo e toca em `Usar esta máquina`. Em `Cabo`, o endereço já vem `http://127.0.0.1:8765`. O app grava os dois cifrados no aparelho. `Desconectar` apaga o endereço gravado e volta à escolha.

### RF-012 — Diretórios e conversas

Com endereço gravado, `GET /pastas` traz os diretórios e `GET /conversas` traz as conversas, cada uma com o diretório e o estado. `Atualizar` repete a leitura. Lista vazia diz `Nenhum diretório ainda.` e `Nenhuma conversa ainda.` Sem resposta, a tela mostra `O processo desta máquina não respondeu.` e oferece `Tentar de novo` e `Desconectar`.

### RF-013 — Abrir run num diretório

Tocar num diretório abre a conversa com o campo `Prompt`. Enviar pede `POST /runs` com o diretório e o prompt. `409` diz `Já existe uma run.` Diretório fora da lista, prompt vazio, falta da chave no processo e run que não começou têm cada um a sua frase.

### RF-014 — Conversa

A conversa mostra os prompts, a resposta do assistente e as ferramentas numa linha com o estado. Enquanto a run está em andamento, a tela lê `GET /runs/{agentId}/{runId}` a cada 2 segundos e mostra `Processando.` O prompt seguinte vai para `POST /runs/{agentId}`, na mesma conversa. Tocar numa conversa da lista abre essa conversa. Sair da conversa volta para Diretório local com a mesma lista, sem outro `GET /pastas`.

### RF-015 — Comandos da pasta

Um prompt que começa com `/` mostra os comandos da pasta que combinam, lidos em `GET /comandos`. Tocar num nome coloca esse comando no prompt. Sem comandos, a tela diz `Nenhum comando nesta pasta.`

### RF-016 — Modelo da run local

Diretório local tem um seletor de modelo lido em `GET /modelos`, com o padrão da conta em primeiro. Os parâmetros do modelo ficam no mesmo bloco. A escolha é gravada no processo com `POST /modelos`. Sem a chave gravada no processo, a tela pede para gravá-la no computador.

### RF-017 — Parar

Com a run em andamento, o controle de enviar vira `Parar` e pede `POST /runs/{agentId}/{runId}/cancel`. A conversa passa a cancelada. Run que já não pode parar diz `Essa run já não pode ser cancelada.`

## Não funcionais

### RNF-001 — Segredo da máquina no aparelho

O endereço e o segredo ficam em `machine.bin`, cifrados com uma chave do Android Keystore, no espaço privado do app. O alias é `dev.remoteagent.api-key`. Backup de nuvem e transferência de aparelho não incluem esse arquivo. A antiga chave da nuvem foi retirada pelo [ADR-007](adr/ADR-007-so-workspace-agent.md).

### RNF-002 — Segredo fora do projeto

O segredo da máquina não entra no repositório, no APK como constante, em `BuildConfig`, em recurso, em teste commitado nem em log. O log de HTTP registra método, caminho e status. O header `Authorization` e o prompt não entram.

### RNF-003 — Retirado

Limite de pedidos da nuvem (`429`, `Retry-After`). Retirado pelo [ADR-007](adr/ADR-007-so-workspace-agent.md).

### RNF-004 — Idioma

Texto da interface em português. Identificadores de código em inglês. Resposta de erro do processo vira uma frase em português. Código HTTP cru não é o texto principal.

### RNF-005 — O que o app é

O README diz: projeto não oficial, cliente do `workspace-agent`, chave da plataforma só no processo, sem vínculo com o Remote Control do iOS.

### RNF-006 — Licença e publicação

Licença Apache-2.0. O repositório é público. Não há chave nem segredo embutido para outras pessoas usarem.

### RNF-007 — Aparelho

`minSdk` 26. O app funciona em retrato. Uma janela estreita empilha os blocos. Girar o tablet permanece na mesma tela.

### RNF-008 — Retirado

Stream SSE e `Last-Event-ID` da run de nuvem. Retirado pelo [ADR-007](adr/ADR-007-so-workspace-agent.md). Hoje a conversa lê a run a cada 2 segundos e não há serviço em primeiro plano. Acompanhar ao vivo fica para uma change futura, com outro ADR.
