## Why

Os dois destinos ainda se chamam `Novo agente` e `Esta máquina`, e a tela local ainda fala em pasta. A issue `07 — melhorias`, ponto 2, pede os nomes `Repositório remoto` e `Diretório local` (RNF-004).

## What Changes

- O botão da lista `Agentes` e o título da tela que ele abre passam de `Novo agente` a `Repositório remoto`.
- O botão da lista e o título da tela local passam de `Esta máquina` a `Diretório local`.
- Nessa tela, o texto que dizia pasta passa a dizer diretório: a frase de cadastro, o rótulo `Pastas`, `Nenhuma pasta ainda.`, `Run aberta nesta pasta.` e `Essa pasta não está na lista.`
- O título `Agentes`, o rótulo `Conversas` e a frase que diz que a run acontece na nuvem permanecem.

## Capabilities

### New Capabilities

- Nenhuma.

### Modified Capabilities

- `agentes`: os botões da lista pronta ou vazia passam a `Repositório remoto` e `Diretório local`. O título da lista continua `Agentes`.
- `novo`: o título do formulário passa a `Repositório remoto`. A frase da nuvem não muda.
- `pastas`: o título passa a `Diretório local` e as frases da tela passam a dizer diretório.
- `conversa`: o rótulo da lista de diretórios passa a `Diretórios`. O rótulo `Conversas` não muda.

## Impact

- Código em `app/`: rótulos e títulos já existentes. Nenhuma biblioteca nova. O campo do pedido continua `folder`. Os caminhos continuam `GET /pastas` e `POST /runs`.
- Desenho em `docs/design/` e na seção correspondente de `docs/04-telas.md`.
- O repositório `workspace-agent` não é editado.

## Non-goals

- Seletor de modelo, objetivo escrito antes de criar, conversas abaixo da configuração do repositório remoto, pull request, persistência, cancelamento e Remote Control.
- Renomear o processo irmão ou mudar o contrato da API.
- Trocar `Usar esta máquina` e `O processo desta máquina não respondeu.`
- Mudar o título `Agentes` ou o rótulo `Conversas`.
