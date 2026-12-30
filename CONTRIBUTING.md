# Contribuir

Obrigado pelo interesse. Para uma correção pequena, abra um pull request. Para algo que muda o comportamento, abra antes uma issue contando o problema: o projeto escreve a mudança antes do código.

```sh
./gradlew ktlintFormat test assembleDebug
npm ci
npx prettier --check .
```

As mesmas verificações rodam no GitHub a cada pull request.

- Mudança em código vem com teste. O teste não usa rede nem computador de verdade.
- Commits em português, no formato [Conventional Commits](https://www.conventionalcommits.org/pt-br/).
- Identificadores em inglês; documentos e textos da tela em português.
- Nenhum segredo, caminho pessoal ou nome de projeto real em exemplo, teste ou imagem.
- As camadas e as regras do código estão em [docs/CONVENCOES-APP.md](docs/CONVENCOES-APP.md).

Quem usa um agente de IA para contribuir encontra as instruções dele em [AGENTS.md](AGENTS.md).
