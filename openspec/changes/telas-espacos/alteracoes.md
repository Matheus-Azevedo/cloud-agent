# Alterações durante a construção

## 30/12/2026

- **Conversa abre no fim.** Há conversas com centenas de linhas, e a tela abria no topo. Agora abre no fim e acompanha o que chega, a menos que a pessoa tenha subido a tela.
- **`GET /conversas` que falha.** Os cartões ficam sem a contagem, e o aviso manda puxar a lista. Antes a falha aparecia como se não houvesse conversa.
- **Conversa nova ou parada na lista.** Ao voltar, Espaço já mostra a conversa criada e o estado atual, com os dados que o app tem, sem outro pedido.
- **`Voltar` do sistema.** Fecha a folha aberta ou volta uma tela. Antes saía do app.
- **Conversa rodando de outro dia.** Fica no topo, em `Hoje`, com a data dela.
- **App fora da tela.** A releitura para quando o app sai da tela e recomeça na volta.
- **Arquivos.** O estado do modelo ficou em `ModelForm.kt`, o agrupamento das ferramentas em `ConversationItems.kt`, a folha em `MachineSheetView.kt`, os avisos em `Notices.kt` e as peças comuns em `ui/Parts.kt`.
