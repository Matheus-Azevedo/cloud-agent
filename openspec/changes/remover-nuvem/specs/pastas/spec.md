## ADDED Requirements

### Requirement: Diretório local é a raiz

Diretório local SHALL ser a tela raiz e SHALL NOT mostrar `Voltar` na barra. Sair da conversa SHALL voltar para Diretório local com a mesma lista, sem outro `GET /pastas`.

#### Scenario: Barra da raiz

- **WHEN** Diretório local está aberto
- **THEN** a barra mostra o título `Diretório local` e não mostra `Voltar`

#### Scenario: Volta da conversa

- **WHEN** a pessoa sai da conversa de `Neoron Direct`
- **THEN** a tela é Diretório local com os mesmos diretórios e não há outro `GET /pastas`

## REMOVED Requirements

### Requirement: Voltar restaura a lista de agentes

**Reason**: A lista de agentes sai do app e Diretório local é a raiz (ADR-007).
**Migration**: Requisito Diretório local é a raiz.
