# modulo

## Purpose

O módulo Android abre em retrato, identifica o app e vai para Conectar ou Espaços, sem pedir a chave da plataforma.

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

### Requirement: Abertura apaga a chave antiga

Na abertura, o arquivo `credential.bin` SHALL ser apagado se existir. O arquivo `machine.bin` SHALL permanecer.

#### Scenario: Instalação anterior com chave

- **WHEN** a pasta do app tem `credential.bin` e `machine.bin` e a chave antiga é descartada
- **THEN** `credential.bin` não existe mais e `machine.bin` continua lá

#### Scenario: Sem chave antiga

- **WHEN** a pasta do app não tem `credential.bin` e a chave antiga é descartada
- **THEN** nada falha e nenhum arquivo é criado

### Requirement: Abertura em Espaços

Sem máquina gravada, a primeira tela SHALL ser Conectar e SHALL NOT pedir `GET /pastas`. Com máquina gravada, a primeira tela SHALL ser Espaços e SHALL pedir `GET /pastas` pelo caminho em uso.

#### Scenario: Primeira abertura

- **WHEN** não há máquina gravada e o app abre
- **THEN** a tela é Conectar e não há `GET /pastas`

#### Scenario: Abertura com máquina gravada

- **WHEN** há máquina gravada com `Cabo` em uso e o app abre
- **THEN** a tela é Espaços e o pedido é `GET /pastas` no endereço do Cabo
