# Visão e escopo

**Data:** 2026-12-01, revista em 2026-12-30 ([ADR-007](adr/ADR-007-so-workspace-agent.md))  
**Estado:** aceite para o primeiro corte

## Por que o app existe

A pessoa quer dirigir, pelo celular, uma run numa pasta que já está no computador. O processo que executa essa run é o `workspace-agent`, repositório irmão deste. O Remote-Agent é o cliente Android desse processo.

## Quem usa

A pessoa que compilou ou baixou o código, roda o `workspace-agent` no próprio computador e gravou a chave da plataforma na janela dele. O celular usa o endereço e o segredo que a janela mostra.

Não há chave do projeto. Não há conta compartilhada. Não há revenda de acesso.

## O que a solução faz

- Guarda o segredo da máquina e um endereço por caminho (`Cabo`, `Wi-Fi` e `Túnel`), cifrados no aparelho.
- Lista os espaços que o `workspace-agent` já guardou e as conversas de cada um.
- Abre uma run num espaço com um prompt.
- Mostra a conversa e manda o prompt seguinte na mesma conversa.
- Mostra os comandos da pasta quando o prompt começa com `/`.
- Escolhe o modelo da run local, gravado no `workspace-agent`.
- Para a run em andamento.

O app fala só com o endereço do `workspace-agent`. Não chama `https://api.cursor.com`.

## Primeiro corte

- Conectar na primeira vez, com `Cabo`, `Wi-Fi` ou `Túnel`, endereço e segredo. Depois, a abertura é em Espaços.
- Folha Máquina: trocar de caminho sem repetir o segredo, incluir ou editar endereço, trocar o segredo e esquecer a máquina.
- Espaços em cartões e, em cada Espaço, as conversas agrupadas por dia. Puxar a lista atualiza.
- Conversa lida a cada 2 segundos enquanto está aberta.
- Prompt seguinte, comandos da pasta e `Parar`.
- Modelo escolhido na conversa nova, com `Auto` em primeiro.
- Conversa do Claude: leitura sempre; envio, pergunta, permissão e `Parar` com `Claude pelo celular` ligado no computador.

## Projeto irmão

O processo que abre a run na pasta desta máquina é o repositório `workspace-agent`, ao lado deste. Os dois andam juntos. A conversa já aberta no editor não entra nesse canal. Detalhe em [05](05-programa-local.md) e no [ADR-006](adr/ADR-006-programa-local.md).

## Próximo passo

Fora deste corte: o `workspace-agent` enviar o provedor, a conta, a cor e os diretórios de cada espaço, e o título e a data das conversas. O app já lê esses campos. Enquanto eles não chegam, mostra só o nome do espaço e o estado. Cada parte entra numa change própria, e trocar a leitura a cada 2 segundos por um stream pede outro ADR.

## Fora do primeiro corte

- O código do `workspace-agent`. Ele tem o próprio repositório e a própria fundação.
- Remote Control, o pareamento do app de iOS, o comando `/remote` e qualquer protocolo não publicado.
- Conexão direta com a nuvem da plataforma. Saiu pelo [ADR-007](adr/ADR-007-so-workspace-agent.md).
- Stream da resposta e aviso com o app fechado.
- Editor, terminal e navegador de arquivos.
- Diff, merge e artefatos.
- Cadastrar ou retirar diretório pelo celular. Isso fica na página do processo, no computador.
- Publicação na Play Store. O app pronto sai nas versões do GitHub.

## Glossário

| Termo           | Significado                                                                                                                    |
| --------------- | ------------------------------------------------------------------------------------------------------------------------------ |
| Workspace agent | Processo em Python no repositório irmão. Executa uma run nova na pasta. A janela dele configura pastas, chave, segredo e túnel |
| Endereço        | URL do `workspace-agent` que o celular alcança: cabo, rede local ou túnel                                                      |
| Segredo         | Valor da página Celular do `workspace-agent`. Vai no header `Authorization` e fica só no aparelho, cifrado                     |
| Espaço          | Pasta deste computador já cadastrada no `workspace-agent`, com provedor e conta. Pode ter mais de um diretório                 |
| Caminho         | Por onde o celular alcança o computador: `Cabo`, `Wi-Fi` ou `Túnel`. Cada um tem o próprio endereço                            |
| Conversa        | Agente aberto num espaço, com uma ou mais runs                                                                                 |
| Run             | Uma passagem a partir de um prompt. O estado de execução mora na run                                                           |
| Chave           | Chave da plataforma. Fica só no `workspace-agent`, nunca no app                                                                |
