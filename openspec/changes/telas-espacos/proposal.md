## Why

Diretório local junta numa rolagem só a conexão, o modelo, os diretórios e as conversas. As conversas aparecem como `Estudos · Terminada`, sem título, data nem conta, e trocar de Wi-Fi para Túnel exige apagar a máquina e digitar o segredo de novo. O app precisa mostrar as conversas do `workspace-agent` por espaço e conta, e trocar de caminho sem perder nada.

## What Changes

- **BREAKING** Diretório local sai. Entram quatro peças: Conectar e a folha Máquina, Espaços (tela inicial), Espaço (conversas) e Conversa. Mockups em `docs/design/maquina.html`, `espacos.html`, `espaco.html` e `conversa.html`.
- O app guarda um segredo e um endereço por caminho (Cabo, Wi-Fi, Túnel) e o caminho em uso. Trocar de caminho é um toque na folha Máquina. Quem já usa o app não perde o endereço gravado.
- O chip da barra mostra o caminho em uso e se ele responde. Quando o caminho em uso cai e outro responde, o app pergunta antes de trocar.
- Espaços mostra um cartão por espaço com cor, provedor, conta, quantas conversas há e se alguma está rodando.
- Espaço lista as conversas da mais recente para a mais antiga, agrupadas por dia, com título, hora e estado. `Nova conversa` fica numa faixa própria no rodapé.
- Conversa mostra o título e o espaço na barra, recolhe as ferramentas numa linha, põe o modelo num chip dentro da caixa do prompt de uma conversa nova e troca enviar por `Parar` enquanto a run anda.
- Conversa do Claude abre só para leitura. Envio recusado por esse motivo mostra `Este espaço ainda não recebe mensagens pelo celular.` e mantém o texto.
- Os campos que o `workspace-agent` ainda não manda (id e cor do espaço, provedor, conta, título e data da conversa) são opcionais. Sem eles, a tela usa o nome do espaço, o nome do diretório e a ordem recebida.

## Capabilities

### New Capabilities

- `maquina`: conectar, trocar de caminho, caminho que caiu e esquecer a máquina.
- `espacos`: a lista de espaços e as conversas de um espaço.

### Modified Capabilities

- `conversa`: barra com título e espaço, ferramentas recolhidas, modelo no prompt e `Ao vivo`. A lista abaixo das pastas vai para Espaço.
- `pastas`: saem os requisitos da tela Diretório local. Ficam os de abrir a run, recusa, log e domínio.
- `modulo`: a abertura vai para Conectar ou Espaços.

## Impact

- Código em `app/`: `MachineStore` e `FileMachineStore` com três endereços, `Session` com as telas novas, telas Compose novas, `FoldersResponse` lendo os campos opcionais. Nenhuma biblioteca nova.
- Desenho: `docs/design/` fica só com `maquina.html`, `espacos.html`, `espaco.html` e `conversa.html`. `pastas.html` saiu antes da implementação.
- Depende de uma change no `workspace-agent` para mandar espaço, provedor, conta, cor, diretórios, título e data. O app funciona sem ela, com menos informação.

## Non-goals

- Mais de um computador.
- Acompanhar ao vivo por stream. A conversa continua lendo a cada 2 segundos.
- Enviar prompt a uma conversa do Claude. O `workspace-agent` ainda responde `409` nesses espaços, e o app só avisa.
- Trocar o modelo de uma conversa já aberta. O `workspace-agent` usa o modelo gravado nela.
- Criar, renomear ou apagar espaço pelo celular.
- Remote Control.
