# Telas do Remote-Agent

Mockups estáticos do app, já na versão escolhida. Onde há mais de um bloco, os seguintes são estados da mesma tela. Todos os dados são fictícios.

Como ver: abra [`index.html`](index.html) no navegador. Não precisa de servidor nem de build. O que se vê é um telefone. A barra de horário e o traço de baixo são do aparelho desenhado. O app Android não implementa essas duas peças.

| Tela            | Arquivo                    | O que mostra                                                                                |
| --------------- | -------------------------- | ------------------------------------------------------------------------------------------- |
| Diretório local | [pastas.html](pastas.html) | Caminho, lista deste computador, vazia, processo sem resposta e a conversa da pasta, no fim |

## Proposta em revisão

Change [`telas-espacos`](../../openspec/changes/telas-espacos/proposal.md). Quando for aprovada e implementada, estas telas substituem Diretório local.

| Tela     | Arquivo                        | O que mostra                                                                                                  |
| -------- | ------------------------------ | ------------------------------------------------------------------------------------------------------------- |
| Máquina  | [maquina.html](maquina.html)   | Conectar na primeira vez, trocar entre Cabo, Wi-Fi e Túnel, caminho sem endereço, caminho que caiu e esquecer |
| Espaços  | [espacos.html](espacos.html)   | Tela raiz. Um cartão por espaço com cor, provedor, conta e conversas; carregando, vazio e sem resposta        |
| Espaço   | [espaco.html](espaco.html)     | Conversas do espaço agrupadas por dia, `Nova conversa`, escolha do diretório e espaço vazio                   |
| Conversa | [conversa.html](conversa.html) | Ao vivo, ferramentas recolhidas e abertas, folha do modelo e conversa nova                                    |

Na proposta, `running` aparece como `Rodando`.

As telas Chave, Agentes, Repositório remoto, Agente e Configurações saíram com o [ADR-007](../adr/ADR-007-so-workspace-agent.md).

## Escolha da tela

Decidida em 1 dez 2026. O HTML mostra só esta versão.

| Tela            | O que fica                                                                                                                     |
| --------------- | ------------------------------------------------------------------------------------------------------------------------------ |
| Todas           | Um telefone de 390px de largura. Blocos empilhados. Botão principal na largura da tela. Sem layout de tablet no primeiro corte |
| Diretório local | Só escolha. Cadastrar e retirar abrem a página local do `workspace-agent`. É a tela raiz e não tem `Voltar`                    |
| Conversa        | O prompt numa caixa presa ao fim da tela, com a seta de enviar dentro. Os prompts seguintes ficam na mesma tela                |

## Regras aplicadas

- O produto é o app. Estes arquivos são o desenho, abertos no navegador.
- Plano: sem gradiente e sem sombra. O aviso fica numa faixa no rodapé e não cobre o conteúdo.
- Texto do app em 16px. A data e a dica ficam em 14px. A frase de abertura de cada tela diz o que ela mostra.
- Cor nunca é o único sinal: toda etiqueta tem texto.
- Botão em progresso troca a palavra por um indicador e mantém a largura.

## Vocabulário na tela

| Na tela      | No `workspace-agent` |
| ------------ | -------------------- |
| Em andamento | `running`            |
| Terminada    | `finished`           |
| Cancelada    | `cancelled`          |
| Erro         | `error` ou `failed`  |
