# Telas

**Data:** 2026-12-01, revista em 2026-12-30  
**Estado:** construído na change [`telas-espacos`](../openspec/changes/archive/2026-12-30-telas-espacos/proposal.md)

As telas de app são Máquina, Espaços, Espaço e Conversa. Onde há mais de um bloco, os seguintes são estados da mesma tela. O mockup está em [design/](design/README.md). Todas falam só com o `workspace-agent`. A lista em si fica no processo. Um computador só.

## Máquina

Sem máquina gravada, a tela é Conectar e ocupa a tela inteira. Mostra a frase do desenho, as escolhas `Cabo`, `Wi-Fi` e `Túnel`, os campos `Endereço` e `Segredo` e o botão `Conectar`. Em `Cabo`, o endereço é `http://127.0.0.1:8765`. `Wi-Fi` e `Túnel` explicam de qual página do computador copiar o endereço. `401` mostra `Segredo recusado.` e não grava.

Se o computador atende com outra versão, Conectar e a folha do endereço mostram o aviso `O app e o computador estão em versões diferentes. Atualize os dois e suba o guia de novo, em Celular.` Em Espaços, a frase é `O app e o computador estão em versões diferentes.`, com o mesmo aviso, `Tentar de novo` e `Trocar de caminho`.

Com máquina gravada, Espaços e Espaço mostram na barra um chip com o caminho em uso. Conversa mostra só o ponto, para sobrar espaço para o título. O ponto é verde quando a última leitura respondeu e vermelho quando falhou. Tocar no chip ou no ponto abre a folha Máquina, com `Cabo`, `Wi-Fi` e `Túnel`, cada um com o endereço ou `Sem endereço. Toque para incluir.` O caminho que responde mostra `No ar`. O caminho em uso mostra `Em uso`. Tocar noutro caminho com endereço troca na hora, guarda o segredo e recarrega a tela. Tocar num caminho sem endereço pede só o endereço, com `Salvar e usar`. `Editar endereço` abre o mesmo campo para o caminho em uso. `Trocar segredo` pede só o segredo. `Esquecer esta máquina` pede confirmação, apaga o segredo e os três endereços e volta a Conectar. No fim da folha fica a versão do app.

Se o computador recusa o segredo gravado, Espaços mostra `O computador recusou o segredo gravado neste celular.`, com `Trocar segredo` como botão principal, `Tentar de novo` e `Trocar de caminho`. A folha `Trocar segredo` grava o novo só depois que o computador o aceita, e os endereços ficam. `Voltar` devolve de onde a pessoa veio. Desenho da change [`trocar-segredo`](../openspec/changes/trocar-segredo/proposal.md).

Se o caminho em uso cai e outro responde, a folha pergunta `O <caminho> não responde`, com `Usar <outro>` e `Continuar no <caminho>`. Se nenhum responde, a tela mostra `O processo desta máquina não respondeu.`, `Tentar de novo` e `Trocar de caminho`. O app não troca de caminho sozinho.

## Espaços

Tela raiz com a máquina gravada. A barra mostra `Espaços` e o chip do caminho, sem `Voltar`. Um cartão por espaço, com a cor na faixa da esquerda, o nome, o provedor, a conta e quantas conversas há. Espaço com conversa rodando mostra `Rodando`. Tocar no cartão abre Espaço. Puxar para baixo atualiza.

Sem `id`, provedor, conta ou cor na resposta, o cartão usa o nome do espaço e a cor padrão. `folders` vazio mostra `Nenhum espaço ainda.` e a frase que manda criar o espaço no computador. Enquanto a leitura não volta, a lista mostra cartões vazios.

## Espaço

