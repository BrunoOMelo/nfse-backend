# 🚀 Guia Rápido - Spec-Kit

Este guia mostra como usar o Spec-Kit no seu projeto.

## ✅ Configuração Inicial (já feita!)

O Spec-Kit já está instalado e configurado. Você pode começar a usar imediatamente!

## 📝 Comandos Principais

### Validar Especificações
Valida todos os arquivos de spec em `docs/specs/`:
```bash
npm run spec:validate
```

### Listar Especificações
Lista todas as especificações organizadas por status:
```bash
npm run spec:list
```

### Verificar Instalação
Verifica se todas as ferramentas necessárias estão instaladas:
```bash
npm run spec:check
```

## 🔧 Configuração do Ambiente

### Adicionar `specify` ao PATH (temporário)
Se precisar usar o comando `specify` diretamente, adicione ao PATH:
```powershell
$env:Path = "C:\Users\BRUNO_MELO\.local\bin;$env:Path"
```

### Adicionar ao PATH Permanentemente
1. Abra "Variáveis de Ambiente" no Windows
2. Edite a variável `Path` do usuário
3. Adicione: `C:\Users\BRUNO_MELO\.local\bin`
4. Reinicie o terminal

Ou execute (como Administrador):
```powershell
[Environment]::SetEnvironmentVariable("Path", $env:Path + ";C:\Users\BRUNO_MELO\.local\bin", [EnvironmentVariableTarget]::User)
```

## 📂 Estrutura de Especificações

```
docs/specs/
├── templates/       # Modelos para criar novas specs
├── in-progress/     # Especificações em elaboração
├── backlog/         # Specs aprovadas aguardando desenvolvimento
└── archive/         # Specs finalizadas
```

## 🎯 Fluxo de Trabalho

### 1. Criar uma Nova Especificação
```bash
# Copie um template
cp docs/specs/templates/spec-first.yaml docs/specs/in-progress/minha-especificacao.yaml

# Edite o arquivo
# Valide
npm run spec:validate
```

### 2. Validar Antes de Commitar
Sempre valide antes de fazer commit ou abrir PR:
```bash
npm run spec:validate
```

### 3. Listar Especificações
Para ver o status de todas as specs:
```bash
npm run spec:list
```

## 🔍 Validação Automática

O script `validate-specs.js` verifica:
- ✅ Sintaxe YAML válida
- ✅ Presença de `metadata.id`
- ✅ `metadata.id` corresponde ao nome do arquivo
- ✅ Estrutura básica do spec

## 📚 Documentação Adicional

- [Spec-Driven Development Guide](./docs/sdd/README.md)
- [Catálogo de Especificações](./docs/specs/README.md)
- [Scripts de Apoio](./scripts/README.md)

## ❓ Problemas Comuns

### Erro: "specify não é reconhecido"
**Solução**: Adicione o PATH temporariamente:
```powershell
$env:Path = "C:\Users\BRUNO_MELO\.local\bin;$env:Path"
```

### Erro ao validar specs
**Solução**: Verifique se o `js-yaml` está instalado:
```bash
npm install
```

### Scripts não funcionam
**Solução**: Certifique-se de estar no diretório do projeto:
```bash
cd c:\xampp\htdocs\nfse-backend
```

## 🎉 Pronto para Usar!

Tudo está configurado. Você pode começar a criar e validar especificações agora mesmo!







