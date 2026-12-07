## Why

Tocar numa pasta mostra o prompt embaixo da lista, e o sucesso só deixa o aviso `Run aberta nesta pasta.` A pessoa não vê a resposta nem volta nessa conversa. A issue `07 — melhorias` pede a conversa na própria tela e a lista das que já existem (ADR-006, RNF-002).

## What Changes

- Tocar numa pasta abre uma tela de conversa. O primeiro prompt, a resposta e os prompts seguintes ficam nela. Enquanto a run trabalha, a tela mostra que está processando.
- A tela Esta máquina lista as conversas abaixo das pastas. Cada linha traz a pasta e o estado. Entram runs em andamento e as que já terminaram. A mesma pasta pode ter várias. Tocar na linha abre essa conversa.
- O app pede `GET /conversas` ao processo. **BREAKING** para o requisito em que o prompt aparecia na própria lista de pastas e o `201` só mostrava um aviso.
- Os nomes `Novo agente` e `Esta máquina` não mudam nesta change. A tela do repositório remoto também não.

## Capabilities

### New Capabilities

- `conversa`: abrir, ler, continuar e listar a conversa local de uma pasta.

### Modified Capabilities

- `pastas`: tocar numa pasta abre a conversa em vez de pedir o prompt na lista. O `201` não fica só no aviso.

## Impact

- Código em `app/`: tela da conversa, lista abaixo das pastas, leitura e continuação no processo. Nenhuma biblioteca nova.
- O processo irmão passa a responder `GET /conversas` com a pasta de cada run. Este repositório não contém esse código. Sem esse pedido, a lista fica vazia.
- A lista some quando o processo reinicia. Gravar a conversa em disco fica de fora.
- A run de nuvem, o seletor de modelo e os nomes Repositório remoto e Diretório local ficam de fora.

## Non-goals

- Renomear `Novo agente` e `Esta máquina`.
- Mudar a tela do repositório remoto.
- Persistir a conversa depois que o processo fecha.
- Fluxo contínuo de tokens. A leitura devolve o texto já reunido.
- Remote Control, pareamento do iOS e o comando `/remote`.
