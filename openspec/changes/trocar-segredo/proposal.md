## Why

Quando a pessoa gera outro segredo no computador, o app diz que o gravado foi recusado, mas não tem onde digitar o novo. O único caminho é `Esquecer esta máquina`, que apaga também os três endereços.

## What Changes

- Com o segredo recusado, Espaços mostra `Trocar segredo` como botão principal.
- A folha Máquina ganha `Trocar segredo`, entre `Editar endereço` e `Esquecer esta máquina`.
- A folha pede só o segredo. O app grava o novo depois que o computador o aceita. Os endereços e o caminho em uso ficam.

## Capabilities

### New Capabilities

Nenhuma.

### Modified Capabilities

- `maquina`: requisito novo, Trocar segredo.

## Impact

- `MachineSheet`, `OpenMachine`, `SpacesForm`, `MachineSheetView`, `SpacesScreen` e `MainActivity`.
- Sem rota nova, sem biblioteca nova e sem mudança no `workspace-agent`.

## Non-goals

- Avisar o celular quando o segredo muda no computador.
- Ler o segredo por QR code.
