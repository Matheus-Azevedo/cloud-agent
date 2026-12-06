# novo

## Purpose

Criar um agente com URL, branch opcional, prompt, modelo e pull request, e abrir o estado criado.

## Requirements

### Requirement: Pedido com o padrão da conta

Com a opção `Padrão da conta`, o `POST /v1/agents` SHALL omitir `model`. O corpo SHALL ter `prompt.text`, um único `repos[0].url` e `autoCreatePR`. Branch preenchida SHALL ir em `repos[0].startingRef`. Branch em branco SHALL omitir `startingRef`. O estado SHALL NOT conter o segredo.

#### Scenario: Padrão da conta e branch

- **WHEN** a pessoa cria com URL `https://github.com/loja/loja-api`, branch `main`, prompt `Acrescente um health check em /health.` e o interruptor ligado, na opção `Padrão da conta`
- **THEN** o corpo tem esse texto, essa URL, `startingRef` `main` e `autoCreatePR` true, não tem `model`, e o estado visível não contém o segredo

#### Scenario: Branch em branco

- **WHEN** a branch está em branco e o restante do pedido é válido
- **THEN** `repos[0]` tem a URL e não tem `startingRef`

#### Scenario: Modelo escolhido

- **WHEN** a pessoa escolhe o modelo de id `composer-2` e nome `Composer 2`
- **THEN** o corpo tem `model.id` `composer-2` e não tem `model.params`

#### Scenario: Interruptor desligado

- **WHEN** a pessoa desliga `Abrir pull request ao terminar` e cria
- **THEN** `autoCreatePR` é false

### Requirement: URL incompleta não chama a API

URL que não começa com `http://` nem `https://` SHALL NOT gerar `POST /v1/agents`. O campo SHALL mostrar `Informe a URL completa do repositório.`

#### Scenario: Nome sem esquema

- **WHEN** o repositório é `loja-api` e a pessoa pede criar
- **THEN** não há `POST` e a ajuda do campo é `Informe a URL completa do repositório.`

#### Scenario: Prompt em branco

- **WHEN** o prompt está em branco ou só com espaços e a URL é `https://github.com/loja/loja-api`
- **THEN** não há `POST` e o formulário continua pronto

### Requirement: Repositórios uma vez por sessão

A primeira abertura do formulário nesta sessão SHALL chamar `GET /v1/repositories`. Reabrir o formulário SHALL usar a lista já guardada e SHALL NOT repetir o pedido. Cada item SHALL aparecer sem o esquema. Tocar um item SHALL preencher a URL completa e marcá-lo.

#### Scenario: Primeira leitura

- **WHEN** a resposta traz `https://github.com/loja/loja-api` e `https://github.com/loja/loja-web`
- **THEN** a lista mostra `github.com/loja/loja-api` e `github.com/loja/loja-web`, nessa ordem

#### Scenario: Reabrir não repete

- **WHEN** a lista já foi lida nesta sessão e a pessoa volta ao formulário
- **THEN** não há outro `GET /v1/repositories` e os mesmos itens aparecem

#### Scenario: Toque preenche a URL

- **WHEN** a pessoa toca em `github.com/loja/loja-web`
- **THEN** o campo fica `https://github.com/loja/loja-web` e esse item é o marcado

### Requirement: Lista de repositórios não bloqueia criar

Enquanto a lista carrega, a ajuda SHALL ser `Buscando repositórios do GitHub…` e SHALL haver um bloco no lugar da lista. Lista vazia, status que não seja `200` e falha de transporte SHALL mostrar `Nenhum repositório do GitHub nesta conta. Cole a URL.` e SHALL NOT repetir o pedido em ciclo. A URL manual SHALL continuar editável.

#### Scenario: Carregando

- **WHEN** o pedido de repositórios ainda não voltou
- **THEN** a ajuda é `Buscando repositórios do GitHub…`, há um bloco no lugar da lista e o campo de URL aceita texto

#### Scenario: Lista vazia

- **WHEN** a resposta é `200` sem itens
- **THEN** a ajuda é `Nenhum repositório do GitHub nesta conta. Cole a URL.` e não há bloco de carregamento

#### Scenario: Lista indisponível

- **WHEN** o pedido de repositórios falha ou não é `200`
- **THEN** a ajuda é a da lista vazia, não há segundo pedido automático e a URL manual segue válida

### Requirement: Modelos com o padrão primeiro

Abrir o formulário SHALL chamar `GET /v1/models`. A primeira opção SHALL ser `Padrão da conta`. As seguintes SHALL usar `displayName` e guardar `id`. Falha dessa leitura SHALL deixar só `Padrão da conta`.

