<!-- github-issue: Matheus-Azevedo/cloud-agent#7 -->

## 1. Domínio e casos de uso

- [x] 1.1 Gravar nome e caminho da pasta em `dev.remoteagent.domain`, sem Android, HTTP nem Keystore. Cobre o requisito Domínio sem Android, com o teste do cenário Fonte da pasta.
- [x] 1.2 Sem endereço, mostrar `Endereço`, `Segredo` e `Usar esta máquina`, sem pedido. Gravar tira o segredo do campo e pede `GET /pastas`. Cobre o requisito Destino pede o endereço, com os testes dos cenários Primeira vez e Gravar e listar.
- [x] 1.3 Mostrar as linhas, a lista vazia e o processo sem resposta. `Tentar de novo` repete o `GET`. Cobre os requisitos Lista com pastas, Lista vazia e Processo sem resposta, com um teste por cenário.
- [x] 1.4 Tocar numa pasta pede o prompt e não envia `POST`. Prompt em branco não envia. `201` fica na tela com `Run aberta nesta pasta.` e não chama a nuvem. Cobre os requisitos Escolher pasta pede o prompt e Abrir run nessa pasta, com um teste por cenário.
- [x] 1.5 `409`, `404`, `502` e a falha de transporte do `POST` mostram o aviso de cada um. `Voltar` restaura a mesma lista sem outro `GET /v1/agents`. Cobre os requisitos Recusa da run e Voltar restaura a lista de agentes, com um teste por cenário.
- [x] 1.6 A lista pronta mostra `Esta máquina` e o toque abre Pastas sem pedido de nuvem. Cobre o requisito Esta máquina abre as pastas, com o teste do cenário Botão abre esta máquina.

## 2. Adaptador

- [x] 2.1 Ler `folders[].name` e `folders[].path` do `GET /pastas`, e `agentId` do `POST /runs`. O corpo do `POST` é só `folder` e `prompt`.
- [x] 2.2 O log é método, caminho e status, sem segredo, prompt nem `Authorization`. Cobre o requisito Log sem segredo, com o teste do cenário Linha de log.
- [x] 2.3 O endereço e o segredo ficam fora de backup, separados da chave da plataforma. O manifesto permite cleartext para a escuta HTTP da casa.

## 3. Telas

- [x] 3.1 Desenhar Pastas com frase, linhas, vazia, processo sem resposta, prompt e aviso no rodapé, repetindo `docs/design/pastas.html` e as decisões do `design.md`.
- [x] 3.2 Ligar `Esta máquina` na lista pronta ou vazia, `Voltar`, gravar o destino e `Abrir run`.
- [x] 3.3 Mostrar `Cabo`, `Wi-Fi` e `Túnel` antes de gravar, `Atualizar` na lista e `Desconectar` quando o caminho já está gravado. A queda mantém o caminho. Cobre os requisitos Destino pede o endereço, Atualizar a lista, Processo sem resposta e Desconectar volta à escolha.

## 4. Caderno

- [x] 4.1 Atualizar a frase de `docs/03-arquitetura-e-stack.md` para dizer que a change `pastas` lista o destino desta máquina e abre a run nessa pasta.
