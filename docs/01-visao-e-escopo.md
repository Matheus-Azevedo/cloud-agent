# Visão e escopo

**Data:** 2026-12-01, revista em 2026-12-25 ([ADR-007](adr/ADR-007-so-workspace-agent.md))  
**Estado:** aceite para o primeiro corte

## Por que o app existe

A pessoa quer dirigir, pelo celular, uma run numa pasta que já está no computador. O processo que executa essa run é o `workspace-agent`, repositório irmão deste. O Remote-Agent é o cliente Android desse processo.

## Quem usa

A pessoa que compilou ou baixou o código, roda o `workspace-agent` no próprio computador e gravou a chave da plataforma na janela dele. O celular usa o endereço e o segredo que a janela mostra.

Não há chave do projeto. Não há conta compartilhada. Não há revenda de acesso.

## O que a solução faz

- Guarda o endereço e o segredo da máquina, cifrados no aparelho.
- Lista os diretórios que o `workspace-agent` já guardou e as conversas que ele devolve.
- Abre uma run num diretório com um prompt.
- Mostra a conversa e manda o prompt seguinte na mesma conversa.
- Mostra os comandos da pasta quando o prompt começa com `/`.
- Escolhe o modelo da run local, gravado no `workspace-agent`.
- Para a run em andamento.

O app fala só com o endereço do `workspace-agent`. Não chama `https://api.cursor.com`.

## Primeiro corte

- Abertura direto em Diretório local. Sem endereço gravado, escolha de `Cabo`, `Wi-Fi` ou `Túnel`, com endereço e segredo.
- Lista de diretórios e de conversas, com `Atualizar` e `Desconectar`.
- Conversa da pasta lida a cada 2 segundos enquanto está aberta.
- Prompt seguinte, comandos da pasta e `Parar`.
- Seletor de modelo da run local, com o padrão da conta em primeiro.

## Projeto irmão

O processo que abre a run na pasta desta máquina é o repositório `workspace-agent`, ao lado deste. Os dois andam juntos. A conversa já aberta no editor não entra nesse canal. Detalhe em [05](05-programa-local.md) e no [ADR-006](adr/ADR-006-programa-local.md).

## Próximo passo

Fora deste corte: listar no celular as conversas do `workspace-agent` por espaço e conta, nas runs do Cursor e na extensão do Claude, abrir, mandar prompt e acompanhar ao vivo. Cada parte entra numa change própria, e o acompanhamento ao vivo pede outro ADR.

## Fora do primeiro corte

- O código do `workspace-agent`. Ele tem o próprio repositório e a própria fundação.
- Remote Control, o pareamento do app de iOS, o comando `/remote` e qualquer protocolo não publicado.
- Conexão direta com a nuvem da plataforma. Saiu pelo [ADR-007](adr/ADR-007-so-workspace-agent.md).
- Acompanhar ao vivo e aviso com o app fechado.
- Editor, terminal e navegador de arquivos.
- Diff, merge e artefatos.
- Cadastrar ou retirar diretório pelo celular. Isso fica na página do processo, no computador.
- Publicação na Play Store. O repositório entrega o código e o jeito de gerar o APK.

## Glossário

| Termo           | Significado                                                                                                                    |
| --------------- | ------------------------------------------------------------------------------------------------------------------------------ |
| Workspace agent | Processo em Python no repositório irmão. Executa uma run nova na pasta. A janela dele configura pastas, chave, segredo e túnel |
| Endereço        | URL do `workspace-agent` que o celular alcança: cabo, rede local ou túnel                                                      |
| Segredo         | Valor da página Celular do `workspace-agent`. Vai no header `Authorization` e fica só no aparelho, cifrado                     |
| Diretório       | Pasta deste computador já cadastrada no `workspace-agent`                                                                      |
| Conversa        | Agente aberto pelo `workspace-agent` num diretório, com uma ou mais runs                                                       |
| Run             | Uma passagem a partir de um prompt. O estado de execução mora na run                                                           |
| Chave           | Chave da plataforma. Fica só no `workspace-agent`, nunca no app                                                                |
