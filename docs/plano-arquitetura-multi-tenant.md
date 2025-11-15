# Plano Arquitetura Multi Tenant NFSe

## Escopo e Objetivos
- Implementar multi tenancy compartilhando um unico banco relacional para backend `nfse-backend` e frontend `nfse-frontend`.
- Garantir isolamento logico por tenant, alto desempenho e facil escalabilidade futura para estrategias de banco dedicado se necessario.
- Integrar autenticacao e autorizacao com Better Auth, incluindo pagina de login unificada.
- Provisionar o primeiro tenant e usuario master (Bruno Melo, senha inicial 0402) com governanca de credenciais segura.

## Visao Geral do Cenário Atual
- Backend baseado em Java (Spring Boot) residente em `nfse/src/main/java`, com integracoes NFSe e foco em servicos.
- Frontend isolado no repo `nfse-frontend` (tecnologia React/Next esperada) e ainda sem suporte nativo a multi tenancy ou Better Auth.
- Ausencia aparente de convencoes para identificacao de tenant nas entidades e APIs.
- Modelo atual provavelmente compartilha schemas NFSe unicos; migracao precisa preservar dados e rotinas existentes.

## Principios Arquiteturais
- Isolamento logico: toda leitura e escrita deve ser filtrada por `tenant_id`.
- Consistencia: operacoes de negocio so enxergam dados do tenant ativo.
- Observabilidade: logs estruturados e metadados de tenant em traces, metrics e eventos.
- Evolutividade: design preparado para migrar para multi banco ou multi schema sem refatoracao massiva.
- Zero trust: token de autenticacao sempre deve carregar `tenant_id` e autorizacoes explicitas.

## Alinhamento com o Modelo Atual (pt-BR)
- Reutilizar a tabela existente `empreendimentos` como conceito de tenant. A PK `id_empreendimento` sera o identificador unico de tenant em todo o sistema.
- Reutilizar a tabela de associacao `usuario_empreendimento_perfis` para vincular usuarios a empreendimentos e perfis (roles). Isto ja atende multi-tenant com multi-vinculo por usuario.
- Nas tabelas de dominio que ja possuem `id_empreendimento`, reforcar a obrigatoriedade (NOT NULL) e garantir FKs para `empreendimentos(id_empreendimento)` onde ainda nao houver.
- Onde ainda nao houver coluna de escopo, adicionar `id_empreendimento` (ex.: tabelas auxiliares e logs especificos); manter consistencia com o padrao pt-BR do banco.
- Indices: padronizar `idx_<tabela>_id_empreendimento` e, quando aplicavel, indices compostos como (`id_empreendimento`, `business_key`) para garantir performance.
- Auditoria: padronizar colunas pt-BR (`criado_em`, `atualizado_em`, `id_empreendimento`, `id_usuario`) e propagar via listeners JPA.

## Modelo de Dados (ajustado)
- Nao criar nova tabela `tenant`. O papel de tenant fica com `empreendimentos` (campos: `id_empreendimento`, `nome_fantasia`, `razao_social`, `cnpj`, `configuracoes_fiscais`, timestamps).
- Configuracoes especificas por empreendimento:
  - Opcao A: manter `configuracoes_fiscais` (JSONB) em `empreendimentos` para chaves simples (ex.: parametros NFSe/municipio).
  - Opcao B: criar `empreendimento_configuracoes` para credenciais segregadas (ex.: tokens de integracao Focus) com criptografia em repouso.
- Usuarios: manter `usuarios` e a relacao `usuario_empreendimento_perfis` como fonte de autorizacao por empreendimento. Evitar duplicar usuarios por tenant.
- Tabelas de dominio (ex.: `documentos_fiscais`, `nfse`, `contas_a_receber`, filas) ja possuem `id_empreendimento` em grande parte; completar cobertura onde faltar.

## Estrategia de Tenant Context no Backend
- Introduzir `TenantContext` com `ThreadLocal<String>` ou `io.micrometer.context.ContextSnapshot` para propagacao manual minima.
- Implementar `TenantContextFilter` (Spring `OncePerRequestFilter`) que extrai `id_empreendimento` do token JWT (claim) gerado pelo Better Auth ou do cabecalho `X-Empreendimento-Id` (temporario para legado).
- Validar tenant existente e ativo via `TenantResolverService`, respondendo 403 com mensagem em pt-BR quando tenant nao encontrado ou bloqueado.
- Configurar `TenantContext` para limpar sempre no final da requisicao, utilizando bloco `try/finally`.
- Propagar contexto para camadas assincronas (`@Async`, eventos, schedulers) usando interceptadores dedicados.

