# ADR-003 — Chave no Android Keystore

**Estado:** substituído pelo [ADR-007](ADR-007-so-workspace-agent.md)  
**Data:** 2026-12-01

## Contexto

A chave da Cloud Agents API age como a pessoa dona dela e debita o plano. O repositório é público. Backup de nuvem do Android e transferência de aparelho copiam arquivos do app se ninguém excluir.

## Decisão

1. A chave é cifrada com uma chave que não sai do Android Keystore.
2. O arquivo cifrado fica no espaço privado do app.
3. `allowBackup` fica desligado, e as regras de extração excluem esse arquivo do backup de nuvem e da transferência.
4. Log, crash e teste commitado não contêm a chave nem o header `Authorization`.
5. Apagar a chave apaga o arquivo. Não há segunda cópia.

## Consequências

- Trocar de aparelho pede colar a chave de novo.
- Uma pessoa que queira backup do segredo faz isso fora do app, por conta própria. O app não oferece esse envio.
- O adaptador de credencial é o único código que lê e grava o segredo.

## Referências

- [02 — requisitos](../02-requisitos.md) (RF-001, RF-009, RNF-001, RNF-002)
- [03 — arquitetura e stack](../03-arquitetura-e-stack.md)
