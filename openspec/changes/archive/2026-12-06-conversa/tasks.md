<!-- github-issue: Matheus-Azevedo/cloud-agent#9 -->

## 1. Domínio e casos de uso

- [x] 1.1 Gravar identificadores, pasta, estado e linhas da conversa em `dev.remoteagent.domain`, sem Android, HTTP nem Keystore. Cobre o requisito Domínio sem Android, com o teste do cenário Fonte da conversa.
- [x] 1.2 Abaixo das pastas, pedir `GET /conversas` e mostrar pasta e estado, inclusive a lista vazia. Cobre o requisito Lista abaixo das pastas, com um teste por cenário.
- [x] 1.3 Tocar numa pasta abre a conversa com `Prompt` e `Enviar`, sem `POST`. Prompt em branco não envia. `201` permanece na conversa e pede `GET /runs/{agentId}/{runId}`, sem a nuvem. Cobre os requisitos Escolher pasta pede o prompt e Abrir run nessa pasta, com um teste por cenário.
- [x] 1.4 Tocar numa linha abre essa conversa e lê o `GET` da run, sem `POST`. A leitura mostra texto, ferramenta e `Processando.` Sair da tela para a repetição. Cobre os requisitos Linha abre a conversa e Leitura mostra o texto, com um teste por cenário.
- [x] 1.5 `Enviar` com `agentId` pede `POST /runs/{agentId}`. `409` mostra `Já existe uma run.` Cobre o requisito Continuar na mesma conversa, com um teste por cenário.

## 2. Adaptador

- [x] 2.1 Ler `conversations[]` do `GET /conversas` e as linhas JSON do `GET /runs/{agentId}/{runId}`. O corpo do `POST /runs/{agentId}` é só `prompt`.
- [x] 2.2 O log é método, caminho e status, sem segredo, prompt nem `Authorization`. Cobre o requisito Log sem segredo, com o teste do cenário Linha de log.

## 3. Telas

- [x] 3.1 Desenhar a conversa e a lista abaixo das pastas em `docs/design/pastas.html` e na seção Pastas de `docs/04-telas.md`, e repetir isso na tela.
- [x] 3.2 Ligar o toque da pasta, o toque da conversa, `Enviar` e a repetição do `GET` só enquanto a tela está visível.

## 4. Caderno

- [x] 4.1 Atualizar a frase de `docs/03-arquitetura-e-stack.md` para dizer que a change `conversa` abre a conversa da pasta e lista as que o processo devolve.
