# Visão e escopo

**Data:** 2026-12-01  
**Estado:** aceite para o primeiro corte

## Por que o app existe

O Grok Build tem app nativo para iPhone e iPad. No Android, o caminho publicado para agentes de nuvem é o navegador em `https://cursor.com/agents`. O Remote-Agent é um cliente Android da Cloud Agents API, para a pessoa dirigir esses agentes no celular com a própria conta.

## Quem usa

A pessoa que compilou ou baixou o código e tem uma chave pessoal, ou de service account, na própria conta Grok Build. O plano de quem é dono da chave precisa incluir cloud agents para a criação de agente ter efeito. Conta Free ou Plus entra na validação da chave e não inicia agente.

Não há chave do projeto. Não há conta compartilhada. Não há revenda de acesso.

## O que a solução faz

- Guarda a chave de quem usa, cifrada no aparelho.
- Confirma a chave em `GET /v1/me`.
- Lista os agentes dessa conta.
- Cria um agente com a URL do repositório, um prompt, modelo opcional e a escolha de abrir pull request ao terminar.
- Abre um agente e acompanha a run.
- Envia uma continuação e cancela a run ativa.

A base é `https://api.cursor.com`. A autenticação é `Authorization: Bearer`. A superfície é a v1. A v0 divide o mesmo orçamento e este app não a chama.

## Primeiro corte

- Colar a chave, validar e guardar. Apagar a chave em Configurações.
- Lista paginada, sem arquivados, com atualização manual.
- Criar com URL, branch opcional e prompt. A lista de repositórios do GitHub ajuda a escolher. GitLab, Bitbucket, Azure DevOps e GitHub Enterprise Server entram pela URL.
- Modelo escolhido em `GET /v1/models`, ou omitido para valer o padrão da conta.
- Interruptor de abrir pull request ao terminar (`autoCreatePR`).
- Na tela do agente, texto do assistente, chamada de ferramenta numa linha, estado da run e branch ou PR quando a API devolver `git`.
- Continuação com `POST /v1/agents/{id}/runs`, sem `delivery`.
- Cancelar com `POST /v1/agents/{id}/runs/{runId}/cancel`.
- Um stream SSE enquanto essa tela está aberta. Fora dela, a lista é uma leitura.

## Projeto irmão

O processo que abre a run na pasta desta máquina é o repositório `workspace-agent`, ao lado deste. Os dois andam juntos. Este app, quando oferecer esse destino, fala só com ele. A conversa já aberta no editor não entra nesse canal. Detalhe em [05](05-programa-local.md) e no [ADR-006](adr/ADR-006-programa-local.md).

## Fora do primeiro corte

- O código do `workspace-agent`. Ele tem o próprio repositório e a própria fundação.
- Remote Control, o pareamento do app de iOS, o comando `/remote` e qualquer protocolo não publicado.
- Editor, terminal e navegador de arquivos.
- Diff, merge e artefatos.
- Steer (`delivery: "steer"`).
- Imagens no prompt, MCP, variáveis de ambiente, modo plan, vários repositórios, ambientes, segredos, automações e workers.
- Várias chaves ao mesmo tempo.
- Aviso com o app fechado.
- API v0 e webhooks.
- Publicação na Play Store. O repositório entrega o código e o jeito de gerar o APK.

## Glossário

| Termo           | Significado                                                                                                                    |
| --------------- | ------------------------------------------------------------------------------------------------------------------------------ |
| Chave           | Credencial criada em Grok Dashboard → API Keys. Formato citado na doc: `crsr_…`. Fica só no aparelho                           |
| Agente          | Registro durável na API (`bc-…`). Uma conversa com repositório e runs                                                          |
| Run             | Uma passagem a partir de um prompt (`run-…`). O estado de execução mora na run                                                 |
| Continuação     | Novo prompt no mesmo agente, numa run nova                                                                                     |
| Repositório     | URL já conectada na conta, no GitHub, GitLab, Bitbucket ou Azure DevOps                                                        |
| Stream          | Server-Sent Events da run ou do agente, enquanto a tela está aberta                                                            |
| Workspace agent | Processo em Python no repositório irmão. Executa uma run nova na pasta. A janela dele configura pastas, chave, segredo e túnel |
