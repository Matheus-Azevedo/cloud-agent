# ADR-008 — Wi-Fi cifrado, com prova do computador

**Estado:** aceite  
**Data:** 2026-12-30

## Contexto

Pelo Wi-Fi, o app mandava o segredo, os prompts e as respostas em HTTP. Quem estivesse na mesma rede podia lê-los. Nenhuma autoridade assina o certificado de um endereço de rede local, então o app precisa de outro modo de saber que fala com o computador certo.

## Decisão

1. Fora do cabo, o app usa só `https`. A configuração de rede do Android permite HTTP apenas em `127.0.0.1` e `localhost`.
2. Em endereço de rede local, o app pede `GET /v1/identidade` com um valor aleatório e sem o segredo. O computador devolve um HMAC feito com o segredo, o valor e a impressão do certificado. O app confere a resposta com o certificado que viu e só então manda o segredo, por uma conexão que aceita apenas esse certificado.
3. A prova vale enquanto o app está aberto e o certificado é o mesmo. Nada novo é gravado em `machine.bin`. Certificado trocado no computador pede outra prova, sem conectar de novo.
4. No túnel vale o certificado público, conferido pelo Android.
5. Sem prova válida, não há volta para HTTP.
6. Não entra leitor de QR code nem biblioteca nova no app. `mockwebserver` e `okhttp-tls` entram só nos testes.
7. O app usa as rotas `/v1` e decide pelo código do erro. O lado do computador está no ADR-009 do `workspace-agent`.

## Consequências

- O app exige um `workspace-agent` com a versão 1, em qualquer caminho. Com um anterior, diz que as versões são diferentes.
- Segredo errado e computador falso têm o mesmo aviso, `Segredo recusado.`, porque nos dois casos a prova não confere.
- A Cloudflare continua a ver o conteúdo no túnel.
