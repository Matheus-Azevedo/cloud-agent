<!-- github-issue: Matheus-Azevedo/cloud-agent#11 -->

## 1. Desenho

- [x] 1.1 Atualizar `docs/design/novo.html`, `docs/design/README.md` e a seção Repositório remoto de `docs/04-telas.md`: configuração em cima, rótulo `Conversas` e `Nenhuma conversa ainda.` embaixo, e o sucesso lista a conversa em vez de abrir a run. Ajustar o RF-004 em `docs/02-requisitos.md`. A frase da nuvem e o título `Agentes` permanecem. O arquivo `novo.html` conserva o nome.

## 2. Configuração

- [x] 2.1 O formulário pronto mostra título, frase, rótulos, ajudas, `Criar`, interruptor ligado, `Padrão da conta` primeiro, o rótulo `Conversas` e `Nenhuma conversa ainda.` Cobre o requisito Tela do formulário, com um teste.
- [x] 2.2 `201` permanece em `Repositório remoto`, acrescenta `agent.name` na lista e não pede `GET /v1/agents/{id}`. A configuração permanece. Não aparecem a frase de instalação nem `Agente criado.` Cobre o requisito Agente criado, cenário Sucesso lista a conversa, com um teste.
- [x] 2.3 Um segundo `201` acrescenta o nome no fim da lista. Cobre o cenário Segunda conversa, com um teste.
- [x] 2.4 Com `Padrão da conta`, o corpo tem o objetivo em `prompt.text` e não tem outro campo além de `prompt`, `repos` e `autoCreatePR`. Branch e interruptor seguem como já estão. Cobre o requisito Pedido com o padrão da conta, com um teste.
- [x] 2.6 O modelo é um seletor fechado no rótulo `Modelo`, com `Padrão da conta` primeiro e a ajuda `Padrão da conta omite o modelo.` Tocar abre a lista. Um modelo com parâmetros mostra cada um num seletor, no valor padrão, e o `POST` manda `model.params`. Um modelo sem parâmetros manda só `model.id`. Cobre os cenários Modelo sem parâmetros e Modelo com parâmetros, e o requisito Tela do formulário, com um teste por cenário.
- [x] 2.7 Os parâmetros do modelo ficam num bloco só. O parâmetro de id `fast` é um interruptor: ligado manda `true` e desligado manda `false`. Os outros parâmetros continuam em seletores. Cobre o cenário Fast como interruptor, com um teste.
- [x] 2.8 O seletor `Modelo` fica dentro do mesmo bloco dos parâmetros. `Padrão da conta` mostra o bloco só com o seletor. Um modelo com parâmetros mostra o seletor, os seletores e o interruptor `Fast` nesse bloco.
- [x] 2.5 `429` com `Retry-After` `2` seguido de `201` espera 2 segundos, repete o `POST` e permanece em `Repositório remoto` com a conversa na lista. Cobre o cenário Limite com uma nova tentativa, com um teste.

## 3. Conversa

- [x] 3.1 Tocar na conversa abre a run e pede `GET /v1/agents/{id}`, sem outro `POST /v1/agents`. Cobre o requisito Entrar na conversa, com um teste.
- [x] 3.2 Voltar dessa run restaura a mesma configuração e a mesma conversa, sem `GET /v1/agents`. Voltar da run aberta pela lista `Agentes` continua restaurando essa lista. Cobre o requisito Abrir na web e voltar, com um teste por cenário.
- [x] 3.3 O texto escrito na run concluída sai só em `prompt.text`, sem outro campo, e a tela acompanha a run devolvida. Run ativa e campo em branco continuam sem `POST`. Cobre o requisito Continuação, com um teste.
