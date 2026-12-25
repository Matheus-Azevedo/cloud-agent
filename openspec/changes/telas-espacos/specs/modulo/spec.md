## ADDED Requirements

### Requirement: Abertura em Espaços

Sem máquina gravada, a primeira tela SHALL ser Conectar e SHALL NOT pedir `GET /pastas`. Com máquina gravada, a primeira tela SHALL ser Espaços e SHALL pedir `GET /pastas` pelo caminho em uso.

#### Scenario: Primeira abertura

- **WHEN** não há máquina gravada e o app abre
- **THEN** a tela é Conectar e não há `GET /pastas`

#### Scenario: Abertura com máquina gravada

- **WHEN** há máquina gravada com `Cabo` em uso e o app abre
- **THEN** a tela é Espaços e o pedido é `GET /pastas` no endereço do Cabo

## REMOVED Requirements

### Requirement: Abertura em Diretório local

**Reason**: Diretório local sai.
**Migration**: Requisito Abertura em Espaços.
