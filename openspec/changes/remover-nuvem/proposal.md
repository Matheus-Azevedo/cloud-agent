## Why

O próximo passo do produto é acompanhar pelo celular as conversas que já existem no `workspace-agent`, separadas por espaço e conta, nas runs do Cursor e na extensão do Claude. A conexão direta com a Cloud Agents API (`api.cursor.com`) não entra nesse caminho e hoje prende a abertura do app a uma chave do Cursor. Por enquanto o app fala só com o `workspace-agent`.

## What Changes

- **BREAKING** O app deixa de chamar `api.cursor.com`. Saem as telas Chave, Agentes, Repositório remoto, Agente (run de nuvem) e Configurações, com os casos de uso, os clientes HTTP, o leitor de SSE e o cofre da chave.
- A abertura vai direto para Diretório local. Sem endereço gravado, mostra a escolha de `Cabo`, `Wi-Fi` e `Túnel`. Com endereço gravado, lista os diretórios.
- Diretório local vira a tela raiz e perde o botão `Voltar`.
- Na abertura, o arquivo `credential.bin` de quem já usava o app é apagado. A chave do Keystore continua com o mesmo alias, porque também cifra `machine.bin`.
- O seletor de modelo e os componentes visuais que a tela local usa saem dos arquivos do fluxo de criação e ficam em arquivos próprios, sem mudar a aparência.
- O caderno passa a descrever um app que fala só com o `workspace-agent`. O ADR-007 substitui os ADR-001, ADR-003 e ADR-005.

## Capabilities

### New Capabilities

- Nenhuma.

### Modified Capabilities

- `modulo`: a abertura vai para Diretório local em vez de pedir a chave, e apaga a chave antiga.
- `pastas`: Diretório local é a raiz. Sai o requisito Voltar restaura a lista de agentes.
- `chave`, `agentes`, `novo` e `run`: todos os requisitos saem.

## Impact

- Código em `app/`: remoção de arquivos e ajuste de `MainActivity`, `Session`, `FoldersForm`, `OpenFolders`, `OpenConversation` e `Chrome`. Nenhuma biblioteca nova.
- Testes da nuvem saem. Os testes da parte local e os estruturais continuam e são ajustados.
- Caderno: `README.md`, `AGENTS.md`, `openspec/config.yaml`, `docs/01` a `docs/05`, `docs/README.md`, `docs/CONVENCOES-APP.md`, `docs/design/` e os ADR.
- O repositório `workspace-agent` não é editado. Rastreio: RF-001 a RF-009 e os RNF da chave e do stream deixam de valer.

## Non-goals

- Listar conversas por espaço e conta, ler o histórico do Claude ou acompanhar ao vivo. Isso fica para as próximas changes, junto com o `workspace-agent`.
- Mudar o contrato com o `workspace-agent` (`GET /pastas`, `GET /conversas`, `POST /runs`, `GET /runs/{agentId}/{runId}`, `POST /runs/{agentId}`, cancelar, comandos e modelos).
- Parar o polling da conversa no `onStop`.
- Tela de configurações da máquina.
- Remote Control.
