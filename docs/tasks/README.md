# Gestão de Tasks vinculadas a Specs

Este diretório organiza as tarefas derivadas das especificações Spec-Driven Development.

## Estrutura
- `templates/`: modelo oficial (`task.yaml`) para criar novas tasks.
- `backlog/`: tarefas aprovadas aguardando execução.
- `in-progress/`: tarefas em andamento (com implementação ativa ou PR aberto).
- `completed/`: tarefas finalizadas (PR mergeado e validações concluídas).

Cada arquivo YAML representa uma task. Nomeie o arquivo com o `metadata.id`, por exemplo `TASK-2025-001.yaml`.

## Campos obrigatórios
- `metadata.id`: identificador único da task.
- `metadata.specId`: especificação à qual a task pertence.
- `metadata.title`: descrição curta.
- `context.summary`: objetivo da task.
- `links.relatedDocs`: caminho para o spec correspondente (backlog ou archive).

Campos opcionais, porém recomendados:
- `plan.implementationSteps`: passos técnicos.
- `links.pullRequests`: lista de PRs associados (atualize conforme evolui).
- `tracking.statusNotes`: histórico curto das atualizações relevantes.

## Fluxo
1. Após aprovação de uma spec (`docs/specs/backlog/`), derive tasks copiando o template para `docs/tasks/backlog/`.
2. Ao iniciar o trabalho, mova a task para `docs/tasks/in-progress/` e preencha `assignees` + `links.pullRequests` (ao abrir o PR).
3. Quando o PR for mergeado e os critérios atendidos, mova a task para `docs/tasks/completed/` com nota final.
4. Atualize o spec correspondente em `docs/specs/archive/` assim que todas as tasks relacionadas estiverem concluídas.

## Boas práticas
- Manter `specId` consistente em commits e PRs (`SPEC-XXXX` no título/descrição).
- Se uma task gerar múltiplos PRs, adicione todos em `links.pullRequests`.
- Documentar dependências cruzadas em `plan.dependencies` para facilitar planejamento.
- Executar `npm run spec:list` (a ser estendido futuramente) para ter visão geral das specs e tasks.
