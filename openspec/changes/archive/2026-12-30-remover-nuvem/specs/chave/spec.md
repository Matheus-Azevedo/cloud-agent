## REMOVED Requirements

### Requirement: Validação grava a conta

**Reason**: O app deixa de usar a chave do Cursor (ADR-007).
**Migration**: A chave fica só no `workspace-agent`. O celular usa o endereço e o segredo da máquina.

### Requirement: Recusa não grava

**Reason**: O app deixa de usar a chave do Cursor (ADR-007).
**Migration**: Nenhuma.

### Requirement: Falta de permissão não grava

**Reason**: O app deixa de usar a chave do Cursor (ADR-007).
**Migration**: Nenhuma.

### Requirement: Sem rede não grava

**Reason**: O app deixa de usar a chave do Cursor (ADR-007).
**Migration**: Nenhuma.

### Requirement: Outra resposta não grava

**Reason**: O app deixa de usar a chave do Cursor (ADR-007).
**Migration**: Nenhuma.

### Requirement: Campo vazio não consulta

**Reason**: O app deixa de usar a chave do Cursor (ADR-007).
**Migration**: Nenhuma.

### Requirement: Tela da chave

**Reason**: A tela Chave sai do app (ADR-007).
**Migration**: A abertura vai para Diretório local (`modulo`).

### Requirement: Validando mascara o campo

**Reason**: A tela Chave sai do app (ADR-007).
**Migration**: Nenhuma.

### Requirement: Sucesso abre a lista

**Reason**: A tela Chave e a lista de agentes saem do app (ADR-007).
**Migration**: Nenhuma.

### Requirement: Configurações mostra a conta

**Reason**: A tela Configurações sai do app (ADR-007).
**Migration**: Nenhuma.

### Requirement: Apagar remove a chave

**Reason**: Não há chave para apagar (ADR-007).
**Migration**: A abertura apaga o `credential.bin` antigo (`modulo`).

### Requirement: Arquivo cifrado

**Reason**: O cofre da chave sai do app (ADR-007).
**Migration**: O endereço e o segredo continuam cifrados em `machine.bin` (`pastas`).

### Requirement: Backup sem a chave

**Reason**: O cofre da chave sai do app (ADR-007).
**Migration**: As regras de backup continuam excluindo `credential.bin` e `machine.bin`.

### Requirement: Log sem o segredo

**Reason**: Não há pedido a `api.cursor.com` (ADR-007).
**Migration**: O log dos pedidos à máquina segue `pastas` e `conversa`.

### Requirement: Leitura do me

**Reason**: Não há pedido a `GET /v1/me` (ADR-007).
**Migration**: Nenhuma.

### Requirement: Barra inferior não cobre o aviso

**Reason**: A tela Chave sai do app (ADR-007).
**Migration**: Nenhuma.
