## REMOVED Requirements

### Requirement: Destino pede o endereço

**Reason**: Conectar e a folha Máquina guardam um endereço por caminho.
**Migration**: Requisito Conectar na primeira vez, em `maquina`.

### Requirement: Lista com pastas

**Reason**: Diretório local sai. Os espaços aparecem em cartões.
**Migration**: Requisito Espaços é a raiz, em `espacos`.

### Requirement: Lista vazia

**Reason**: Diretório local sai.
**Migration**: Requisito Espaços vazios e carregando, em `espacos`.

### Requirement: Processo sem resposta

**Reason**: A falha agora testa os outros caminhos.
**Migration**: Requisito Caminho caiu, em `maquina`.

### Requirement: Atualizar a lista

**Reason**: Puxar a lista de Espaços para baixo atualiza.
**Migration**: Requisito Espaços é a raiz, em `espacos`.

### Requirement: Desconectar volta à escolha

**Reason**: Trocar de caminho não apaga mais a máquina.
**Migration**: Requisitos Trocar de caminho e Esquecer esta máquina, em `maquina`.

### Requirement: Escolher pasta pede o prompt

**Reason**: A conversa nova começa em Espaço.
**Migration**: Requisito Nova conversa, em `espacos`.

### Requirement: Diretório local é a raiz

**Reason**: Espaços é a raiz.
**Migration**: Requisito Espaços é a raiz, em `espacos`.
