# ADR-002 — Kotlin e Jetpack Compose

**Estado:** aceite  
**Data:** 2026-12-01

## Contexto

O primeiro corte é um app Android. A interface é curta: chave, lista, criação, acompanhamento e ajustes. O stream da API é Server-Sent Events, com reconexão por `Last-Event-ID`.

## Decisão

1. Um app nativo em Kotlin e Jetpack Compose, Material 3, Navigation Compose.
2. `minSdk` 26. Pacote `dev.remoteagent`. Nome visível: Remote-Agent.
3. HTTP com OkHttp e JSON com kotlinx.serialization.
4. Um módulo Gradle, `app/`. Domínio e aplicação não importam Android.
5. A change `fundacao` escolhe as versões estáveis, grava o formatador Kotlin e cria `app/`. Até lá o repositório só tem o caderno.

## Consequências

- Não há projeto Flutter nem módulo compartilhado com o desktop.
- Biblioteca de rede diferente de OkHttp pede outro ADR: o leitor de SSE e o `Last-Event-ID` ficam nesse cliente.
- A `fundacao` fixou, em 2026-12-02, as versões que usa. O registro está em [03 — arquitetura e stack](../03-arquitetura-e-stack.md). Biblioteca nova continua entrando só na change que tiver requisito.

## Referências

- [03 — arquitetura e stack](../03-arquitetura-e-stack.md)
- [ADR-004](ADR-004-camadas-testes-e-review.md)
