# Telas

**Data:** 2026-12-01  
**Estado:** aceite para o primeiro corte

Seis telas de app, desenhadas como telefone. Onde há mais de um bloco, os seguintes são estados da mesma tela. Os mockups estão em [design/](design/README.md). A tela Diretório local vale para o destino `workspace-agent`. A lista em si fica no processo.

## Chave

Primeira tela sem credencial gravada. Uma frase diz que a chave é da própria conta e fica neste aparelho. Campo para colar, botão Validar.

Estados: ociosa, validando, chave recusada (`401`), sem permissão (`403`), sem rede, gravada. Gravada segue para a lista. O segredo não permanece no campo depois do sucesso.

## Agentes

Lista. Cada linha tem nome, estado (`ACTIVE`, `IDLE`, `ARCHIVED` não entra) e data. Puxar atualiza. O fim da lista pede a página seguinte se houver `nextCursor`.

Estados: carregando, com itens, vazia, erro com botão de tentar de novo, sem chave (volta para a tela da chave). Um botão abre o repositório remoto. Outro abre o diretório local. Outro abre Configurações.

## Repositório remoto

Configuração em cima. URL do repositório, com a lista do GitHub da sessão por baixo quando ela existir. Branch opcional. O que o agente deve fazer, no campo `O que fazer`, escrito antes de criar. Modelo num seletor fechado, com o padrão da conta em primeiro, dentro do mesmo bloco das opções do modelo. Ao tocar, a lista abre. As opções da API aparecem nesse bloco, começando no valor padrão. Fast é um interruptor: ligado manda `true` e desligado manda `false`. As outras opções seguem em seletores. O padrão da conta não mostra esse bloco. Interruptor «Abrir pull request ao terminar». Botão Criar. A frase de abertura diz que a run acontece na nuvem.

Abaixo, a lista `Conversas`. Sem conversa nesta abertura, `Nenhuma conversa ainda.` Criar acrescenta a conversa e permanece nesta tela. Entrar nela abre o agente, e é lá que se escreve o prompt. Os prompts seguintes ficam nessa mesma tela.

Estados: pronta, lista de repositórios carregando, lista vazia ou indisponível (a URL manual segue), criando, erro de validação da API, limite (`429`), plano que não inicia agente, criada (a conversa aparece embaixo e a run não abre ainda).

## Agente

Nome, estado da run, texto que vai chegando, chamadas de ferramenta numa linha, branch e link de PR quando existirem. Campo de continuação. Botão cancelar, visível com run ativa. A URL do agente na web abre no navegador.

Estados: carregando, acompanhando, run terminada, run cancelada, run com erro, agente ocupado na continuação (`409 agent_busy`), stream expirado (`410`, a tela passa a mostrar a run lida), sem rede na volta (reconecta ou lê a run).

## Diretório local

Destino deste computador. A pessoa vê os diretórios que o `workspace-agent` já guardou e escolhe um para abrir a run. Cadastrar e retirar ficam na página local do processo, neste computador.

Estados: escolha de `Cabo`, `Wi-Fi` ou `Túnel`, com diretórios, vazia, processo sem resposta. A lista pronta tem `Atualizar`. Sem resposta, a tela mantém o caminho e oferece `Tentar de novo` e `Desconectar`. `Desconectar` volta à escolha. A lista de diretórios leva o rótulo `Diretórios`. Abaixo, a lista de conversas leva o rótulo `Conversas`, com o diretório e o estado, ou `Nenhuma conversa ainda.` Tocar num diretório abre a conversa, com `Prompt`. O prompt fica numa caixa branca com borda, alta o bastante para várias linhas, presa ao fim da tela. A seta de enviar fica dentro dessa caixa, no canto, sem a palavra `Enviar`. A resposta e os prompts seguintes ficam nessa tela. Enquanto a run trabalha, a tela mostra `Processando.`

## Configurações

Nome da chave e e-mail quando `GET /v1/me` trouxe. Botão destrutivo para apagar a chave, com confirmação. Frase fixa: projeto não oficial, API em beta, chave de quem usa, plano com cloud agents necessário para iniciar agente, sem vínculo com o Remote Control do iOS.

## Aviso

Um único lugar de aviso, no rodapé da tela, sem cobrir o conteúdo. O botão em progresso troca o rótulo por um indicador e não muda de largura.
