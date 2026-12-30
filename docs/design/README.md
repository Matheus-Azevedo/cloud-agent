# Telas do Remote-Agent

Mockups estáticos do app, já na versão escolhida. Onde há mais de um bloco, os seguintes são estados da mesma tela. Todos os dados são fictícios.

Como ver: abra [`index.html`](index.html) no navegador. Não precisa de servidor nem de build. O que se vê é um telefone. A barra de horário e o traço de baixo são do aparelho desenhado. O app Android não implementa essas duas peças.

| Tela     | Arquivo                        | O que mostra                                                                                                  |
| -------- | ------------------------------ | ------------------------------------------------------------------------------------------------------------- |
| Máquina  | [maquina.html](maquina.html)   | Conectar na primeira vez, trocar entre Cabo, Wi-Fi e Túnel, caminho sem endereço, caminho que caiu e esquecer |
| Espaços  | [espacos.html](espacos.html)   | Tela raiz. Um cartão por espaço com cor, provedor, conta e conversas; carregando, vazio e sem resposta        |
| Espaço   | [espaco.html](espaco.html)     | Conversas do espaço agrupadas por dia, `Nova conversa`, escolha do diretório e espaço vazio                   |
| Conversa | [conversa.html](conversa.html) | Ao vivo, ferramentas recolhidas e abertas, folha do modelo, conversa nova e conversa do Claude só leitura     |

Estas telas foram construídas na change [`telas-espacos`](../../openspec/changes/archive/2026-12-30-telas-espacos/proposal.md). O desenho a seguir continua sendo este.

As telas Chave, Agentes, Repositório remoto, Agente e Configurações saíram com o [ADR-007](../adr/ADR-007-so-workspace-agent.md).

## Escolha da tela

| Tela     | O que fica                                                                                                                                     |
| -------- | ---------------------------------------------------------------------------------------------------------------------------------------------- |
| Todas    | Um telefone de 390px de largura. Blocos empilhados. Sem layout de tablet no primeiro corte                                                     |
| Máquina  | Um segredo e um endereço por caminho. Trocar de caminho não pede o segredo de novo. Trocar segredo mantém os endereços. Esquecer fica separado |
| Espaços  | Tela raiz, sem `Voltar`. Um cartão por espaço                                                                                                  |
| Espaço   | Conversas do espaço, agrupadas por dia. `Nova conversa` numa faixa própria no rodapé                                                           |
| Conversa | Título e espaço na barra. Ferramentas recolhidas. Modelo no chip do prompt só em conversa nova. `Parar` enquanto a run anda                    |

## Regras aplicadas

- O produto é o app. Estes arquivos são o desenho, abertos no navegador.
- Plano: sem gradiente e sem sombra. O aviso fica numa faixa no rodapé e não cobre o conteúdo.
- Texto do app em 16px. A data e a dica ficam em 14px. A frase de abertura de cada tela diz o que ela mostra. Espaços e Espaço não têm essa frase: o título da barra já diz.
- Cor nunca é o único sinal: toda etiqueta tem texto.
- Botão em progresso troca a palavra por um indicador e mantém a largura.

## Vocabulário na tela

| Na tela   | No `workspace-agent` |
| --------- | -------------------- |
| Rodando   | `running`            |
| Terminada | `finished`           |
| Cancelada | `cancelled`          |
| Erro      | `error` ou `failed`  |

Na lista de Espaço, uma conversa que não está rodando nem com erro mostra `Aberta` ou `Fechada`, pelo campo `open`.
