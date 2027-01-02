## Context

`QuestionForm` guarda as opções marcadas por pergunta (`picked`). `canAnswer` exige uma marcada em cada pergunta. `answers` monta um texto por pergunta. O leitor ignora campo desconhecido, e `options` ausente já vira lista vazia.

## Goals / Non-Goals

**Goals:**

- Responder pergunta aberta sem mudar o `POST`.
- Não perder o texto escrito quando a tela relê a mesma pergunta.

**Non-Goals:**

- Os da proposta.

## Decisions

1. **Pergunta aberta é `options` vazia.** É o que o computador envia. Não há tipo novo no contrato.
2. **O texto fica no `QuestionForm`, por pergunta.** A releitura com o mesmo `id` já mantém o formulário, e por isso mantém o texto. Alternativa recusada: estado dentro do cartão, que se perderia na releitura.
3. **A descrição acompanha a opção no domínio.** O leitor junta `options` e `details` pela posição. Lista de tamanho diferente é ignorada inteira, para uma descrição nunca cair na opção errada.
4. **A resposta vai sem espaço nas pontas.** Só espaço conta como vazio, igual ao computador.
5. **Enter quebra a linha.** No teclado do celular, quem envia é `Continuar`.

## Risks / Trade-offs

- [O teclado cobre o cartão] → O cartão rola para a vista quando o campo ganha foco. Conferir no aparelho.
- [Computador novo com app antigo] → Só `Pular` funciona na pergunta aberta. Instalar o app antes de ligar a pergunta aberta no computador.
