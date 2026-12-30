## ADDED Requirements

### Requirement: Envio com id

Cada envio SHALL levar um `sendId`. Enviar de novo o mesmo texto depois de uma falha SHALL usar o mesmo id. Texto diferente ou envio depois de um sucesso SHALL usar outro.

#### Scenario: Repetir depois de uma falha

- **WHEN** o envio fica sem resposta e a pessoa toca em `Enviar` com o mesmo texto
- **THEN** o segundo pedido leva o mesmo `sendId`

### Requirement: Motivo da recusa

O app SHALL escolher o aviso pelo código do erro. Um código sem frase própria SHALL mostrar o texto do computador.

#### Scenario: Limite de uso

- **WHEN** o envio é recusado com o texto `Limite de uso atingido.`
- **THEN** o aviso é `Limite de uso atingido.`, e não o de processo sem resposta
