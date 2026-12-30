# Arquitetura e stack

**Data:** 2026-12-01, revista em 2026-12-30  
**Estado:** aceite para o primeiro corte  
**Decisões:** [ADR-002](adr/ADR-002-kotlin-compose.md), [ADR-004](adr/ADR-004-camadas-testes-e-review.md), [ADR-006](adr/ADR-006-programa-local.md), [ADR-007](adr/ADR-007-so-workspace-agent.md)

## Peças

```text
tela (Jetpack Compose)
        │
        ▼
Session em MainActivity (Connect, Spaces, Space ou Conversation)
        │
        ▼
caso de uso (máquina, espaços, conversa)
        │
        ▼
domínio (máquina, pasta, conversa, comando)
        │
        ▼
adaptadores
        ├── workspace-agent   endereço e segredo da máquina
        └── Android Keystore  (cifra machine.bin; a chave não sai do aparelho)
```

A tela não conhece OkHttp. O domínio não conhece Android nem HTTP. O caso de uso não monta JSON e não abre o Keystore. Quem fala com o `workspace-agent` é o adaptador HTTP. Quem guarda o endereço e o segredo é o adaptador de credencial.

O estado é uma máquina de estados, `Session`, com quatro casos: `Connect`, `Spaces`, `Space` e `Conversation`. A folha Máquina é um campo da `Session` e abre por cima de Espaços, Espaço e Conversa. `MainActivity` monta os casos de uso à mão e troca a tela conforme o estado. Não há ViewModel, injeção de dependência nem Navigation Compose.

## Camadas

| Camada                  | Pacote                            | Responsabilidade                                                                        |
| ----------------------- | --------------------------------- | --------------------------------------------------------------------------------------- |
| Domínio                 | `dev.remoteagent.domain`          | Máquina e caminhos, pasta, conversa, grupos por dia, comando. Sem Android, sem OkHttp   |
| Aplicação               | `dev.remoteagent.application`     | `OpenMachine`, `OpenSpaces` e `OpenConversation`, os formulários e `Session`            |
| Adaptador HTTP          | `dev.remoteagent.data.api`        | OkHttp, Bearer com o segredo da máquina, JSON, linha de log sem segredo                 |
| Adaptador de credencial | `dev.remoteagent.data.credencial` | Cifra `machine.bin` com o Android Keystore. Apaga o `credential.bin` antigo na abertura |
| Tela                    | `dev.remoteagent.ui`              | Compose, Material 3. `MainActivity` guarda a `Session` e chama os casos de uso          |

Um módulo Gradle: `app/`. O código de domínio e de aplicação não importa Android, para o teste de unidade rodar na JVM.

## Stack

| Camada                                 | Escolha                                                          |
| -------------------------------------- | ---------------------------------------------------------------- |
| Linguagem                              | Kotlin. Identificadores em inglês. Pacote raiz `dev.remoteagent` |
| Tela                                   | Jetpack Compose, Material 3                                      |
| Aparelho                               | `minSdk` 26                                                      |
| HTTP                                   | OkHttp 4.12.0. kotlinx.serialization 1.9.0 no JSON               |
| Credencial                             | Android Keystore cifra `machine.bin`. Excluído de backup         |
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

O app fala só com os endereços do `workspace-agent` que a pessoa gravou, um por caminho: `http://127.0.0.1:8765` no cabo, o da rede local e o do túnel. Os pedidos vão pelo caminho em uso. Quando ele cai, ou com a folha Máquina aberta, o app testa os outros com `GET /pastas`. Não há servidor nosso no meio e não há pedido a outro host. O segredo vai no header e não volta em log.

## Onde o código mora

`app/src/main/kotlin/dev/remoteagent/`, nos pacotes da tabela acima. A change `fundacao` criou o módulo. A change `pastas` lista o destino desta máquina e abre a run nessa pasta. A change `conversa` abre a conversa dessa pasta e lista as que o processo devolve. A change `telas-espacos` trocou a tela única das pastas por Máquina, Espaços, Espaço e Conversa. A change `remover-nuvem` tirou a conexão direta com a nuvem e as telas que dependiam dela ([ADR-007](adr/ADR-007-so-workspace-agent.md)).

## Projeto irmão

O processo desta máquina é o repositório `workspace-agent`, ao lado deste. Detalhe em [05](05-programa-local.md).

```text
cloud-agent (este app)
        │
        └── cabo, Wi-Fi ou túnel ───► workspace-agent (Python, cursor-sdk)
                                            │
                                            ├── bridge em 127.0.0.1
                                            └── cwd da pasta escolhida
```

A chave da plataforma é gravada na janela do `workspace-agent` e não entra neste app. A fundação deste repositório não cria o processo.
