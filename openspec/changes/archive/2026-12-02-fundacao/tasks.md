<!-- github-issue: Matheus-Azevedo/cloud-agent#2 -->

## 1. Módulo

- [x] 1.1 Criar o wrapper Gradle 9.8.1, `settings.gradle.kts` e o build da raiz com o AGP 9.4.1 e o plugin Compose 2.5.0, sem o plugin `kotlin-android`. Cobre o requisito Módulo identifica o app.
- [x] 1.2 Criar `app/build.gradle.kts` com `minSdk` 26, pacote `dev.remoteagent`, BOM `2026.11.01`, `activity-compose` 1.13.0, JUnit 4.13.2 e o ktlint 14.2.0 na tarefa `test`. Cobre os requisitos Módulo identifica o app e Formatador corre com o teste, com os testes dos cenários Identidade do módulo e Tarefa de teste.

## 2. Abertura

- [x] 2.1 Gravar a abertura em `dev.remoteagent.domain`, sem Android, HTTP nem Keystore. Cobre o requisito Domínio sem Android, com o teste do cenário Fontes do domínio.
- [x] 2.2 Devolver essa abertura em `ReadOpening`. Cobre os requisitos Abertura nomeia o Remote-Agent e Abertura não oferece o produto, com os testes dos cenários Frase de abertura e Superfície vazia de produto.

## 3. Tela

- [x] 3.1 Declarar a activity em retrato, o nome Remote-Agent e sem permissão `INTERNET`. Cobre o requisito Tela em retrato e sem rede, com o teste do cenário Manifesto da abertura.
- [x] 3.2 Desenhar só a frase da abertura em Compose. Cobre o requisito Abertura nomeia o Remote-Agent.
- [x] 3.3 Trocar o ícone genérico do Android pelo ícone adaptativo do Remote-Agent. Cobre o requisito Ícone próprio, com o teste do cenário Ícone do lançador.

## 4. Caderno

- [x] 4.1 Gravar as versões em `docs/03-arquitetura-e-stack.md` e atualizar as frases que ainda dizem que `app/` não existe.
