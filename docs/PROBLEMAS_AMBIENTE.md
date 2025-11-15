# Problemas de Ambiente Identificados

Este documento descreve os problemas identificados e suas soluções.

## 1. Problema: WSL 1 não suportado

### Descrição
O erro "WSL 1 is not supported" ocorre quando o ambiente WSL exposto está usando a versão 1 do Windows Subsystem for Linux, que não é compatível com algumas ferramentas modernas como Gradle e Node.js.

### Causa
- Gradle e Node.js requerem funcionalidades disponíveis apenas no WSL 2
- O ambiente WSL exposto está configurado com WSL 1

### Solução

#### Opção 1: Atualizar para WSL 2 (Recomendado)
```powershell
# Verificar versão atual do WSL
wsl --list --verbose

# Atualizar para WSL 2
wsl --set-version <distribuicao> 2

# Ou atualizar o WSL padrão
wsl --set-default-version 2
```

#### Opção 2: Executar comandos diretamente no PowerShell
Se não for possível atualizar o WSL, execute os comandos diretamente no PowerShell do Windows:

**Backend (Java/Gradle):**
```powershell
cd nfse
.\gradlew.bat test
```

**Frontend (Node.js):**
```powershell
cd ..\nfse-frontend
npm run lint
```

### Nota
O erro "WSL 1 is not supported" não impede o funcionamento da aplicação, apenas indica que os testes e lint não podem ser executados automaticamente no ambiente WSL atual.

---

## 2. Problema: Variáveis de ambiente do Better Auth ausentes

### Descrição
O `BetterAuthProperties` requer 7 propriedades obrigatórias, mas apenas 3 estavam configuradas nos arquivos de propriedades.

### Variáveis faltantes
As seguintes propriedades estavam ausentes:
- `better-auth.authorization-uri`
- `better-auth.token-uri`
- `better-auth.introspection-uri`
- `better-auth.client-id`
- `better-auth.client-secret`

### Causa
As propriedades foram adicionadas ao código (`BetterAuthProperties.java`) mas não foram adicionadas aos arquivos de configuração.

### Solução Aplicada
As propriedades foram adicionadas aos seguintes arquivos:

1. **application-local.yml** - Com valores padrão para desenvolvimento local
2. **application-prod.yml** - Sem valores padrão (deve ser configurado via variáveis de ambiente)
3. **application.properties** - Com valores padrão para desenvolvimento local

### Variáveis de ambiente necessárias

Para cada ambiente, configure as seguintes variáveis:

| Variável | Descrição | Exemplo (Local) |
|----------|-----------|-----------------|
| `BETTER_AUTH_ISSUER` | URI do emissor do token | `http://localhost:3000/realms/nfse` |
| `BETTER_AUTH_JWKS` | URI do conjunto de chaves JWK | `http://localhost:3000/realms/nfse/protocol/openid-connect/certs` |
| `BETTER_AUTH_AUDIENCE` | Audience esperado no token | `nfse-backend` |
| `BETTER_AUTH_AUTHORIZATION_URI` | URI do endpoint de autorização OAuth2 | `http://localhost:3000/realms/nfse/protocol/openid-connect/auth` |
| `BETTER_AUTH_TOKEN_URI` | URI do endpoint de token OAuth2 | `http://localhost:3000/realms/nfse/protocol/openid-connect/token` |
| `BETTER_AUTH_INTROSPECTION_URI` | URI do endpoint de introspecção | `http://localhost:3000/realms/nfse/protocol/openid-connect/token/introspect` |
| `BETTER_AUTH_CLIENT_ID` | ID do cliente OAuth2 | `nfse-backend` |
| `BETTER_AUTH_CLIENT_SECRET` | Secret do cliente OAuth2 | Configurar no ambiente |

### Valores padrão configurados

**Desenvolvimento local (application-local.yml):**
- Todas as URIs apontam para `http://localhost:3000/realms/nfse`
- `client-id` padrão: `nfse-backend`
- `client-secret` padrão: `secret` (alterar em produção!)

**Produção (application-prod.yml):**
- Todas as propriedades devem ser configuradas via variáveis de ambiente
- Nenhum valor padrão está configurado (exceto para `client-id`)

### Como configurar em produção

1. Defina as variáveis de ambiente no servidor/provedor de hospedagem
2. Ou crie um arquivo `.env` (se suportado) com as variáveis necessárias
3. **Importante:** Nunca commitar o `client-secret` em repositórios públicos

---

## Checklist de Resolução

- [x] Variáveis de ambiente adicionadas ao `application-local.yml`
- [x] Variáveis de ambiente adicionadas ao `application-prod.yml`
- [x] Variáveis de ambiente adicionadas ao `application.properties`
- [x] README.md atualizado com documentação das variáveis
- [ ] WSL atualizado para versão 2 (ação manual necessária)
- [ ] Variáveis de ambiente configuradas no ambiente de produção (ação manual necessária)

---

## Próximos Passos

1. **Imediato:**
   - Configurar variáveis de ambiente no ambiente de desenvolvimento local (se diferentes dos padrões)
   - Atualizar WSL para versão 2 ou usar comandos diretos no PowerShell

2. **Antes de fazer deploy:**
   - Configurar todas as variáveis `BETTER_AUTH_*` no ambiente de produção
   - Verificar se o `client-secret` está seguro e não está commitado
   - Testar a autenticação em ambiente de staging antes de produção

3. **Documentação:**
   - Atualizar guias de setup conforme necessário
   - Documentar processo de configuração de variáveis por ambiente





