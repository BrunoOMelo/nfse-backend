# AGENTS.md — Diretrizes do Projeto

> Nota de escopo — 2025-11-01: este arquivo se aplica a todo o repositório (escopo global).

Este documento define regras e boas práticas para todo o repositório. Siga estas orientações ao escrever, revisar e refatorar código.

> **Organização dos projetos:** todo código de backend (Spring Boot/Liquibase) vive em `nfse-backend/`. O frontend (Next.js/React) fica no repositório irmão `../nfse-frontend/`. Sempre confirme em qual pasta está antes de rodar comandos, instalar dependências ou editar arquivos.

## Prioridade das Instruções
- Instruções diretas do usuário no chat têm prioridade sobre este arquivo.
- Este arquivo se aplica a todo o repositório (todas as pastas e subpastas), exceto quando houver outro `AGENTS.md` mais profundo com regras específicas.
- Prefira melhorar código existente a criar novo: antes de implementar algo, procure utilitários e padrões já presentes.

## Linguagem e Localização
- Código (nomes, identificadores, docstrings, commits): em inglês.
- Mensagens de erro, logs de negócio e textos para usuário: em português (pt-BR).
- Respostas do assistente no chat: em português (pt-BR).

## Estilo de Código
- Python 3.11+ com type hints em todo código público.
- Sem comentários inline. O código deve ser autoexplicativo por meio de bons nomes e pequenas funções.
- Docstrings sucintas somente em APIs públicas quando indispensável (estilo Google). Evite redundância.
- Imports organizados (stdlib, third-party, local). Nomes explícitos, nada de abreviações obscuras.
- Máximo de 100 colunas por linha. Funções e classes curtas.

## SOLID (aplicar quando fizer sentido)
- Single Responsibility: cada módulo/classe/função com um motivo único para mudar.
- Open/Closed: estenda comportamentos via composição/estratégias, evite editar código estável.
- Liskov Substitution: tipos substituíveis sem quebrar contratos. Prefira Protocols para interfaces.
- Interface Segregation: interfaces pequenas e específicas; evite obrigar dependentes a métodos que não usam.
- Dependency Inversion: dependa de abstrações (interfaces/protocolos), injete dependências externamente.

## Object Calisthenics (guidelines)
- Um nível de indentação por método; use guard clauses.
- Pequenas classes e pequenos métodos; evite métodos com muitos parâmetros (prefira objetos de valor).
- Sem else sempre que possível; use early return.
- Envolva primitivos quando um conceito do domínio existir (value objects).
- Sem getters/setters desnecessários; exponha comportamentos.
- Evite coleções nuas; encapsule regras de coleção.

## Reuso e Organização
- Antes de criar algo novo, procure similar com `rg` por nome/conceito.
- Prefira composição a herança; fatores comuns vão para utilitários bem nomeados.
- DRY: extraia funções reutilizáveis e centralize regras de negócio.
- Mantenha coesão: arquivos/pacotes devem agrupar responsabilidades relacionadas.

## Spec-Driven Development
- Nunca iniciar implementação sem uma especificação aprovada em `docs/specs/backlog/`.
- Se não houver spec, criar ou atualizar uma em `docs/specs/in-progress/`, validar com `npm run spec:validate` e mover para `backlog/` após aprovação.
- Cada spec ativa deve possuir tasks derivadas em `docs/tasks/` (backlog → in-progress → completed) com `specId` correspondente.
- Vincular PRs e commits aos IDs de spec e task (`SPEC-XXXX`, `TASK-XXXX`) e manter `links.pullRequests` atualizado.
- Ao concluir uma entrega, mover a spec para `docs/specs/archive/` e as tasks para `docs/tasks/completed/`, registrando notas finais.

## Erros e Exceções (mensagens em pt-BR)
- Nunca use `except:` nu. Capture exceções específicas e preserve causa com `raise ... from e`.
- Crie exceções de domínio quando necessário (ex.: `ForecastingError`).
- Mensagens claras e acionáveis, em português, sem revelar detalhes sensíveis.
- Não sufoque erros. Se recuperar, registre com contexto e retorne estado consistente.

