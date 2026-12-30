## ADDED Requirements

### Requirement: Trocar segredo

Quando o computador recusa o segredo gravado, Espaços SHALL mostrar `Trocar segredo` como botão principal, antes de `Tentar de novo` e `Trocar de caminho`. A folha Máquina SHALL ter `Trocar segredo` entre `Editar endereço` e `Esquecer esta máquina`. O botão SHALL abrir a folha `Trocar segredo`, com o campo `Segredo` vazio, sem mostrar o que é digitado, `Salvar e usar` e `Voltar`. `Salvar e usar` SHALL pedir `GET /v1/pastas` no caminho em uso com o segredo digitado e, com `200`, SHALL gravar só o segredo, fechar a folha e recarregar a tela aberta. Os endereços e o caminho em uso SHALL permanecer. Sem `200`, o segredo gravado SHALL permanecer e a folha SHALL mostrar o motivo. O segredo SHALL NOT aparecer na tela nem no log.

#### Scenario: Segredo gravado recusado

- **WHEN** o `GET /v1/pastas` responde `401` em Espaços
- **THEN** a tela mostra `Trocar segredo`, `Tentar de novo` e `Trocar de caminho`

#### Scenario: Computador sem resposta

- **WHEN** nenhum caminho responde em Espaços
- **THEN** a tela não mostra `Trocar segredo`

#### Scenario: Segredo novo aceito

- **WHEN** a pessoa digita o segredo novo, toca em `Salvar e usar` e o computador responde `200`
- **THEN** a máquina gravada tem o segredo novo, os mesmos endereços e o mesmo caminho em uso, e a lista é lida com o segredo novo

#### Scenario: Segredo novo recusado

- **WHEN** o computador recusa o segredo digitado
- **THEN** a folha continua aberta com `Segredo recusado.` e o segredo gravado é o de antes

#### Scenario: Voltar

- **WHEN** a folha foi aberta pela tela de recusa e a pessoa toca em `Voltar`
- **THEN** a folha fecha. Aberta pela folha Máquina, `Voltar` devolve a folha Máquina
