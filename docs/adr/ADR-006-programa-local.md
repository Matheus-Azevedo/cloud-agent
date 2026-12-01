# ADR-006 — Programa local ao lado do app

**Estado:** aceite  
**Data:** 2026-12-01

## Contexto

A Cloud Agents API cria a run numa VM. O arquivo que só existe no disco desta máquina, e a pasta que ainda não foi enviada ao remoto, ficam de fora dessa run. A pessoa quer, pelo celular, mandar um prompt numa pasta que já está no computador, por exemplo um repositório da Neoron ou um projeto da Inova.

O Remote Control do cliente oficial acompanha a conversa já aberta no editor. Esse pareamento não está publicado para um app de terceiros.

O SDK oficial tem runtime local: `Agent.create` com `local` e `cwd` lê e edita a pasta. A bridge do SDK escuta em `127.0.0.1`. O celular não alcança esse endereço.

## Decisão

1. São dois programas. O app Android dirige a run. O programa local, em Python com `cursor-sdk`, executa. A janela dele configura pastas, chave, segredo e túnel. Ela não dirige a run.
2. O app escolhe o destino. Nuvem fala com `https://api.cursor.com`. Pasta local fala só com o programa local.
3. A pessoa grava a chave da plataforma na janela do programa local. O app não a recebe e não a guarda para esse modo.
4. A bridge do SDK continua em `127.0.0.1`. Em casa, o app usa o endereço e o segredo da página Celular. Fora de casa, o programa local liga um túnel de saída e o app usa o endereço da página Túnel, com o mesmo segredo.
5. Cada pedido pelo celular abre uma run nova no `cwd` escolhido. O programa enxerga o arquivo modificado e ainda não commitado. A conversa já aberta no editor do Grok Build não entra nesse canal.
6. O pareamento do Remote Control, do app de iOS e do `/remote` continua fora. Não há análise desse protocolo.
7. O código mora no repositório irmão `workspace-agent`. Este repositório não cria essa pasta. A fundação de cada um não espera a outra.

## Consequências

- O computador fica ligado e o programa local fica em execução enquanto o celular dirige a pasta.
- Dois destinos no mesmo app: a conta na nuvem e esta máquina. A run de um não aparece na lista do outro.
- Sem o programa rodando, o destino local fica indisponível. A nuvem segue sozinha.
- O `workspace-agent` é um repositório público à parte. A chave não entra no git, no log nem no exemplo de nenhum dos dois.

## Referências

- [05 — programa local](../05-programa-local.md)
- [01 — visão e escopo](../01-visao-e-escopo.md)
- [ADR-001](ADR-001-cliente-cloud-agents.md)
