## Context

A tela `Repositório remoto` pede repositório, branch, `O que fazer`, o seletor de modelo e o interruptor de pull request. O `POST /v1/agents` manda o texto em `prompt.text`. No sucesso, `CreateAgent` abre a run na hora (`Session.Run`) e a activity pede `GET /v1/agents/{id}`.

A conversa da run já escreve o prompt seguinte em `POST /v1/agents/{id}/runs`, só com `prompt.text`. Enquanto a run está ativa, `Enviar` fica desabilitado. Voltar dessa tela restaura a lista `Agentes`.

Os textos ficam no formulário de aplicação. O domínio não abre HTTP nem importa Android (ADR-004). A API v1 é a única superfície (ADR-001). O processo irmão não entra neste repositório (ADR-006).

## Goals / Non-Goals

**Goals:**

- Deixar a configuração em cima e as conversas criadas nesta abertura embaixo.
- Manter repositório, branch opcional, objetivo, seletor de modelo e interruptor como já estão.
- No sucesso, listar a conversa e só abrir a run quando a pessoa entra nela.
- O prompt escrito nessa run continua a continuação existente.
- Voltar dessa abertura restaura a mesma configuração e as mesmas conversas.
- Repetir o desenho em `docs/design/novo.html` e em `docs/04-telas.md`, e ajustar o RF-004.

**Non-Goals:**

- Diretório local, persistência da conversa local, fluxo contínuo de tokens, cancelamento e Remote Control.
- Pedir `GET /v1/agents` nesta tela para encher a lista de baixo.
- Guardar as conversas depois de sair para `Agentes`.
- Trocar a frase da nuvem ou o título `Agentes`.
- Campo novo no JSON.

## Decisions

1. O sucesso de `CreateAgent` devolve `Session.Create`. A conversa (`id` e `name` da resposta) entra no fim da lista do formulário. A fase volta a pronta, sem aviso `Agente criado.` e sem a frase de instalação. Repositório, branch, objetivo, modelo e interruptor permanecem.
2. A lista vive no formulário de aplicação, não no domínio. Abrir a tela de novo, a partir de `Agentes`, começa sem linhas. Os agentes seguem na lista da conta.
3. Abaixo de `Criar`, o rótulo é `Conversas`. Sem linha, a frase é `Nenhuma conversa ainda.` A linha mostra `agent.name`.
4. Tocar a linha abre a run que já existe, com `GET /v1/agents/{id}`, e guarda o formulário para a volta. Não há outro `POST /v1/agents`.
5. O texto escrito na run continua em `continuation` e sai em `prompt.text` do `POST /v1/agents/{id}/runs`, sem outro campo. Run ativa, campo em branco e cancelamento não mudam.
6. `OpenRun.close` restaura `Session.Create` quando a run guardou esse formulário. A run aberta pela linha de `Agentes` continua voltando para essa lista.
7. O desenho usa `docs/design/novo.html`. O estado criado passa a mostrar a configuração e a conversa embaixo. A tela em que se escreve o prompt continua `docs/design/agente.html`.
8. O modelo deixa de ser a lista aberta. Um seletor fechado mostra a escolha atual. `Padrão da conta` vem primeiro, omite `model` e não mostra parâmetros. Tocar abre a lista. O seletor fica no mesmo bloco dos parâmetros. Cada parâmetro começa no valor do variant `isDefault`, ou no primeiro valor. O parâmetro de id `fast` é um interruptor: `true` liga e `false` desliga. Os outros parâmetros continuam em seletores. O `POST` manda `model.id` e, quando há parâmetros, `model.params` com `id` e `value`. A escolha vale para esta criação. Não há botão separado para gravá-la na máquina.

## Risks / Trade-offs

- [Sair para Agentes esvazia a lista de baixo] → Os agentes continuam na lista da conta. A spec não pede persistência.
- [O objetivo já dispara a run, então o primeiro texto na conversa espera a run terminar] → É o `prompt.text` da continuação, como a API já exige. Não há campo novo.
- [Teste espera abrir a run no `201`] → A asserção passa a esperar a tela de configuração e a linha.
