<!-- github-issue: Matheus-Azevedo/cloud-agent#3 -->

## 1. Domínio e casos de uso

- [ ] 1.1 Gravar `Account` e o resultado da validação em `dev.remoteagent.domain`, sem Android, HTTP nem Keystore. Cobre o requisito Domínio sem Android, com o teste do cenário Fontes do domínio.
- [ ] 1.2 Implementar `ValidateKey` com porta de consulta e porta de cofre. Cobre os requisitos Validação grava a conta, Recusa não grava, Falta de permissão não grava, Sem rede não grava, Outra resposta não grava e Campo vazio não consulta, com um teste por cenário.
- [ ] 1.3 Implementar `ReadInstallation` e `DeleteKey`. Cobre os requisitos Ajustes mostra a conta e Apagar remove a chave, com os testes dos cenários Conta com e-mail, Chave sem e-mail, Apagar confirmado e Apagar cancelado.
- [ ] 1.4 Gravar o estado das telas Chave e Ajustes no caso de uso, com as frases dos mockups. Cobre os requisitos Tela da chave, Validando mascara o campo, Sucesso abre Ajustes e Abertura pede a chave, com os testes dos cenários Chave ociosa, Consulta em curso, Chave gravada e Primeira tela.

## 2. Adaptador HTTP

- [ ] 2.1 Ler o corpo de `GET /v1/me` com kotlinx.serialization. Cobre o requisito Leitura do me, com os testes dos cenários Corpo com e-mail e Corpo sem e-mail.
- [ ] 2.2 Mapear `200`, `401`, `403`, falha de transporte e o resto para o resultado do domínio, sem rede no teste. Cobre os requisitos Recusa não grava, Falta de permissão não grava, Sem rede não grava e Outra resposta não grava.
- [ ] 2.3 Formatar o log só com método, caminho e status. Cobre o requisito Log sem o segredo, com o teste do cenário Linha de log.
- [ ] 2.4 Ligar OkHttp `4.12.0` e o plugin de serialization `2.5.0` no módulo, com o cliente limitado a `https://api.cursor.com/v1/me`.

## 3. Cofre

- [ ] 3.1 Gravar `credential.bin` com AES-GCM e apagar o arquivo. Cobre o requisito Arquivo cifrado, com o teste do cenário Cifra e apaga. O teste gera a chave em memória e não grava credencial da plataforma.
- [ ] 3.2 Abrir a chave AES no Android Keystore, alias `dev.remoteagent.api-key`, sem biometria. O adaptador é o único que lê e grava o segredo.
- [ ] 3.3 Desligar `allowBackup` e excluir `credential.bin` da extração. Cobre o requisito Backup sem a chave, com o teste do cenário Regras de backup.

## 4. Telas

- [ ] 4.1 Trocar a abertura pela tela da chave, em retrato, com a permissão `INTERNET`. Cobre o requisito Manifesto em retrato com internet, com o teste do cenário Manifesto com rede.
- [ ] 4.2 Desenhar a chave com os estados ociosa, validando, recusada, sem permissão e sem rede, aviso no rodapé e botão que não muda de largura.
- [ ] 4.3 Desenhar Ajustes com a conta, a frase de projeto não oficial, a folha de confirmação e a volta para a chave. Sem lista e sem botão Voltar.

## 5. Caderno

- [ ] 5.1 Gravar OkHttp `4.12.0` e kotlinx.serialization `1.9.0` em `docs/03-arquitetura-e-stack.md` e atualizar a frase que ainda diz que os adaptadores não existem.
