## Context

A change `agentes` lista a conta e deixa o botão `Novo agente` na mesma tela. O desenho em `docs/design/novo.html` e a seção Novo agente de `docs/04-telas.md` já mostram o formulário, as recusas e o estado criado. A API, conferida para esta change, descreve `POST https://api.cursor.com/v1/agents` com `prompt.text`, `repos[0].url`, `repos[0].startingRef` opcional, `model.id` opcional e `autoCreatePR`. Omitir `model` usa o padrão da conta. A resposta traz `agent` e `run`. `GET /v1/repositories` devolve só GitHub, pode demorar e tem teto baixo. `GET /v1/models` devolve `id` e `displayName`.

O domínio não importa Android, HTTP nem Keystore (ADR-004). O log continua só com método, caminho e status (ADR-003, RNF-002). `429` no `POST` espera uma vez (RNF-003). A lista de repositórios não entra em ciclo. O acompanhamento da run continua no ADR-005 e fica fora desta change.

## Goals / Non-Goals

**Goals:**

- Abrir o formulário pelo botão da lista e repetir os estados de `docs/design/novo.html`.
- Pedir repositórios uma vez por sessão e modelos ao abrir.
- Criar com URL, branch opcional, prompt, modelo opcional e pull request.
- Tratar URL incompleta, `400`, `403 plan_required`, `429` e falha de transporte no próprio formulário.
- No sucesso, mostrar o estado criado, sem stream.
- Testar os cenários na JVM, sem rede e sem aparelho.

**Non-Goals:**

- `GET /v1/agents/{id}`, stream, continuação, cancelamento e texto real da run.
- Imagens, `model.params`, vários repositórios, `env`, MCP, nome no corpo e modo plan.
- Espera de `429` em `GET /v1/agents` e nova tentativa automática em `GET /v1/repositories`.
- Biblioteca nova e Navigation Compose. A sessão troca as telas.

## Decisions

1. O domínio ganha o pedido (`url`, branch opcional, texto, id de modelo opcional, pull request), o repositório da lista (URL completa e rótulo sem esquema) e o agente criado (`name`, URL da web, rótulo da run e último segmento do repositório). `CREATING` é `Preparando`. Sem Android, sem HTTP e sem Keystore.
2. Um caso de uso, `OpenCreate`, lê o cofre. Sem segredo, devolve a chave com `Entre com a sua chave para ver os agentes.` Com segredo, devolve o formulário e pede repositórios e modelos. A memória da sessão guarda os repositórios. A segunda abertura não chama `GET /v1/repositories`. Apagar a chave limpa essa memória. Modelos são lidos de novo a cada abertura. Falha de modelos deixa só `Padrão da conta`.
3. A lista de repositórios em carga mostra `Buscando repositórios do GitHub…` e um bloco. `200` vazio, outro status ou falha de transporte mostram `Nenhum repositório do GitHub nesta conta. Cole a URL.` e não disparam outro pedido. Tocar um item copia a URL completa para o campo e o marca. O rótulo tira o esquema `http://` ou `https://`.
4. `CreateAgent` recusa, sem `POST`, URL que não começa com `http://` ou `https://`, e prompt em branco ou só com espaços. A URL incompleta mostra `Informe a URL completa do repositório.` O prompt em branco deixa o formulário pronto, sem aviso novo. O corpo válido tem `prompt.text`, um item em `repos` e `autoCreatePR`. Branch em branco omite `startingRef`. `Padrão da conta` omite `model`. Outra opção manda só `model.id`. O interruptor começa ligado.
5. O adaptador é o único que monta `https://api.cursor.com/v1/agents`, `/v1/repositories` e `/v1/models`. O `POST` manda `Authorization: Bearer` e `Content-Type: application/json`. `200` e `201` com `agent.name`, `agent.url` e `run.status` são sucesso. O log reutiliza a linha já existente. O caminho não leva query nem corpo. `GET /v1/repositories` e `GET /v1/models` também.
6. `429` no `POST` espera `Retry-After` quando o valor é um inteiro de segundos. Sem ele, espera a diferença até `X-RateLimit-Reset` em unix, usando um relógio injetado. Uma segunda tentativa. A segunda `429`, ou um `429` sem os dois headers, mostra `Muitos pedidos. Tentamos de novo em alguns segundos.` e para. `400` mostra `A API não aceitou este pedido.` `403` com `error.code` `plan_required` mostra `Esta conta entra no app e não inicia agente. É preciso um plano com cloud agents.` Outro status, corpo ilegível ou falha de transporte mostram `Não foi possível criar o agente.` O formulário permanece e os campos voltam a aceitar texto.
7. O sucesso troca a sessão para o estado criado de `docs/design/novo.html`: título `agent.name`, etiqueta `Preparando` quando a run é `CREATING`, complemento com o último segmento da URL, frase `A run vai instalar o ambiente antes de editar o repositório.` e aviso `Agente criado.` Outro status de run usa o vocabulário de `docs/design/README.md` (`Trabalhando`, `Concluída`, `Cancelada`, `Falhou`). Não há pedido de stream. O ícone expõe `agent.url` para a tela abrir no navegador. Voltar, do formulário ou do criado, restaura a lista guardada e não chama `GET /v1/agents`.
8. A tela repete `docs/design/novo.html`. Título `Novo agente`, frase `Diga o repositório e o que o agente deve fazer. A run acontece na nuvem.`, rótulos `Repositório`, `Branch` e `O que fazer`, ajudas `GitHub, GitLab, Bitbucket ou Azure DevOps.` e `Opcional. Em branco, vale a branch padrão do repositório.`, opções em rádio e o interruptor. No progresso o botão troca o rótulo por um indicador e mantém a largura. O aviso fica no rodapé. A barra de status continua a da change `agentes`.
9. `AgentListActions.create` passa a abrir o formulário e a guardar a lista. `open` continua na lista. A frase de `docs/03-arquitetura-e-stack.md` passa a citar este `POST`.

## Risks / Trade-offs

- [O estado criado não acompanha a run] → O texto é a frase fixa do mockup. Stream e continuação são a change seguinte.
- [Voltar não mostra o agente novo na lista] → A lista guardada não é reescrita. Puxar para atualizar lê a conta de novo.
- [Prompt em branco não tem aviso no desenho] → O pedido não sai e a tela não ganha frase nova.
- [`429` sem header não espera] → Uma espera inventada atrasaria a pessoa. O aviso de limite aparece na hora.
- [Repositórios lentos] → A URL manual e o botão `Criar` não esperam essa lista.
- [A frase de falha genérica não está num telefone] → O mockup cobre `400`, limite e plano. Transporte usa uma frase no mesmo rodapé, sem bloco novo.
