# chave

## Purpose

Colar a chave, confirmar em `GET /v1/me`, guardar cifrada no aparelho e apagar em Configurações.

## Requirements

### Requirement: Validação grava a conta

O caso de uso SHALL gravar a chave só quando `GET /v1/me` devolver a conta. A tela SHALL NOT receber o segredo de volta.

#### Scenario: Conta aceita

- **WHEN** a validação devolve nome `Celular` e e-mail `ana.ribeiro@example.com`
- **THEN** o cofre guarda a conta e o segredo, e o estado da tela não contém o segredo

### Requirement: Recusa não grava

Uma resposta `401` SHALL NOT gravar. A ajuda SHALL ser `Esta chave não serve.` e o aviso SHALL ser `Não gravamos a chave.`

#### Scenario: Chave recusada

- **WHEN** a validação é recusada
- **THEN** o cofre permanece vazio, o campo fica vazio, a ajuda é `Esta chave não serve.` e o aviso é `Não gravamos a chave.`

### Requirement: Falta de permissão não grava

Uma resposta `403` SHALL NOT gravar. A ajuda SHALL ser `Esta chave não tem permissão para a API.` e o aviso SHALL ser `Não gravamos a chave.`

#### Scenario: Chave sem permissão

- **WHEN** a validação não tem permissão
- **THEN** o cofre permanece vazio, o campo fica vazio, a ajuda é `Esta chave não tem permissão para a API.` e o aviso é `Não gravamos a chave.`

### Requirement: Sem rede não grava

Falha de transporte SHALL NOT gravar. O aviso SHALL ser `Sem rede. A chave não foi gravada.` O campo SHALL continuar mascarado.

#### Scenario: Conferência sem rede

- **WHEN** a validação não alcança a API
- **THEN** o cofre permanece vazio, o aviso é `Sem rede. A chave não foi gravada.` e o texto visível do campo não é o segredo

### Requirement: Outra resposta não grava

Status que não seja `200`, `401` ou `403`, e um `200` sem `apiKeyName`, SHALL NOT gravar. O aviso SHALL ser `Não gravamos a chave.`

#### Scenario: Resposta inesperada

- **WHEN** a validação termina sem conta, sem recusa e sem falta de permissão
- **THEN** o cofre permanece vazio e o aviso é `Não gravamos a chave.`

### Requirement: Campo vazio não consulta

Campo em branco SHALL NOT chamar a API e SHALL NOT gravar.

#### Scenario: Validar sem colar

- **WHEN** a pessoa valida com o campo vazio
- **THEN** não há consulta e o cofre permanece vazio

### Requirement: Tela da chave

Sem credencial, a tela SHALL mostrar o título `Remote-Agent`, a frase `A chave é da sua conta e fica só neste aparelho.`, o rótulo `Chave da API`, a ajuda `Crie em Grok Dashboard → API Keys.` e o botão `Validar`.

#### Scenario: Chave ociosa

- **WHEN** não há credencial gravada
- **THEN** a tela mostra essa frase, esse rótulo, essa ajuda e o botão `Validar`

### Requirement: Validando mascara o campo

Enquanto a consulta corre, o campo SHALL ficar desabilitado e mascarado, a ajuda SHALL ser `Conferindo a conta.` e o botão SHALL trocar o rótulo por um indicador sem mudar a largura.

#### Scenario: Consulta em curso

- **WHEN** a validação está em curso
- **THEN** o campo fica desabilitado, o texto visível não é o segredo, a ajuda é `Conferindo a conta.` e o botão reserva a largura do rótulo `Validar`

### Requirement: Sucesso abre a lista

Depois de gravar, a sessão SHALL abrir a lista de agentes carregando e o aviso SHALL ser `Chave gravada neste aparelho.` A tela SHALL NOT ser Configurações.

#### Scenario: Chave gravada

- **WHEN** a validação grava a conta
- **THEN** a tela visível é a lista carregando, o aviso é `Chave gravada neste aparelho.` e não é Configurações

### Requirement: Configurações mostra a conta

Configurações SHALL mostrar a frase `A chave desta instalação. Apagar tira o acesso deste aparelho.`, o nome da chave e, quando existir, o e-mail. Sem e-mail, SHALL mostrar `Sem e-mail nesta chave.` e SHALL NOT inventar conta. A frase fixa SHALL ser `Projeto não oficial. A API está em beta. Cada pessoa usa a própria chave. Iniciar um agente pede um plano com cloud agents. Este app não tem vínculo com o Remote Control do iOS.` O título SHALL ser `Configurações`.

#### Scenario: Conta com e-mail

- **WHEN** a credencial gravada tem nome e e-mail
- **THEN** Configurações mostra os dois, a frase da instalação e a frase de projeto não oficial, e não mostra o segredo

#### Scenario: Chave sem e-mail

- **WHEN** a credencial gravada não tem e-mail
- **THEN** Configurações mostra o nome e o texto `Sem e-mail nesta chave.`

### Requirement: Apagar remove a chave

Confirmar SHALL apagar o arquivo e SHALL voltar para a tela da chave com o aviso `Entre com a sua chave para ver os agentes.` Cancelar SHALL NOT apagar.

#### Scenario: Apagar confirmado

- **WHEN** a pessoa confirma apagar
- **THEN** o cofre fica vazio, a tela volta a pedir a chave e o aviso é `Entre com a sua chave para ver os agentes.`

#### Scenario: Apagar cancelado

- **WHEN** a pessoa cancela a confirmação
- **THEN** o cofre conserva a conta e a confirmação fecha

### Requirement: Arquivo cifrado

O arquivo `credential.bin` SHALL ser AES-GCM e SHALL NOT conter o segredo em claro. Apagar SHALL remover o arquivo.

#### Scenario: Cifra e apaga

- **WHEN** o cofre grava um segredo e depois apaga
- **THEN** os bytes gravados não contêm o segredo e, depois de apagar, o arquivo não existe

### Requirement: Backup sem a chave

O manifesto SHALL desligar `allowBackup` e as regras de extração SHALL excluir `credential.bin` do backup de nuvem e da transferência.

#### Scenario: Regras de backup

- **WHEN** o manifesto e as regras de extração são lidos
- **THEN** `allowBackup` está desligado e `credential.bin` está excluído do backup e da transferência

### Requirement: Log sem o segredo

O log de HTTP SHALL registrar só método, caminho e status, e SHALL NOT incluir o header `Authorization` nem o segredo.

#### Scenario: Linha de log

- **WHEN** uma troca HTTP é formatada para log
- **THEN** a linha contém método, caminho e status, e não contém `Authorization` nem o segredo

### Requirement: Leitura do me

O adaptador SHALL ler `apiKeyName` e, se vier, `userEmail` do corpo de `GET /v1/me`.

#### Scenario: Corpo com e-mail

- **WHEN** o corpo traz `apiKeyName` e `userEmail`
- **THEN** a conta fica com os dois

#### Scenario: Corpo sem e-mail

- **WHEN** o corpo traz `apiKeyName` e omite `userEmail`
- **THEN** a conta fica com o nome e sem e-mail

### Requirement: Barra inferior não cobre o aviso

Enquanto a activity está aberta, o app SHALL esconder a barra de navegação do aparelho. O aviso SHALL ficar acima dessa área se o sistema a mostrar de novo.

#### Scenario: Barra inferior escondida

- **WHEN** o fonte da activity é lido
- **THEN** ele esconde `navigationBars` e aplica o recuo dessa barra no conteúdo
