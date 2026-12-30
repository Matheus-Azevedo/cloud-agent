## Context

O app só existe como compilação de teste, assinada com a chave de depuração desta máquina. O Android só aceita atualizar um app se a versão nova tiver o mesmo identificador e a mesma assinatura da instalada.

## Goals / Non-Goals

**Goals:** uma pessoa instala pelo celular e, depois, atualiza por cima sem perder a máquina gravada.

**Non-Goals:** os da `proposal.md`.

## Decisions

1. **APK nas versões do GitHub.** Sem custo e ao lado do código. A Play Store pede conta paga e revisão, e pode vir depois.
2. **Assinar neste computador, não no GitHub.** A chave fica num arquivo fora do repositório, com senha que só o dono sabe. Quem invadir a conta do GitHub consegue trocar o arquivo publicado, mas não consegue atualizar um app já instalado. O custo é publicar só daqui.
3. **O script não recebe a senha por argumento nem a grava.** `scripts/publicar-app` pede a senha na hora, assina, confere a assinatura e deixa o APK e o resumo numa pasta. Enviar ao GitHub é outro passo, com confirmação.
4. **O app de teste ganha o final `.teste` no identificador e no nome.** Quem desenvolve mantém os dois no celular, e um não apaga o outro.
5. **O número interno da versão sai do nome dela.** `0.1.0` vira `100` e `1.2.3` vira `10203`. Assim ninguém esquece de aumentar os dois.
6. **Sem encolher o código no começo.** O R8 pode tirar algo que só falha no aparelho. O ganho de tamanho não vale isso na primeira versão.

## A decidir antes do código

- **Identificador definitivo.** Hoje é `dev.remoteagent`, do nome antigo do projeto e de um domínio que não é nosso. Depois de publicado ele não muda mais: outro identificador é outro app. Proposta: `io.github.matheus_azevedo.cloudagent`, a forma usual de quem publica pelo GitHub.

## A regra de verificação do Google

Conferido em 30/12/2026 na [página oficial](https://developer.android.com/developer-verification/guides/faq). Desde 30/09/2026, no Brasil, as lojas participantes só instalam app de desenvolvedor verificado. A página diz que a regra ainda não vale para o app baixado direto, que é o nosso caso.

A regra se estende a outros países em 2027, e o efeito sobre o download direto não está claro. As saídas previstas são a conta completa (US$ 25 e documento) ou, para quem instala, um fluxo avançado com um dia de espera. A conta gratuita, sem documento, cobre só 50 aparelhos. Nada disso impede a primeira versão, e convém reler a página antes de publicar.

## Risks / Trade-offs

- [Chave ou senha perdida] → ninguém mais atualiza por cima; todos teriam de desinstalar. O dono guarda uma cópia da chave fora deste computador e a senha num gerenciador, antes da primeira publicação.
- [O celular do dono tem o app de teste de hoje] → uma desinstalação e uma conexão nova, uma vez só.
- [O Android avisa ao instalar fora da loja] → o README explica o aviso e como conferir o arquivo.
