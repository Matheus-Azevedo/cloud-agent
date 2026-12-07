<!-- github-issue: Matheus-Azevedo/cloud-agent#10 -->

## 1. Cópia

- [x] 1.1 Na lista pronta ou vazia, o botão passa a `Repositório remoto` e abre o formulário sem `POST /v1/agents`. A lista vazia mostra esse botão. O título da lista continua `Agentes`. Cobre os requisitos Lista vazia e Novo agente abre o formulário, com um teste por cenário.
- [x] 1.2 O outro botão passa a `Diretório local` e abre essa tela sem pedido de nuvem. Voltar restaura a mesma lista. Cobre o requisito Esta máquina abre as pastas e o requisito Voltar restaura a lista de agentes, com um teste por cenário.
- [x] 1.3 O formulário mostra o título `Repositório remoto` e a frase `Diga o repositório e o que o agente deve fazer. A run acontece na nuvem.` Voltar dessa tela restaura a lista. Cobre os requisitos Tela do formulário e Voltar restaura a lista, com um teste por cenário.
- [x] 1.4 A tela local mostra o título `Diretório local`, a frase dos diretórios cadastrados, o rótulo `Diretórios`, `Nenhum diretório ainda.`, `Run aberta neste diretório.` e `Esse diretório não está na lista.` O rótulo `Conversas` e `Nenhuma conversa ainda.` permanecem. O campo continua `folder` e os caminhos continuam `GET /pastas` e `POST /runs`. Cobre os requisitos Lista com pastas, Lista vazia, Recusa da run e Lista abaixo das pastas, com um teste por cenário.

## 2. Telas

- [x] 2.1 Repetir esses títulos e essas frases em `docs/design/` e em `docs/04-telas.md`, e na interface. Os arquivos `novo.html` e `pastas.html` conservam o nome.
