## Context

O app tem dois destinos. Repositório remoto fala com `https://api.cursor.com/v1` usando a chave colada pela pessoa e guardada em `credential.bin`. Diretório local fala com o `workspace-agent` pelo endereço e segredo guardados em `machine.bin`. A abertura lê `credential.bin`: sem chave mostra a tela Chave, com chave mostra Agentes. Diretório local só se abre a partir de Agentes, e `FoldersForm` carrega a lista de agentes para restaurá-la ao voltar.

O estado é uma máquina de estados (`Session`) montada à mão em `MainActivity`. Não há ViewModel, DI nem Navigation Compose. Os tipos de modelo (`ModelChoice`, `ModelParameter`, `ModelParameterValue`, `ModelParamSelection`) ficam em `CreateCatalog.kt`, a linha de parâmetro em `CreateForm.ParameterRow` e os composables `SelectorRow`, `Chevron`, `ModelRow` e `SwitchMark` em `CreateScreen.kt`. A tela local usa todos eles.

## Goals / Non-Goals

**Goals:**

- Tirar do app todo pedido a `api.cursor.com` e todo código que só serve a ele.
- Abrir o app em Diretório local, com ou sem endereço gravado.
- Manter o comportamento da parte local, os textos e o desenho.
- Apagar `credential.bin` de quem já usava o app.
- Deixar o caderno e as specs iguais ao código.

**Non-Goals:**

- Conversas por espaço e conta, histórico do Claude, stream ao vivo.
- Mudar o contrato com o `workspace-agent`.
- Parar o polling no `onStop`.
- Configurações da máquina.

## Decisions

1. **Diretório local é a raiz.** `Session` fica com `Folders` e `Conversation`. `FoldersForm` perde o campo `list`. `FoldersForm.asking()` não recebe argumento. `OpenFolders.prepare()` decide entre `Ask` e `Ready` pelo `MachineStore`, como já faz. `OpenFolders.close` sai. A falta de máquina no meio da conversa volta para `FoldersForm.asking()`. `ReadInstallation` sai e `MainActivity` abre com `openFolders.prepare()`, seguido de `load` quando há endereço.
2. **Sem `Voltar` na raiz.** `FoldersScreen` chama `AppBar` sem `onBack`. O voltar do sistema segue o padrão do Android e fecha a activity.
3. **Peças compartilhadas mudam de arquivo, não de forma.** Os tipos de modelo vão para `application/ModelChoice.kt`. `CreateForm.ParameterRow` vira `application/ParameterRow.kt`, com os mesmos campos, `switchedOn` e `flipped()`. `SelectorRow`, `Chevron`, `ModelRow` e `SwitchMark` vão para `ui/Selectors.kt`. `AppBar` perde `onSettings`, `onWeb` e os ícones que só eles usavam.
4. **Chave antiga.** `data/credencial/LegacyCredential.kt` recebe o arquivo e apaga `credential.bin` se existir. `MainActivity` chama no `onCreate`. As regras de backup continuam excluindo `credential.bin` e `machine.bin`. `AndroidKeystoreKeys` continua com o alias `dev.remoteagent.api-key`, porque `FileMachineStore` cifra com ele.
5. **O que sai.**
   - `data/api`: `MeClient`, `MeResponse`, `AgentsClient`, `AgentsResponse`, `CreateClient`, `CreateResponse`, `RunClient`, `RunResponse`.
   - `application`: `AccountLookup`, `ValidateKey`, `KeyForm`, `CredentialVault`, `DeleteKey`, `ReadInstallation`, `AgentCatalog`, `ListAgents`, `AgentsForm`, `AgentListActions`, `CreateCatalog`, `CreateForm`, `OpenCreate`, `RepositoryMemory`, `RunCatalog`, `RunForm`, `OpenRun`, `StreamPiece`, `OpenSettings`, `CloseSettings`, `SettingsForm`.
   - `domain`: `Account`, `Validation`, `Agent`, `Create`, `Run`.
   - `data/credencial`: `FileCredentialVault`.
   - `ui`: `KeyScreen`, `AgentsScreen`, `CreateScreen`, `RunScreen`, `SettingsScreen`.
   - Os testes que só cobrem esses arquivos.
6. **Testes que ficam e mudam.** `localSecret()` vai para `application/TestSecrets.kt`. `AndroidKeystoreSourceTest` ganha arquivo próprio. `DomainSourcesTest` lê a pasta por `Folder.kt` e confere `Folder.kt` e `Conversation.kt`. `FoldersTest` e `ConversationTest` deixam de montar `AgentsForm`. `BackupRulesTest` não muda.
7. **Caderno.** O ADR-007 registra que o app fala só com o `workspace-agent` por enquanto e substitui os ADR-001, ADR-003 e ADR-005. O ADR-006 perde a decisão dos dois destinos. Os mockups `chave.html`, `agentes.html`, `novo.html`, `agente.html` e `ajustes.html` saem de `docs/design/`, e `index.html` perde os links. Peças de `base.css` que só eles usavam ficam, para não mexer no desenho da tela local.

## Risks / Trade-offs

- [Quem já usava perde a lista da nuvem] → É a intenção desta change. A conta continua acessível em cursor.com.
- [Apagar o alias quebraria `machine.bin`] → O alias não muda e `AndroidKeystoreSourceTest` continua conferindo o nome.
- [Mover os componentes muda a tela local sem querer] → Os arquivos mudam de lugar com o mesmo corpo. A conferência visual fica no passo do aparelho.
- [Texto antigo sobra no caderno] → A tarefa de documentação procura `api.cursor.com`, `Cloud Agents`, `chave` e `Repositório remoto` em `README.md`, `AGENTS.md`, `docs/` e `openspec/config.yaml`.
