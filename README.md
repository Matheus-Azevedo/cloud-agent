# Remote-Agent

Cliente Android, não oficial, do processo [`../workspace-agent`](../workspace-agent/README.md). Pelo celular, a pessoa escolhe uma pasta deste computador, abre uma run nela, manda o prompt seguinte, acompanha a resposta e para a run.

O app fala só com o `workspace-agent`, por cabo, Wi-Fi ou túnel, com o endereço e o segredo da máquina. A chave da plataforma fica na janela do `workspace-agent` e não entra no app. O computador fica ligado e o processo rodando enquanto o celular dirige a pasta. A conversa já aberta no editor não entra nesse canal.

Na primeira vez, a tela Conectar pede o caminho (`Cabo`, `Wi-Fi` ou `Túnel`), o endereço e o segredo. Depois, o app abre em Espaços, com um cartão por espaço do computador. Tocar num cartão mostra as conversas desse espaço e o botão `Nova conversa`. O chip na barra abre a folha Máquina, que troca de caminho sem pedir o segredo de novo. Na conversa, a seta de enviar fica dentro da caixa do prompt e vira `Parar` enquanto a run anda. A resposta aparece com negrito, código e lista, e as ferramentas ficam recolhidas numa linha. Um prompt que começa com `/` mostra os comandos da pasta. Conversa do Claude é só leitura. Quando a run faz uma pergunta com opções, um cartão mostra as alternativas e devolve a escolha.

Até a change `remover-nuvem`, o app também falava com a Cloud Agents API. Essa parte saiu pelo [ADR-007](docs/adr/ADR-007-so-workspace-agent.md).

Este repositório é público, licença Apache-2.0. O caderno de produto fica em [`docs/`](docs/README.md). Quem for implementar com IA começa por [`AGENTS.md`](AGENTS.md). O módulo Android está em [`app/`](app/). As próximas changes seguem o OpenSpec.

## Em inglês

Unofficial Android client for the sibling `workspace-agent` process. From the phone, a person picks a folder on this computer, starts a run there, sends follow-up prompts, reads the answer, and stops the run. The app talks only to `workspace-agent`, over cable, Wi-Fi, or the tunnel, using the machine address and secret. The platform API key stays in `workspace-agent` and never reaches the app. The app has no connection to iOS Remote Control. An editor chat already open on the computer stays on that computer.

## Documentos

| Documento                                                | Conteúdo                                                   |
| -------------------------------------------------------- | ---------------------------------------------------------- |
| [Visão e escopo](docs/01-visao-e-escopo.md)              | O que o Remote-Agent é e o que fica fora do primeiro corte |
| [Requisitos](docs/02-requisitos.md)                      | O que a primeira versão faz                                |
| [Arquitetura e stack](docs/03-arquitetura-e-stack.md)    | Como as partes se ligam e com o quê são feitas             |
| [Telas](docs/04-telas.md)                                | As quatro telas e os estados de cada uma                   |
| [Workspace agent](docs/05-programa-local.md)             | Ponte para o projeto irmão `workspace-agent`               |
| [Convenções](docs/CONVENCOES-APP.md)                     | Regras do código, dos testes e do review                   |
| [ADR-001](docs/adr/ADR-001-cliente-cloud-agents.md)      | Cliente da nuvem. Substituído pelo ADR-007                 |
| [ADR-002](docs/adr/ADR-002-kotlin-compose.md)            | App nativo em Kotlin e Jetpack Compose                     |
| [ADR-003](docs/adr/ADR-003-chave-no-keystore.md)         | Chave no Keystore. Substituído pelo ADR-007                |
| [ADR-004](docs/adr/ADR-004-camadas-testes-e-review.md)   | Camadas, testes e review                                   |
| [ADR-005](docs/adr/ADR-005-stream-com-leitura-da-run.md) | SSE da run de nuvem. Substituído pelo ADR-007              |
| [ADR-006](docs/adr/ADR-006-programa-local.md)            | O processo na máquina é o repositório `workspace-agent`    |
| [ADR-007](docs/adr/ADR-007-so-workspace-agent.md)        | Por enquanto o app fala só com o `workspace-agent`         |
| [ADR-008](docs/adr/ADR-008-wifi-cifrado.md)              | Wi-Fi cifrado, com prova do computador                     |
