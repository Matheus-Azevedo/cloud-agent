# Alterações — configuracao

## 2026-12-07 — Seletor de modelo

A lista de modelos ficava aberta, uma linha por modelo, e o pedido não levava `model.params`. A tela passa a usar um seletor fechado, com `Padrão da conta` primeiro. Ao tocar, a lista abre. O modelo escolhido mostra os parâmetros que `GET /v1/models` devolve, cada um num seletor, no valor padrão. Esses valores saem em `model.params`. O padrão da conta continua omitindo `model`.

## 2026-12-07 — Limite que consegue criar

O cenário de `429` seguido de `201` ainda dizia que a tela segue para o agente. O sucesso da criação, inclusive depois da nova tentativa, permanece em `Repositório remoto` e lista a conversa. Não há campo novo nem outro pedido.
