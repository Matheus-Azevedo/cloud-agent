<!-- github-issue: Matheus-Azevedo/cloud-agent#12 -->

## 1. Antes do código

- [ ] 1.1 Esperar as rotas da `skills-na-run` no `../workspace-agent`, reler o formato no código e gerar o `code-spec.md`, com um teste por cenário.
- [x] 1.2 Desenhar em `docs/design/conversa.html` os estados pergunta com uma escolha, várias perguntas, enviando e respondida, e descrevê-los em `docs/04-telas.md`. Aprovação da pessoa antes do código. Aprovado em 30/12/2026.

## 2. Leitura

- [ ] 2.1 Domínio da pergunta e leitura de `GET /runs/{agentId}/pergunta`, com `200`, `204` e `404`. Cobre os requisitos Pergunta pendente na Conversa, Log sem segredo e Domínio sem Android.
- [ ] 2.2 `OpenConversation` pede a pergunta junto com a leitura da run, para com ela, e não pede em conversa `ext-` nem depois de `404`. Cobre o requisito Pergunta pendente na Conversa.

## 3. Resposta

- [ ] 3.1 Marcação das opções, mantida na releitura do mesmo `id`, e `Continuar` desligado até todas as perguntas terem escolha. Cobre o requisito Escolha no cartão.
- [ ] 3.2 `POST /runs/{agentId}/pergunta` com `answers` ou `skip`, e a linha com a resposta dada. Cobre os requisitos Responder e pular e Log sem segredo.
- [ ] 3.3 `409`, `400`, falha de transporte e cartão respondido no editor. Cobre o requisito Resposta que não valeu.

## 4. Tela e fechamento

- [ ] 4.1 Cartão na Conversa conforme o mockup aprovado, com `Parar` disponível. Conferir a tela contra o desenho.
- [ ] 4.2 `./gradlew test` e, com `testar`, teste no aparelho: responder, pular e responder pelo editor com o cartão aberto no celular.
- [ ] 4.3 Atualizar `README.md` e `docs/02-requisitos.md` com a pergunta na Conversa.
