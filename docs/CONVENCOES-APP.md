# Convenções da app

**Data:** 2026-12-01  
**Estado:** aceite

Decisões já tomadas. Não reinventar no meio de uma tarefa. Mudança de fundo atualiza este arquivo e, se alterar stack ou canal, um ADR em `docs/adr/`.

Fonte de produto: [visão](01-visao-e-escopo.md), [requisitos](02-requisitos.md), [arquitetura](03-arquitetura-e-stack.md).

## Repositório

- Este repositório é o `cloud-agent` e é público, licença Apache-2.0.
- `docs/` é o caderno de produto. Spec de comportamento fica no OpenSpec, não espalhada em comentário de código.
- O código da app fica em `app/`. O processo na máquina é o repositório irmão `../workspace-agent`.
- Nunca commitar chave, segredo da máquina, `local.properties`, keystore de assinatura, `.env` nem log com header `Authorization`.
- Commit em `main` é permitido. Push de `app/` só se for pedido. Push de `docs/` e `openspec/` faz parte do fluxo, quando o remoto existir.
- Mensagens em português, Conventional Commits (`feat`, `fix`, `docs`, `chore`, `test`, `refactor`).

## Stack

- Kotlin, Jetpack Compose, Material 3, OkHttp, kotlinx.serialization, Android Keystore. `minSdk` 26. Pacote `dev.remoteagent`. Um módulo `app/`.
- Sem ViewModel e sem Navigation Compose. O estado é a máquina de estados `Session`, montada em `MainActivity`.
- Coordenadas e o que fica de fora estão no [ADR-002](adr/ADR-002-kotlin-compose.md) e no [ADR-007](adr/ADR-007-so-workspace-agent.md).
- O formatador Kotlin entra na change `fundacao`. Detalhe no [ADR-004](adr/ADR-004-camadas-testes-e-review.md).
- Não instalar biblioteca por se.

## Specs

Formato decidido em 2026-12-01, no mesmo desenho do Rastro. Uma change por vez.

Pasta da change: `openspec/changes/<nome>/`

- `proposal.md` — o que entra e o que fica de fora.
- `design.md` — como, com pasta e módulo.
- `specs/<capacidade>/spec.md` — um requisito por comportamento, com SHALL e cenário WHEN/THEN. Frase que não vira teste ainda está ambígua.
- `tasks.md` — passos em ordem. Cada tarefa cita o requisito que cobre.
- `code-spec.md` — antes de implementar. Modelo em [TEMPLATE-CODE-SPEC.md](TEMPLATE-CODE-SPEC.md). Sem caminho lido no repositório, o campo fica `TBD` e a implementação não começa.

Ao arquivar, a spec viva vai para `openspec/specs/<capacidade>/spec.md`. A change arquivada fica como histórico.

O GitHub acompanha com uma issue por change, no repositório público `Matheus-Azevedo/cloud-agent`. A issue não substitui o cenário. O checklist da issue é o `tasks.md`.

O comando é `/opsx-issues` (`.cursor/commands/opsx-issues.md`, skill `opsx-issues`). A fonte é o `tasks.md`. A ponte fica na primeira linha: `<!-- github-issue: Matheus-Azevedo/cloud-agent#N -->`.

| Comando             | Efeito na issue                                          |
| ------------------- | -------------------------------------------------------- |
| `/opsx-propose`     | cria ou atualiza, depois de gravar `tasks.md`            |
| `/opsx-apply`       | atualiza ao pausar ou terminar                           |
| `/opsx-update`      | atualiza se `tasks.md` mudou                             |
| `/opsx-archive`     | atualiza e fecha, antes de mover a pasta                 |
| `/opsx-issues pull` | traz `[x]` da issue para o `tasks.md`, sem desmarcar     |
| `/opsx-fluxo`       | ao propor e a cada anotação, envia `docs/` e `openspec/` |

Falha do `gh` não bloqueia o comando. Trabalho sem change (caderno, decisão) não vira spec e não passa por `/opsx-issues`. Pode ter issue avulsa, aberta à mão.

