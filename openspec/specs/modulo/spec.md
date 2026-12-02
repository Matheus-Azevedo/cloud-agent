# modulo

## Purpose

O módulo Android abre, identifica o app e não oferece o produto ainda.

## Requirements

### Requirement: Módulo identifica o app

O módulo `app/` SHALL usar `minSdk` 26 e o pacote `dev.remoteagent`.

#### Scenario: Identidade do módulo

- **WHEN** a configuração do módulo é lida
- **THEN** o `minSdk` é 26 e o pacote é `dev.remoteagent`

### Requirement: Abertura nomeia o Remote-Agent

A abertura SHALL devolver a frase `Remote-Agent é o cliente Android da Cloud Agents API.`

#### Scenario: Frase de abertura

- **WHEN** o caso de uso lê a abertura
- **THEN** a frase é `Remote-Agent é o cliente Android da Cloud Agents API.`

### Requirement: Abertura não oferece o produto

A abertura SHALL NOT pedir chave, SHALL NOT listar agente e SHALL NOT oferecer pareamento.

#### Scenario: Superfície vazia de produto

- **WHEN** o caso de uso lê a abertura
- **THEN** a abertura não pede chave, não lista agente e não oferece pareamento

### Requirement: Domínio sem Android

O código em `dev.remoteagent.domain` SHALL NOT importar Android, HTTP nem Keystore.

#### Scenario: Fontes do domínio

- **WHEN** as fontes do domínio são lidas
- **THEN** nenhuma importa `android`, `okhttp3` nem `java.security`

### Requirement: Tela em retrato e sem rede

A activity de abertura SHALL ficar em retrato e o manifesto SHALL NOT declarar a permissão `android.permission.INTERNET`.

#### Scenario: Manifesto da abertura

- **WHEN** o manifesto é lido
- **THEN** a activity pede retrato e o manifesto não declara `android.permission.INTERNET`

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
