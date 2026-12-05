## REMOVED Requirements

### Requirement: Sucesso abre Ajustes

**Reason**: A lista passou a existir. O telefone Gravada de `docs/design/chave.html` abre Agentes.
**Migration**: O aceite da validação abre a lista carregando, com o aviso `Chave gravada neste aparelho.`

## ADDED Requirements

### Requirement: Sucesso abre a lista

Depois de gravar, a sessão SHALL abrir a lista de agentes carregando e o aviso SHALL ser `Chave gravada neste aparelho.` A tela SHALL NOT ser Ajustes.

#### Scenario: Chave gravada

- **WHEN** a validação grava a conta
- **THEN** a tela visível é a lista carregando, o aviso é `Chave gravada neste aparelho.` e não é Ajustes

## MODIFIED Requirements

### Requirement: Apagar remove a chave

Confirmar SHALL apagar o arquivo e SHALL voltar para a tela da chave com o aviso `Entre com a sua chave para ver os agentes.` Cancelar SHALL NOT apagar.

#### Scenario: Apagar confirmado

- **WHEN** a pessoa confirma apagar
- **THEN** o cofre fica vazio, a tela volta a pedir a chave e o aviso é `Entre com a sua chave para ver os agentes.`

#### Scenario: Apagar cancelado

- **WHEN** a pessoa cancela a confirmação
- **THEN** o cofre conserva a conta e a confirmação fecha
