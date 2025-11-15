# Scripts de Apoio ao Spec-Driven Development

Este diretório contém scripts utilitários para facilitar o trabalho com especificações.

## Scripts Disponíveis

### Node.js Scripts

- **validate-specs.js**: Valida todos os arquivos YAML de especificação
  - Verifica sintaxe YAML
  - Valida presença de `metadata.id`
  - Confirma que `metadata.id` corresponde ao nome do arquivo
  - Verifica estrutura básica do spec

- **list-specs.js**: Lista todas as especificações organizadas por status
  - Mostra specs em progresso
  - Mostra specs no backlog
  - Mostra specs arquivadas

### PowerShell Scripts

- **setup-spec-kit.ps1**: Configura o ambiente Spec-Kit no Windows
  - Instala o `uv` se necessário
  - Instala o `specify-cli`
  - Fornece instruções de uso

## Como Usar

### Validar Especificações

```bash
npm run spec:validate
```

### Listar Especificações

```bash
npm run spec:list
```

### Configurar Ambiente (Windows)

```powershell
.\scripts\setup-spec-kit.ps1
```

## Notas

- O `validate-specs.js` requer o pacote `js-yaml` (incluído como devDependency)
- Os scripts são compatíveis com Windows, Linux e macOS
- Certifique-se de que o `specify` está no PATH antes de usar comandos diretamente







