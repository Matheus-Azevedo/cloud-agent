# modulo

## Purpose

O módulo Android abre em retrato, identifica o app e vai direto para a máquina, sem pedir a chave da plataforma.

## Requirements

### Requirement: Módulo identifica o app

O módulo `app/` SHALL usar `minSdk` 26 e o pacote `dev.remoteagent`.

#### Scenario: Identidade do módulo

- **WHEN** a configuração do módulo é lida
- **THEN** o `minSdk` é 26 e o pacote é `dev.remoteagent`

### Requirement: Domínio sem Android

O código em `dev.remoteagent.domain` SHALL NOT importar Android, HTTP nem Keystore.

#### Scenario: Fontes do domínio

- **WHEN** as fontes do domínio são lidas
- **THEN** nenhuma importa `android`, `okhttp3` nem `java.security`

### Requirement: Manifesto em retrato com internet

A activity SHALL ficar em retrato e o manifesto SHALL declarar `android.permission.INTERNET`.

#### Scenario: Manifesto com rede

- **WHEN** o manifesto é lido
- **THEN** a activity pede retrato e o manifesto declara `android.permission.INTERNET`

### Requirement: Ícone próprio

O lançador SHALL usar o ícone do Remote-Agent.

#### Scenario: Ícone do lançador

- **WHEN** o manifesto é lido
- **THEN** o ícone é `@mipmap/ic_launcher` e o manifesto não usa `sym_def_app_icon`

### Requirement: Formatador corre com o teste

A tarefa de teste do módulo SHALL depender da verificação do formatador Kotlin.

#### Scenario: Tarefa de teste

- **WHEN** a configuração do módulo é lida
- **THEN** a tarefa `test` depende de `ktlintCheck`

### Requirement: Abertura em Diretório local

A primeira tela SHALL ser Diretório local. Sem endereço gravado, SHALL mostrar a escolha de `Cabo`, `Wi-Fi` e `Túnel` e SHALL NOT pedir `GET /pastas`. Com endereço gravado, SHALL pedir `GET /pastas` com esse segredo. Nenhum dos dois casos SHALL pedir a chave nem chamar `api.cursor.com`.

#### Scenario: Primeira abertura

- **WHEN** não há endereço gravado e o app abre
- **THEN** a tela é Diretório local com `Cabo`, `Wi-Fi` e `Túnel`, e não há `GET /pastas` nem pedido a `api.cursor.com`

#### Scenario: Abertura com máquina gravada

- **WHEN** há endereço gravado e o app abre
- **THEN** a tela é Diretório local e o pedido é `GET /pastas` com o segredo gravado

### Requirement: Abertura apaga a chave antiga

Na abertura, o arquivo `credential.bin` SHALL ser apagado se existir. O arquivo `machine.bin` SHALL permanecer.

#### Scenario: Instalação anterior com chave

- **WHEN** a pasta do app tem `credential.bin` e `machine.bin` e a chave antiga é descartada
- **THEN** `credential.bin` não existe mais e `machine.bin` continua lá

#### Scenario: Sem chave antiga

- **WHEN** a pasta do app não tem `credential.bin` e a chave antiga é descartada
- **THEN** nada falha e nenhum arquivo é criado
