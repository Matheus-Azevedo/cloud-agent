<!-- github-issue: Matheus-Azevedo/cloud-agent#17 -->

## 1. Antes do código

- [ ] 1.1 Decidir o identificador definitivo do app.
- [ ] 1.2 `code-spec.md`.

## 2. Código

- [ ] 2.1 Identificador, app de teste separado e número interno tirado da versão. Cobre App de teste separado e Atualizar por cima.
- [ ] 2.2 `scripts/publicar-app`: compila, assina, confere e entrega o APK e o resumo. Cobre Versão publicada.
- [ ] 2.3 README e `docs/01-visao-e-escopo.md`: baixar, conferir, instalar e o que o Android avisa.
- [ ] 2.4 No `workspace-agent`, o botão da página Atualizações abre as versões do app.

## 3. Fechamento

- [ ] 3.1 `./gradlew test` e o script com uma chave de mentira.
- [ ] 3.2 O dono cria a chave definitiva e guarda uma cópia fora do computador.
- [ ] 3.3 Com `testar`, no aparelho: instalar o assinado, conectar e instalar a versão seguinte por cima.
