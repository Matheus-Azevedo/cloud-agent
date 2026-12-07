## MODIFIED Requirements

### Requirement: Voltar restaura a lista

Voltar do formulário SHALL restaurar a mesma lista e SHALL NOT pedir `GET /v1/agents` de novo.

#### Scenario: Volta do formulário

- **WHEN** a pessoa abre `Repositório remoto` e volta
- **THEN** a lista restaurada é a mesma e não há outro pedido da lista

### Requirement: Tela do formulário

O formulário SHALL mostrar o título `Repositório remoto`, a frase `Diga o repositório e o que o agente deve fazer. A run acontece na nuvem.`, os rótulos `Repositório`, `Branch`, `O que fazer` e `Abrir pull request ao terminar`, a ajuda `GitHub, GitLab, Bitbucket ou Azure DevOps.` quando a lista já está pronta, a ajuda `Opcional. Em branco, vale a branch padrão do repositório.` e o botão `Criar`. O interruptor SHALL começar ligado. O aviso SHALL ficar no rodapé.

#### Scenario: Formulário pronto

- **WHEN** repositórios e modelos já chegaram e nada está em progresso
- **THEN** a tela mostra esse título, essa frase, esses rótulos, essas ajudas, o botão `Criar` e o interruptor ligado