## Código

- Quatro camadas: domínio, aplicação, adaptadores, tela. Detalhe no [ADR-004](adr/ADR-004-camadas-testes-e-review.md).
- O domínio não abre HTTP, não lê o Keystore e não importa Android.
- Casos de uso por tela: `OpenMachine` (conectar, trocar de caminho, endereço, esquecer), `OpenSpaces` (espaços, conversas do espaço, nova conversa) e `OpenConversation` (enviar, comandos, modelo, acompanhar, responder pergunta, parar).
- Identificadores de código em inglês. Texto da tela, docs e commits em português.
- Mudança em código da app inclui teste.
- O app fala só com o `workspace-agent`. Não chamar `api.cursor.com`. Não implementar Remote Control.
- O `workspace-agent` usa `cursor-sdk` com runtime `local`. A bridge permanece em `127.0.0.1`. Quem atende este app é esse processo.

## Testes

- Domínio e leitor de resposta do `workspace-agent`: JUnit na JVM, sem rede.
- Caso de uso: processo falso em memória. Sem aparelho.
- Cada cenário WHEN/THEN da spec tem um teste nomeado no `code-spec.md`. Sem percentual mínimo de cobertura.
- Sem teste de ponta a ponta no primeiro corte. O percurso no aparelho é o passo `testar` do fluxo.

## Review e fluxo

- O fluxo de uma change é `/opsx-fluxo` (`.cursor/commands/opsx-fluxo.md`).
- `/opsx-code-spec` grava o `code-spec.md` depois do propose e antes do apply.
- `/opsx-review` lê a change e não edita. A tabela usa ✅ Completo, ⚠️ Parcial, ❌ Incompleto. A linha do aparelho fica ⏸️ até a palavra `testar`.
- `❌` na documentação impede `testar`. A palavra `prosseguir` commita o código e arquiva. O push de `app/` não faz parte do fluxo.
- Documentação (`docs/`, `openspec/`, `alteracoes.md`) é commitada e enviada ao GitHub quando é escrita, se o remoto existir. Mudança durante a construção entra em `alteracoes.md`, no `docs/` se a decisão mudou, e num comentário na issue.
- `/opsx-archive` espera o review, a menos que a pessoa dispense.

## Log e credencial

- Log com método, caminho e status. Sem header `Authorization`, sem corpo que ecoe o segredo da máquina ou o prompt. [RNF-002](02-requisitos.md).
- O endereço e o segredo da máquina ficam em `machine.bin`, cifrado, fora do git e fora do backup de nuvem. [RNF-001](02-requisitos.md).

## Formato

- O Husky já está na raiz. O pre-commit roda o Prettier nos arquivos staged. O gancho da mensagem recusa commit fora do Conventional Commits, em português.
- O formatador Kotlin entra na change `fundacao`, que cria `app/`, e roda com os testes.
- Analisador extra fica fora do primeiro corte. O ESLint do Rastro é da tela Angular e não entra neste app.

## Interface

- Copy em português. Sem código de requisito na tela.
- Ação (usar esta máquina, abrir run, enviar, parar): aviso breve e botão em progresso. O indicador substitui o texto e não muda o tamanho do botão.
- Botão primário para a ação principal. Outline para voltar e fechar diálogo. Destrutivo só para cancelar a run.
- Um único sistema de aviso na tela. O aviso tem faixa própria no rodapé e não cobre conteúdo.
- Toda tela abre com uma frase que diz o que ela mostra. Exceção: Espaços e Espaço, porque o título da barra já diz.
- As telas em [04](04-telas.md) e os telefones em [design/](design/README.md) são a referência. Na construção, abrir esses arquivos antes de escrever a interface e repetir blocos, estados, frases, botões e cores. Conferir a tela inteira contra o mockup antes de dar a tarefa por feita. Não inventar layout, cor nem controle que o desenho não tenha. O primeiro corte não tem layout de tablet.
