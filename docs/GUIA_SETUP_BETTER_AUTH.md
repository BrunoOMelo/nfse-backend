# Guia Completo: Como Fazer o Better Auth Funcionar

Este guia explica passo a passo como configurar e fazer funcionar o sistema de autenticação Better Auth no projeto NFSe.

## 📋 Visão Geral

O sistema utiliza uma arquitetura onde:
- **Servidor OAuth2** (Keycloak ou similar): Emite tokens JWT
- **Backend Spring Boot**: Valida tokens e atua como bridge/proxy
- **Frontend Next.js**: Realiza login e gerencia sessão

## 🎯 Pré-requisitos

- Docker e Docker Compose instalados
- Java 21+ instalado
- Node.js 18+ instalado
- PostgreSQL rodando (via Docker Compose)

## 📦 Passo 1: Configurar o Servidor OAuth2 (Keycloak)

O sistema espera um servidor OAuth2 rodando em `http://localhost:3000`. Vamos configurar o Keycloak.

### 1.1. Adicionar Keycloak ao Docker Compose

Edite o arquivo `nfse/compose.yaml` e adicione:

```yaml
services:
  postgres:
    # ... configuração existente ...

  keycloak:
    image: quay.io/keycloak/keycloak:latest
    container_name: nfse-keycloak
    environment:
      KEYCLOAK_ADMIN: admin
      KEYCLOAK_ADMIN_PASSWORD: admin
      KC_DB: postgres
      KC_DB_URL: jdbc:postgresql://keycloak-db:5432/keycloak
      KC_DB_USERNAME: keycloak
      KC_DB_PASSWORD: keycloak
      KC_HTTP_PORT: 3000
    ports:
      - "3000:3000"
    command: start-dev
    depends_on:
      keycloak-db:
        condition: service_healthy
    healthcheck:
      test: ["CMD-SHELL", "curl -f http://localhost:3000/health/ready || exit 1"]
      interval: 10s
      timeout: 5s
      retries: 5

  keycloak-db:
    image: postgres:15
    container_name: nfse-keycloak-db
    environment:
      POSTGRES_DB: keycloak
      POSTGRES_USER: keycloak
      POSTGRES_PASSWORD: keycloak
    volumes:
      - keycloak-db-data:/var/lib/postgresql/data
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U keycloak"]
      interval: 5s
      timeout: 5s
      retries: 5

volumes:
  keycloak-db-data:
```

### 1.2. Subir o Keycloak

```bash
cd nfse
docker-compose up -d keycloak keycloak-db
```

Aguarde alguns minutos até o Keycloak estar pronto. Acesse: `http://localhost:3000`

### 1.3. Configurar o Realm

1. **Acesse o Console Admin do Keycloak:**
   - URL: `http://localhost:3000`
   - Usuário: `admin`
   - Senha: `admin`

2. **Criar um novo Realm:**
   - Clique no dropdown no canto superior esquerdo (Master)
   - Selecione "Create Realm"
   - Nome: `nfse`
   - Clique em "Create"

3. **Criar um Client:**
   - No menu lateral, vá em "Clients"
   - Clique em "Create client"
   - **Client ID**: `nfse-backend`
   - **Client protocol**: `openid-connect`
   - Clique em "Next"
   
   - **Access Type**: `confidential`
   - **Standard Flow Enabled**: ON
   - **Direct Access Grants Enabled**: ON
   - **Valid Redirect URIs**: 
     - `http://localhost:3001/login*`
     - `http://localhost:3000/realms/nfse/protocol/openid-connect/auth`
   - **Web Origins**: `*` (apenas para desenvolvimento)
   - Clique em "Save"

4. **Obter o Client Secret:**
   - Na aba "Credentials" do client criado
   - Copie o valor de "Secret" (você precisará disso para configurar o backend)

5. **Configurar User Attributes (Claims do JWT):**
   - No menu lateral, vá em "Realm Settings" > "User Profile"
   - Ou configure via "Client Scopes" > "roles" para incluir roles
   - No menu "Clients" > "nfse-backend" > "Mappers"
   - Clique em "Create" para adicionar mappers:
     - **Mapper Type**: `User Attribute`
     - **Name**: `id_empreendimento`
     - **User Attribute**: `id_empreendimento`
     - **Token Claim Name**: `id_empreendimento`
     - **Claim JSON Type**: `String`
     - Repita para: `empreendimentos`, `perfis`, `session_id`

