# Alterações — configuracao

## 2026-12-07 — Modelo no bloco

O seletor do modelo ficava fora do bloco de Esforço e Fast. Ele passa para dentro desse bloco. `Padrão da conta` mostra o bloco só com o seletor.

## 2026-12-07 — Bloco dos parâmetros

Os parâmetros do modelo apareciam soltos, e Fast era mais um seletor. Eles passam a um bloco só. Fast vira interruptor: ligado manda `true` e desligado manda `false`. Os outros parâmetros continuam em seletores.

## 2026-12-07 — Seletor de modelo

A lista de modelos ficava aberta, uma linha por modelo, e o pedido não levava `model.params`. A tela passa a usar um seletor fechado, com `Padrão da conta` primeiro. Ao tocar, a lista abre. O modelo escolhido mostra os parâmetros que `GET /v1/models` devolve, cada um num seletor, no valor padrão. Esses valores saem em `model.params`. O padrão da conta continua omitindo `model`.

## 2026-12-07 — Limite que consegue criar

O cenário de `429` seguido de `201` ainda dizia que a tela segue para o agente. O sucesso da criação, inclusive depois da nova tentativa, permanece em `Repositório remoto` e lista a conversa. Não há campo novo nem outro pedido.
