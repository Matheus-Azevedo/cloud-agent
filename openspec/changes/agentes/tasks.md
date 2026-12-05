<!-- github-issue: Matheus-Azevedo/cloud-agent#4 -->

## 1. Domínio e casos de uso

- [x] 1.1 Gravar o agente da lista, os rótulos `Em curso` e `Parado` e a data no fuso recebido, em `dev.remoteagent.domain`, sem Android, HTTP nem Keystore. Cobre o requisito Primeira página sem arquivados, com o teste do cenário Página com em curso e parado, e o requisito Domínio sem Android.
- [x] 1.2 Implementar `ListAgents` para a primeira página, a página seguinte, o fim, o atualizar, a lista vazia e a falha que mantém as linhas. Cobre os requisitos Fim da lista e página seguinte, Atualizar substitui a página, Lista vazia e Falha mantém a lista, com um teste por cenário.
- [x] 1.3 Sem segredo, devolver a chave com o aviso de entrar de novo e não consultar. O estado visível não contém o segredo. Cobre os requisitos Sem credencial volta para a chave e Tela da lista, com os testes dos cenários Lista sem chave, Lista carregando e Segredo fora da lista.
- [x] 1.4 `Novo agente` e a linha não disparam outro pedido. O ícone abre Configurações e Voltar restaura a lista. Cobre os requisitos Novo agente e a linha não navegam e Configurações a partir da lista, com os testes dos cenários Toque sem outra chamada e Ida e volta.
- [x] 1.5 No aceite, `ValidateKey` abre a lista carregando com o aviso de chave gravada. Apagar volta para a chave com o aviso de entrar de novo. Cobre os requisitos Sucesso abre a lista e Apagar remove a chave, com os testes dos cenários Chave gravada e Apagar confirmado.

## 2. Adaptador

- [x] 2.1 Ler o corpo de `GET /v1/agents`, descartar `ARCHIVED` e outro status, e tratar `nextCursor` ausente como fim. Cobre os requisitos Leitura do corpo e Primeira página sem arquivados, com os testes dos cenários Corpo com cursor, Corpo sem cursor e Arquivado fica de fora.
- [x] 2.2 Montar a URL com `includeArchived=false` e `cursor` só na página seguinte. O log continua método, caminho e status, sem o segredo. Cobre o requisito Primeira página sem arquivados.
- [x] 2.3 O cofre entrega o segredo ao caso de uso e a mais ninguém na tela.

## 3. Telas

- [x] 3.1 Desenhar Agentes com carregando, itens, vazia, erro e o aviso no rodapé, repetindo `docs/design/agentes.html` e o estado Gravada de `docs/design/chave.html`.
- [x] 3.2 Ligar a abertura com credencial, o sucesso da validação, o ícone Configurações, Voltar e apagar a essa lista. O conteúdo fica abaixo da barra de status.

## 4. Caderno

- [x] 4.1 Atualizar a frase de `docs/03-arquitetura-e-stack.md` que ainda diz que a lista de agentes não existe.
