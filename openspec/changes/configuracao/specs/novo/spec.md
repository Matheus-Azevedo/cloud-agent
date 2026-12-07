## MODIFIED Requirements

### Requirement: Pedido com o padrão da conta

Com a opção `Padrão da conta`, o `POST /v1/agents` SHALL omitir `model`. O corpo SHALL ter `prompt.text` com o texto de `O que fazer`, um único `repos[0].url` e `autoCreatePR`, e SHALL NOT ter outro campo além de `prompt`, `repos` e `autoCreatePR`. Branch preenchida SHALL ir em `repos[0].startingRef`. Branch em branco SHALL omitir `startingRef`. O estado SHALL NOT conter o segredo.

#### Scenario: Padrão da conta e branch

- **WHEN** a pessoa cria com URL `https://github.com/loja/loja-api`, branch `main`, objetivo `Acrescente um health check em /health.` e o interruptor ligado, na opção `Padrão da conta`
- **THEN** o corpo tem esse texto em `prompt.text`, essa URL, `startingRef` `main` e `autoCreatePR` true, não tem `model` nem outro campo, e o estado visível não contém o segredo

#### Scenario: Branch em branco

- **WHEN** a branch está em branco e o restante do pedido é válido
- **THEN** `repos[0]` tem a URL e não tem `startingRef`

#### Scenario: Modelo escolhido

- **WHEN** a pessoa escolhe o modelo de id `composer-2` e nome `Composer 2`
- **THEN** o corpo tem `model.id` `composer-2` e não tem `model.params`

#### Scenario: Interruptor desligado

- **WHEN** a pessoa desliga `Abrir pull request ao terminar` e cria
- **THEN** `autoCreatePR` é false

### Requirement: Agente criado

Resposta `200` ou `201` com `agent.id` SHALL permanecer na tela `Repositório remoto` e SHALL acrescentar uma conversa com `agent.name` no fim da lista abaixo da configuração. Essa resposta SHALL NOT abrir a run e SHALL NOT pedir `GET /v1/agents/{id}`. A frase `A run vai instalar o ambiente antes de editar o repositório.` e o aviso `Agente criado.` SHALL NOT aparecer. Repositório, branch, objetivo, modelo e interruptor SHALL permanecer como estavam.

#### Scenario: Sucesso lista a conversa

- **WHEN** o `POST` responde `201` com `agent.id` `bc-1` e `agent.name` `Acrescentar health check`
- **THEN** a tela continua `Repositório remoto`, a lista mostra `Acrescentar health check`, não há `GET /v1/agents/bc-1` e não há a frase nem o aviso do estado criado

#### Scenario: Segunda conversa

- **WHEN** um segundo `POST` responde `201` com `agent.id` `bc-2` e `agent.name` `README de instalação`
- **THEN** a lista mostra `Acrescentar health check` e depois `README de instalação`

### Requirement: Tela do formulário

O formulário SHALL mostrar o título `Repositório remoto`, a frase `Diga o repositório e o que o agente deve fazer. A run acontece na nuvem.`, os rótulos `Repositório`, `Branch`, `O que fazer` e `Abrir pull request ao terminar`, a ajuda `GitHub, GitLab, Bitbucket ou Azure DevOps.` quando a lista já está pronta, a ajuda `Opcional. Em branco, vale a branch padrão do repositório.` e o botão `Criar`. O seletor de modelo SHALL continuar com `Padrão da conta` primeiro. O interruptor SHALL começar ligado. Abaixo do botão, a lista SHALL levar o rótulo `Conversas`. Sem conversa nesta abertura, SHALL mostrar `Nenhuma conversa ainda.` O aviso SHALL ficar no rodapé.

#### Scenario: Formulário pronto

- **WHEN** repositórios e modelos já chegaram e nada está em progresso
- **THEN** a tela mostra esse título, essa frase, esses rótulos, essas ajudas, o botão `Criar`, o interruptor ligado, o rótulo `Conversas` e `Nenhuma conversa ainda.`

## ADDED Requirements

### Requirement: Entrar na conversa

Tocar numa conversa desta lista SHALL abrir a tela da run desse `agent.id` e SHALL pedir `GET /v1/agents/{id}`. O toque SHALL NOT enviar outro `POST /v1/agents`.

#### Scenario: Toque abre a run

- **WHEN** a pessoa toca na conversa `bc-1` de nome `Acrescentar health check`
- **THEN** a tela é a da run `bc-1`, o pedido é `GET /v1/agents/bc-1` e não há outro `POST /v1/agents`
