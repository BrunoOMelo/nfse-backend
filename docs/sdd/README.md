# Spec-Driven Development (SDD)

## Objetivo
Este repositório opera com Spec-Driven Development até o segundo nível (spec-first e spec-anchored). Todas as demandas passam por especificações versionadas, garantindo rastreabilidade entre requisitos, implementação e validação.

## Níveis adotados
- **Spec-first**: especificações completas antes de iniciar o desenvolvimento. Usar quando a demanda impacta comportamento crítico, integrações externas, contratos públicos ou domínios sem cobertura prévia.
- **Spec-anchored**: documentação enxuta conectada a uma especificação principal existente. Aplicar em incrementos menores que extendem funcionalidades já especificadas.

## Estrutura de pastas
```
docs/
├── specs/
│   ├── backlog/          # Especificações aprovadas e aguardando implementação
│   ├── in-progress/      # Especificações ativas (abertas em PR ou execução)
│   ├── archive/          # Especificações concluídas ou obsoletas
│   └── templates/        # Modelos spec-first e spec-anchored
├── tasks/
│   ├── backlog/          # Tasks derivadas de specs aguardando execução
│   ├── in-progress/      # Tasks ativas (PRs em andamento)
│   ├── completed/        # Tasks finalizadas
│   └── templates/        # Modelo task.yaml
└── sdd/
    └── README.md         # Diretriz geral (este arquivo)
```

- **Backend**: vincule cada especificação às camadas `nfse/application` ou `nfse/domain` afetadas e registre IDs de endpoints, entidades e migrações previstas.
- **Frontend**: referencie componentes em `src/components`, hooks em `src/hooks` e contratos com `services`/`types`.

## Fluxo spec-first
1. Copiar `docs/specs/templates/spec-first.yaml` para `docs/specs/in-progress/<spec-id>.yaml`.
2. Preencher a especificação com problema, escopo e critérios de aceitação completos.
3. Validar o arquivo: `npx spec-kit lint docs/specs/in-progress/<spec-id>.yaml`.
4. Abrir PR somente com o spec. Após aprovação, mover para `docs/specs/backlog/`.
5. Implementar a funcionalidade usando o `spec-id` no título do PR e nos commits relacionados.
6. Derivar tasks (quando necessário) em `docs/tasks/backlog/`, garantindo que cada task referencie `specId`.

## Fluxo spec-anchored
1. Selecionar a especificação base (`spec-id`) em `docs/specs/archive/` ou `docs/specs/backlog/`.
2. Copiar `docs/specs/templates/spec-anchored.yaml` para `docs/specs/in-progress/<spec-id>-<sufixo>.yaml` e registrar o incremento planejado.
3. Validar com `npx spec-kit lint docs/specs/in-progress/<spec-id>-<sufixo>.yaml`.
4. Revisar e aprovar o anexo junto ao PR de implementação ou em PR dedicado. Ao concluir o desenvolvimento, mover o anexo para `docs/specs/archive/`.
5. Atualizar ou criar tasks associadas em `docs/tasks/` refletindo o status (backlog/in-progress/completed).

## Uso do spec-kit (GitHub)
- O pacote `@githubnext/spec-kit` está configurado como utilitário padrão para criação e lint de specs.
- Scripts `spec:lint` e `spec:new` no `package.json` executam os comandos mais usados.
- Para demandas do backend, rode o lint antes de abrir PRs que afetam APIs ou integrações. No frontend, valide alterações que impactam experiências do usuário, contratos de dados ou feature flags.
- Se necessário, ajuste `spec.config.json` na raiz para metadados padrão (autores, labels, ambientes).

## Governança
- Cada demanda indica explicitamente se segue **spec-first** ou **spec-anchored**.
- Implementações só iniciam após aprovação da especificação correspondente.
- Revisões de código confirmam se o spec em `docs/specs/archive/` reflete o estado atual e se as tasks associadas em `docs/tasks/completed/` estão sincronizadas.
- `spec-id` deve aparecer em PRs, commits e, quando aplicável, em logs administrativos (migracoes, webhooks, integrações).
