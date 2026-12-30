## MODIFIED Requirements

### Requirement: Espaço só leitura

Um espaço com `provider` `claude-extension`, ou com uma conversa cujo `agentId` começa com `ext-`, SHALL NOT mostrar `Nova conversa`, a não ser que chegue com `canSend` verdadeiro.

#### Scenario: Espaço do Claude sem provedor na resposta

- **WHEN** `GET /pastas` traz `Orion` só com `name` e `path`, e `GET /conversas` traz `ext-1` em `Orion`
- **THEN** Espaço lista a conversa e não mostra `Nova conversa`

#### Scenario: Claude ligado no computador

- **WHEN** `GET /pastas` traz `Orion` com `canSend` verdadeiro
- **THEN** Espaço mostra `Nova conversa`
