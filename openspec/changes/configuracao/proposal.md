## Why

A tela Repositório remoto manda o objetivo e abre a run na hora. A issue `07 — melhorias`, ponto 3, pede a configuração em cima e as conversas embaixo: o objetivo sai na criação, e o prompt da pessoa é escrito dentro da conversa (RF-004, RF-006, RNF-004).

## What Changes

- A tela `Repositório remoto` mantém a configuração em cima e lista as conversas embaixo.
- A configuração continua pedindo repositório, branch opcional, o que o agente deve fazer e o interruptor `Abrir pull request ao terminar`, ligado por padrão.
- O modelo passa a um seletor fechado, com `Padrão da conta` primeiro. O seletor e os parâmetros do modelo escolhido ficam no mesmo bloco, e o pedido manda `model.params`. Fast é um interruptor. O padrão da conta continua omitindo `model`.
- O texto do campo `O que fazer` é o objetivo. O `POST /v1/agents` continua levando esse texto em `prompt.text`. Não há outro campo.
- **BREAKING** Criar não abre a run. A resposta entra como conversa na lista de baixo. A pessoa entra nela para escrever o prompt. Os prompts seguintes ficam nessa mesma tela e usam o `POST /v1/agents/{id}/runs` que já manda só `prompt.text`.
- O título e o botão continuam `Repositório remoto`. A lista da conta continua `Agentes`. A frase de abertura continua dizendo que a run acontece na nuvem.

## Capabilities

### New Capabilities

- Nenhuma.

### Modified Capabilities

- `novo`: a configuração fica na tela, Criar acrescenta a conversa na lista e entrar nela abre a run. O pedido de criação não ganha campo.
- `run`: o prompt escrito na conversa aberta por essa lista continua sendo a continuação. Voltar dessa abertura restaura a mesma tela de configuração.

## Impact

- Código em `app/`: o sucesso da criação permanece na tela e guarda a conversa no formulário. Entrar nela reusa a abertura da run. Nenhuma biblioteca nova.
- Desenho em `docs/design/novo.html`, `docs/design/README.md`, `docs/04-telas.md` e o RF-004 em `docs/02-requisitos.md`.
- O repositório `workspace-agent` não é editado.

## Non-goals

- Diretório local, persistência da conversa local, fluxo contínuo de tokens, cancelamento e Remote Control.
- Listar de novo os agentes da conta nesta tela. A lista de baixo mostra as conversas criadas enquanto a tela está aberta. Sair para `Agentes` e voltar começa sem essas linhas; os agentes continuam na lista da conta.
- Trocar o título `Agentes` ou a frase da nuvem.
- Inventar campo além de `prompt.text`.
