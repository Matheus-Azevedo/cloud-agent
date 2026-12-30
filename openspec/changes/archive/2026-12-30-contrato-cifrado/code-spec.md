# Code spec — `contrato-cifrado`

Rastreio: RF-011, RF-013, RNF-001 / tasks 2.1 a 3.2. Caminhos relativos a `app/src/main/kotlin/dev/remoteagent/`, lidos em 30/12/2026 no commit `6b0100f`.

## 1. Código atual (lido)

- `data/api/FoldersClient.kt` — um cliente OkHttp, sem distinção de caminho, com prazo de 20 segundos
- `data/api/FoldersResponse.kt` — pedidos e leitura das respostas; `409` separado pelo texto `somente leitura`
- `application/OpenMachine.kt`, `OpenSpaces.kt`, `OpenConversation.kt` — conectar, listar e enviar
- `AndroidManifest.xml` — `usesCleartextTraffic="true"` para qualquer endereço

## 2. ANTES / DEPOIS

**ANTES (`FoldersClient.read`):** manda o pedido com o segredo direto ao endereço.
**DEPOIS:** em rede local, pede a prova primeiro e usa um cliente preso ao certificado.

**ANTES (`OpenConversation.send`):** o envio repetido é igual a um novo.
**DEPOIS:** leva o id da tentativa anterior com o mesmo texto.

**ANTES (`localRunFrom`, `continueFrom`):** código HTTP e texto.
**DEPOIS:** código do erro, com o texto do computador quando não há frase própria.

## 3. Arquivos impactados

| Path                                                                                             | Alteração                                          |
| ------------------------------------------------------------------------------------------------ | -------------------------------------------------- |
| `domain/MachineAddress.kt`, `data/api/MachineIdentity.kt`, `res/xml/network_security_config.xml` | criar — esquema do endereço, prova e regra de HTTP |
| `data/api/FoldersClient.kt`, `data/api/FoldersResponse.kt`, `application/FoldersCatalog.kt`      | editar — `/v1`, erros e `sendId`                   |
| `application/OpenMachine.kt`, `OpenSpaces.kt`, `SpacesForm.kt`, `Notices.kt`                     | editar — endereço e versões diferentes             |
| `application/OpenConversation.kt`, `ConversationForm.kt`                                         | editar — tentativa de envio                        |

## 4. Testes

| Cenário                       | Teste                                                                                                                        |
| ----------------------------- | ---------------------------------------------------------------------------------------------------------------------------- |
| Conectar pelo Wi-Fi           | `MachineTest.typedAddressIsSavedAsItIsUsed`, `MachineAddressTest`                                                            |
| Computador certo              | `MachineIdentityTest.provenComputerReceivesTheSecretOnlyAfterTheProof`                                                       |
| Computador no meio do caminho | `MachineIdentityTest.relayedProofIsRefusedAndTheSecretStaysHere`                                                             |
| Certificado trocado           | `MachineIdentityTest.changedCertificateFailsBeforeTheRequestLeaves`                                                          |
| Guia anterior                 | `MachineIdentityTest.computerWithoutEncryptionIsOutdatedAndAbsentIsDown`, `MachineTest.differentVersionsSaySoAndSaveNothing` |
| HTTP só no cabo               | `NetworkSecurityTest.onlyTheCableMayGoWithoutEncryption`                                                                     |
| Repetir depois de uma falha   | `ConversationTest.repeatedSendKeepsTheIdUntilItOpens`                                                                        |
| Limite de uso                 | `FoldersResponseTest.refusalWithoutAnOwnPhraseShowsTheOneFromTheComputer`                                                    |

A prova tem o mesmo vetor nos testes dos dois repositórios.

## 5. Riscos

- TLS do Android diferente do da JVM → teste no aparelho (4.2)
- Rajada de apertos de mão na leitura de 2 segundos → conferir no aparelho

## 6. TBD

Nenhum.
