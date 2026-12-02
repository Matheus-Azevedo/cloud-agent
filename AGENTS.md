# Instruções do projeto (Remote-Agent)

Cliente Android não oficial da Cloud Agents API do Grok Build. Cada pessoa cola a própria chave. A primeira versão valida a conta, lista agentes, cria um agente com repositório e prompt, acompanha a run, manda continuação e cancela. Detalhe em `docs/02-requisitos.md` e `docs/04-telas.md`.

O processo na máquina é o repositório irmão `../workspace-agent`. Este app fala só com ele quando oferecer esse destino. A conversa já aberta no editor fica de fora. Detalhe em `docs/05-programa-local.md` e no ADR-006. Este repositório não cria esse processo. Os dois andam juntos.

As decisões estão em `docs/CONVENCOES-APP.md` e nos ADR em `docs/adr/`. A stack é Kotlin e Jetpack Compose num módulo `app/` ([ADR-002](docs/adr/ADR-002-kotlin-compose.md)). Este arquivo não as repete.

## Antes de agir

1. Ler `docs/CONVENCOES-APP.md`.
2. Ler os ADR em `docs/adr/` e o documento do assunto em `docs/`.
3. Se o pedido contradizer esses arquivos, parar e perguntar.

## Como trabalhar

- Sem change ativa em `openspec/changes/`, não implementar comportamento de produto.
- Formato da change, `code-spec.md` e issue no GitHub: secção Specs de `docs/CONVENCOES-APP.md`.
- Comandos: `/opsx-propose`, `/opsx-explore`, `/opsx-apply`, `/opsx-update`, `/opsx-sync`, `/opsx-archive`, `/opsx-issues`, `/opsx-code-spec`, `/opsx-review`, `/opsx-fluxo`.
- Uma change completa segue `/opsx-fluxo`. Propose, apply, update e archive já chamam `/opsx-issues`. Não criar issue por outro caminho.
- `testar` roda `./gradlew test` e, se houver aparelho ou emulador, percorre a tela da change. `prosseguir` commita o código e arquiva. Outra frase não autoriza esses passos.
- O módulo Android está em `app/`. O processo da máquina mora em `../workspace-agent`.
- Tela nova segue `docs/design/` e `docs/04-telas.md`. Abrir o mockup antes de escrever a interface e conferir a tela contra ele antes de concluir a tarefa.
- Não investigar, reproduzir nem implementar o pareamento do Remote Control.
