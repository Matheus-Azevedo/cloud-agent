# Code spec — `trocar-segredo`

Rastreio: RF-011, RNF-001, RNF-002 / tasks 2.1 e 2.2. Caminhos relativos a `app/src/main/kotlin/dev/remoteagent/`, lidos em 30/12/2026 no commit `5ddb953`.

## 1. Código atual (lido)

- `application/MachineSheet.kt` — passos `Paths`, `Address`, `Forget` e `Fallen`
- `application/OpenMachine.kt` — `saveAddress` testa e grava o endereço
- `application/SpacesForm.kt` — `downCopy` separa a recusa pelo aviso
- `ui/MachineSheetView.kt`, `ui/SpacesScreen.kt`, `ui/MainActivity.kt` — folha, tela de falha e chamadas em segundo plano

## 2. ANTES / DEPOIS

**ANTES (`SpacesScreen`, fase `Down`):** `Tentar de novo` e `Trocar de caminho`, também com o segredo recusado.
**DEPOIS:** com o segredo recusado, `Trocar segredo` vem primeiro, como principal.

**ANTES (`OpenMachine`):** trocar o segredo exige `forget` e `connect`.
**DEPOIS:** `saveSecret` testa o segredo no caminho em uso e troca só ele.

## 3. Arquivos impactados

| Path                                                                 | Alteração                                               |
| -------------------------------------------------------------------- | ------------------------------------------------------- |
| `application/MachineSheet.kt`                                        | editar — passo `Secret`, campo e `toString` sem segredo |
| `application/OpenMachine.kt`                                         | editar — `saveSecret`                                   |
| `application/SpacesForm.kt`                                          | editar — `refused`                                      |
| `ui/MachineSheetView.kt`, `ui/SpacesScreen.kt`, `ui/MainActivity.kt` | editar — botões, folha e gravação                       |

## 4. Testes

| Cenário                  | Teste                                                    |
| ------------------------ | -------------------------------------------------------- |
| Segredo gravado recusado | `MachineTest.refusedSecretOffersToReplaceIt`             |
| Computador sem resposta  | `MachineTest.noPathAnsweringOffersRetry`                 |
| Segredo novo aceito      | `MachineTest.newSecretIsSavedAndTheAddressesStay`        |
| Segredo novo recusado    | `MachineTest.secretThatIsNotAcceptedKeepsTheSavedOne`    |
| Voltar                   | `MachineTest.backFromTheSecretReturnsToWhereItWasOpened` |
| Segredo fora do log      | `MachineTest.formsDoNotPrintTheSecret`                   |

## 5. Riscos

- Folha Máquina mais alta em tela pequena → ela já rola; conferir no aparelho (3.2)

## 6. TBD

Nenhum.
