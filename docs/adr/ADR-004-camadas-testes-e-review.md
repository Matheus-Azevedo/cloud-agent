# ADR-004 — Camadas, testes e review

**Estado:** aceite  
**Data:** 2026-12-01

## Contexto

A regra de agente, run e limite precisa continuar testável sem aparelho e sem a API real. A change de código precisa ser conferida contra o cenário antes de arquivar.

## Decisão

1. Quatro camadas: domínio, aplicação, adaptadores, tela. O domínio não abre HTTP, não lê o Keystore e não importa Android. Um caso de uso por ação da pessoa.
2. Identificadores de código em inglês. Texto da tela, docs e commits em português.
3. Teste de domínio, do leitor de SSE e do caso de uso: JUnit na JVM, API falsa, sem rede e sem aparelho. Sem teste de ponta a ponta no primeiro corte.
4. Cada cenário WHEN/THEN da spec vira um teste nomeado no `code-spec.md`. Não há percentual mínimo de cobertura. Cenário sem teste não passa no review.
5. Depois do apply, `/opsx-review` lê a change e não edita código. Confere cenário, teste, camada e biblioteca nova. O archive espera essa passagem, a menos que a pessoa dispense. O fluxo inteiro é `/opsx-fluxo`.
6. A palavra `testar` roda `./gradlew test`. Se `adb devices` mostrar um aparelho ou emulador, o fluxo instala e percorre a tela da change. Sem aparelho, a linha fica parcial e diz o que faltou. A palavra `prosseguir` commita `app/` e arquiva. Esse commit não faz push.
7. O Husky, o Prettier e o gancho do Conventional Commits ficam na raiz desde o caderno. O formatador Kotlin entra na change `fundacao`, junto com `app/`, e roda com os testes.
8. Não há pacote de utilitários soltos. Cliente HTTP, leitor de SSE e cofre da chave são adaptadores nomeados.

## Consequências

- A change `fundacao` inclui o esqueleto do módulo, o formatador Kotlin e um teste que sobe sem rede. O Husky já guarda a mensagem do commit.
- Biblioteca nova sem requisito na change não entra.
- O percurso visual no aparelho não substitui o teste de unidade do cenário.

## Referências

- [03 — arquitetura e stack](../03-arquitetura-e-stack.md)
- [CONVENCOES-APP.md](../CONVENCOES-APP.md)
