## Why

Hoje só instala o app quem o compila. Quem conhecer o projeto pela divulgação precisa baixar o app no próprio celular, sem Android SDK nem cabo.

## What Changes

- Cada versão publicada no GitHub traz o APK assinado e o resumo SHA-256 dele.
- O app publicado é assinado com uma chave definitiva, que fica só com o dono do projeto.
- O app publicado e o de teste têm identificadores diferentes e podem ficar no mesmo celular.
- O README ensina a baixar, conferir e instalar, e a página Celular do Início mostra um QR code para baixar.

## Capabilities

### New Capabilities

- `publicacao`: o que uma versão publicada traz e o que ela garante a quem atualiza.

### Modified Capabilities

Nenhuma.

## Impact

- `app/build.gradle.kts`, um script novo em `scripts/`, `README.md`, `docs/01-visao-e-escopo.md`.
- No `workspace-agent`, a página Celular ganha o QR code e a página Atualizações passa a apontar para as versões do app.

## Non-goals

- Publicar na Play Store ou no F-Droid.
- O app se atualizar sozinho.
- Publicar a primeira versão: fica para a hora da divulgação.
