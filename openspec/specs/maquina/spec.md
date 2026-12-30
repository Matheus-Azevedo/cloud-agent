# maquina

## Purpose

Guardar o segredo da máquina e um endereço por caminho, conectar na primeira vez, trocar de caminho e esquecer a máquina.

## Requirements

### Requirement: Conectar na primeira vez

Sem máquina gravada, a tela SHALL ser Conectar, com as escolhas `Cabo`, `Wi-Fi` e `Túnel`, os campos `Endereço` e `Segredo` e o botão `Conectar`. `Cabo` SHALL preencher `http://127.0.0.1:8765`. O endereço SHALL aceitar a falta do esquema e, fora do laço local, SHALL ser usado e gravado com `https`. `Conectar` SHALL pedir `GET /v1/pastas` com `Authorization: Bearer` do segredo e, com `200`, SHALL gravar o segredo, o endereço desse caminho e esse caminho como o caminho em uso, fora de backup, e SHALL abrir Espaços. O segredo SHALL sair do campo e SHALL NOT aparecer na tela nem no log.

#### Scenario: Primeira abertura

- **WHEN** não há máquina gravada e o app abre
- **THEN** a tela é Conectar com `Cabo`, `Wi-Fi`, `Túnel`, `Endereço`, `Segredo` e `Conectar`, e não há `GET /pastas`

#### Scenario: Conectar pelo Wi-Fi

- **WHEN** a pessoa escolhe `Wi-Fi`, digita `http://192.168.0.8:8765` e um segredo, toca em `Conectar`, o computador prova que conhece o segredo e o `GET /v1/pastas` responde `200`
- **THEN** a máquina gravada tem esse segredo, o endereço do Wi-Fi é `https://192.168.0.8:8765`, o caminho em uso é `Wi-Fi` e a tela é Espaços

#### Scenario: Segredo recusado

- **WHEN** o `GET /v1/pastas` responde `401`
- **THEN** a tela continua em Conectar com o aviso `Segredo recusado.` e nada é gravado

### Requirement: Chip do caminho

Espaços e Espaço SHALL mostrar na barra um chip com o nome do caminho em uso. Conversa SHALL mostrar só o ponto, com o nome do caminho na descrição de acessibilidade. O ponto SHALL ser verde quando a última leitura respondeu e vermelho quando falhou. Tocar no chip ou no ponto SHALL abrir a folha Máquina.

#### Scenario: Leitura com sucesso

- **WHEN** o caminho em uso é `Cabo` e o `GET /pastas` responde `200`
- **THEN** a barra mostra o chip `Cabo` com o ponto verde

#### Scenario: Toque no chip

- **WHEN** a pessoa toca no chip
- **THEN** a folha Máquina abre

### Requirement: Trocar de caminho

A folha Máquina SHALL listar `Cabo`, `Wi-Fi` e `Túnel`, cada um com o endereço gravado ou `Sem endereço. Toque para incluir.` Ao abrir, SHALL pedir `GET /pastas` em cada caminho com endereço e SHALL marcar `No ar` os que responderem `200` e `Em uso` o caminho em uso. Tocar num caminho com endereço SHALL torná-lo o caminho em uso, SHALL gravar a troca, SHALL fechar a folha e SHALL recarregar a tela aberta. O segredo SHALL permanecer.

#### Scenario: Wi-Fi para Cabo

- **WHEN** o caminho em uso é `Wi-Fi`, o `Cabo` tem endereço e a pessoa toca em `Cabo`
- **THEN** o caminho gravado passa a `Cabo`, o próximo `GET /pastas` vai para o endereço do Cabo com o mesmo segredo e a folha fecha

#### Scenario: Estado dos caminhos

- **WHEN** a folha abre com `Cabo` e `Wi-Fi` gravados, `Wi-Fi` em uso, e só o `Cabo` responde
- **THEN** `Cabo` mostra `No ar` e `Wi-Fi` mostra `Em uso`

### Requirement: Caminho sem endereço

Tocar num caminho sem endereço SHALL pedir só o endereço, com `Salvar e usar`. `Salvar e usar` SHALL testar o endereço com `GET /pastas` e o segredo gravado e, com `200`, SHALL gravar o endereço e tornar esse caminho o caminho em uso. `Editar endereço` SHALL abrir o mesmo campo para o caminho em uso.

#### Scenario: Incluir o Túnel

- **WHEN** o Túnel não tem endereço, a pessoa toca nele, digita `https://exemplo.trycloudflare.com` e toca em `Salvar e usar`, e o `GET /pastas` responde `200`
- **THEN** o endereço do Túnel fica gravado, o caminho em uso é `Túnel` e o segredo não foi pedido

### Requirement: Caminho caiu

Quando a leitura falha no caminho em uso, o app SHALL testar os outros caminhos com endereço. Se algum responder, SHALL mostrar `O <caminho> não responde` com `Usar <outro>` e `Continuar no <caminho>`. Se nenhum responder, SHALL mostrar `O processo desta máquina não respondeu.` com `Tentar de novo` e `Trocar de caminho`. O app SHALL NOT trocar de caminho sem o toque da pessoa.

#### Scenario: Wi-Fi caiu e Túnel responde

- **WHEN** o caminho em uso é `Wi-Fi`, o `GET /pastas` falha nele e responde `200` no Túnel
- **THEN** a folha mostra `O Wi-Fi não responde`, `Usar Túnel` e `Continuar no Wi-Fi`, e o caminho gravado continua `Wi-Fi`

#### Scenario: Nenhum responde

- **WHEN** o `GET /pastas` falha em todos os caminhos
- **THEN** a tela mostra `O processo desta máquina não respondeu.`, `Tentar de novo` e `Trocar de caminho`

### Requirement: Esquecer esta máquina

`Esquecer esta máquina` SHALL pedir confirmação. Confirmar SHALL apagar o segredo e os três endereços e SHALL abrir Conectar.

#### Scenario: Confirmar

- **WHEN** a pessoa toca em `Esquecer esta máquina` e depois em `Esquecer`
- **THEN** `machine.bin` não existe mais e a tela é Conectar

### Requirement: Máquina antiga continua

Na abertura, um `machine.bin` no formato antigo, com um endereço, um segredo e um caminho, SHALL virar a máquina nova com esse segredo, esse endereço nesse caminho e esse caminho em uso. Os outros caminhos SHALL ficar sem endereço.

#### Scenario: Instalação anterior pelo cabo

- **WHEN** o `machine.bin` tem `http://127.0.0.1:8765`, um segredo e o caminho `Cabo`
- **THEN** a abertura vai para Espaços pelo `Cabo` com o mesmo segredo, e `Wi-Fi` e `Túnel` ficam sem endereço

### Requirement: Log sem segredo

O log dos pedidos de teste de caminho SHALL trazer método, caminho e status, e SHALL NOT trazer o segredo nem o header `Authorization`.

#### Scenario: Teste do Túnel

- **WHEN** a folha testa o Túnel
- **THEN** o log tem o método, o caminho e o status, e não contém o segredo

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
