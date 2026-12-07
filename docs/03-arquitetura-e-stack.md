# Arquitetura e stack

**Data:** 2026-12-01  
**Estado:** aceite para o primeiro corte  
**Decisões:** [ADR-001](adr/ADR-001-cliente-cloud-agents.md), [ADR-002](adr/ADR-002-kotlin-compose.md), [ADR-003](adr/ADR-003-chave-no-keystore.md), [ADR-004](adr/ADR-004-camadas-testes-e-review.md), [ADR-005](adr/ADR-005-stream-com-leitura-da-run.md), [ADR-006](adr/ADR-006-programa-local.md)

## Peças

```text
tela (Jetpack Compose)
        │
        ▼
caso de uso (validar, listar, criar, acompanhar, continuar, cancelar)
        │
        ▼
domínio (agente, run, conta, repositório, evento)
        │
        ▼
adaptadores
        ├── Cloud Agents API  https://api.cursor.com
        └── Android Keystore  (a chave não sai do aparelho)
```

A tela não conhece OkHttp. O domínio não conhece Android nem HTTP. O caso de uso não monta JSON e não abre o Keystore. Quem fala com a API é o adaptador HTTP. Quem guarda a chave é o adaptador de credencial.

## Camadas

| Camada                  | Pacote                            | Responsabilidade                                                           |
| ----------------------- | --------------------------------- | -------------------------------------------------------------------------- |
| Domínio                 | `dev.remoteagent.domain`          | Agente, run, conta, repositório, evento de stream. Sem Android, sem OkHttp |
| Aplicação               | `dev.remoteagent.application`     | Um caso de uso por ação. Devolve estado e `Flow`                           |
| Adaptador HTTP          | `dev.remoteagent.data.api`        | OkHttp, Bearer, JSON, leitor de SSE, espera de `429`                       |
| Adaptador de credencial | `dev.remoteagent.data.credencial` | Cifra a chave com o Android Keystore e apaga o arquivo                     |
| Tela                    | `dev.remoteagent.ui`              | Compose, Material 3, um ViewModel por tela                                 |

Um módulo Gradle: `app/`. O código de domínio e de aplicação não importa Android, para o teste de unidade rodar na JVM.

## Stack

| Camada                                 | Escolha                                                          |
| -------------------------------------- | ---------------------------------------------------------------- |
| Linguagem                              | Kotlin. Identificadores em inglês. Pacote raiz `dev.remoteagent` |
| Tela                                   | Jetpack Compose, Material 3, Navigation Compose                  |
| Aparelho                               | `minSdk` 26                                                      |
| HTTP                                   | OkHttp 4.12.0. kotlinx.serialization 1.9.0 no JSON               |
| Credencial                             | Android Keystore. Arquivo excluído de backup                     |
| Teste de domínio, parser e caso de uso | JUnit na JVM, API falsa, sem rede e sem aparelho                 |
| Teste de tela                          | Fora do primeiro corte, junto com o percurso manual              |
| Formato                                | ktlint 1.8.0, plugin Gradle 14.2.0, na tarefa `test`             |
| Commits                                | Conventional Commits, em português                               |

A change `fundacao` gravou as versões estáveis abaixo. Biblioteca nova só entra na change que tiver um requisito para ela.

| Peça                  | Versão     |
| --------------------- | ---------- |
| Gradle                | 9.8.1      |
| Android Gradle Plugin | 9.4.1      |
| Kotlin                | 2.5.0      |
| Plugin do Compose     | 2.5.0      |
| Compose BOM           | 2026.11.01 |
| activity-compose      | 1.13.0     |
| OkHttp                | 4.12.0     |
| kotlinx.serialization | 1.9.0      |
| Plugin serialization  | 2.5.0      |
| JUnit                 | 4.13.2     |
| `compileSdk`          | 37.1       |
| `targetSdk`           | 36         |
| `minSdk`              | 26         |

O `compileSdk` 37.1 é o que o Compose BOM `2026.11.01` exige. O Kotlin 2.5.0 lista o AGP 9.4.1 e o Gradle 9.8.1 dentro da faixa que ele suporta por completo.

## Internet

O app fala só com `https://api.cursor.com`. Não há servidor nosso no meio. A chave vai no header e não volta em log.

`GET /v1/repositories` pode levar dezenas de segundos e tem teto de 5 pedidos por minuto e 30 por hora. A lista fica na memória da sessão.

## Onde o código mora

`app/src/main/kotlin/dev/remoteagent/`, nos pacotes da tabela acima. A change `fundacao` criou o módulo. A change `chave` acrescentou o adaptador de `GET /v1/me` e o cofre da chave. A change `agentes` lista a conta com `GET /v1/agents`. A change `novo` cria o agente com `POST /v1/agents`. A change `run` abre a run, acompanha o stream SSE, continua e cancela. A change `pastas` lista o destino desta máquina e abre a run nessa pasta. A change `conversa` abre a conversa dessa pasta e lista as que o processo devolve.

## Projeto irmão

O destino desta máquina é o repositório `workspace-agent`, ao lado deste. Detalhe em [05](05-programa-local.md).

```text
cloud-agent (este app)
        │
        ├── nuvem ──────────► https://api.cursor.com
        │
        └── esta máquina ───► workspace-agent (Python, cursor-sdk)
                                    │
                                    ├── bridge em 127.0.0.1
                                    └── cwd da pasta escolhida
```

A chave da plataforma é gravada na janela do `workspace-agent` e não entra neste app. A fundação deste repositório não cria o processo.