6. **Criar um Usuário de Teste:**
   - No menu lateral, vá em "Users"
   - Clique em "Create new user"
   - **Username**: `bruno.melo` (ou seu usuário)
   - **Email**: `bruno.melo@empresa.com`
   - **Email Verified**: ON
   - Clique em "Save"
   
   - Na aba "Credentials", defina uma senha
   - **Temporary**: OFF (para não forçar troca)
   - Clique em "Set Password"

7. **Adicionar Attributes ao Usuário:**
   - Na aba "Attributes" do usuário
   - Adicione:
     - **Key**: `id_empreendimento`, **Value**: `00000000-0000-0000-0000-000000000001`
     - **Key**: `perfis`, **Value**: `["MASTER"]` (array JSON)
     - **Key**: `session_id`, **Value**: `sess-123` (será gerado automaticamente em produção)

## 🔧 Passo 2: Configurar o Backend

### 2.1. Configurar Variáveis de Ambiente

Crie um arquivo `.env` na raiz do projeto ou configure as variáveis de ambiente:

**Para desenvolvimento local (`application-local.yml` já está configurado):**

As variáveis abaixo já têm valores padrão, mas você pode sobrescrever:

```bash
# Backend - Variáveis Better Auth
BETTER_AUTH_ISSUER=http://localhost:3000/realms/nfse
BETTER_AUTH_JWKS=http://localhost:3000/realms/nfse/protocol/openid-connect/certs
BETTER_AUTH_AUDIENCE=nfse-backend
BETTER_AUTH_AUTHORIZATION_URI=http://localhost:3000/realms/nfse/protocol/openid-connect/auth
BETTER_AUTH_TOKEN_URI=http://localhost:3000/realms/nfse/protocol/openid-connect/token
BETTER_AUTH_INTROSPECTION_URI=http://localhost:3000/realms/nfse/protocol/openid-connect/token/introspect
BETTER_AUTH_CLIENT_ID=nfse-backend
BETTER_AUTH_CLIENT_SECRET=<cole-o-secret-do-keycloak-aqui>
```

**Como obter o Client Secret:**
1. Acesse o Keycloak: `http://localhost:3000`
2. Vá em "Clients" > "nfse-backend" > "Credentials"
3. Copie o valor de "Secret"

### 2.2. Iniciar o Backend

```bash
cd nfse
./gradlew bootRun
```

O backend deve iniciar na porta `8080`. Verifique os logs para garantir que não há erros de conexão com o Keycloak.

### 2.3. Testar o Backend

Teste se o backend está configurado corretamente:

```bash
# Testar endpoint de login
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"redirectUri": "http://localhost:3001/login"}'
```

Você deve receber uma resposta com `authorizationUrl` e `state`.

## 🎨 Passo 3: Configurar o Frontend

### 3.1. Verificar Configuração da API

Verifique se o arquivo `nfse-frontend/src/lib/api.ts` está correto:

```typescript
export const API_BASE_URL = 'http://localhost:8080'
```

### 3.2. Iniciar o Frontend

```bash
cd nfse-frontend
npm install  # se ainda não instalou
npm run dev
```

O frontend deve iniciar na porta `3001` (ou outra se 3001 estiver ocupada).

### 3.3. Testar o Login

1. Acesse: `http://localhost:3001/login`
2. Clique em "Entrar com Better Auth"
3. Você deve ser redirecionado para o Keycloak
4. Faça login com as credenciais do usuário criado
5. Você deve ser redirecionado de volta para o frontend

## ✅ Passo 4: Verificar se Está Funcionando

### 4.1. Fluxo de Login Completo

