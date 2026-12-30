<!-- github-issue: Matheus-Azevedo/cloud-agent#17 -->

## 1. Antes do código

- [x] 1.1 Identificador definitivo: `io.github.matheus_azevedo.cloudagent`.
- [x] 1.2 `code-spec.md`.

## 2. Código

- [x] 2.1 Identificador, app de teste separado e número interno tirado da versão. Cobre App de teste separado e Atualizar por cima.
- [x] 2.2 `scripts/publicar-app`: compila, assina, confere e entrega o APK e o resumo. Cobre Versão publicada.
- [ ] 2.3 Na hora de publicar, README: baixar, conferir, instalar e o que o Android avisa.
- [x] 2.4 Instalar e atualizar num celular simulado, no GitHub. Cobre Atualizar por cima e App de teste separado.
- [x] 2.5 No `workspace-agent`, com o desenho mostrado antes: QR code na página Celular e o botão da página Atualizações nas versões do app.

## 3. Fechamento

- [x] 3.1 `./gradlew test` e o script com uma chave de mentira.
- [ ] 3.2 O dono cria a chave definitiva e guarda uma cópia fora do computador.
- [x] 3.3 Com `testar`, no aparelho: o app de teste atualiza por cima e segue conectado.
