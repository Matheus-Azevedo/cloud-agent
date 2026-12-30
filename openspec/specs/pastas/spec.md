# pastas

## Purpose

Listar as pastas do workspace-agent, escolher uma e abrir a conversa que cria a run nesse cwd.

## Requirements

### Requirement: Destino pede o endereço

Sem endereço gravado, a tela SHALL mostrar a frase do desenho, as escolhas `Cabo`, `Wi-Fi` e `Túnel`, os campos `Endereço` e `Segredo` e o botão `Usar esta máquina`. `Cabo` SHALL preencher `http://127.0.0.1:8765`. `Wi-Fi` e `Túnel` SHALL explicar de qual página do computador copiar o endereço. Gravar SHALL guardar o endereço, o segredo e o caminho fora de backup e SHALL NOT pedir a API de nuvem. O segredo SHALL sair do campo. Com endereço gravado, a abertura SHALL pedir `GET /pastas` com `Authorization: Bearer` desse segredo e SHALL NOT mostrar o segredo.

#### Scenario: Primeira vez

- **WHEN** não há endereço gravado e a pessoa abre esta máquina
- **THEN** a tela mostra `Cabo`, `Wi-Fi`, `Túnel`, `Endereço`, `Segredo` e `Usar esta máquina`, e não há `GET /pastas` nem pedido à nuvem

#### Scenario: Cabo preenche o endereço

- **WHEN** a pessoa escolhe `Cabo`
- **THEN** o endereço é `http://127.0.0.1:8765` e a frase diz que esse caminho vale com o tablet no cabo

#### Scenario: Gravar e listar

- **WHEN** a pessoa grava o endereço `http://192.168.0.8:8765` e um segredo
- **THEN** o campo fica vazio, o pedido é `GET http://192.168.0.8:8765/pastas` com esse segredo no `Bearer`, e o segredo não aparece na tela nem no log

### Requirement: Lista com pastas

Resposta `200` com pastas SHALL mostrar o título `Diretório local`, a frase `Diretórios cadastrados neste computador. Para incluir outra, use a página aberta nele.` e uma linha por pasta, com o nome e o caminho.

#### Scenario: Duas pastas

- **WHEN** `GET /pastas` responde `200` com `Acme Direct` em `/home/ana/dev/Acme/acme-direct` e `Farmácia digital` em `/home/ana/dev/Orion/loja_virtual_exemplo`
- **THEN** a tela mostra esses dois nomes e esses dois caminhos, e não mostra `Nenhum diretório ainda.`

### Requirement: Lista vazia

Resposta `200` com `folders` vazio SHALL mostrar `Nenhum diretório ainda.` e SHALL NOT mostrar `Tentar de novo`.

#### Scenario: Processo no ar sem pasta

- **WHEN** `GET /pastas` responde `200` com `folders` vazio
- **THEN** a tela mostra `Nenhum diretório ainda.` e não mostra `Tentar de novo`

### Requirement: Processo sem resposta

Falha de transporte, tempo esgotado ou status diferente de `200` no `GET /pastas` SHALL esconder as linhas, SHALL mostrar `Tentar de novo` e o aviso `O processo desta máquina não respondeu.` O caminho gravado SHALL permanecer. A tela SHALL NOT voltar sozinha para a escolha de `Cabo`, `Wi-Fi` e `Túnel`. O toque em `Tentar de novo` SHALL repetir o `GET`.

#### Scenario: Processo parado

- **WHEN** o `GET /pastas` não obtém resposta
- **THEN** a tela não mostra pasta, mostra `Tentar de novo` e o aviso `O processo desta máquina não respondeu.`

#### Scenario: Queda mantém o caminho

- **WHEN** a lista já estava em `Wi-Fi` e um novo `GET /pastas` não obtém resposta
- **THEN** a tela mostra `Conectado por Wi-Fi.`, `Tentar de novo` e `Desconectar`, e não mostra os campos `Endereço` e `Segredo`

#### Scenario: Tentar de novo

- **WHEN** a pessoa toca em `Tentar de novo` depois de uma falha
- **THEN** há outro `GET /pastas` com o mesmo segredo

### Requirement: Atualizar a lista

Com pastas ou com a lista vazia, a tela SHALL mostrar `Atualizar`. O toque SHALL repetir o `GET /pastas` com o caminho já gravado.

#### Scenario: Atualizar repete a leitura

