## Context

A change `chave` grava a credencial e, no sucesso, abre Ajustes. O desenho em `docs/design/chave.html` (estado Gravada) e em `docs/design/agentes.html` já mostra a lista. As frases estão em `docs/04-telas.md`. A API, conferida para esta change, descreve `GET https://api.cursor.com/v1/agents`: os mais recentes primeiro, `includeArchived` com padrão `true`, `cursor` vindo de `nextCursor`, e `nextCursor` omitido quando a página acaba. Cada item de lista traz `id`, `name`, `status`, `url`, `createdAt`, `updatedAt` e `latestRunId`. O `status` do agente é `ACTIVE`, `IDLE` ou `ARCHIVED`.

O domínio não importa Android, HTTP nem Keystore (ADR-004). O log continua só com método, caminho e status (ADR-003, RNF-002). O vocabulário da tela está em `docs/design/README.md`: `ACTIVE` é Em curso e `IDLE` é Parado.

## Goals / Non-Goals

**Goals:**

- Listar a conta com `includeArchived=false`, atualizar puxando e pedir a página seguinte só quando houver `nextCursor`.
- Mostrar os estados desenhados: carregando, com itens, vazia, erro e sem chave.
- Fazer a validação e a reabertura com credencial caírem nessa lista.
- Devolver Configurações pelo ícone de engrenagem, com Voltar para a mesma lista.
- Testar os cenários na JVM, sem rede e sem aparelho.

**Non-Goals:**

- `POST /v1/agents`, `GET /v1/agents/{id}`, stream, continuação, cancelamento e `429`.
- Navigation Compose. A sessão troca Chave, Agentes e Configurações.
- Biblioteca nova. O gesto de puxar usa o `PullToRefreshBox` do Material 3 já trazido pelo BOM.

## Decisions

1. O domínio ganha o agente da lista (`id`, nome, `ACTIVE` ou `IDLE` e instante), o rótulo Em curso ou Parado e a data `d mmm, HH:mm` no fuso recebido. `ARCHIVED` não é valor do domínio: o adaptador descarta esse item. Sem Android, sem HTTP e sem Keystore.
2. A data usa `updatedAt`. Se faltar, usa `createdAt`. Se nenhuma parsear, a linha fica `Sem data`. O teste fixa `America/Sao_Paulo`, então `2026-12-01T19:40:00Z` aparece como `1 dez, 16:40`. No aparelho o fuso é o do sistema.
3. Um caso de uso, `ListAgents`, pede a página ao catálogo. A primeira página e o atualizar não mandam `cursor` e substituem as linhas. `Mostrar mais` manda o `nextCursor` e acrescenta. Sem `nextCursor`, o pedido seguinte não acontece. Falha de transporte ou status que não seja `200` mantém as linhas já mostradas e o aviso `Não foi possível atualizar os agentes.` A primeira leitura, sem linha ainda, fica só com esse aviso e `Tentar de novo`.
4. O cofre passa a entregar o segredo ao caso de uso, que o repassa só ao catálogo. O estado da tela não tem campo de segredo. Sem segredo, a sessão volta para a chave com o aviso `Entre com a sua chave para ver os agentes.` A abertura sem credencial continua a chave ociosa, sem esse aviso, como em `docs/design/chave.html`. O aviso do telefone «Sem chave» aparece quando a lista é pedida sem credencial, inclusive ao apagar.
5. O adaptador é o único que monta `https://api.cursor.com/v1/agents`. A query leva sempre `includeArchived=false` e, na página seguinte, `cursor`. O JSON ignora campo desconhecido. Item sem `id`, sem nome ou com status que não seja `ACTIVE` nem `IDLE` fica de fora. `200` com lista vazia é lista vazia, não erro. O log reutiliza a linha já existente: método, caminho e status. O caminho é `/v1/agents`, sem query e sem `Authorization`.
6. A tela repete `docs/design/agentes.html`. Título `Agentes`, frase `Agentes de nuvem desta conta. Puxe a lista para atualizar.`, cartão com nome, etiqueta e data, três blocos cinza no carregamento, `Nenhum agente ainda. Crie um com o repositório e o que ele deve fazer.` na vazia, `Mostrar mais` só com cursor, `Novo agente` na lista pronta ou vazia, `Tentar de novo` no erro. O aviso fica no rodapé. O ícone é uma engrenagem e abre Configurações. `Novo agente` e o cartão não mudam de tela.
7. `ValidateKey`, no aceite, devolve a lista carregando com o aviso `Chave gravada neste aparelho.` A Activity então pede a primeira página e conserva esse aviso se a leitura der certo. Se falhar, o aviso de erro ocupa o único lugar de aviso. `ReadInstallation` com credencial devolve a mesma lista carregando, sem esse aviso. Configurações guarda a lista aberta; Voltar a restaura sem outro pedido. Apagar continua a remover o arquivo e volta para a chave com o aviso de entrar de novo.
8. A frase de `docs/03-arquitetura-e-stack.md` que diz que a lista ainda não existe passa a citar este `GET`.
9. A barra de status fica visível. O conteúdo recua por ela, para a bateria não cobrir a engrenagem. A barra de navegação continua escondida.

## Risks / Trade-offs

- [O botão Novo agente não cria] → A criação é outra change. O botão existe porque o mockup o tem e o toque não chama a API.
- [O cartão não abre a run] → O acompanhamento é RF-005. A linha só informa.
- [A abertura sem credencial não usa o aviso de «Sem chave»] → Esse telefone é a volta da lista. A primeira vez continua o mockup da chave ociosa.
- [Puxar para atualizar depende do Material 3 do BOM] → Não entra dependência nova. Se o composable não estiver no BOM, a review marca a tela como incompleta.
- [Um pedido em voo pode voltar depois de Configurações] → A Activity aplica o resultado na lista guardada em Configurações, em vez de cobrir a tela aberta.
