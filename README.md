# cloud-agent

[![Verificar](https://github.com/Matheus-Azevedo/cloud-agent/actions/workflows/verificar.yml/badge.svg)](https://github.com/Matheus-Azevedo/cloud-agent/actions/workflows/verificar.yml)
[![Licença](https://img.shields.io/badge/licença-Apache--2.0-blue)](LICENSE)

O app Android que comanda, pelo celular, os agentes de IA que rodam no seu computador.

Ele é o par do [`workspace-agent`](https://github.com/Matheus-Azevedo/workspace-agent), que precisa estar instalado e ligado no computador. Sozinho, o app não faz nada. O nome vem da primeira versão, que falava com agentes na nuvem; hoje ele fala só com a sua máquina.

> **Projeto pessoal e não oficial.** Não tem vínculo com a Cursor (Anysphere), a Anthropic nem o Google.

## O que ele faz

- Mostra os espaços do computador e as conversas de cada um.
- Abre uma conversa nova, manda o pedido, mostra a resposta e as ferramentas que o agente usou.
- Responde às perguntas com opções que o agente faz no meio do trabalho.
- Para a run.
- Conecta por cabo USB, Wi-Fi cifrado ou túnel, e troca de caminho sem pedir o segredo de novo.

A conversa de um espaço Claude aparece só para leitura.

## Instalar

Ainda não há versão pronta para baixar: o app é compilado no computador. Precisa de JDK 17, do Android SDK (plataforma 37.1) e de um celular com Android 8 ou mais novo, com a depuração USB ligada.

```sh
git clone https://github.com/Matheus-Azevedo/cloud-agent.git
cd cloud-agent
./gradlew installDebug
```

No computador, abra o Início do `workspace-agent` e vá à página **Celular**: ela mostra o endereço e o segredo. No app, escolha o caminho, preencha os dois e toque em conectar.

## Segurança

O segredo fica cifrado com o Android Keystore e fora do backup. No Wi-Fi, o app só o envia por HTTPS e depois de o computador provar que o conhece ([ADR-008](docs/adr/ADR-008-wifi-cifrado.md)). A chave da conta de IA nunca chega ao celular. Quem tem o segredo consegue pedir ao agente que rode comandos no computador, então trate-o como uma senha. Para avisar sobre uma falha, veja [SECURITY.md](SECURITY.md).

## Desenvolver

```sh
./gradlew ktlintCheck test assembleDebug
```

Kotlin e Jetpack Compose, um módulo só, em [`app/`](app/). As regras estão em [CONTRIBUTING.md](CONTRIBUTING.md), e o caderno do projeto, com requisitos, arquitetura e decisões, em [docs/](docs/README.md).

## In English

An unofficial, personal Android client for [`workspace-agent`](https://github.com/Matheus-Azevedo/workspace-agent), which must be running on your Linux computer. From the phone you pick a space, start a conversation, read the answer, reply to the agent's questions and stop the run, over USB, encrypted Wi-Fi or a tunnel. There is no prebuilt APK yet: build it with `./gradlew installDebug`. The interface and documentation are in Portuguese.

## Licença

[Apache-2.0](LICENSE).
