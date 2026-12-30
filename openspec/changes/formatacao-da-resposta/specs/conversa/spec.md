## MODIFIED Requirements

### Requirement: Leitura mostra o texto

A resposta `200` do `GET /runs/{agentId}/{runId}` SHALL mostrar cada linha `user` como o prompt enviado e cada linha `assistant` num cartão, com negrito, itálico, código, título, lista, citação, tabela e link aplicados e sem as marcas de formatação. Cada linha de tabela SHALL virar um bloco com o nome da coluna e o valor. Bloco de código SHALL rolar para o lado. Só link `http` ou `https` SHALL abrir ao toque. As linhas `tool` seguem o requisito Ferramentas recolhidas, e o estado `running` segue o requisito Ao vivo. Não há serviço em primeiro plano.

#### Scenario: Texto e ferramenta

- **WHEN** o `GET` traz uma linha `user` com `explica o teste`, uma linha `assistant` com `olha o teste` e uma linha `tool` com nome `Shell` e estado `done`
- **THEN** a tela mostra `explica o teste`, `olha o teste` e uma linha de ferramentas que, ao toque, mostra `Shell` com `concluída`

#### Scenario: Sair para

- **WHEN** a pessoa sai da conversa enquanto o estado é `running`
- **THEN** o app não repete o `GET`

#### Scenario: Tabela

- **WHEN** a resposta traz uma tabela com as colunas `PR` e `Data` e a linha `#16` e `18/12`
- **THEN** o cartão mostra um bloco com `PR` ao lado de `#16` e `Data` ao lado de `18/12`, sem `|`

#### Scenario: Título e lista

- **WHEN** a resposta traz `## Abertas` e uma lista com número e um item recuado
- **THEN** o cartão mostra `Abertas` como título, os números da lista e o item recuado sob o de cima

#### Scenario: Link

- **WHEN** a resposta traz `[a PR](https://exemplo.com)` e `[app.ts](src/app.ts)`
- **THEN** `a PR` abre o endereço ao toque e `app.ts` aparece só com o nome

#### Scenario: Código que ainda chega

- **WHEN** a run está em andamento e o bloco de código ainda não fechou
- **THEN** o que já chegou aparece na caixa de código
