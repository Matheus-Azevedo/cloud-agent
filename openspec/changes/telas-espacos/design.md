## Context

Depois da change `remover-nuvem`, o app tem duas telas: Diretório local (raiz) e Conversa. Diretório local mostra numa rolagem só o caminho, `Atualizar`, `Desconectar`, o modelo, os diretórios e as conversas. `MachineStore` guarda um endereço, um segredo e um caminho em `machine.bin`. `Desconectar` apaga tudo.

O `workspace-agent` responde, pelo guia na porta 8765:

- `GET /pastas`: `{"folders":[{name, path}]}`, um item por espaço, com o nome do espaço e a raiz principal.
- `GET /conversas`: `{"conversations":[{agentId, runId, folder, status}]}`, onde `folder` é o nome do espaço.

Não há id do espaço, provedor, conta, cor, lista de diretórios, título nem data. A investigação de 25/12 mostrou que esses dados existem no disco do `workspace-agent` (`espaco.json`, `accounts.json`, `conversations.json`, `ai-title` nas sessões do Claude) e precisam de uma change lá.

## Goals / Non-Goals

**Goals:**

- Separar conexão, espaços, conversas e conversa em telas próprias, seguindo os mockups.
- Trocar de caminho sem perder o segredo.
- Aceitar os campos novos do `workspace-agent` sem depender deles.

**Non-Goals:**

- Mais de um computador, stream ao vivo, envio para conversa do Claude, gestão de espaço pelo celular.

## Decisions

1. **Navegação.** `Session` passa a ter `Connect`, `Spaces`, `Space` e `Conversation`. A folha Máquina é um estado de `Spaces`, `Space` e `Conversation` (`machineSheet`), não uma tela. `Voltar` em Conversa volta a Espaço, em Espaço volta a Espaços. Espaços é a raiz e não tem `Voltar`.
2. **Armazenamento da máquina.** `MachineTarget` vira `Machine(secret, addresses: Map<MachinePath, String>, active: MachinePath)`. `FileMachineStore` lê o formato antigo `{address, secret, path}` e o converte para o novo com o endereço no caminho que estava em uso. O arquivo continua `machine.bin`, com o mesmo alias do Keystore. `Esquecer esta máquina` apaga o arquivo.
3. **Estado dos caminhos.** Ao abrir a folha Máquina, o app pede `GET /pastas` em cada caminho com endereço, em paralelo, com prazo curto. Responder `200` é `No ar`. O caminho em uso mostra `Em uso`.
4. **Caminho que caiu.** Quando a leitura de Espaços falha no caminho em uso, o app testa os outros caminhos com endereço. Se algum responder, mostra a folha `O <caminho> não responde` com `Usar <outro>` e `Continuar no <caminho>`. Se nenhum responder, mostra `Tentar de novo` e `Trocar de caminho`. O app nunca troca sem perguntar.
5. **Campos opcionais.** `FoldersResponse` passa a ler, quando vierem:
   - em `/pastas`: `id`, `provider`, `account`, `accountName`, `color` e `dirs[] {name, path}`;
   - em `/conversas`: `space` (id do espaço), `title`, `updatedAt` (ISO 8601) e `account`.

   Sem `id`, o espaço é identificado pelo `name`. Sem `title`, a linha mostra o nome do diretório. Sem `updatedAt`, a lista fica na ordem recebida, sem os grupos por dia. Sem `dirs`, `Nova conversa` usa o espaço inteiro (`folder` = nome do espaço), como hoje.

6. **Espaço.** A lista filtra `/conversas` pelo espaço (`space` ou, na falta, `folder` igual ao nome). Ordena por `updatedAt` decrescente, com as que estão `running` primeiro. Os grupos são Hoje, Ontem, Esta semana e Antes.
7. **Conversa.** As ferramentas consecutivas viram uma linha `▸ N ferramentas`, que abre ao toque. O chip do modelo abre a folha Modelo com a lista de `GET /modelos` e grava com `POST /modelos`, como faz hoje o bloco de Diretório local. Com run em andamento, o botão de enviar vira `Parar` (`POST /runs/{agentId}/{runId}/cancel`). O título vem de `title` ou do primeiro prompt, cortado em uma linha.
8. **Componentes.** `ui/Selectors.kt` e `AnswerCard` continuam. As telas novas ficam em `ui/ConnectScreen.kt`, `ui/SpacesScreen.kt`, `ui/SpaceScreen.kt` e `ui/MachineSheet.kt`. `FoldersScreen.kt`, `FoldersForm.kt` e `OpenFolders.kt` saem no fim da change.

## Risks / Trade-offs

- [O `workspace-agent` ainda não manda os campos] → A tela cai nos padrões da decisão 5. O ganho completo depende da change de lá.
- [Testar três caminhos gasta rede] → Só ao abrir a folha e quando o caminho em uso falha. Prazo curto por pedido.
- [Converter `machine.bin` perde dados se falhar] → O app só regrava depois de ler o formato antigo com sucesso. Teste com o JSON antigo.
- [A folha Modelo vale para o processo, não para a conversa] → É o comportamento de hoje (`POST /modelos` grava a escolha do celular). A frase da folha diz que vale para a próxima mensagem.
