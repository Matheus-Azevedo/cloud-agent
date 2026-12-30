# Code spec — `publicar-app`

Rastreio: tasks 2.1 a 2.4. Caminhos lidos em 30/12/2026 no commit `48b649c`.

## 1. Código atual (lido)

- `app/build.gradle.kts` — identificador `dev.remoteagent`, `versionCode = 1`, sem assinatura de publicação
- `app/src/main/res/values/strings.xml` — nome `Remote-Agent`

## 2. ANTES / DEPOIS

**ANTES (`app/build.gradle.kts`):** um identificador para tudo, e os dois números da versão escritos à mão.
**DEPOIS:** o publicado é `io.github.matheus_azevedo.cloudagent`; o de teste continua `dev.remoteagent`; o número interno sai de `appVersion`. O pacote do código não muda.

## 3. Arquivos impactados

| Path                                                                     | Alteração                                           |
| ------------------------------------------------------------------------ | --------------------------------------------------- |
| `app/build.gradle.kts`                                                   | editar — identificadores e versão                   |
| `app/src/main/res/values/strings.xml`                                    | editar — `cloud-agent`                              |
| `app/src/debug/res/values/strings.xml`                                   | criar — `Remote-Agent`, o nome do app de teste      |
| `scripts/publicar-app`                                                   | criar — chave, compilação, assinatura e conferência |
| `scripts/testar-app-publicado`, `.github/workflows/testar-publicado.yml` | criar — instalar e atualizar num celular simulado   |
| `app/assinatura.sha256`                                                  | criado pelo script, com a chave definitiva          |

## 4. Testes

| Cenário            | Teste                                                                                    |
| ------------------ | ---------------------------------------------------------------------------------------- |
| Pacote conferido   | `scripts/publicar-app` com uma chave de mentira, numa cópia do repositório               |
| Sem a chave        | o mesmo script sem a chave, com a senha errada e com outra chave                         |
| Versão seguinte    | `scripts/testar-app-publicado`, no GitHub                                                |
| Os dois instalados | `ModuleConfigTest.publishedAndTestAppsAreDifferentApps` e `scripts/testar-app-publicado` |

## 5. Riscos

- O emulador não substitui um aparelho → o mesmo código é usado todo dia no app de teste

## 6. TBD

- O desenho do QR code (2.5)
