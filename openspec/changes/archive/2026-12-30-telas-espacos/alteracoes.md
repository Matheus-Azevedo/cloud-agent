# Alterações durante a construção

## 30/12/2026

- **Conversa abre no fim.** Há conversas com centenas de linhas, e a tela abria no topo. Agora abre no fim e acompanha o que chega, a menos que a pessoa tenha subido a tela.
- **`GET /conversas` que falha.** Os cartões ficam sem a contagem, e o aviso manda puxar a lista. Antes a falha aparecia como se não houvesse conversa.
- **Conversa nova ou parada na lista.** Ao voltar, Espaço já mostra a conversa criada e o estado atual, com os dados que o app tem, sem outro pedido.
- **`Voltar` do sistema.** Fecha a folha aberta ou volta uma tela. Antes saía do app.
- **Conversa rodando de outro dia.** Fica no topo, em `Hoje`, com a data dela.
- **App fora da tela.** A releitura para quando o app sai da tela e recomeça na volta.
- **Arquivos.** O estado do modelo ficou em `ModelForm.kt`, o agrupamento das ferramentas em `ConversationItems.kt`, a folha em `MachineSheetView.kt`, os avisos em `Notices.kt` e as peças comuns em `ui/Parts.kt`.

### Teste no aparelho

Percorrido pelo cabo: conversão do `machine.bin` antigo, incluir o Wi-Fi, trocar para ele e voltar, queda do cabo com a pergunta antes de trocar, espaço, conversa terminada, conversa do Claude só leitura, folha Modelo e envio de um prompt.

**Falta:** `Parar` com uma run andando. As duas runs de teste terminaram com erro em segundos, porque a conta do Cursor do espaço está no limite de uso.

O teste levou a quatro acertos:

- **Motivo do erro.** O `workspace-agent` manda `message` na linha `status`, e o app a descartava. Agora aparece abaixo de `Erro`.
- **`Auto` uma vez só.** A lista do computador traz `default` e `auto-smart`, que também se chamam `Auto`. A folha mostra só o próprio `Auto`. Os modos do `auto-smart` não aparecem no celular.
- **Campo de endereço e segredo.** O toque vale na caixa inteira.
- **Barra da Conversa.** Cresce com a fonte grande do aparelho, em vez de cortar o título.

### Ao arquivar

- **Requisito Leitura mostra o texto.** Ainda pedia `Processando.` e uma linha por ferramenta. O delta de `conversa` passou a modificá-lo, para não contradizer Ferramentas recolhidas e Ao vivo.
