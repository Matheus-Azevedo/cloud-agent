<!-- github-issue: Matheus-Azevedo/cloud-agent#14 -->

## 1. Desenho

- [x] 1.1 Mockups `docs/design/maquina.html`, `espacos.html`, `espaco.html` e `conversa.html`, com as classes novas em `base.css` e os links no índice.
- [x] 1.2 Tirar o desenho antigo: apagar `docs/design/pastas.html` e deixar o índice, o `docs/design/README.md` e o `docs/04-telas.md` só com Máquina, Espaços, Espaço e Conversa.
- [x] 1.3 Aprovação dos mockups pela pessoa antes do código. Aprovados em 30/12/2026, com os ajustes já gravados nos mockups e nas specs.

## 2. Máquina

- [x] 2.1 `Machine(secret, addresses, active)` no domínio e `FileMachineStore` gravando o formato novo em `machine.bin`. Teste: o JSON antigo `{address, secret, path}` vira a máquina nova com o endereço no caminho que estava em uso.
- [x] 2.2 Teste de caminho: `GET /pastas` em cada caminho com endereço, em paralelo e com prazo curto, devolvendo `No ar` ou sem resposta. Teste com servidor falso.
- [x] 2.3 Conectar (primeira vez), com `401` mostrando `Segredo recusado.` e sem gravar nada.
- [x] 2.4 Folha Máquina: trocar de caminho, incluir endereço, editar endereço, esquecer com confirmação.
- [x] 2.5 Caminho caiu: pergunta antes de trocar; sem resposta em nenhum, `Tentar de novo` e `Trocar de caminho`.

## 3. Espaços e Espaço

- [x] 3.1 `FoldersResponse` lendo `id`, `provider`, `account`, `accountName`, `color` e `dirs` em `/pastas`, e `space`, `title`, `updatedAt` e `account` em `/conversas`, todos opcionais. Testes com e sem os campos.
- [x] 3.2 Espaços como raiz: cartões, `Rodando`, carregando, vazio e puxar para atualizar.
- [x] 3.3 Espaço: filtro por espaço, ordem, grupos por dia, linha abre a conversa, `Voltar` sem novo pedido.
- [x] 3.4 Nova conversa, com a folha `Onde começar` quando há mais de um diretório.

## 4. Conversa

- [x] 4.1 Barra com título, espaço e ponto do caminho; `Nova conversa` para conversa vazia.
- [x] 4.2 Ferramentas seguidas recolhidas em `▸ N ferramentas`.
- [x] 4.3 Chip do modelo na caixa do prompt, só em conversa nova, e folha Modelo com `GET /modelos` e `POST /modelos`.
- [x] 4.4 `Ao vivo` enquanto a run anda; `Parar` no lugar de enviar.
- [x] 4.5 Só leitura: conversa `ext-` sem caixa do prompt, espaço do Claude sem `Nova conversa` e `409` de só leitura com aviso, mantendo o texto. Testes com e sem `provider`.

## 5. Fechamento

- [x] 5.1 Remover `FoldersScreen.kt`, `FoldersForm.kt`, `OpenFolders.kt` e os testes que só cobrem Diretório local.
- [ ] 5.2 `./gradlew test installDebug` e teste no aparelho pelo cabo: trocar para Wi-Fi e voltar, abrir um espaço, abrir uma conversa rodando, enviar um prompt e parar. Feito em 30/12/2026, menos `Parar`: falta testar com uma run real, porque a conta do Cursor do espaço está no limite de uso. O teste automático cobre o caso com um computador simulado.
- [x] 5.3 Atualizar `docs/03` com as telas novas. O desenho e o `docs/04-telas.md` já estão na versão nova.
