# Catálogo de Especificações (SDD)

Este diretório mantém o histórico completo de especificações utilizadas no Spec-Driven Development do projeto.

## Estrutura
- `templates/`: modelos oficiais para criação de specs (`spec-first.yaml` e `spec-anchored.yaml`). Copie-os para iniciar uma nova demanda.
- `in-progress/`: especificações em elaboração ou com implementação ativa. Nenhum item aqui deve ser considerado entregue.
- `backlog/`: specs aprovadas e aguardando desenvolvimento. Use este diretório como fonte de verdade para o planejamento.
- `archive/`: especificações finalizadas (implementadas ou canceladas). Referencie-as para auditoria e aprendizado histórico.

## Convenções
- Nomeie arquivos como `<spec-id>.yaml`. Para anexos spec-anchored, use `<spec-id>-<sufixo>.yaml`.
- A primeira propriedade `metadata.id` deve corresponder ao nome do arquivo.
- Sempre rode `npm run spec:lint` antes de abrir PRs contendo especificações novas ou revisadas.

## Fluxo resumido
1. Crie o arquivo em `in-progress/` usando o template apropriado.
2. Valide o conteúdo com `npx spec-kit lint`.
3. Submeta o spec para revisão. Após aprovação, mova para `backlog/`.
4. Ao encerrar o desenvolvimento, mova o spec (ou anexo) para `archive/` com nota no PR de conclusão.
5. Derive tasks em `docs/tasks/` para rastrear implementação e PRs relacionados.
