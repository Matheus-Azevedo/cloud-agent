## REMOVED Requirements

### Requirement: Sucesso abre Ajustes

**Reason**: A lista passou a existir. O telefone Gravada de `docs/design/chave.html` abre Agentes.
**Migration**: O aceite da validação abre a lista carregando, com o aviso `Chave gravada neste aparelho.`

### Requirement: Ajustes mostra a conta

**Reason**: A tela passa a se chamar Configurações.
**Migration**: O mesmo conteúdo, com o título `Configurações`.

## ADDED Requirements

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

## MODIFIED Requirements

### Requirement: Apagar remove a chave

Confirmar SHALL apagar o arquivo e SHALL voltar para a tela da chave com o aviso `Entre com a sua chave para ver os agentes.` Cancelar SHALL NOT apagar.

#### Scenario: Apagar confirmado

- **WHEN** a pessoa confirma apagar
- **THEN** o cofre fica vazio, a tela volta a pedir a chave e o aviso é `Entre com a sua chave para ver os agentes.`

#### Scenario: Apagar cancelado

- **WHEN** a pessoa cancela a confirmação
- **THEN** o cofre conserva a conta e a confirmação fecha
