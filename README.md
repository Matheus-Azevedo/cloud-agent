# Remote-Agent

Cliente Android, não oficial, da Cloud Agents API do Grok Build. A pessoa usa a própria chave e acompanha agentes de nuvem no celular: lista, cria, lê a run, manda continuação e cancela.

O computador pode ficar fechado. A run acontece numa VM da plataforma. O uso debita o plano de quem é dono da chave. Plano com cloud agents é necessário para iniciar um agente.

O processo na máquina é o projeto irmão [`../workspace-agent`](../workspace-agent/README.md). Ele abre uma run nova na pasta escolhida. Este app fala com ele. A conversa já aberta no editor não entra nesse canal. Os dois andam juntos.

Este repositório é público, licença Apache-2.0. O caderno de produto fica em [`docs/`](docs/README.md). Quem for implementar com IA começa por [`AGENTS.md`](AGENTS.md). O módulo Android está em [`app/`](app/). As próximas changes seguem o OpenSpec.

## Em inglês

Unofficial Android client for the Grok Build Cloud Agents API. Each person brings their own API key. The app does not ship a key, does not log it, and has no connection to iOS Remote Control. The API is in public beta. A plan that includes cloud agents is required to start an agent. A later local program, on the person's computer, starts a new run in a chosen folder. The phone talks only to that program. An editor chat already open on the computer stays on that computer.

## Documentos

| Documento                                                | Conteúdo                                                   |
| -------------------------------------------------------- | ---------------------------------------------------------- |
| [Visão e escopo](docs/01-visao-e-escopo.md)              | O que o Remote-Agent é e o que fica fora do primeiro corte |
| [Requisitos](docs/02-requisitos.md)                      | O que a primeira versão faz                                |
| [Arquitetura e stack](docs/03-arquitetura-e-stack.md)    | Como as partes se ligam e com o quê são feitas             |
| [Telas](docs/04-telas.md)                                | As cinco telas e os estados de cada uma                    |
| [Convenções](docs/CONVENCOES-APP.md)                     | Regras já tomadas para quando o código começar             |
| [ADR-001](docs/adr/ADR-001-cliente-cloud-agents.md)      | Só a Cloud Agents API, com a chave de quem usa             |
| [ADR-002](docs/adr/ADR-002-kotlin-compose.md)            | App nativo em Kotlin e Jetpack Compose                     |
| [ADR-003](docs/adr/ADR-003-chave-no-keystore.md)         | Chave no Android Keystore, fora de backup                  |
| [ADR-004](docs/adr/ADR-004-camadas-testes-e-review.md)   | Camadas, testes e review                                   |
| [Workspace agent](docs/05-programa-local.md)             | Ponte para o projeto irmão `workspace-agent`               |
| [ADR-005](docs/adr/ADR-005-stream-com-leitura-da-run.md) | SSE na tela aberta e leitura da run quando o stream acaba  |
| [ADR-006](docs/adr/ADR-006-programa-local.md)            | O processo na máquina é o repositório `workspace-agent`    |
