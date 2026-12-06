<!-- github-issue: Matheus-Azevedo/cloud-agent#5 -->

## 1. Domínio e casos de uso

- [x] 1.1 Gravar o pedido, o repositório sem esquema e o agente criado com `Preparando`, em `dev.remoteagent.domain`, sem Android, HTTP nem Keystore. Cobre os requisitos Pedido com o padrão da conta e Domínio sem Android, com o teste do cenário Fonte do domínio.
- [x] 1.2 Implementar `OpenCreate` para a primeira leitura de repositórios, a reabertura sem outro pedido, a lista vazia, a lista indisponível, os modelos e a falha de modelos. Cobre os requisitos Repositórios uma vez por sessão, Lista de repositórios não bloqueia criar e Modelos com o padrão primeiro, com um teste por cenário.
- [x] 1.3 Implementar `CreateAgent` para o corpo com padrão da conta, branch em branco, modelo escolhido, interruptor desligado, URL incompleta e prompt em branco. Cobre o requisito Pedido com o padrão da conta e o requisito URL incompleta não chama a API, com um teste por cenário.
- [x] 1.4 Tratar o botão em progresso, `400`, `403 plan_required`, `429` com uma nova tentativa, o limite esgotado e a falha que mantém o formulário. Cobre o requisito Criar e as recusas, com um teste por cenário.
- [x] 1.5 No `200` ou `201`, abrir o estado criado, expor a URL da web e não pedir stream. Sem segredo, voltar para a chave. Voltar restaura a lista. Cobre os requisitos Agente criado, Sem credencial não cria e Voltar restaura a lista, com um teste por cenário.
- [x] 1.6 `Novo agente` abre o formulário sem `POST`. A linha não pede o agente. Cobre o requisito Novo agente abre o formulário, com os testes dos cenários Botão abre o formulário e Linha não abre a run.

## 2. Adaptador

- [x] 2.1 Ler os corpos de repositórios, modelos e do agente criado. Cobre o requisito Leitura dos corpos, com o teste do cenário Corpo criado.
- [x] 2.2 Montar `POST /v1/agents`, `GET /v1/repositories` e `GET /v1/models`. O log continua método, caminho e status, sem o segredo. Cobre o cenário Log sem segredo.
- [x] 2.3 Esperar `Retry-After` ou `X-RateLimit-Reset` e repetir o `POST` uma vez. Apagar a chave limpa a memória dos repositórios.

## 3. Telas

- [x] 3.1 Desenhar Novo agente com pronta, repositórios carregando, lista vazia, criando, validação, limite, plano e o aviso no rodapé, repetindo `docs/design/novo.html` e a seção Novo agente de `docs/04-telas.md`. Cobre o requisito Tela do formulário, com o teste do cenário Formulário pronto.
- [x] 3.2 Ligar o botão da lista, Voltar, o estado criado e o ícone que abre `agent.url`. O conteúdo continua abaixo da barra de status.

## 4. Caderno

- [x] 4.1 Atualizar a frase de `docs/03-arquitetura-e-stack.md` que ainda não cita a criação do agente.
