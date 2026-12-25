# ADR-001 — Cliente da Cloud Agents API

**Estado:** substituído pelo [ADR-007](ADR-007-so-workspace-agent.md)  
**Data:** 2026-12-01

## Contexto

O app oficial do Grok Build existe para iOS. A API pública de agentes de nuvem está em beta e autentica com a chave de quem chama. O pareamento do Remote Control não está publicado para um app de terceiros, e os termos proíbem engenharia reversa.

## Decisão

1. O Remote-Agent é um cliente da Cloud Agents API v1, em `https://api.cursor.com`, com `Authorization: Bearer`.
2. Cada pessoa cola a própria chave. O projeto não embute chave e não revende acesso.
3. O app não investiga, não reproduz e não implementa o pareamento do Remote Control, do app de iOS nem do comando `/remote`.
4. O processo na máquina é o repositório irmão `workspace-agent`, decidido no [ADR-006](ADR-006-programa-local.md). Este repositório não inclui o código dele.
5. A v0 não é chamada. Artefatos, diff, merge, steer, imagens e MCP ficam fora até um requisito novo.

## Consequências

- Sem plano com cloud agents, a validação da chave pode passar e a criação do agente falha. A tela diz isso.
- O computador da pessoa pode ficar fechado: a run é na VM da plataforma.
- Dirigir a pasta desta máquina usa o `workspace-agent`. Os dois repositórios andam juntos.

## Referências

- [01 — visão e escopo](../01-visao-e-escopo.md)
- [03 — arquitetura e stack](../03-arquitetura-e-stack.md)