- **WHEN** a lista está pronta e a pessoa toca em `Atualizar`
- **THEN** há outro `GET /pastas` com o mesmo segredo

### Requirement: Desconectar volta à escolha

`Desconectar` SHALL aparecer quando já há caminho gravado. O toque SHALL apagar esse endereço e esse segredo e SHALL voltar à escolha de `Cabo`, `Wi-Fi` e `Túnel`, sem outro `GET /pastas`.

#### Scenario: Trocar de caminho

- **WHEN** a pessoa toca em `Desconectar` numa lista pronta
- **THEN** a tela volta a mostrar `Cabo`, `Wi-Fi` e `Túnel`, o endereço gravado some e não há outro `GET /pastas`

### Requirement: Escolher pasta pede o prompt

Tocar numa pasta SHALL abrir a tela da conversa dessa pasta, com `Prompt` e a seta de enviar dentro da caixa do prompt, e SHALL NOT enviar `POST /runs` nesse toque. Prompt em branco SHALL NOT enviar o `POST`.

#### Scenario: Toque na linha

- **WHEN** a pessoa toca em `Acme Direct`
- **THEN** a tela é a conversa dessa pasta, mostra `Prompt` e a seta de enviar dentro da caixa, e não há `POST /runs`

#### Scenario: Prompt em branco

- **WHEN** o prompt está em branco e a pessoa toca em `Enviar`
- **THEN** não há `POST /runs`

### Requirement: Abrir run nessa pasta

`Enviar` com prompt, ainda sem `agentId`, SHALL enviar `POST /runs` cujo corpo é `folder` com o nome da pasta e `prompt` com o texto. Resposta `201` SHALL permanecer na tela da conversa, SHALL pedir `GET /runs/{agentId}/{runId}` e SHALL NOT pedir `api.cursor.com` nem abrir a tela da run de nuvem. SHALL NOT ficar só no aviso `Run aberta neste diretório.`

#### Scenario: Run aberta

- **WHEN** a pasta escolhida é `Acme Direct`, o prompt é `acrescente um teste` e o `POST` responde `201` com `agent-1` e `run-1`
- **THEN** o corpo tem esse nome e esse prompt, a tela continua na conversa, o pedido seguinte é `GET /runs/agent-1/run-1`, e não há pedido a `api.cursor.com`

### Requirement: Recusa da run

`400` SHALL mostrar `Informe o prompt.` `404` SHALL mostrar `Esse diretório não está na lista.` `409` SHALL mostrar `Sem chave gravada, uma run local não começa.` `502` SHALL mostrar `A run não começou.` Falha de transporte no `POST` SHALL usar o aviso `O processo desta máquina não respondeu.`

#### Scenario: Sem chave no processo

- **WHEN** o `POST /runs` responde `409`
- **THEN** o aviso é `Sem chave gravada, uma run local não começa.`

#### Scenario: Pasta ausente

- **WHEN** o `POST /runs` responde `404`
- **THEN** o aviso é `Esse diretório não está na lista.`

#### Scenario: Run que não começou

- **WHEN** o `POST /runs` responde `502`
- **THEN** o aviso é `A run não começou.`

### Requirement: Log sem segredo

O log de `GET /pastas` e de `POST /runs` SHALL trazer método, caminho e status, e SHALL NOT trazer o segredo, o prompt nem o header `Authorization`.

#### Scenario: Linha de log

- **WHEN** o processo responde o `POST /runs`
- **THEN** o log tem o método, o caminho e o status, e não contém o segredo nem o prompt

### Requirement: Domínio sem Android

O código da pasta em `dev.remoteagent.domain` SHALL NOT importar Android, HTTP nem Keystore.

#### Scenario: Fonte da pasta

- **WHEN** a fonte da pasta é lida
- **THEN** ela não importa `android`, `okhttp3`, `java.net` nem `javax.crypto`

### Requirement: Diretório local é a raiz

Diretório local SHALL ser a tela raiz e SHALL NOT mostrar `Voltar` na barra. Sair da conversa SHALL voltar para Diretório local com a mesma lista, sem outro `GET /pastas`.

#### Scenario: Barra da raiz

- **WHEN** Diretório local está aberto
- **THEN** a barra mostra o título `Diretório local` e não mostra `Voltar`

#### Scenario: Volta da conversa

- **WHEN** a pessoa sai da conversa de `Acme Direct`
- **THEN** a tela é Diretório local com os mesmos diretórios e não há outro `GET /pastas`
