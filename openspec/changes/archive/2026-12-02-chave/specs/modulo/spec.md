## REMOVED Requirements

### Requirement: Abertura não oferece o produto

**Reason**: Sem credencial, a primeira tela passa a pedir a chave.
**Migration**: O caso de uso da chave substitui a abertura sem produto.

### Requirement: Tela em retrato e sem rede

**Reason**: `GET /v1/me` precisa da permissão `INTERNET`.
**Migration**: O manifesto continua em retrato, declara `INTERNET` e exclui a chave do backup.

### Requirement: Abertura nomeia o Remote-Agent

**Reason**: A frase da fundação sai junto com a abertura.
**Migration**: O título da tela da chave é `Remote-Agent`, coberto pelo requisito Tela da chave.

## ADDED Requirements

### Requirement: Abertura pede a chave

Sem credencial gravada, a primeira tela SHALL pedir a chave e SHALL NOT listar agente.

#### Scenario: Primeira tela

- **WHEN** não há credencial gravada
- **THEN** a tela pede a chave e não lista agente

### Requirement: Manifesto em retrato com internet

A activity SHALL ficar em retrato e o manifesto SHALL declarar `android.permission.INTERNET`.

#### Scenario: Manifesto com rede

- **WHEN** o manifesto é lido
- **THEN** a activity pede retrato e o manifesto declara `android.permission.INTERNET`
