# Quick Start: Better Auth em 5 Minutos

Guia rápido para fazer o Better Auth funcionar rapidamente.

## ⚡ Passos Rápidos

### 1. Subir o Keycloak (OAuth2 Server)

```bash
cd nfse
docker-compose -f compose-keycloak.yaml up -d
```

Aguarde ~2 minutos até o Keycloak iniciar. Acesse: http://localhost:3000 (admin/admin)

### 2. Configurar Keycloak (via Console Web)

1. **Criar Realm:**
   - Acesse http://localhost:3000
   - Login: `admin` / `admin`
   - Crie realm "nfse"

2. **Criar Client:**
   - Clients → Create client
   - Client ID: `nfse-backend`
   - Access Type: `confidential`
   - Valid Redirect URIs: `http://localhost:3001/*`
   - Save → Copie o "Secret" da aba "Credentials"

3. **Criar Usuário:**
   - Users → Create new user
   - Username: `test`
   - Credentials → Set password: `test123`

### 3. Configurar Backend

Crie arquivo `.env` na raiz ou exporte as variáveis:

```bash
export BETTER_AUTH_CLIENT_SECRET=<cole-o-secret-copiado-do-keycloak>
```

**Importante:** Substitua `<cole-o-secret-copiado-do-keycloak>` pelo secret real!

### 4. Iniciar Backend

```bash
cd nfse
./gradlew bootRun
```

Backend estará em: http://localhost:8080

### 5. Iniciar Frontend

```bash
cd ../nfse-frontend
npm run dev
```

Frontend estará em: http://localhost:3001

### 6. Testar Login

1. Acesse: http://localhost:3001/login
2. Clique em "Entrar com Better Auth"
3. Faça login no Keycloak: `test` / `test123`
4. Você será redirecionado de volta

## ✅ Está Funcionando?

- [ ] Keycloak acessível em http://localhost:3000
- [ ] Backend iniciado sem erros
- [ ] Frontend iniciado sem erros  
- [ ] Login redireciona para Keycloak
- [ ] Após login, retorna ao frontend

## ❌ Problemas Comuns

**"Connection refused" ao Keycloak:**
```bash
docker ps  # Verifique se keycloak está rodando
docker logs nfse-keycloak  # Verifique erros
```

**"Invalid client credentials":**
- Verifique se `BETTER_AUTH_CLIENT_SECRET` está correto
- Verifique se copiou o secret da aba "Credentials" do client

**"Redirect URI mismatch":**
- No Keycloak: Clients → nfse-backend → Valid Redirect URIs
- Adicione: `http://localhost:3001/*`

## 📚 Documentação Completa

Para configuração detalhada, veja: [GUIA_SETUP_BETTER_AUTH.md](./GUIA_SETUP_BETTER_AUTH.md)





