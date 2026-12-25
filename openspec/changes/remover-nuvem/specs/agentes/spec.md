## REMOVED Requirements

### Requirement: Primeira página sem arquivados

**Reason**: A lista de agentes da nuvem sai do app (ADR-007).
**Migration**: As conversas da máquina aparecem em Diretório local (`conversa`).

### Requirement: Fim da lista e página seguinte

**Reason**: A lista de agentes da nuvem sai do app (ADR-007).
**Migration**: Nenhuma.

### Requirement: Atualizar substitui a página

**Reason**: A lista de agentes da nuvem sai do app (ADR-007).
**Migration**: `Atualizar` em Diretório local repete `GET /pastas` (`pastas`).

### Requirement: Lista vazia

**Reason**: A lista de agentes da nuvem sai do app (ADR-007).
**Migration**: Nenhuma.

### Requirement: Falha mantém a lista

**Reason**: A lista de agentes da nuvem sai do app (ADR-007).
**Migration**: Nenhuma.

### Requirement: Sem credencial volta para a chave

**Reason**: Não há chave no app (ADR-007).
**Migration**: Nenhuma.

### Requirement: Tela da lista

**Reason**: A tela Agentes sai do app (ADR-007).
**Migration**: A abertura vai para Diretório local (`modulo`).

### Requirement: Novo agente abre o formulário

**Reason**: Repositório remoto sai do app (ADR-007).
**Migration**: Nenhuma.

### Requirement: Configurações a partir da lista

**Reason**: A tela Configurações sai do app (ADR-007).
**Migration**: Nenhuma.

### Requirement: Barra de status não cobre o app

**Reason**: A tela Agentes sai do app (ADR-007).
**Migration**: Nenhuma.

### Requirement: Leitura do corpo

**Reason**: Não há pedido a `GET /v1/agents` (ADR-007).
**Migration**: Nenhuma.

### Requirement: Esta máquina abre as pastas

**Reason**: Diretório local passa a ser a primeira tela (ADR-007).
**Migration**: `modulo`, requisito Abertura em Diretório local.