A barra mostra o nome do espaço, `Voltar` e o chip do caminho. Embaixo, o provedor, a conta e a raiz. As conversas desse espaço vêm com as que estão rodando primeiro e depois da mais recente para a mais antiga, agrupadas em `Hoje`, `Ontem`, `Esta semana` e `Antes`. Cada linha mostra o título, a hora (ou a data, fora de hoje e ontem) e o estado: `Rodando`, `Erro`, `Aberta` ou `Fechada`. Aberta é a que está numa janela do computador agora. Sem título, a linha usa o nome do diretório. Sem data, a lista fica na ordem recebida, sem grupos. Tocar numa linha abre a Conversa. `Voltar` devolve Espaços com a mesma lista.

O botão `Nova conversa` fica numa faixa própria no rodapé e não cobre a lista. Com um diretório só, abre a Conversa vazia desse espaço. Com mais de um, a folha `Onde começar` mostra o espaço inteiro e cada diretório, com `Abrir conversa`. Espaço sem conversa mostra `Nenhuma conversa neste espaço.` e o mesmo botão.

## Conversa

A barra mostra o título e, embaixo, o espaço e a conta. Sem título, usa o primeiro prompt numa linha. Conversa nova mostra `Nova conversa`. `Voltar` devolve Espaço com a mesma lista.

Os prompts e a resposta aparecem como no desenho. A resposta mostra título, negrito, itálico, lista com recuo e número, citação e bloco de código, que rola para o lado. Cada linha de uma tabela vira um bloco com o nome da coluna e o valor. O toque num link da web abre o navegador. Caminho de arquivo do computador mostra só o nome. As ferramentas seguidas ficam numa linha `▸ N ferramentas`, que abre e recolhe ao toque. Enquanto a run anda, a tela mostra `Ao vivo` e lê a run a cada 2 segundos.

O campo do prompt fica numa caixa presa ao fim da tela. Em conversa nova, o chip do modelo dentro dela abre a folha Modelo. A escolha vale para as novas conversas deste celular. A conversa já aberta segue com o modelo dela e não mostra o chip. A seta de enviar fica no canto. Enquanto a run anda, essa seta vira `Parar`. Um prompt que começa com `/` abre a lista de comandos da pasta.

Quando a run faz uma pergunta, um cartão aparece no fim da conversa com o texto, as opções, `Pular` e `Continuar`. Marcar uma opção não envia. `Continuar` fica desligado até todas as perguntas terem resposta. Pergunta que aceita várias opções usa caixa quadrada e diz `Pode marcar mais de uma.` Pergunta sem opções mostra um campo de texto, e só espaço não conta como resposta. Uma opção pode ter descrição e a marca `Recomendada`, que não a deixa marcada. Respondida, vira uma linha com a pergunta e a resposta, ou `Pulada`. Se alguém respondeu antes no computador, o cartão some e o aviso diz `Essa pergunta já foi respondida.` Desenho da change [`pergunta-na-conversa`](../openspec/changes/archive/2026-12-30-pergunta-na-conversa/proposal.md).

Num espaço Claude, com `Claude pelo celular` ligado no computador, a Conversa envia, responde e para como as outras, sem o chip do modelo. Quando o Claude pede licença para agir, um cartão mostra o título, o lugar e o começo do que ele vai fazer, com `Negar` e `Permitir`. A resposta vale só para aquela ação e vira uma linha, como `Permitido: npm test`. Se alguém respondeu antes no computador, o cartão some e o aviso diz `Esse pedido já foi respondido.`

Com a função desligada, a Conversa do Claude é só leitura: no lugar da caixa, a tela mostra `Só leitura. Para enviar daqui, ligue “Claude pelo celular” na página Celular do Início.` Se o espaço recusa o envio, o mesmo texto aparece no aviso e o prompt fica no campo.

Estados: nova, sem run ainda; rodando; terminada; cancelada; com erro; run já em andamento (`Já existe uma run.`); processo sem resposta.

## Aviso

Um único lugar de aviso, no rodapé da tela, sem cobrir o conteúdo. O botão em progresso troca o rótulo por um indicador e não muda de largura.
