# Telas do Remote-Agent

Mockups estáticos do app, já na versão escolhida. Cada arquivo é uma tela. Onde há mais de um bloco, os seguintes são estados da mesma tela. Todos os dados são fictícios e a mesma conta, Ana, aparece em todas.

Como ver: abra [`index.html`](index.html) no navegador. Não precisa de servidor nem de build. O que se vê é um telefone. A barra de horário e o traço de baixo são do aparelho desenhado. O app Android não implementa essas duas peças.

| Tela               | Arquivo                      | O que mostra                                                                    |
| ------------------ | ---------------------------- | ------------------------------------------------------------------------------- |
| Chave              | [chave.html](chave.html)     | Colar, validar, recusa, falta de permissão, sem rede e a lista depois de gravar |
| Agentes            | [agentes.html](agentes.html) | Lista, carregando, vazia, erro e a volta para a chave                           |
| Repositório remoto | [novo.html](novo.html)       | Configuração em cima e as conversas criadas nesta abertura embaixo              |
| Agente             | [agente.html](agente.html)   | Texto, ferramenta, continuação, cancelar, falha, ocupado e ao vivo expirado     |
| Diretório local    | [pastas.html](pastas.html)   | Lista deste computador para abrir a run. O cadastro fica na página do processo  |
| Configurações      | [ajustes.html](ajustes.html) | Conta, confirmação de apagar e chave sem e-mail                                 |

## Escolha da tela

Decidida em 1 dez 2026. O HTML mostra só esta versão.

| Tela               | O que fica                                                                                                                                                                                                                                                                                                                                       |
| ------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| Todas              | Um telefone de 390px de largura. Blocos empilhados. Botão principal na largura da tela. Sem layout de tablet no primeiro corte                                                                                                                                                                                                                   |
| Chave              | Campo único e Validar. No sucesso o campo some e abre a lista                                                                                                                                                                                                                                                                                    |
| Agentes            | Cartões, não tabela. Em curso e Parado no lugar de ACTIVE e IDLE. Mostrar mais quando houver outra página                                                                                                                                                                                                                                        |
| Repositório remoto | URL sempre editável. A lista do GitHub ajuda e não impede colar GitLab, Bitbucket ou Azure DevOps. O modelo é um seletor fechado; o padrão da conta vem primeiro e omite o modelo. O seletor e os parâmetros do modelo escolhido ficam no mesmo bloco. Fast é um interruptor. Criar lista a conversa embaixo; o prompt se escreve ao entrar nela |
| Agente             | Uma run. Cancelar só com run ativa. O ícone abre `agent.url` no navegador do aparelho                                                                                                                                                                                                                                                            |
| Diretório local    | Só escolha. Cadastrar e retirar abrem a página local do `workspace-agent`                                                                                                                                                                                                                                                                        |
| Configurações      | A frase de projeto não oficial fica no corpo, não num aviso passageiro. Apagar pede confirmação numa folha                                                                                                                                                                                                                                       |

## Regras aplicadas

- O produto é o app. Estes arquivos são o desenho, abertos no navegador.
- Plano: sem gradiente e sem sombra. O aviso fica numa faixa no rodapé e não cobre o conteúdo.
- Texto do app em 16px. A data e a dica ficam em 14px. A frase de abertura de cada tela diz o que ela mostra.
- Cor nunca é o único sinal: toda etiqueta tem texto.
- Botão em progresso troca a palavra por um indicador e mantém a largura.

## Vocabulário na tela

| Na tela     | Na API                                              |
| ----------- | --------------------------------------------------- |
| Em curso    | `ACTIVE` no agente                                  |
| Parado      | `IDLE`                                              |
| Preparando  | `CREATING`                                          |
| Trabalhando | `RUNNING`                                           |
| Concluída   | `FINISHED`                                          |
| Cancelada   | `CANCELLED`                                         |
| Falhou      | `ERROR`                                             |
| Chave       | Credencial da pessoa. O valor não volta para a tela |
