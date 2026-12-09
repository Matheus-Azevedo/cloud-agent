## ADDED Requirements

### Requirement: Opções na conversa local

Quando o processo envia uma pergunta com opções na conversa de Diretório local, a tela SHALL mostrar o texto e essas opções. O toque numa opção SHALL devolver essa escolha ao processo. A tela SHALL NOT inventar opções. Sem essa pergunta, a conversa SHALL continuar como está.

#### Scenario: A pessoa escolhe

- **WHEN** a conversa recebe uma pergunta com opções e a pessoa toca numa delas
- **THEN** o app envia essa escolha ao processo
- **THEN** a tela mostra a opção escolhida

#### Scenario: Sem pergunta

- **WHEN** a run responde sem uma pergunta com opções
- **THEN** a tela não mostra um formulário de opções
