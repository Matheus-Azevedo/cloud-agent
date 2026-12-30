# ADR-002 — Kotlin e Jetpack Compose

**Estado:** aceite  
**Data:** 2026-12-01

## Contexto

O primeiro corte é um app Android. A interface é curta. Desde o [ADR-007](ADR-007-so-workspace-agent.md), são duas telas: Diretório local e a conversa da pasta.

> **Nota de 30/12/2026:** a change [`telas-espacos`](../../openspec/changes/archive/2026-12-30-telas-espacos/proposal.md) trocou essas duas telas por Máquina, Espaços, Espaço e Conversa. A decisão de stack não muda.

## Decisão

1. Um app nativo em Kotlin e Jetpack Compose, Material 3. A troca de tela é uma máquina de estados (`Session`) montada em `MainActivity`, sem Navigation Compose.
2. `minSdk` 26. Pacote `dev.remoteagent`. Nome visível: Remote-Agent.
3. HTTP com OkHttp e JSON com kotlinx.serialization.
4. Um módulo Gradle, `app/`. Domínio e aplicação não importam Android.
5. A change `fundacao` escolhe as versões estáveis, grava o formatador Kotlin e cria `app/`. Até lá o repositório só tem o caderno.

## Consequências

- Não há projeto Flutter nem módulo compartilhado com o desktop.
- Biblioteca de rede diferente de OkHttp pede outro ADR.
- A `fundacao` fixou, em 2026-12-02, as versões que usa. O registro está em [03 — arquitetura e stack](../03-arquitetura-e-stack.md). Biblioteca nova continua entrando só na change que tiver requisito.

## Referências

- [03 — arquitetura e stack](../03-arquitetura-e-stack.md)
- [ADR-004](ADR-004-camadas-testes-e-review.md)