## Logs (em pt-BR para mensagens de negócio)
- Use logging estruturado; inclua chaves como `series_id`, `window`, `model`, `run_id`.
- Níveis: DEBUG (detalhe), INFO (fluxo), WARNING (degradação), ERROR (falha recuperável), CRITICAL (irrecuperável).
- Não logue dados sensíveis. Respeite LGPD; anonimização quando aplicável.

## Tipagem e Contratos
- Use `typing`/`typing_extensions` e `Protocol` para interfaces.
- Prefira `pandas.Series`/`DataFrame` tipados via `Series`/`DataFrame` e documente colunas esperadas em docstring concisa.
- Retornos explícitos; evite `Any` em APIs públicas.

## Testes
- `pytest` com cobertura dos caminhos críticos. Nomeie testes como `test_*`.
- Tipos de teste: unit (rápidos, sem I/O), integration (com I/O/controlado), end-to-end (quando houver).
- Use fixtures para dados; evite aleatoriedade sem `seed` fixo.
- Teste comportamento observável; evite mocks excessivos. Controle bordas de tempo com freezegun ou equivalentes quando aplicável.

## Desempenho e Paralelismo
- Evite otimização prematura. Meça antes com perf counters.
- Use vetorização `numpy/pandas` antes de loops Python.
- Para paralelismo, prefira `concurrent.futures`/processos quando CPU-bound; cuidado com GIL e memória.
- Lotes pequenos e streaming para conjuntos grandes; evite carregar tudo em memória sem necessidade.

## Datas, Fuso e Séries Temporais
- Use `pd.DatetimeIndex` timezone-aware (UTC internamente). Converta na borda.
- Valide frequência (`freq`) e trate lacunas/duplicatas explicitamente.
- Padronize agregações e janelas; documente convenções (ex.: janela inclusiva à esquerda).

## Dependências
- Evite novas libs quando funcionalidade existe na base/stdlib.
- Se precisar adicionar, justifique e avalie impacto (tamanho, licenças, manutenção).

## Estrutura do Projeto (orientativa)
- `app/core/`: modelos, pré-processamento, estratégias e contratos.
- `app/service_impl/`: orquestração e casos de uso.
- `streamlit_app/`: UI e visualizações.
- `tests/`: testes unitários e de integração.

## Revisão e Commits
- Commits pequenos e descritivos em inglês (imperativo curto).
- PRs com motivação, abordagem e riscos. Referencie issues.

## Checklist ao Subir Código
- [ ] Procurei reuso e padrões existentes.
- [ ] Código sem comentários e nomes claros.
- [ ] Mensagens de erro/log em pt-BR, código em inglês.
- [ ] Testes cobrindo casos principais e bordas.
- [ ] Tipos corretos e contratos estáveis.
- [ ] Sem duplicação e com funções pequenas/coesas.

## Exemplos de Convenções
- Nomes: `train_arima_model`, `fit_garch_residuals`, `forecast_horizon`.
- Exceções: `raise ForecastingError("Janela de previsão inválida: {horizon}")`.
- Logs: `logger.info("Treinamento concluído", extra={"model": name, "series_id": sid})`.

## Ferramentas Sugeridas (opcional)
- Formatação: `black` (line-length 100) e `isort`.
- Lint: `ruff` para regras comuns (flake8/pylint-like) e simplicidade.
- Tipagem: `mypy` com nível moderado (permitir `warn-unused-ignores`, `strict_optional` ligado).

## Quando em Dúvida
- Reuso > Criação. Clareza > Esperteza. Composição > Herança. Contratos estáveis > Implementações voláteis.
- Falhe de forma explícita e informativa (em pt-BR), com contexto suficiente para diagnóstico, sem vazar segredos.
