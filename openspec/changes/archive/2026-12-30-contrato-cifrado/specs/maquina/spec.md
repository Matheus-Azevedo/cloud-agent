## MODIFIED Requirements

### Requirement: Conectar na primeira vez

Sem máquina gravada, a tela SHALL ser Conectar, com as escolhas `Cabo`, `Wi-Fi` e `Túnel`, os campos `Endereço` e `Segredo` e o botão `Conectar`. `Cabo` SHALL preencher `http://127.0.0.1:8765`. O endereço SHALL aceitar a falta do esquema e, fora do laço local, SHALL ser usado e gravado com `https`. `Conectar` SHALL pedir `GET /v1/pastas` com `Authorization: Bearer` do segredo e, com `200`, SHALL gravar o segredo, o endereço desse caminho e esse caminho como o caminho em uso, fora de backup, e SHALL abrir Espaços. O segredo SHALL sair do campo e SHALL NOT aparecer na tela nem no log.

#### Scenario: Primeira abertura

- **WHEN** não há máquina gravada e o app abre
- **THEN** a tela é Conectar com `Cabo`, `Wi-Fi`, `Túnel`, `Endereço`, `Segredo` e `Conectar`, e não há `GET /pastas`

#### Scenario: Conectar pelo Wi-Fi

- **WHEN** a pessoa escolhe `Wi-Fi`, digita `http://192.168.0.8:8765` e um segredo, toca em `Conectar` o computador prova que conhece o segredo e o `GET /v1/pastas` responde `200`
- **THEN** a máquina gravada tem esse segredo, o endereço do Wi-Fi é `https://192.168.0.8:8765`, o caminho em uso é `Wi-Fi` e a tela é Espaços

#### Scenario: Segredo recusado

- **WHEN** o `GET /v1/pastas` responde `401`
- **THEN** a tela continua em Conectar com o aviso `Segredo recusado.` e nada é gravado

## ADDED Requirements

### Requirement: Computador provado antes do segredo

Num endereço de rede local, o app SHALL pedir `GET /v1/identidade` com um valor aleatório e sem o segredo, e SHALL mandar o segredo só depois de conferir a prova com o certificado visto na conexão. As conexões seguintes SHALL aceitar só esse certificado. O app SHALL NOT mandar pedido em HTTP fora de `127.0.0.1` e `localhost`.

#### Scenario: Computador certo

- **WHEN** a prova confere com o certificado
- **THEN** o pedido seguinte leva o segredo, cifrado, e a prova não é pedida de novo

#### Scenario: Computador no meio do caminho

- **WHEN** outro computador repassa a prova com um certificado dele
- **THEN** o aviso é `Segredo recusado.` e o segredo não sai do celular

#### Scenario: Certificado trocado

- **WHEN** o computador passa a usar outro certificado
- **THEN** o pedido não sai pela conexão antiga e o app pede outra prova

### Requirement: Versões diferentes

Quando o computador atende sem a conexão cifrada ou sem a versão 1, o app SHALL mostrar `O app e o computador estão em versões diferentes. Atualize os dois e suba o guia de novo, em Celular.` e SHALL NOT gravar a máquina.

#### Scenario: Guia anterior

- **WHEN** o computador atende a porta do Wi-Fi sem HTTPS
- **THEN** a tela mostra o aviso de versões diferentes, e não o de processo sem resposta
