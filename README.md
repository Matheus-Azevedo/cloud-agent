# cloud-agent

[![Verificar](https://github.com/Matheus-Azevedo/cloud-agent/actions/workflows/verificar.yml/badge.svg)](https://github.com/Matheus-Azevedo/cloud-agent/actions/workflows/verificar.yml)
[![Licença](https://img.shields.io/badge/licença-Apache--2.0-blue)](LICENSE)

O app Android que comanda, pelo celular, os agentes de IA que rodam no seu computador.

Ele é o par do [`workspace-agent`](https://github.com/Matheus-Azevedo/workspace-agent), que precisa estar instalado e ligado no computador. Sozinho, o app não faz nada. O nome vem da primeira versão, que falava com agentes na nuvem; hoje ele fala só com a sua máquina.

> **Projeto pessoal e não oficial.** Não tem vínculo com a Cursor (Anysphere), a Anthropic nem o Google.

## O que ele faz

- Mostra os espaços do computador e as conversas de cada um.
- Abre uma conversa nova, manda o pedido, mostra a resposta e as ferramentas que o agente usou.
- Responde às perguntas que o agente faz no meio do trabalho, com opções ou com texto.
- Para a run.
- Conecta por cabo USB, Wi-Fi cifrado ou túnel, e troca de caminho sem pedir o segredo de novo.

Num espaço Claude, a conversa vem só para leitura. Com «Claude pelo celular» ligado no computador, o app também envia, responde, permite ou nega cada ação e para. A função é experimental.

## Instalar

Precisa de um celular com Android 8 ou mais novo.

1. No celular, baixe o [`cloud-agent.apk`](https://github.com/Matheus-Azevedo/cloud-agent/releases/latest/download/cloud-agent.apk) da última versão. A página **Celular** do Início mostra um QR code com esse mesmo endereço.
2. Abra o arquivo. O Android avisa que o app não vem da loja e pede para permitir a instalação por aquele navegador. Permita, instale e, se quiser, desligue a permissão depois. O Play Protect também pode avisar que não conhece o app.
3. Para atualizar, baixe a versão nova e instale por cima. A conexão com o computador continua.

Baixe só por esta página. Para conferir o arquivo num computador, baixe também o [`cloud-agent.apk.sha256`](https://github.com/Matheus-Azevedo/cloud-agent/releases/latest/download/cloud-agent.apk.sha256) e rode, na mesma pasta:

```sh
sha256sum --check cloud-agent.apk.sha256
```

Todas as versões são assinadas com a mesma chave, e a impressão digital dela está em [`app/assinatura.sha256`](app/assinatura.sha256). O Android recusa uma atualização assinada por outra.

### Conectar

No computador, abra o Início do `workspace-agent` e vá à página **Celular**: ela mostra o endereço e o segredo. No app, escolha o caminho, preencha os dois e toque em conectar.

## Segurança

O segredo fica cifrado com o Android Keystore e fora do backup. No Wi-Fi, o app só o envia por HTTPS e depois de o computador provar que o conhece ([ADR-008](docs/adr/ADR-008-wifi-cifrado.md)). A chave da conta de IA nunca chega ao celular. Quem tem o segredo consegue pedir ao agente que rode comandos no computador, então trate-o como uma senha. Para avisar sobre uma falha, veja [SECURITY.md](SECURITY.md).

## Desenvolver

Precisa de JDK 17 e do Android SDK (plataforma 37.1). O `installDebug` instala o app de teste num celular com a depuração USB ligada. Ele se chama `Remote-Agent` e convive com o app publicado.

```sh
git clone https://github.com/Matheus-Azevedo/cloud-agent.git
cd cloud-agent
./gradlew ktlintCheck test assembleDebug
./gradlew installDebug
```

Kotlin e Jetpack Compose, um módulo só, em [`app/`](app/). As regras estão em [CONTRIBUTING.md](CONTRIBUTING.md), e o caderno do projeto, com requisitos, arquitetura e decisões, em [docs/](docs/README.md).

## In English

An unofficial, personal Android client for [`workspace-agent`](https://github.com/Matheus-Azevedo/workspace-agent), which must be running on your Linux computer. From the phone you pick a space, start a conversation, read the answer, reply to the agent's questions and stop the run, over USB, encrypted Wi-Fi or a tunnel. Download the APK from the [latest release](https://github.com/Matheus-Azevedo/cloud-agent/releases/latest). The interface and documentation are in Portuguese.

## Licença

[Apache-2.0](LICENSE).
