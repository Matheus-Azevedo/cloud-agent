## Why

A run na nuvem não enxerga a pasta que só existe neste computador (ADR-006). A issue `06 — pastas` pede listar o que o `workspace-agent` já guardou e escolher uma pasta para abrir uma run nova nesse `cwd`.

## What Changes

- A lista de agentes ganha o destino `Esta máquina`. Ele abre a tela de `docs/design/pastas.html`.
- Com o endereço e o segredo da página Celular já gravados neste aparelho, a tela pede `GET /pastas` ao processo. Mostra nome e caminho, a lista vazia, ou o processo sem resposta.
- Tocar numa pasta pede o prompt e envia `POST /runs` com o nome dessa pasta. A chave da plataforma não entra neste app: ela continua no processo.
- O sucesso não abre a tela da run de nuvem. Acompanhar essa run local fica fora.

## Capabilities

### New Capabilities

- `pastas`: listar as pastas do `workspace-agent`, escolher uma e abrir uma run nova nesse `cwd`.

### Modified Capabilities

- `agentes`: a lista pronta ou vazia oferece `Esta máquina` e essa ida não pede a API de nuvem.

## Impact

- Código em `app/`: destino desta máquina, caso de uso de listar e abrir a run local, adaptador HTTP do processo e a tela Pastas. A lista de agentes ganha o botão.
- Nenhuma biblioteca nova. O processo irmão já atende `GET /pastas` e `POST /runs`. Este repositório não altera o `workspace-agent`.
- A escuta da casa é HTTP. O manifesto passa a permitir cleartext para esse destino. O túnel HTTPS continua válido.

## Non-goals

- Cadastrar e retirar pasta. Isso fica na janela do `workspace-agent`.
- A chave da plataforma dessa run. Ela fica na máquina.
- Acompanhar, continuar e cancelar a run local, e a tela de nuvem `docs/design/agente.html` para esse destino.
- Remote Control, pareamento do iOS e o comando `/remote`.
