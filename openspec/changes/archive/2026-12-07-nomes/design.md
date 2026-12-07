## Context

A lista pronta ou vazia mostra os botões `Novo agente` e `Esta máquina`. O formulário que o primeiro abre tem o título `Novo agente` e a frase `Diga o repositório e o que o agente deve fazer. A run acontece na nuvem.` A tela local tem o título `Esta máquina`, fala em pasta e rotula a lista com `Pastas`. A lista de conversas, abaixo, já usa `Conversas`.

Os textos vivem nos formulários de aplicação. Os identificadores continuam em inglês (ADR-004, RNF-004). O pedido local continua com o campo `folder`. Os caminhos continuam `GET /pastas` e `POST /runs`. O processo irmão não entra neste repositório (ADR-006).

## Goals / Non-Goals

**Goals:**

- Trocar o botão e o título `Novo agente` por `Repositório remoto`.
- Trocar o botão e o título `Esta máquina` por `Diretório local`.
- Na tela local, trocar as frases e o rótulo que dizem pasta por diretório.
- Repetir esses textos em `docs/design/` e em `docs/04-telas.md`.
- Manter o título `Agentes`, o rótulo `Conversas` e a frase da nuvem.

**Non-Goals:**

- Seletor de modelo, objetivo antes de criar, conversas abaixo da configuração do repositório remoto, pull request, persistência, cancelamento e Remote Control.
- Renomear `Usar esta máquina` ou `O processo desta máquina não respondeu.`
- Mudar o campo `folder`, `GET /pastas`, `POST /runs` ou o repositório `workspace-agent`.
- Renomear os arquivos `novo.html` e `pastas.html`.

## Decisions

1. Só a cópia muda. Não há tela nova, pedido novo nem biblioteca nova.
2. Na lista, `createLabel` passa a `Repositório remoto` e `machineLabel` passa a `Diretório local`. O título da lista continua `Agentes`.
3. O título do formulário de criação passa a `Repositório remoto`. A frase permanece `Diga o repositório e o que o agente deve fazer. A run acontece na nuvem.`
4. O título da tela local passa a `Diretório local`. A frase passa a `Diretórios cadastrados neste computador. Para incluir outra, use a página aberta nele.` O rótulo passa a `Diretórios`. A lista vazia passa a `Nenhum diretório ainda.` O aviso de run aberta passa a `Run aberta neste diretório.` A recusa `404` passa a `Esse diretório não está na lista.`
5. O desenho usa os mesmos arquivos. O que a pessoa lê neles e em `docs/04-telas.md` acompanha os títulos e as frases. Os nomes dos arquivos ficam, para os links atuais continuarem válidos.

## Risks / Trade-offs

- [Teste ainda espera o texto antigo] → Atualizar a asserção junto com a constante, no mesmo comportamento.
- [Caderno e mockup ficam com o nome antigo] → A tarefa de tela edita `docs/design/` e `docs/04-telas.md` antes de repetir a cópia na interface.
