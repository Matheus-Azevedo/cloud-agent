## ADDED Requirements

### Requirement: Abertura em Diretório local

A primeira tela SHALL ser Diretório local. Sem endereço gravado, SHALL mostrar a escolha de `Cabo`, `Wi-Fi` e `Túnel` e SHALL NOT pedir `GET /pastas`. Com endereço gravado, SHALL pedir `GET /pastas` com esse segredo. Nenhum dos dois casos SHALL pedir a chave nem chamar `api.cursor.com`.

#### Scenario: Primeira abertura

- **WHEN** não há endereço gravado e o app abre
- **THEN** a tela é Diretório local com `Cabo`, `Wi-Fi` e `Túnel`, e não há `GET /pastas` nem pedido a `api.cursor.com`

#### Scenario: Abertura com máquina gravada

- **WHEN** há endereço gravado e o app abre
- **THEN** a tela é Diretório local e o pedido é `GET /pastas` com o segredo gravado

### Requirement: Abertura apaga a chave antiga

Na abertura, o arquivo `credential.bin` SHALL ser apagado se existir. O arquivo `machine.bin` SHALL permanecer.

#### Scenario: Instalação anterior com chave

- **WHEN** a pasta do app tem `credential.bin` e `machine.bin` e a chave antiga é descartada
- **THEN** `credential.bin` não existe mais e `machine.bin` continua lá

#### Scenario: Sem chave antiga

- **WHEN** a pasta do app não tem `credential.bin` e a chave antiga é descartada
- **THEN** nada falha e nenhum arquivo é criado

## REMOVED Requirements

### Requirement: Abertura pede a chave

**Reason**: O app deixa de usar a chave do Cursor (ADR-007).
**Migration**: Requisito Abertura em Diretório local.
