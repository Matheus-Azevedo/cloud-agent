## Context

Diretório local abre a conversa no processo desta máquina. A resposta já aparece nessa tela. Uma ferramenta que termina vira uma linha. A pergunta com opções é outra coisa: o editor a mostra num cartão, e o processo, na change `skills-na-run`, entrega o mesmo texto e as mesmas opções ao celular. O app ainda não tem onde a pessoa escolher.

## Goals / Non-Goals

**Goals:**

- A conversa local mostra a pergunta e as opções recebidas.
- O toque devolve a escolha ao processo e a run segue.

**Non-Goals:**

- Implementar antes de a pessoa pedir.
- Inventar opções que o processo não enviou.
- Mudar a tela de Repositório remoto.
- Carregar skills neste app.

## Decisions

1. A pergunta aparece na conversa já aberta, no lugar em que a resposta aparece. O texto e as opções são os do processo. Tocar numa opção envia essa escolha. A run não segue por uma linha de ferramenta.
2. Sem pergunta, a tela não ganha um formulário vazio. O prompt, a resposta e `Processando.` continuam como estão.

## Risks / Trade-offs

- [A escuta ainda não envia a pergunta] → a tela não mostra opções. Esta change não finge a pergunta.
- [A pessoa sai da tela antes de escolher] → a run continua esperando. Voltar à conversa mostra a mesma pergunta.

## Migration Plan

Nada migra. Conversas sem pergunta permanecem como estão.

## Open Questions

- O formato do pedido fica o que a escuta do workspace definir no code-spec, quando a implementação for pedida.
