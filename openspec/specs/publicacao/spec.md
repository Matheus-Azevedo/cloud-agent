# publicacao

## Purpose

Entregar o app pronto pelo GitHub, sempre assinado com a mesma chave, para instalar e atualizar por cima.

## Requirements

### Requirement: Versão publicada

Cada versão publicada SHALL trazer o APK assinado com a chave definitiva e o SHA-256 dele. O arquivo SHALL chamar-se sempre `cloud-agent.apk`, para o endereço da última versão não mudar; a versão fica no título da publicação e dentro do app. A chave e a senha SHALL NOT entrar no repositório, no GitHub, na linha de comando nem em log.

#### Scenario: Pacote conferido

- **WHEN** o dono gera uma versão
- **THEN** o script confere que a assinatura é a definitiva e que a versão do APK é a pedida, e só então entrega o arquivo e o resumo

#### Scenario: Sem a chave

- **WHEN** a chave não está no computador ou a senha está errada
- **THEN** o script para, diz o motivo e não entrega arquivo

### Requirement: Atualizar por cima

Uma versão nova SHALL instalar por cima da anterior e manter a máquina gravada. O número interno SHALL crescer sempre que a versão crescer.

#### Scenario: Versão seguinte

- **WHEN** a pessoa instala a versão seguinte com a anterior no celular
- **THEN** o app abre em Espaços, com o mesmo segredo e os mesmos endereços

### Requirement: App de teste separado

O app compilado para teste SHALL ter identificador e nome próprios, e SHALL poder ficar no mesmo celular que o publicado.

#### Scenario: Os dois instalados

- **WHEN** quem desenvolve instala o app de teste com o publicado no celular
- **THEN** os dois aparecem, com nomes diferentes, e nenhum perde os dados

### Requirement: Baixar pelo Início

Com uma versão do app publicada, a página Celular do Início SHALL mostrar um QR code que abre o APK dela. Sem versão publicada, SHALL NOT mostrar o QR code.

#### Scenario: QR code

- **WHEN** a pessoa aponta a câmera do celular para o QR code
- **THEN** o navegador baixa o APK da última versão publicada
