## Context

O segredo é um só e vale para os três caminhos. `OpenMachine.saveAddress` já testa um endereço com `GET /v1/pastas` antes de gravar.

## Goals / Non-Goals

**Goals:** trocar o segredo sem perder os endereços e sem perder o segredo gravado por um erro de digitação.

**Non-Goals:** os da `proposal.md`.

## Decisions

1. **Mais um passo da folha Máquina.** `MachineSheet.Step.Secret`, no mesmo desenho do endereço. Uma tela nova repetiria a folha.
2. **Testar pelo caminho em uso.** Um caminho basta, porque o segredo é o mesmo. Se ele não responde, a folha mostra o aviso e nada muda.
3. **Gravar por cima da máquina lida na hora.** Só o segredo muda. Se a máquina foi esquecida durante o teste, nada é gravado.
4. **`Voltar` devolve de onde a pessoa veio.** Pela tela de recusa, fecha a folha. Pela folha Máquina, volta a ela.
5. **O segredo digitado fica fora do `toString` da folha**, como já é em Conectar.

No Wi-Fi, a prova do [ADR-008](../../../docs/adr/ADR-008-wifi-cifrado.md) continua antes: o segredo novo só sai do celular se o computador provar que o conhece.

## Risks / Trade-offs

- [Segredo certo com o caminho em uso fora do ar] → o aviso é o de processo sem resposta, e a pessoa pode trocar de caminho antes.
