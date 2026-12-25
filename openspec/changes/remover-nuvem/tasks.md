<!-- github-issue: Matheus-Azevedo/cloud-agent#13 -->

## 1. Peças compartilhadas

- [x] 1.1 Mover `ModelChoice`, `ModelParameter`, `ModelParameterValue` e `ModelParamSelection` para `application/ModelChoice.kt`, `CreateForm.ParameterRow` para `application/ParameterRow.kt`, e `SelectorRow`, `Chevron`, `ModelRow` e `SwitchMark` para `ui/Selectors.kt`, sem mudar o corpo. Mover `localSecret()` para `application/TestSecrets.kt` e `AndroidKeystoreSourceTest` para arquivo próprio. Os testes continuam verdes.

## 2. Diretório local como raiz

- [x] 2.1 Tirar `list: AgentsForm` de `FoldersForm`, `FoldersForm.asking()` sem argumento, `OpenFolders.prepare()` sem argumento e sem `close`. A falta de máquina na conversa volta para `FoldersForm.asking()`. Cobre o requisito Abertura em Diretório local, com os testes `firstVisitShowsTheAddressAndDoesNotCall` e `openingWithSavedMachineListsFolders`.
- [x] 2.2 `FoldersScreen` sem `Voltar`. Sair da conversa devolve a mesma lista sem outro `GET /pastas`. Cobre o requisito Diretório local é a raiz, com os testes `rootBarHasNoBack` e `leavingTheConversationKeepsTheList`.
- [x] 2.3 `LegacyCredential` apaga `credential.bin` na abertura e não toca em `machine.bin`. Cobre o requisito Abertura apaga a chave antiga, com os testes `discardRemovesTheOldKeyAndKeepsTheMachine` e `discardWithoutOldKeyDoesNothing`.

## 3. Remover a nuvem

- [x] 3.1 `Session` só com `Folders` e `Conversation`. `MainActivity` abre com `OpenFolders.prepare()` e perde clientes, stream, `onStart`/`onStop` da run, `openWeb` e configurações. `AppBar` perde `onSettings` e `onWeb`.
- [x] 3.2 Apagar telas, casos de uso, clientes, domínio e cofre da nuvem listados no design, com os testes que só cobrem esses arquivos. `DomainSourcesTest` passa a ler a pasta por `Folder.kt`. Nenhum arquivo em `app/src/main` contém `api.cursor.com`.
- [x] 3.3 `./gradlew test` verde, com o `ktlintCheck`.

## 4. Caderno

- [x] 4.1 ADR-007 substitui ADR-001, ADR-003 e ADR-005, e o ADR-006 perde os dois destinos. Atualizar `README.md`, `AGENTS.md`, `openspec/config.yaml`, `docs/01` a `docs/05`, `docs/README.md` e `docs/CONVENCOES-APP.md`.
- [x] 4.2 Tirar de `docs/design/` os mockups `chave.html`, `agentes.html`, `novo.html`, `agente.html` e `ajustes.html`, e os links em `index.html` e no `README.md` do desenho.
