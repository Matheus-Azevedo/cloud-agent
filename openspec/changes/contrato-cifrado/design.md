## Context

O app fala com o guia por três caminhos. O cabo e o túnel chegam ao guia por `127.0.0.1`; só o Wi-Fi atravessa a rede da casa. O segredo tem 144 bits e já está nos dois lados.

## Goals / Non-Goals

**Goals:** segredo e conversa cifrados no Wi-Fi, sem conectar de novo; uma run por envio; motivo da recusa na tela.

**Non-Goals:** os da `proposal.md`.

## Decisions

1. **Prova em vez de QR code.** O computador assina, com o segredo, um valor aleatório e a impressão do certificado. Evita câmera, biblioteca e um passo a mais. Alternativa recusada: aceitar o primeiro certificado visto, porque quem já está no meio passaria.
2. **Prova na memória.** Vale para o par endereço e segredo enquanto o app está aberto. Trocar o certificado no computador só pede outra prova.
3. **Endereço.** `domain/MachineAddress.kt` decide o esquema: laço local fica em `http`, o resto vai para `https`. Um endereço gravado antes é convertido ao usar.
4. **Sem volta para HTTP.** Quem atende a porta e não faz o aperto de mão é um computador de outra versão, não um motivo para mandar o segredo aberto.
5. **Id do envio.** Fica em `ConversationForm.attempt` com o texto. Texto diferente gera outro id. Sucesso apaga.
6. **Prazo do envio.** Sobe de 20 para 50 segundos, acima dos 40 que o guia pode levar.
7. **Erros.** O código escolhe a frase do app. Sem frase própria, vale o texto do computador, cortado em 200 caracteres.

## Risks / Trade-offs

- [App novo com guia antigo] → aviso que diz para atualizar os dois.
- [Segredo errado e computador falso têm o mesmo aviso] → nos dois casos o segredo não sai do celular.
- [Aperto de mão a cada leitura de 2 segundos] → o guia fecha a conexão a cada resposta. Conferir a fluidez no aparelho.

## Migration Plan

Instalar o app, atualizar o `workspace-agent` e subir o guia de novo. Depois, gerar outro segredo, porque o atual já passou sem cifra.
