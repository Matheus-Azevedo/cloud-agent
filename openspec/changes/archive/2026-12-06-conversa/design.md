## Context

A change `pastas` lista as pastas e, no toque, mostra `Prompt` e `Abrir run` na mesma lista. O `201` fica no aviso `Run aberta nesta pasta.` O processo já atende `POST /runs`, `GET /runs/{agentId}/{runId}`, `POST /runs/{agentId}` e o cancelamento. Não há pedido que liste as runs, e o quadro em memória não guarda a pasta.

A issue `07 — melhorias`, ponto 1, pede a conversa na própria tela e a lista abaixo das pastas. Os nomes `Repositório remoto` e `Diretório local` são o ponto 2 e ficam de fora. A tela do repositório remoto é o ponto 3 e fica de fora.

O domínio não importa Android, HTTP nem Keystore (ADR-004). Não há serviço em primeiro plano (RNF-008). O log é método, caminho e status (RNF-002).

## Goals / Non-Goals

**Goals:**

- Abrir a conversa ao tocar numa pasta, com o prompt nessa tela.
- Ler a resposta e enviar o prompt seguinte na mesma tela.
- Mostrar que a run está processando enquanto o estado é `running`.
- Listar em andamento e terminadas abaixo das pastas, com a pasta e o estado.
- Testar os cenários na JVM, sem rede e sem aparelho.

**Non-Goals:**

- Renomear botões e títulos.
- Alterar a tela do repositório remoto.
- Gravar a lista em disco. O processo reiniciado devolve lista vazia.
- Empurrar token por token.
- Cancelar a run local nesta change.
- Abrir `Session.Run` da nuvem.
- Remote Control e biblioteca nova.

## Decisions

1. A conversa é uma sessão própria. O toque na pasta não envia `POST`. A tela mostra o nome da pasta, `Prompt` e `Enviar`. O prompt fica numa caixa branca com borda, alta o bastante para várias linhas, presa ao fim da tela. Prompt em branco não envia.
2. Sem `agentId`, `Enviar` faz `POST /runs` com `folder` e `prompt`. Com `agentId`, faz `POST /runs/{agentId}` com `prompt`. `201` permanece nesta tela e pede `GET /runs/{agentId}/{runId}`. Não chama `api.cursor.com`.
3. O texto da leitura é uma linha JSON por evento, como o processo já devolve: `assistant` com `text`, `tool` com `name` e `state`, `status` com `state`. A tela mostra o texto do assistente e uma linha por ferramenta. `status` `running` mostra `Processando.` Os outros estados aparecem na lista.
4. Enquanto a tela está visível e o estado é `running`, o app repete o `GET` a cada 2 segundos. Sair da tela para. Não há serviço em primeiro plano.
5. `GET /conversas` responde `200` com `{"conversations":[{"agentId","runId","folder","status"}]}`. A lista de pastas leva o rótulo `Pastas`. A lista de conversas fica abaixo e leva o rótulo `Conversas`. Linha vazia mostra `Nenhuma conversa ainda.` Duas runs da mesma pasta são duas linhas, cada uma com a pasta e o estado. Tocar na linha abre essa conversa e lê o `GET` da run.
6. `409` na continuação mostra `Já existe uma run.` `400`, `404`, `502` e a falha de transporte usam os avisos que a change `pastas` já tem. A queda mantém o caminho gravado.
7. O log não traz segredo, prompt nem `Authorization`. O domínio da conversa só conhece identificadores, pasta, estado e linhas.
8. O `GET /conversas` mora no processo irmão. Este repositório implementa o cliente. Sem o pedido no processo, a lista fica vazia e o restante da conversa continua valendo para a run que o `POST /runs` acabou de abrir.

## Risks / Trade-offs

- Lista só na memória do processo → reiniciar o processo esvazia a lista. A pessoa abre outra conversa.
- Leitura em bloco, repetida a cada 2 segundos → a tela não mostra token por token. O texto aparece quando o `GET` devolve a linha.
- Duas runs da mesma pasta e do mesmo estado → as linhas repetem pasta e estado. A ordem é a do processo, a mais recente por último.