1. **Frontend**: Usuário acessa `/login`
2. **Frontend**: Chama `/auth/login` no backend
3. **Backend**: Retorna URL de autorização do Keycloak
4. **Frontend**: Redireciona para Keycloak
5. **Usuário**: Faz login no Keycloak
6. **Keycloak**: Redireciona de volta com `code` e `state`
7. **Frontend**: Chama `/auth/callback` no backend
8. **Backend**: Troca o `code` por token no Keycloak
9. **Backend**: Retorna token para o frontend
10. **Frontend**: Armazena token e redireciona para dashboard

### 4.2. Verificar Logs

**Backend:**
```bash
# Você deve ver logs como:
INFO - Login concluído | tenant_id=... | usuario_id=... | session_id=...
```

**Frontend:**
- Abra o DevTools (F12)
- Vá na aba "Network"
- Verifique se as requisições para `/auth/*` retornam 200
- Vá na aba "Application" > "Local Storage"
- Verifique se há um token armazenado

## 🔍 Troubleshooting

### Problema: "Connection refused" ao acessar Keycloak

**Solução:**
- Verifique se o Keycloak está rodando: `docker ps`
- Verifique os logs: `docker logs nfse-keycloak`
- Aguarde alguns minutos (Keycloak demora para iniciar)

### Problema: "Invalid client credentials"

**Solução:**
- Verifique se o `BETTER_AUTH_CLIENT_SECRET` está correto
- Verifique se o Client ID no Keycloak é `nfse-backend`
- Verifique se o Client está configurado como "confidential"

### Problema: "Token de autenticação inválido ou expirado"

**Solução:**
- Verifique se o JWT contém os claims obrigatórios:
  - `id_empreendimento` ou `empreendimentos`
  - `perfis`
  - `session_id`
- Verifique se o `BETTER_AUTH_ISSUER` está correto
- Verifique se o `BETTER_AUTH_JWKS` está acessível

### Problema: "Redirect URI mismatch"

**Solução:**
- No Keycloak, vá em "Clients" > "nfse-backend" > "Settings"
- Adicione todas as URLs de redirect necessárias em "Valid Redirect URIs"
- Para desenvolvimento, você pode usar: `http://localhost:3001/*`

### Problema: Frontend não se comunica com Backend

**Solução:**
- Verifique se o backend está rodando na porta 8080
- Verifique se `API_BASE_URL` no frontend está correto
- Verifique o CORS no backend (se necessário, adicione configuração)

## 📝 Checklist Final

- [ ] Keycloak rodando e acessível em `http://localhost:3000`
- [ ] Realm `nfse` criado no Keycloak
- [ ] Client `nfse-backend` configurado no Keycloak
- [ ] Client Secret copiado e configurado no backend
- [ ] Usuário de teste criado no Keycloak
- [ ] Attributes do usuário configurados (id_empreendimento, perfis)
- [ ] Variáveis de ambiente do backend configuradas
- [ ] Backend iniciado sem erros na porta 8080
- [ ] Frontend iniciado sem erros na porta 3001
- [ ] Fluxo de login completo funcionando
- [ ] Token sendo armazenado no frontend
- [ ] Requisições autenticadas funcionando

## 🚀 Próximos Passos

Após o setup básico funcionar:

1. **Configurar Mappers do Keycloak** para incluir claims customizados automaticamente
2. **Configurar Refresh Token** para renovação automática de sessão
3. **Adicionar MFA** (Multi-Factor Authentication) no Keycloak
4. **Configurar Logout** no frontend
5. **Implementar seleção de tenant** quando usuário tiver múltiplos empreendimentos

## 📚 Referências

- [Documentação do Keycloak](https://www.keycloak.org/documentation)
- [Spring Security OAuth2](https://docs.spring.io/spring-security/reference/servlet/oauth2/index.html)
- [SPEC-2025-001: Login unificado com Better Auth](./specs/in-progress/SPEC-2025-001.yaml)

---

**Nota:** Este guia assume uso do Keycloak, mas o sistema é compatível com qualquer servidor OAuth2/OpenID Connect que siga o padrão (ex: Auth0, Okta, etc.). Ajuste as URLs e configurações conforme necessário.





![1762119237700](image/GUIA_SETUP_BETTER_AUTH/1762119237700.png)![1762119251943](image/GUIA_SETUP_BETTER_AUTH/1762119251943.png)