## Integracao com Persistence (Hibernate/JPA)
- Introduzir `@FilterDef` e `@Filter` do Hibernate para aplicar `tenant_id = :tenantId` automaticamente em todas as entidades marcadas.
- Garantir que repositories custom (QueryDSL, NativeQuery) acrescentem clausula `id_empreendimento` manualmente, criar helper `TenantQueryHelper`.
- Ajustar caches de segundo nivel e caches aplicacionais para chavear por `tenant_id`, evitando vazamento de dados.
- Configurar migrations e seeds em `db/migration` com script para criar tenant inicial e associar dados existentes.
- Avaliar uso de `MultiTenantConnectionProvider` em modo `DATABASE` futuramente, mas manter `SCHEMA` compartilhado no momento.

## Camada de Servico e Dominio
- Revisar servicos em `com.br.nfse.application.service` para aceitar `TenantScoped` parameters (ex.: `Tenant tenant`) ao inves de IDs soltos.
- Onde houver instancias de `FocusNfeIntegrationService`, injecao deve receber `EmpreendimentoIntegrationCredentials` obtidas de `empreendimentos` (JSONB) ou `empreendimento_configuracoes`.
- Adicionar excecoes de dominio especificas como `TenantNotAccessibleException` com mensagens em pt-BR.
- Reforcar validacao de autorizacao: `RoleGuard` ou anotacoes custom (`@RequireTenantRole`) avaliadas via AOP.
- Eventos de dominio e listeners devem carregar `tenant_id` e repassar para filas/integacoes externas (Kafka, SQS, etc.) no payload.

## Endpoints REST e Contratos
- Incluir campo `tenantId` nos DTOs de entrada quando indispensavel (ex.: cadastro de tenant via painel master).
- Preferir o claim `id_empreendimento` no token; DTOs nao precisam carregar este campo nas chamadas autenticadas comuns.
- Respostas nunca exibirao dados de outro tenant; testes e validacoes para garantir cobertura.
- Documentar no OpenAPI (Springdoc) novo header `X-Tenant-Id` apenas para rotas internas/legado; clientes externos devem depender do JWT.
- Atualizar testes de integracao para incluir mock de `TenantContextFilter`.

## Fluxo de Autenticacao com Better Auth
- Hospedar Better Auth no `nfse-frontend` (Next.js App Router) com adaptador `better-auth/next`.
- Configurar providers: `credentials` (login com email e senha) e suporte a OAuth corporativo futuro.
- Persistencia principal de usuarios no backend: Better Auth armazenara apenas sessao e tokens, delegando verificacao de credenciais via webhook ou API custom.
- Criar `Auth Bridge API` no backend com rotas `/auth/login`, `/auth/callback`, `/auth/token-introspect` para interagir com Better Auth e com a tabela `usuarios` existente.
- JWT emitido pelo Better Auth deve conter claims `sub` (id_usuario), `id_empreendimento` (ou lista `empreendimentos` quando multi), `perfis` (roles por empreendimento), `session_id`, `exp`.
- Backend valida tokens usando chave publica exposta pelo Better Auth, com cache de JWKs (respeitando restricao de rede).
- Planejar expiracao curta (15 min) com refresh tokens utilizando cookies httpOnly e rota `/auth/session`.

## Provisionamento do Primeiro Usuario
- Criar migracao que cadastra tenant `TENANT_MASTER` com dados da empresa do Bruno Melo.
- Inserir na tabela `empreendimentos` o empreendimento master (ex.: "EMPRESA BRUNO MELO") e vincular o usuario Bruno via `usuario_empreendimento_perfis` com perfil MASTER.
- Inserir usuario `Bruno Melo` em `usuarios` com email corporativo definido (ex.: `bruno.melo@empresa.com`) e `hash_senha` Argon2id da senha inicial `0402`.
- Forcar reset de senha no primeiro login via flag `force_password_reset`.
- Registrar role `MASTER` com autorizacoes amplas: gerenciar tenants, usuarios, integracoes, faturamento.
- Documentar passo a passo de ativacao: Bruno acessa pagina de login, insere credenciais, define nova senha, configura tenants adicionais.

## Frontend `nfse-frontend` Ajustes
- Adicionar pagina `/login` usando componente `better-auth/react` com suporte a l10n pt-BR.
- Implementar seletor de tenant para usuarios multi tenant (dropdown carregando tenants vinculados).
- Garantir que cada requisicao API use token obtido do Better Auth e injete no header `Authorization: Bearer`.
- Centralizar estado de sessao em hook `useTenantSession`, expondo `tenantId`, `roles`, `permissions`.
- Implementar guardas de rota para impedir acesso sem tenant selecionado.
- Ajustar layout e menu para exibir informacoes do tenant atual (nome fantasia, CNPJ).

