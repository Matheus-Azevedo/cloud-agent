# Alterações durante a construção

## 30/12/2026

- **`Parar` durante o envio.** Enquanto a resposta está sendo enviada, `Parar` espera. As duas ações ao mesmo tempo poderiam desfazer uma à outra na tela.
- **Pergunta antiga.** A linha `question` que o computador guarda na conversa agora aparece. Sem a resposta, quando ela foi dada em outra visita ou no editor.
- **Falha ao ler a pergunta.** Um `GET` da pergunta sem resposta mantém o cartão que já está na tela.
- **Leitor de tela.** As opções dizem se estão marcadas. Vale também para a folha Modelo, que usa a mesma linha.

### Teste no aparelho

Percorrido pelo cabo, com o código do `workspace-agent` e um agente falso: uma escolha, várias perguntas, várias opções, pular, pergunta respondida antes no computador, queda da conexão com a marcação mantida, `Parar` com o cartão aberto e conversa reaberta. O cartão confere com o desenho. O log do app não tem o texto da pergunta nem o segredo.

**Falta:** uma pergunta de run real, e um `workspace-agent` sem a rota, que só os testes automáticos cobrem.
