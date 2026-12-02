## Why

Não existe `app/`. Sem o módulo Android, as changes de chave, lista e run não têm onde morar. O caderno já escolheu Kotlin, Jetpack Compose, `minSdk` 26 e o pacote `dev.remoteagent` (ADR-002, RNF-007). A fundação do `workspace-agent` já está no repositório irmão e não espera esta.

## What Changes

- Criar o módulo Gradle `app/`, em Kotlin e Jetpack Compose, com `minSdk` 26 e pacote `dev.remoteagent`.
- Abrir uma tela com uma frase em português que identifica o Remote-Agent, sem chave, lista ou pareamento.
- Deixar o domínio e o caso de uso sem Android, sem HTTP e sem Keystore, com teste JUnit na JVM.
- Ligar o formatador Kotlin à tarefa de teste.
- Gravar no caderno as versões estáveis que esta change passar a usar.

## Capabilities

### New Capabilities

- `modulo`: o módulo Android abre, identifica o app e não oferece o produto ainda.

### Modified Capabilities

- Nenhuma. `openspec/specs/` ainda não tem capacidade.

## Impact

- Código novo em `app/`. O repositório irmão `../workspace-agent` não muda.
- Dependências desta change: Android Gradle Plugin, Kotlin, Jetpack Compose, Material 3 e o plugin do ktlint. Sem OkHttp, sem Navigation Compose, sem Keystore.
- O aparelho mínimo continua o da API 26 (RNF-007). A tela fica em retrato.

## Non-goals

- Guardar, validar ou apagar a chave (RF-001, RF-002, RF-009, RNF-001).
- Listar, criar, acompanhar, continuar ou cancelar agente (RF-003 a RF-008).
- Stream, `429` e log de HTTP (RNF-002, RNF-003, RNF-008).
- A tela Pastas e qualquer fala com o `workspace-agent` (ADR-006).
- Remote Control, pareamento do iOS e o comando `/remote`.
