## Context

O módulo `app/` abre uma frase e não tem adaptador. O manifesto pede retrato, não declara `INTERNET` e não fala de backup. A issue `02 — chave` pede colar, validar em `GET /v1/me`, guardar no Android Keystore e apagar em Ajustes. A lista de agentes fica na change `agentes`.

A doc da API, conferida para esta change, descreve `GET https://api.cursor.com/v1/me` com `apiKeyName`, `createdAt` e, só em chave de pessoa, `userEmail`. Chave de service account omite o e-mail. A autenticação é `Authorization: Bearer` (ADR-001). O domínio não importa Android, HTTP nem Keystore (ADR-004). O segredo não entra em log, teste commitado nem constante (ADR-003, RNF-002).

Os desenhos estão em `docs/design/chave.html` e `docs/design/ajustes.html`, e as frases em `docs/04-telas.md`. O telefone «Gravada» de `chave.html` é a lista. Esta change não a desenha.

## Goals / Non-Goals

**Goals:**

- Validar a chave em `GET /v1/me` e gravar só com sucesso.
- Cifrar o segredo e o nome da conta no mesmo arquivo, com chave que não sai do Android Keystore.
- Excluir esse arquivo do backup de nuvem e da transferência, com `allowBackup` desligado.
- Mostrar a tela da chave e a tela de Ajustes com as frases dos mockups, inclusive apagar com confirmação.
- Testar os cenários na JVM, sem rede e sem aparelho.

**Non-Goals:**

- Lista, criação, stream, continuação, cancelamento e espera de `429`.
- Navigation Compose. Duas telas trocam pelo estado da sessão.
- Biometria, segunda cópia do segredo e a chave do `workspace-agent`.
- Biblioteca além de OkHttp e kotlinx.serialization.

## Decisions

1. O domínio ganha `Account` (nome da chave e e-mail opcional) e o resultado da validação: aceita, recusada, sem permissão, sem rede, outra falha. Sem status HTTP, sem JSON e sem o tipo do Keystore. A frase e o título ficam no caso de uso, para o teste ver o texto sem Compose.
2. Dois casos de uso. `ValidateKey` chama a porta da conta e, só no aceite, a porta do cofre. Campo em branco não chama a porta. `DeleteKey` apaga o arquivo. `ReadInstallation` devolve o nome e o e-mail, nunca o segredo. A Activity monta os casos de uso, como já faz com a abertura.
3. O adaptador HTTP é o único que fala com `https://api.cursor.com/v1/me`. OkHttp `4.12.0`, a última estável; a linha `5` ainda é alfa e não entra. O JSON usa `kotlinx-serialization-json` `1.9.0` e o plugin `org.jetbrains.kotlin.plugin.serialization` `2.5.0`, o mesmo Kotlin do módulo. `200` exige `apiKeyName`. `userEmail` ausente vira conta sem e-mail. `401` recusa. `403` é falta de permissão. Falha de transporte é sem rede. Qualquer outro status, ou `200` sem `apiKeyName`, não grava. O log é uma função pura com método, caminho e status. O interceptor só registra essa linha.
4. O cofre grava um único arquivo `credential.bin` em `filesDir`. O conteúdo é AES-GCM. A chave AES de 256 bits nasce no Android Keystore, alias `dev.remoteagent.api-key`, sem autenticação biométrica, porque o caderno não pede isso. O mesmo código de cifra recebe a chave por parâmetro: no aparelho ela vem do Keystore; no teste da JVM ela é gerada em memória e descartada. O arquivo não contém o segredo em claro. Apagar remove o arquivo e não deixa cópia. O manifesto fica com `allowBackup="false"`, `fullBackupContent` e `dataExtractionRules`, e os dois XML excluem `credential.bin` de backup e de transferência.
5. Sem credencial, a tela é a da chave: título `Remote-Agent`, frase, campo, ajuda e botão dos mockups. Validando, o campo fica desabilitado e mascarado, a ajuda passa a `Conferindo a conta.` e o botão troca a palavra por um indicador sem mudar a largura. Recusa e falta de permissão esvaziam o campo. Sem rede, o rascunho continua mascarado. O aviso fica no rodapé e não cobre o corpo.
6. No sucesso, o segredo sai do campo e a sessão abre Ajustes, com o aviso `Chave gravada neste aparelho.` A lista não existe ainda, então não há botão Voltar: ele só teria a tela dos agentes. Abrir o app de novo, já com credencial, cai em Ajustes sem esse aviso e sem mostrar o segredo. Ajustes repete a frase, o nome, o e-mail ou `Sem e-mail nesta chave.`, a frase de projeto não oficial e o botão destrutivo. A folha de confirmação sobe por cima da conta inteira. Cancelar fecha. Apagar volta para a chave.
7. A abertura da fundação sai. O requisito que proibia pedir a chave e o que proibia `INTERNET` saem com ela. Retrato, ícone, pacote e formatador ficam. As versões do OkHttp e do serialization entram na tabela de `docs/03-arquitetura-e-stack.md`.
8. Teste commitado não contém chave da plataforma nem o prefixo citado no glossário. O valor de cifra nasce dentro do teste e não é credencial.
9. A barra de navegação do aparelho fica escondida enquanto a activity está aberta. No tablet, essa barra traz os ícones de outros apps e cobria o aviso. Um gesto pode mostrá-la de novo; o conteúdo usa o recuo dela para o aviso continuar acima. A barra de status permanece.

## Risks / Trade-offs

- [O sucesso não abre a lista desenhada em `chave.html`] → A issue deixou a lista de fora. O aviso de chave gravada aparece em Ajustes. A change `agentes` passa a ser o destino.
- [Ajustes sem Voltar diverge do mockup] → Não há destino. O botão entra junto com a lista.
- [O Keystore não roda na JVM] → O teste cifra com AES-GCM e uma chave efêmera. O manifesto e o fonte do adaptador é que amarram o Android Keystore e o backup.
- [OkHttp 4.12.0 é anterior à linha 5] → A linha 5 não tem estável. Trocar de versão pede outra change.
- [A folha de confirmar, no HTML, omite e-mail e a frase fixa no fundo] → A folha cobre a conta já desenhada. O fundo mantém os dois.
- [O fabricante pode recusar esconder a barra] → O recuo do conteúdo mantém o aviso acima dos ícones.