#### Scenario: Lista de modelos

- **WHEN** a resposta traz um item `composer-2` com `displayName` `Composer 2`
- **THEN** as opções são `Padrão da conta` e depois `Composer 2`

#### Scenario: Modelos indisponíveis

- **WHEN** `GET /v1/models` falha
- **THEN** a única opção é `Padrão da conta` e o formulário continua pronto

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
- **THEN** a espera é de 2 segundos, há um segundo `POST` e a tela segue para o agente criado

#### Scenario: Limite esgotado

- **WHEN** os dois `POST` respondem `429`
- **THEN** não há terceiro pedido e o aviso é `Muitos pedidos. Tentamos de novo em alguns segundos.`

### Requirement: Agente criado

Resposta `200` ou `201` com agente e run SHALL abrir o estado criado. O título SHALL ser `agent.name`. Run `CREATING` SHALL aparecer como `Preparando`. O complemento SHALL ser o último segmento da URL. A frase SHALL ser `A run vai instalar o ambiente antes de editar o repositório.` O aviso SHALL ser `Agente criado.` Esse estado SHALL NOT chamar stream nem `GET /v1/agents/{id}`.

#### Scenario: Criado em preparação

- **WHEN** a resposta traz o agente `Acrescentar health check`, a URL `https://github.com/loja/loja-api` e a run `CREATING`
- **THEN** a tela mostra esse nome, `Preparando`, `loja-api`, essa frase e o aviso `Agente criado.`, e não há stream

#### Scenario: Abrir na web

- **WHEN** a pessoa pede para abrir na web um agente cuja `url` é `https://cursor.com/agents/bc-1`
- **THEN** a ação expõe essa URL e não há outro pedido

### Requirement: Voltar restaura a lista

Voltar do formulário ou do agente criado SHALL restaurar a mesma lista e SHALL NOT pedir `GET /v1/agents` de novo.

#### Scenario: Volta do formulário

- **WHEN** a pessoa abre `Novo agente` e volta
- **THEN** a lista restaurada é a mesma e não há outro pedido da lista

#### Scenario: Volta do criado

- **WHEN** a pessoa volta do agente criado
- **THEN** a lista restaurada é a mesma e não há outro pedido da lista

### Requirement: Sem credencial não cria

Pedir o formulário sem segredo no cofre SHALL abrir a tela da chave com o aviso `Entre com a sua chave para ver os agentes.` e SHALL NOT chamar a API.

#### Scenario: Formulário sem chave

- **WHEN** o formulário é pedido com o cofre vazio
- **THEN** não há consulta, a tela pede a chave e o aviso é `Entre com a sua chave para ver os agentes.`

### Requirement: Tela do formulário

O formulário SHALL mostrar o título `Novo agente`, a frase `Diga o repositório e o que o agente deve fazer. A run acontece na nuvem.`, os rótulos `Repositório`, `Branch`, `O que fazer` e `Abrir pull request ao terminar`, a ajuda `GitHub, GitLab, Bitbucket ou Azure DevOps.` quando a lista já está pronta, a ajuda `Opcional. Em branco, vale a branch padrão do repositório.` e o botão `Criar`. O interruptor SHALL começar ligado. O aviso SHALL ficar no rodapé.

#### Scenario: Formulário pronto

- **WHEN** repositórios e modelos já chegaram e nada está em progresso
- **THEN** a tela mostra esse título, essa frase, esses rótulos, essas ajudas, o botão `Criar` e o interruptor ligado

### Requirement: Leitura dos corpos

O adaptador SHALL ler os itens de repositório, os modelos `id` e `displayName`, e o agente criado com `name`, `url` e o `status` da run. O log SHALL registrar método, caminho e status, e SHALL NOT incluir `Authorization` nem o segredo.

#### Scenario: Corpo criado

- **WHEN** o corpo traz `agent.name`, `agent.url` e `run.status` `CREATING`
- **THEN** o resultado fica com esses três valores

#### Scenario: Log sem segredo

- **WHEN** o adaptador registra um `POST /v1/agents`
- **THEN** a linha tem método, caminho `/v1/agents` e status, e não tem o segredo nem `Authorization`

### Requirement: Domínio sem Android

O código novo de domínio SHALL NOT importar Android, OkHttp nem Keystore.

#### Scenario: Fonte do domínio

- **WHEN** o fonte do pedido de criação é lido
- **THEN** ele não importa `android`, `okhttp3` nem `java.security`
