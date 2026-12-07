## MODIFIED Requirements

### Requirement: Pedido com o padrão da conta

Com a opção `Padrão da conta`, o `POST /v1/agents` SHALL omitir `model`. O corpo SHALL ter `prompt.text` com o texto de `O que fazer`, um único `repos[0].url` e `autoCreatePR`, e SHALL NOT ter outro campo além de `prompt`, `repos` e `autoCreatePR`. Branch preenchida SHALL ir em `repos[0].startingRef`. Branch em branco SHALL omitir `startingRef`. O estado SHALL NOT conter o segredo.

#### Scenario: Padrão da conta e branch

- **WHEN** a pessoa cria com URL `https://github.com/loja/loja-api`, branch `main`, objetivo `Acrescente um health check em /health.` e o interruptor ligado, na opção `Padrão da conta`
- **THEN** o corpo tem esse texto em `prompt.text`, essa URL, `startingRef` `main` e `autoCreatePR` true, não tem `model` nem outro campo, e o estado visível não contém o segredo

#### Scenario: Branch em branco

- **WHEN** a branch está em branco e o restante do pedido é válido
- **THEN** `repos[0]` tem a URL e não tem `startingRef`

#### Scenario: Modelo sem parâmetros

- **WHEN** a pessoa escolhe o modelo de id `composer-2` e nome `Composer 2`, sem parâmetros
- **THEN** o corpo tem `model.id` `composer-2` e não tem `model.params`

#### Scenario: Modelo com parâmetros

- **WHEN** a pessoa escolhe `Composer 2` e o parâmetro `Esforço` fica em `low`
- **THEN** o corpo tem `model.id` `composer-2` e `model.params` com `id` `reasoning` e `value` `low`

#### Scenario: Fast como interruptor

- **WHEN** a pessoa escolhe um modelo com o parâmetro `fast` em `true` e desliga o interruptor
- **THEN** o corpo tem `model.params` com `id` `fast` e `value` `false`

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

O formulário SHALL mostrar o título `Repositório remoto`, a frase `Diga o repositório e o que o agente deve fazer. A run acontece na nuvem.`, os rótulos `Repositório`, `Branch`, `O que fazer` e `Abrir pull request ao terminar`, a ajuda `GitHub, GitLab, Bitbucket ou Azure DevOps.` quando a lista já está pronta, a ajuda `Opcional. Em branco, vale a branch padrão do repositório.` e o botão `Criar`. O modelo SHALL ser um seletor fechado no rótulo `Modelo`, mostrando a escolha atual, com `Padrão da conta` primeiro, dentro do mesmo bloco dos parâmetros. Tocar SHALL abrir a lista e a escolha SHALL fechá-la. `Padrão da conta` SHALL NOT mostrar parâmetros. Um modelo com parâmetros SHALL mostrar esses parâmetros nesse bloco, no valor padrão da API, até a pessoa trocar. O parâmetro de id `fast` SHALL ser um interruptor, ligado quando o valor é `true` e desligado quando é `false`. Os demais parâmetros SHALL ser seletores. A ajuda SHALL ser `Padrão da conta omite o modelo.` O interruptor SHALL começar ligado. Abaixo do botão, a lista SHALL levar o rótulo `Conversas`. Sem conversa nesta abertura, SHALL mostrar `Nenhuma conversa ainda.` O aviso SHALL ficar no rodapé.

#### Scenario: Formulário pronto

- **WHEN** repositórios e modelos já chegaram e nada está em progresso
- **THEN** a tela mostra esse título, essa frase, esses rótulos, o seletor `Modelo` em `Padrão da conta`, a ajuda `Padrão da conta omite o modelo.`, o botão `Criar`, o interruptor ligado, o rótulo `Conversas` e `Nenhuma conversa ainda.`

### Requirement: Criar e as recusas

Durante o `POST`, os campos SHALL ficar desabilitados e o botão SHALL ficar em progresso sem mudar o rótulo de largura. `400` SHALL mostrar `A API não aceitou este pedido.` `403` com código `plan_required` SHALL mostrar `Esta conta entra no app e não inicia agente. É preciso um plano com cloud agents.` `429` com `Retry-After` em segundos, ou sem ele e com `X-RateLimit-Reset` em unix, SHALL esperar esse prazo, tentar uma vez e, se a segunda também for `429`, SHALL mostrar `Muitos pedidos. Tentamos de novo em alguns segundos.` e SHALL NOT tentar de novo. Outra falha SHALL mostrar `Não foi possível criar o agente.` O formulário SHALL permanecer.

#### Scenario: Botão em progresso

- **WHEN** o `POST` ainda não voltou
- **THEN** os campos estão desabilitados e o botão está em progresso

#### Scenario: Validação da API

- **WHEN** o `POST` responde `400`
- **THEN** o aviso é `A API não aceitou este pedido.` e o formulário continua

#### Scenario: Plano sem cloud agents

- **WHEN** o `POST` responde `403` com código `plan_required`
- **THEN** o aviso é `Esta conta entra no app e não inicia agente. É preciso um plano com cloud agents.`

#### Scenario: Limite com uma nova tentativa

- **WHEN** o `POST` responde `429` com `Retry-After` `2` e a tentativa seguinte responde `201`
- **THEN** a espera é de 2 segundos, há um segundo `POST` e a tela continua `Repositório remoto` com a conversa na lista

#### Scenario: Limite esgotado

- **WHEN** os dois `POST` respondem `429`
- **THEN** não há terceiro pedido e o aviso é `Muitos pedidos. Tentamos de novo em alguns segundos.`

## ADDED Requirements

### Requirement: Entrar na conversa

Tocar numa conversa desta lista SHALL abrir a tela da run desse `agent.id` e SHALL pedir `GET /v1/agents/{id}`. O toque SHALL NOT enviar outro `POST /v1/agents`.

#### Scenario: Toque abre a run

- **WHEN** a pessoa toca na conversa `bc-1` de nome `Acrescentar health check`
- **THEN** a tela é a da run `bc-1`, o pedido é `GET /v1/agents/bc-1` e não há outro `POST /v1/agents`
