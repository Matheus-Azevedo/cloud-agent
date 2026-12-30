## Context

O app só existe como compilação de teste, assinada com a chave de depuração desta máquina. O Android só aceita atualizar um app se a versão nova tiver o mesmo identificador e a mesma assinatura da instalada.

## Goals / Non-Goals

**Goals:** uma pessoa instala pelo celular e, depois, atualiza por cima sem perder a máquina gravada.

**Non-Goals:** os da `proposal.md`.

## Decisions

1. **APK nas versões do GitHub.** Sem custo e ao lado do código. A Play Store pede conta paga e revisão, e pode vir depois.
2. **Assinar neste computador, não no GitHub.** A chave fica num arquivo fora do repositório, com senha que só o dono sabe. Quem invadir a conta do GitHub consegue trocar o arquivo publicado, mas não consegue atualizar um app já instalado. O custo é publicar só daqui.
3. **O script não recebe a senha por argumento nem a grava.** `scripts/publicar-app` pede a senha na hora, assina, confere a assinatura e deixa o APK e o resumo numa pasta. Enviar ao GitHub é outro passo, com confirmação.
4. **O app de teste continua como está.** Ele fica com `dev.remoteagent` e o nome `Remote-Agent`, e quem já o tem não reinstala nem conecta de novo. O publicado é outro app para o Android: `io.github.matheus_azevedo.cloudagent`, a forma usual de quem publica pelo GitHub, com o nome `cloud-agent`. Depois da primeira versão esse identificador não muda mais.
5. **O número interno da versão sai do nome dela.** `0.1.0` vira `100` e `1.2.3` vira `10203`. Assim ninguém esquece de aumentar os dois.
6. **Sem encolher o código no começo.** O R8 pode tirar algo que só falha no aparelho. O APK fica com cerca de 10 MB, e o ganho não vale isso na primeira versão.
7. **QR code na página Celular do Início.** Ele abre o APK da última versão no navegador do celular. O arquivo tem sempre o mesmo nome, e por isso o endereço e o desenho são fixos. Só aparece quando a busca diária acha uma versão publicada.
8. **Instalar e atualizar são testados num celular simulado, no GitHub.** O dono usa só o app de teste, e o código dos dois é o mesmo.

## A regra de verificação do Google

Conferido em 30/12/2026 na [página oficial](https://developer.android.com/developer-verification/guides/faq). Desde 30/09/2026, no Brasil, as lojas participantes só instalam app de desenvolvedor verificado. A página diz que a regra ainda não vale para o app baixado direto, que é o nosso caso.

A regra se estende a outros países em 2027, e o efeito sobre o download direto não está claro. As saídas previstas são a conta completa (US$ 25 e documento) ou, para quem instala, um fluxo avançado com um dia de espera. A conta gratuita, sem documento, cobre só 50 aparelhos. Nada disso impede a primeira versão, e convém reler a página antes de publicar.

## Risks / Trade-offs

- [Chave ou senha perdida] → ninguém mais atualiza por cima; todos teriam de desinstalar. O dono guarda uma cópia da chave fora deste computador e a senha num gerenciador, antes da primeira publicação.
- [O Android avisa ao instalar fora da loja] → o README explica o aviso e como conferir o arquivo.
