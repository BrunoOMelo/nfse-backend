# Script de configuração do Spec-Kit no Windows
# Este script configura o ambiente para usar o specify-cli

Write-Host "🔧 Configurando Spec-Kit..." -ForegroundColor Cyan

$uvPath = "$env:USERPROFILE\.local\bin"

if (-not (Test-Path $uvPath)) {
    Write-Host "⚠️  uv não encontrado. Instalando..." -ForegroundColor Yellow
    powershell -ExecutionPolicy Bypass -c "irm https://astral.sh/uv/install.ps1 | iex"
}

if (-not (Get-Command specify -ErrorAction SilentlyContinue)) {
    Write-Host "📦 Instalando specify-cli..." -ForegroundColor Yellow
    $env:Path = "$uvPath;$env:Path"
    uv tool install specify-cli --from git+https://github.com/github/spec-kit.git
}

Write-Host "✅ Spec-Kit configurado!" -ForegroundColor Green
Write-Host ""
Write-Host "Para usar o specify, adicione ao PATH:" -ForegroundColor Yellow
Write-Host "  `$env:Path = `"$uvPath;`$env:Path`"" -ForegroundColor Gray
Write-Host ""
Write-Host "Ou reinicie o terminal para carregar automaticamente." -ForegroundColor Yellow
Write-Host ""
Write-Host "Comandos disponíveis:" -ForegroundColor Cyan
Write-Host "  npm run spec:check    - Verifica se as ferramentas estão instaladas" -ForegroundColor White
Write-Host "  npm run spec:validate - Valida todos os arquivos de spec" -ForegroundColor White
Write-Host "  npm run spec:list     - Lista todas as especificações" -ForegroundColor White







