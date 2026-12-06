## Context

A lista de agentes fala só com `https://api.cursor.com`. O desenho em `docs/design/pastas.html` e a seção Pastas de `docs/04-telas.md` já mostram o título `Esta máquina`, a frase, as linhas com nome e caminho, a lista vazia e o processo sem resposta. A issue `06 — pastas` pede listar o que o `workspace-agent` guardou e escolher uma pasta para abrir uma run nova nesse `cwd`.

O processo irmão, já em execução no repositório ao lado, atende a escuta da casa com `Authorization: Bearer` do segredo da página Celular:

- `GET /pastas` responde `200` com `{"folders":[{"name","path"}]}`.
- `POST /runs` recebe `{"folder","prompt"}`. `201` traz `agentId`, `runId` e `status`. `400` pede o prompt. `404` recusa pasta ausente. `409` recusa sem chave da plataforma. `502` diz que a run não começou.

A chave da plataforma fica no processo (ADR-006). O domínio deste app não importa Android, HTTP nem Keystore (ADR-004). O log continua método, caminho e status (RNF-002).

O mockup não tem campos de endereço, de segredo nem de prompt, e o toque da linha aponta para `agente.html`. Essas três diferenças ficam decididas abaixo, antes da construção.

## Goals / Non-Goals

**Goals:**

- Abrir a tela de `docs/design/pastas.html` a partir da lista de agentes.
- Listar nome e caminho, a lista vazia e o processo sem resposta.
- Escolher uma pasta e abrir uma run nova nesse `cwd` com `POST /runs`.
- Guardar o endereço e o segredo do celular fora de backup, log e repositório.
- Testar os cenários na JVM, sem rede e sem aparelho.

**Non-Goals:**

- Cadastrar e retirar pasta.
- Receber ou guardar a chave da plataforma.
- Acompanhar, continuar e cancelar a run local.
- Abrir a tela de nuvem para essa run.
- Remote Control, túnel configurado dentro deste app e biblioteca nova.

## Decisions

1. A lista pronta ou vazia ganha o botão `Esta máquina`. O mockup de agentes não tem esse controle, e a tela Pastas tem `Voltar`, então a lista é a entrada. O toque não pede `GET /v1/agents` nem `POST /v1/agents`.
2. Sem endereço gravado, a tela mostra `Endereço`, `Segredo` e `Usar esta máquina`, além da frase do desenho. Gravar não chama a nuvem. O segredo sai do campo. O arquivo fica no armazenamento privado do app, fora de backup, separado da chave da plataforma. Com endereço gravado, a tela pede `GET /pastas` e não mostra o segredo.
3. `200` com itens mostra o nome e o caminho em linha mono. `200` com lista vazia mostra `Nenhuma pasta ainda.` e não mostra `Tentar de novo`. Qualquer outra resposta, inclusive `401`, e a falha de transporte mostram o botão `Tentar de novo` e o aviso `O processo desta máquina não respondeu.` O toque repete o `GET`.
4. Tocar numa pasta não envia `POST` ainda. O processo exige `prompt`, e o mockup não tem esse campo. A mesma tela passa a mostrar `Prompt` e `Abrir run`. Prompt em branco não envia. O corpo é só `folder` (o nome) e `prompt`.
5. `201` permanece na tela Pastas e mostra `Run aberta nesta pasta.` Não abre `Session.Run` e não chama `api.cursor.com`. `400` mostra `Informe o prompt.` `404` mostra `Essa pasta não está na lista.` `409` mostra `Sem chave gravada, uma run local não começa.` `502` mostra `A run não começou.` Falha de transporte no `POST` usa o mesmo aviso de processo sem resposta.
6. A escuta da casa é HTTP. O manifesto declara `android:usesCleartextTraffic="true"` para o endereço informado pela pessoa. Endereço `https` continua válido para o túnel. O app não fixa IP.
7. O log da chamada é método, caminho e status. Não inclui segredo, prompt, `Authorization` nem a chave da plataforma. O domínio só conhece nome e caminho.
8. Sem caminho gravado, a pessoa escolhe `Cabo`, `Wi-Fi` ou `Túnel`. `Cabo` preenche `http://127.0.0.1:8765` e avisa que só vale com o tablet no cabo. `Wi-Fi` pede o endereço da página Celular. `Túnel` pede o endereço da página Túnel. O segredo é sempre o da página Celular. O caminho gravado fica junto do endereço, fora de backup.
9. A queda é percebida no pedido seguinte: abrir a tela, `Atualizar`, `Tentar de novo` ou `Abrir run`. Não há vigia de rede em segundo plano. A lista pronta ou vazia tem `Atualizar`. Sem resposta, a tela fica em `Conectado por …`, com `Tentar de novo` e `Desconectar`, e não volta sozinha à escolha. `Desconectar` apaga o caminho e devolve `Cabo`, `Wi-Fi` e `Túnel`.

## Risks / Trade-offs

- [Cleartext na rede local] → O segredo vai no header. A pessoa informa o endereço da página Celular. Fora de casa, o endereço do túnel é HTTPS.
- [A run abre e a tela não acompanha] → O aviso confirma a abertura. O stream local fica para outra change. Não se reutiliza a tela de nuvem, porque o contrato é outro.
- [O processo parado parece lista vazia] → Lista vazia só existe com `200` e `folders` vazio. Sem resposta, o aviso e `Tentar de novo` ocupam o lugar das linhas.
- [Uma queda breve apaga o endereço] → O caminho fica gravado. A pessoa só volta à escolha por `Desconectar`.
