<!-- github-issue: Matheus-Azevedo/cloud-agent#15 -->

## 1. Antes do código

- [x] 1.1 ADR-008, desenho do aviso em `docs/design/maquina.html` e `docs/04-telas.md`, e `code-spec.md`.

## 2. Conexão

- [x] 2.1 Endereço com o esquema certo, também no que já estava gravado. Cobre Conectar na primeira vez.
- [x] 2.2 Prova do computador, conexão presa ao certificado e HTTP só no cabo. Cobre Computador provado antes do segredo.
- [x] 2.3 Aviso de versões diferentes em Conectar, na folha do endereço e em Espaços. Cobre Versões diferentes.

## 3. Envio

- [x] 3.1 `sendId` por envio e prazo de 50 segundos. Cobre Envio com id.
- [x] 3.2 Rotas `/v1` e aviso pelo código do erro. Cobre Motivo da recusa.

## 4. Fechamento

- [x] 4.1 `README.md` e `docs/` com a conexão nova.
- [x] 4.2 `./gradlew test` e, com `testar`, teste no aparelho: conectar pelo Wi-Fi com a máquina já gravada, cabo, segredo errado e envio repetido. `./gradlew test` passou em 30/12/2026. No aparelho, em 30/12/2026, contra um guia de teste: Wi-Fi cifrado, segredo errado (o segredo não saiu do celular), envio repetido (uma conversa só) e Wi-Fi sem cifra recusado com 426. Depois, com o guia do computador reiniciado: a máquina já gravada conectou pelo Wi-Fi cifrado, o segredo foi trocado e o cabo respondeu.
