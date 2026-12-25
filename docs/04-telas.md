# Telas

**Data:** 2026-12-01, revista em 2026-12-25 ([ADR-007](adr/ADR-007-so-workspace-agent.md))  
**Estado:** aceite para o primeiro corte

Duas telas de app, desenhadas como telefone: Diretório local e a conversa da pasta. Onde há mais de um bloco, os seguintes são estados da mesma tela. O mockup está em [design/](design/README.md). As duas falam só com o `workspace-agent`. A lista em si fica no processo.

## Diretório local

Tela raiz. A abertura do app cai aqui. A barra mostra o título `Diretório local` e não tem `Voltar`. O voltar do sistema fecha o app. A pessoa vê os diretórios que o `workspace-agent` já guardou e escolhe um para abrir a run. Cadastrar e retirar ficam na página local do processo, neste computador.

Sem endereço gravado, a tela mostra a escolha de `Cabo`, `Wi-Fi` ou `Túnel`, com `Endereço`, `Segredo` e `Usar esta máquina`. Em `Cabo`, o endereço é `http://127.0.0.1:8765`.

Com endereço gravado, a tela diz por onde está conectada e oferece `Atualizar` e `Desconectar`. `Desconectar` volta à escolha. O seletor `Modelo` escolhe o modelo da run local, com o padrão da conta em primeiro e os parâmetros no mesmo bloco. A lista de diretórios leva o rótulo `Diretórios`. Abaixo, a lista de conversas leva o rótulo `Conversas`, com o diretório e o estado, ou `Nenhuma conversa ainda.`

Estados: escolha do caminho, com diretórios, vazia, processo sem resposta. Sem resposta, a tela mantém o caminho e oferece `Tentar de novo` e `Desconectar`.

## Conversa

Abre ao tocar num diretório ou numa conversa da lista. O título é o nome do diretório. A barra tem `Voltar`, que devolve Diretório local com a mesma lista, sem ler de novo.

A tela mostra os prompts, a resposta numa mensagem com negrito, código e lista, e cada ferramenta numa linha com o estado. O campo `Prompt` fica numa caixa branca com borda, alta o bastante para várias linhas, presa ao fim da tela. A seta de enviar fica dentro dessa caixa, no canto, sem a palavra `Enviar`. Um prompt que começa com `/` abre a lista de comandos da pasta. Enquanto a run trabalha, a tela mostra `Processando.`, lê a run a cada 2 segundos e o controle de enviar vira `Parar`.

Estados: nova, sem run ainda; em andamento; terminada; cancelada; com erro; run já em andamento (`Já existe uma run.`); processo sem resposta.

## Aviso

Um único lugar de aviso, no rodapé da tela, sem cobrir o conteúdo. O botão em progresso troca o rótulo por um indicador e não muda de largura.
