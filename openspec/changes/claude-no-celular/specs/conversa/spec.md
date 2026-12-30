## MODIFIED Requirements

### Requirement: Conversa só leitura

Conversa cujo `agentId` começa com `ext-`, num espaço sem `canSend` verdadeiro, SHALL mostrar `Só leitura. Para enviar daqui, ligue “Claude pelo celular” na página Celular do Início.` no lugar da caixa do prompt e SHALL NOT pedir `POST`. Envio que recebe `409` de só leitura SHALL mostrar o mesmo texto no aviso e SHALL manter o prompt no campo.

#### Scenario: Conversa do Claude

- **WHEN** a conversa `ext-1` abre num espaço com `canSend` falso
- **THEN** a tela mostra a resposta e `Só leitura. Para enviar daqui, ligue “Claude pelo celular” na página Celular do Início.`, sem a caixa do prompt

#### Scenario: Claude ligado no computador

- **WHEN** a conversa `ext-1` abre num espaço com `canSend` verdadeiro
- **THEN** a tela mostra a caixa do prompt, sem o chip do modelo

#### Scenario: Envio recusado

- **WHEN** a pessoa envia `revise o contrato` numa conversa nova e o `POST /runs` responde `409` de só leitura
- **THEN** o aviso mostra `Só leitura. Para enviar daqui, ligue “Claude pelo celular” na página Celular do Início.` e o campo continua com `revise o contrato`
