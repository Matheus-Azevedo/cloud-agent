# Requisitos

**Data:** 2026-12-01, revista em 2026-12-30 ([ADR-007](adr/ADR-007-so-workspace-agent.md))  
**Estado:** primeiro corte

Os requisitos descrevem comportamento. Detalhe de tela está em [04 — telas](04-telas.md). Stack e camadas estão em [03 — arquitetura](03-arquitetura-e-stack.md). O contrato do processo está em `workspace-agent/docs/`.

O app fala só com o `workspace-agent`. Todo pedido leva o segredo da máquina no header `Authorization: Bearer`.

## Funcionais

### RF-001 a RF-009 — Retirados

Chave, validação da conta, lista de agentes, criação na nuvem, acompanhamento por stream, continuação, cancelamento, modelos da nuvem e apagar a chave. Retirados pelo [ADR-007](adr/ADR-007-so-workspace-agent.md). Os números não são reaproveitados.

### RF-010 — Abertura

Sem máquina gravada, a primeira tela é Conectar e não há pedido. Com máquina gravada, a primeira tela é Espaços e o app pede `GET /pastas` pelo caminho em uso. Na abertura, o arquivo `credential.bin` de uma instalação anterior é apagado e `machine.bin` fica. Um `machine.bin` no formato antigo continua valendo, com o endereço no caminho que estava em uso.

### RF-011 — Máquina e caminhos

Em Conectar, a pessoa escolhe `Cabo`, `Wi-Fi` ou `Túnel`, informa o endereço e o segredo e toca em `Conectar`. Em `Cabo`, o endereço já vem `http://127.0.0.1:8765`. `401` diz `Segredo recusado.` e não grava. O endereço pode vir sem o esquema. Fora do cabo, o app usa e grava `https`, e no Wi-Fi só manda o segredo depois de o computador provar que o conhece ([ADR-008](adr/ADR-008-wifi-cifrado.md)). Com um `workspace-agent` de outra versão, o aviso é `O app e o computador estão em versões diferentes. Atualize os dois e suba o guia de novo, em Celular.`

A máquina tem um segredo e um endereço por caminho. A folha Máquina troca de caminho sem pedir o segredo, inclui ou edita um endereço e mostra qual caminho está `No ar`. Se o caminho em uso cai e outro responde, o app pergunta antes de trocar. `Trocar segredo` pede só o segredo, testa no caminho em uso e grava depois do `200`, sem mexer nos endereços. `Esquecer esta máquina` pede confirmação e apaga o segredo e os endereços.

### RF-012 — Espaços e conversas

`GET /pastas` traz os espaços e `GET /conversas` traz as conversas. Espaços mostra um cartão por espaço, com `Rodando` quando há run em andamento. Espaço mostra as conversas dele, com as que estão rodando primeiro e as outras agrupadas por dia. Puxar a lista repete a leitura. Sem espaço, a tela diz `Nenhum espaço ainda.` Sem conversa, diz `Nenhuma conversa neste espaço.` Sem resposta em nenhum caminho, mostra o aviso `O processo desta máquina não respondeu.`, `Tentar de novo` e `Trocar de caminho`.

### RF-013 — Nova conversa

`Nova conversa`, em Espaço, abre a conversa vazia. Com mais de um diretório no espaço, a folha `Onde começar` pergunta antes. Enviar pede `POST /runs` com o nome do espaço ou do diretório e o prompt. Diretório fora da lista, prompt vazio, falta da chave no processo e run que não começou têm cada um a sua frase. Outra recusa mostra o texto do computador, como o limite de uso da conta. Enviar de novo o mesmo texto depois de uma falha usa o mesmo id, e o computador não abre outra run.

### RF-014 — Conversa

A barra mostra o título, o espaço e a conta. A conversa mostra os prompts, a resposta do assistente e as ferramentas seguidas recolhidas numa linha, que abre ao toque. Enquanto a run está em andamento, a tela lê `GET /runs/{agentId}/{runId}` a cada 2 segundos e mostra `Ao vivo`. O prompt seguinte vai para `POST /runs/{agentId}`, na mesma conversa. `409` diz `Já existe uma run.` Sair volta para Espaço com a mesma lista, sem outro pedido.

Conversa do Claude recebe mensagens quando o espaço chega com `canSend` verdadeiro em `GET /pastas`. Nela, a tela lê também `GET /runs/{agentId}/permissao` e mostra um cartão com `Negar` e `Permitir`, que respondem em `POST /runs/{agentId}/permissao` com `id` e `allow`. Sem `canSend`, ela é só leitura: no lugar da caixa do prompt, a tela diz `Só leitura. Para enviar daqui, ligue “Claude pelo celular” na página Celular do Início.`

Quando a run faz uma pergunta, a tela lê `GET /runs/{agentId}/pergunta` junto com a run e mostra um cartão com as opções, ou um campo de texto quando não há opções, `Pular` e `Continuar`. A resposta vai para `POST /runs/{agentId}/pergunta`. Vale a primeira resposta, do celular ou do editor. Se o editor respondeu antes, o aviso diz `Essa pergunta já foi respondida.`

### RF-015 — Comandos da pasta

Um prompt que começa com `/` mostra os comandos da pasta que combinam, lidos em `GET /comandos`. Tocar num nome coloca esse comando no prompt. Sem comandos, a tela diz `Nenhum comando nesta pasta.`

### RF-016 — Modelo da run local

Em conversa nova, um chip na caixa do prompt abre a folha Modelo, lida em `GET /modelos`, com `Auto` em primeiro. Os parâmetros do modelo ficam na mesma folha. A escolha é gravada no processo com `POST /modelos` e vale para as novas conversas deste celular. A conversa já aberta segue com o modelo dela e não mostra o chip. Sem a chave gravada no processo, a folha pede para gravá-la no computador.

### RF-017 — Parar

Com a run em andamento, o controle de enviar vira `Parar` e pede `POST /runs/{agentId}/{runId}/cancel`. A conversa passa a cancelada. Run que já não pode parar diz `Essa run já não pode ser cancelada.`

## Não funcionais

### RNF-001 — Segredo da máquina no aparelho

O segredo e os endereços ficam em `machine.bin`, cifrados com uma chave do Android Keystore, no espaço privado do app. O alias é `dev.remoteagent.api-key`. Backup de nuvem e transferência de aparelho não incluem esse arquivo. A antiga chave da nuvem foi retirada pelo [ADR-007](adr/ADR-007-so-workspace-agent.md).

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

Stream SSE e `Last-Event-ID` da run de nuvem. Retirado pelo [ADR-007](adr/ADR-007-so-workspace-agent.md). Hoje a conversa lê a run a cada 2 segundos e não há serviço em primeiro plano. Trocar essa leitura por um stream fica para uma change futura, com outro ADR.
