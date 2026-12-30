## Why

Pelo Wi-Fi, o segredo e as conversas passam sem cifra. Um envio repetido depois de uma falha pode abrir duas runs e gastar crédito em dobro. O app também lê o motivo de uma recusa pelo texto, e uma recusa que ele não conhece aparece como computador fora do ar.

O lado do computador é a tarefa 20 da change `revisao-e-melhorias` do `../workspace-agent`, construída junto.

## What Changes

- Fora do cabo, o app usa só HTTPS. No Wi-Fi, o computador prova que conhece o segredo antes de o app o mandar.
- Cada envio leva um id. Repetir o mesmo texto depois de uma falha usa o mesmo id.
- O app usa as rotas `/v1` e decide pelo código do erro. Recusa sem frase própria mostra o texto do computador.
- **BREAKING**: o app exige um `workspace-agent` com a versão 1. Com um anterior, diz que as versões são diferentes.

## Capabilities

### New Capabilities

Nenhuma.

### Modified Capabilities

- `maquina`: endereço, prova do computador e aviso de versão.
- `conversa`: envio com id e motivo da recusa.

## Impact

- `data/api`, `OpenMachine`, `OpenSpaces`, `OpenConversation` e a configuração de rede do Android.
- Dependências só de teste: `mockwebserver` e `okhttp-tls`. O [ADR-008](../../../../docs/adr/ADR-008-wifi-cifrado.md) registra a decisão.

## Non-goals

- Ler QR code.
- Cifrar o conteúdo além do TLS da Cloudflare no túnel.
- Avisar dentro do app que uma versão nova existe.
