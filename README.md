# 🚛 Sistema de Gestão de Documentos Fiscais - NFSe e CT-e
> **Importante:** este repositório armazena apenas o **backend** (nfse-backend/). O frontend Next.js vive no diretório irmão ../nfse-frontend/. Sempre valide em qual pasta está antes de rodar comandos ou editar arquivos.



## 📋 Visão Geral

Sistema Spring Boot para processamento e gestão de documentos fiscais brasileiros, com foco especial em **Nota Fiscal de Serviço Eletrônica (NFSe)** e **Conhecimento de Transporte Eletrônico (CT-e)** com ambicao de se tornar um ERP logistico.

## 🎯 Funcionalidades Principais

### ✅ **NFSe (Nota Fiscal de Serviço Eletrônica)**
- Upload e parsing de XML de NFSe
- Mapeamento para entidades JPA normalizadas
- Persistência em banco PostgreSQL
- API REST para consultas

### ✅ **CT-e (Conhecimento de Transporte Eletrônico)**
- Upload e parsing de XML de CT-e
- **Estrutura modular** com 12 grupos funcionais
- Mapeamento completo de todas as tags XML
- Persistência robusta com tratamento de conflitos
- API REST para upload e consultas

## 🏗️ Arquitetura

### **Backend (Spring Boot)**
- **Java 21** + **Spring Boot 3.x**
- **JPA/Hibernate** para ORM
- **PostgreSQL** como banco de dados
- **Liquibase** para migrações
- **Docker Compose** para ambiente de desenvolvimento

### **Banco de Dados**
- **PostgreSQL 15** com extensões UUID
- **Estrutura normalizada** com relacionamentos otimizados
- **Índices** para performance
- **Constraints** de integridade

## 🚀 Quick Start
## Configuracao de Ambiente

### Better Auth
- Defina as variaveis de ambiente abaixo em cada ambiente:
  - `BETTER_AUTH_ISSUER` - URI do emissor do token
  - `BETTER_AUTH_JWKS` - URI do conjunto de chaves JWK
  - `BETTER_AUTH_AUDIENCE` - Audience esperado no token
  - `BETTER_AUTH_AUTHORIZATION_URI` - URI do endpoint de autorização OAuth2
  - `BETTER_AUTH_TOKEN_URI` - URI do endpoint de token OAuth2
  - `BETTER_AUTH_INTROSPECTION_URI` - URI do endpoint de introspecção de token
  - `BETTER_AUTH_CLIENT_ID` - ID do cliente OAuth2
  - `BETTER_AUTH_CLIENT_SECRET` - Secret do cliente OAuth2
- No desenvolvimento local, o arquivo `application-local.yml` aponta por padrao para `http://localhost:3000/realms/nfse`.
- O JWT emitido deve incluir os claims `id_empreendimento`, `empreendimentos` (lista quando houver multiplos) e `perfis`.

### FocusNFe
- Os campos de autenticacao agora residem no JSON `configuracoes_fiscais` da tabela `empreendimentos` (chave `focus_nfe`).
- Estrutura sugerida:
  ```json
  {
    "focus_nfe": {
      "authentication": "Bearer <token-opcional>",
      "token": "<token-basico>",
      "webhookAuthorization": "<segredo-do-webhook>"
    }
  }
  ```
- O arquivo `application-*.yml` mantem apenas `base-url` e `timeout-ms` globais.


### **Pré-requisitos**
- Java 21+
- Docker e Docker Compose
- Gradle 7+

### **Execução**
```bash
# 1. Subir o banco de dados
docker-compose up -d

# 2. Executar a aplicação
cd nfse
./gradlew bootRun

# 3. Acessar a API
# Base URL: http://localhost:8080
```

## 📊 Endpoints da API

### **CT-e**
```http
POST /api/documentos-fiscais/cte/upload
Content-Type: multipart/form-data

# Upload de arquivo XML de CT-e
```

### **NFSe**
```http
POST /api/documentos-fiscais/nfse/upload
Content-Type: multipart/form-data

# Upload de arquivo XML de NFSe
```

## 🗂️ Estrutura do Projeto

```
nfse-backend/
├── nfse/                          # Aplicação Spring Boot
│   ├── src/main/java/com/br/nfse/
│   │   ├── application/           # Camada de aplicação
│   │   │   ├── controller/        # Controllers REST
│   │   │   ├── dto/              # Data Transfer Objects
│   │   │   ├── mapper/           # Mappers XML → Entity
│   │   │   └── service/          # Serviços de negócio
│   │   ├── domain/               # Camada de domínio
│   │   │   ├── entity/           # Entidades JPA
│   │   │   └── repository/       # Repositórios JPA
│   │   └── shared/               # Código compartilhado
│   │       └── exception/        # Exceções customizadas
│   └── src/main/resources/
│       ├── db/                   # Scripts Liquibase
│       └── application.properties
└── docker-compose.yml            # Configuração Docker
```

## 🔧 Tecnologias Utilizadas

- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **Hibernate 6.x**
- **PostgreSQL 15**
- **Liquibase 4.x**
- **Docker & Docker Compose**
- **Gradle 8.x**

## 📈 Status do Projeto

### ✅ **Implementado**
- [x] Estrutura base do projeto
- [x] Configuração do banco PostgreSQL
- [x] Migrações Liquibase
- [x] Entidades JPA para NFSe e CT-e
- [x] Parsing XML robusto
- [x] API REST funcional
- [x] Tratamento de erros
- [x] Estrutura modular do CT-e

### 🚧 **Em Desenvolvimento**
- [ ] Interface web (Frontend)
- [ ] Relatórios e dashboards
- [ ] Integração com SEFAZ
- [ ] Validações adicionais
- [ ] Sistema de login com batterAuth

## 📚 Documentação Detalhada

- [📖 Estrutura do CT-e - Grupos Funcionais](./docs/cte-grupos-funcionais.md)
- [🗄️ Modelo de Dados](./docs/modelo-dados.md)
- [🔌 API Reference](./docs/api-reference.md)
- [🧭 Spec-Driven Development](./docs/sdd/README.md)

## 🧭 Spec-Driven Development

Este repositório opera com Spec-Driven Development (SDD) nos níveis spec-first e spec-anchored.
Especificações vivem em `docs/specs/` e seguem o fluxo descrito em `docs/sdd/README.md`.
Tasks derivadas das specs ficam em `docs/tasks/` e representam o detalhamento operacional (cards/PRs).

### Scripts úteis
- `npm run spec:lint` — valida todas as especificações usando o spec-kit.
- `npm run spec:new` — inicia um novo spec a partir dos templates oficiais.

> Instale o spec-kit localmente antes de executar os scripts (`npm install --save-dev @githubnext/spec-kit`
> ou conforme documentação oficial).

## 🤝 Contribuição

1. Fork o projeto
2. Crie uma branch para sua feature
3. Commit suas mudanças
4. Push para a branch
5. Abra um Pull Request

## 📄 Licença

Este projeto está sob a licença MIT. Veja o arquivo [LICENSE](LICENSE) para mais detalhes.

---