## Backend Autorizacao e Controle de Acesso
- Integrar Spring Security com filtro JWT (`JwtAuthenticationFilter`) validando token do Better Auth.
- Mapear claims `perfis` para `GrantedAuthority` e associar `id_empreendimento` ao `TenantContext`.
- Criar anotacoes `@TenantSecured(roles = {TenantRole.MASTER})` para controlar endpoints criticos.
- Implementar auditoria de acesso via `AuditTrailService`, registrando `tenant_id`, `usuario_id`, acao, IP, sucesso/erro.

## Performance e Escalabilidade
- Garantir indices por tenant nas tabelas mais utilizadas: `nfse`, `nfse_item`, `cliente`, `emissao_evento`.
- Habilitar connection pooling (Hikari) com parametros ajustados ao numero de tenants ativos.
- Avaliar caching distribuido por tenant (ex.: Redis namespaces `tenant:{id}`) para configs e templates NFSe.
- Monitorar queries longas via APM (Micrometer + Prometheus + Grafana) segmentando metadados por tenant.
- Planejar particoes futuras (sharding) com base em `tenant_id` quando volume exigir.

## Observabilidade e Logs
- Padronizar logs `extra={"tenant_id": "...", "usuario_id": "...", "run_id": ...}`.
- Em pt-BR para mensagens de negocio; nos campos extra, manter a chave `tenant_id` (ou `id_empreendimento`) de forma consistente em todo o backend.
- Implementar tracing distribuido (OpenTelemetry) capturando `tenant_id` como atributo padrao.
- Criar dashboards segregados por tenant mostrando volume de notas, erros, latencias.
- Definir alertas quando algum tenant apresentar taxas de erro acima do baseline.

## Estrategia de Testes
- Unit tests: garantir que repositories e services lancem erro ao acessar dados sem `TenantContext`.
- Integration tests: uso de banco em memoria com multiplos tenants simulados, validando isolamento.
- Contract tests: garantir que Better Auth entregue claims esperados, mockando responses.
- E2E tests: fluxo completo login -> selecao tenant -> emissao NFSe -> verificacao de logs.
- Testar concorrencia com JMeter/Gatling simulando multiplos tenants simultaneos e medindo latencia.

## Migracao de Dados
- Passo 1: backup completo e validacao de restore.
- Passo 2: script para identificar registros sem empresa associada e mapear para tenants.
- Passo 3: rodar migracoes que criam tabelas `tenant` e adicionam coluna `tenant_id`.
- Passo 4: atualizar serviços batch e jobs externos para enviar `tenant_id`.
- Passo 5: smoke tests focados no tenant legado antes de liberar novos tenants.

## Roadmap de Implementacao
- Fase 0: Diagnosticar tabelas e fluxo atual, definir matriz entidade x tenant_id.
- Fase 1: Criar fundacoes (tabelas tenant, migracoes, TenantContext, filtros).
- Fase 2: Ajustar autenticacao com Better Auth e integrar JWT.
- Fase 3: Adequar serviços core (emissao, consulta, integracoes Focus) ao novo tenant model.
- Fase 4: Adaptar frontend, entregar pagina de login e selecao de tenant.
- Fase 5: Observabilidade, auditoria, testes completos e cutover para multi tenant.
- Fase 6: Planejar features avançadas (billing por tenant, limites, customizacoes).

## Riscos e Mitigacoes
- Risco: vazamento de dados entre tenants por falha em filtros -> Mitigacao: testes automaticos e revisao manual de queries.
- Risco: aumento de latencia por indices adicionais -> Mitigacao: analise de planos de execucao e ajustes gradativos.
- Risco: dependencia do Better Auth em ambiente sem internet -> Mitigacao: hospedagem interna e estrategia fallback.
- Risco: usuario master com senha fraca -> Mitigacao: forcar reset imediato e ativar MFA no Better Auth.

## Governanca e Compliance
- Manter cadastro de tenants com status (ATIVO, SUSPENSO, ENCERRADO) para cumprimento de LGPD.
- Armazenar consentimentos e termos por tenant e usuario.
- Planejar expiracao e purge de dados inativos conforme politicas fiscais.
- Garantir criptografia em repouso e em transito para campos sensiveis (ex.: tokens, credenciais).

## Checklist para o Time Codex
- Validar migracoes em ambiente de homologacao com snapshot real.
- Configurar pipelines CI/CD para rodar testes multitenant e linters.
- Garantir documentação atualizada em `docs/` e diagramas arquivados.
- Preparar runbooks de suporte para provisionar novos tenants e resetar credenciais.
- Documentar procedimentos de rollback caso ocorra incidentes na transicao.

