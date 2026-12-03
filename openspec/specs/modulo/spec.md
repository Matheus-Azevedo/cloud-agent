# modulo

## Purpose

O módulo Android abre em retrato, identifica o app e, sem credencial, pede a chave.

## Requirements

### Requirement: Módulo identifica o app

O módulo `app/` SHALL usar `minSdk` 26 e o pacote `dev.remoteagent`.

#### Scenario: Identidade do módulo

- **WHEN** a configuração do módulo é lida
- **THEN** o `minSdk` é 26 e o pacote é `dev.remoteagent`

### Requirement: Abertura pede a chave

Sem credencial gravada, a primeira tela SHALL pedir a chave e SHALL NOT listar agente.

#### Scenario: Primeira tela

- **WHEN** não há credencial gravada
- **THEN** a tela pede a chave e não lista agente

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
