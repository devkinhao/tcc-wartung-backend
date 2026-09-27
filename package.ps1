<#
.SYNOPSIS
    Empacota o Wartung (frontend + backend) em um unico JAR executavel.

.DESCRIPTION
    1. Roda "npm run build" no repo do frontend (gera dist/ com VITE_API_URL=/api,
       via .env.production).
    2. Limpa src/main/resources/static neste repo e copia o conteudo de dist/ para la.
    3. Roda "mvnw clean package" para gerar o JAR final, ja com o frontend embutido.

    O resultado fica em target/Wartung-<versao>.jar, pronto para ser copiado para a
    pasta do servico do WinSW na maquina de destino.

.PARAMETER FrontendPath
    Caminho do repo tcc-wartung-frontend. Por padrao, assume o layout atual:
    pasta irma de tcc-wartung-backend.

.PARAMETER SkipTests
    Pula os testes do backend durante o build (padrao: $true, para builds rapidos
    de empacotamento local; rode os testes separadamente antes de liberar uma versao).

.EXAMPLE
    .\package.ps1

.EXAMPLE
    .\package.ps1 -FrontendPath "D:\projetos\tcc-wartung-frontend" -SkipTests:$false
#>

param(
    [string]$FrontendPath = (Join-Path (Split-Path $PSScriptRoot -Parent) "tcc-wartung-frontend"),
    [bool]$SkipTests = $true
)

$ErrorActionPreference = "Stop"

$BackendPath = $PSScriptRoot
$StaticPath = Join-Path $BackendPath "src\main\resources\static"

function Write-Step($message) {
    Write-Host ""
    Write-Host "==> $message" -ForegroundColor Cyan
}

# --- 1. Validacoes iniciais -------------------------------------------------

if (-not (Test-Path $FrontendPath)) {
    throw "Repo do frontend nao encontrado em '$FrontendPath'. Use -FrontendPath para indicar o caminho correto."
}

$envProduction = Join-Path $FrontendPath ".env.production"
if (-not (Test-Path $envProduction)) {
    throw "'$envProduction' nao existe. Ele precisa conter VITE_API_URL=/api para o build de producao funcionar servido pelo backend."
}

# --- 2. Build do frontend ----------------------------------------------------

Write-Step "Instalando dependencias e buildando o frontend em '$FrontendPath'"
Push-Location $FrontendPath
try {
    if (-not (Test-Path "node_modules")) {
        npm install
        if ($LASTEXITCODE -ne 0) { throw "npm install falhou." }
    }

    npm run build
    if ($LASTEXITCODE -ne 0) { throw "npm run build falhou." }
}
finally {
    Pop-Location
}

$distPath = Join-Path $FrontendPath "dist"
if (-not (Test-Path (Join-Path $distPath "index.html"))) {
    throw "Build do frontend nao gerou '$distPath\index.html'. Abortando."
}

# --- 3. Copia do build para o backend ---------------------------------------

Write-Step "Copiando o build do frontend para '$StaticPath'"

Get-ChildItem -Path $StaticPath -Force |
    Where-Object { $_.Name -ne ".gitkeep" } |
    Remove-Item -Recurse -Force

Copy-Item -Path (Join-Path $distPath "*") -Destination $StaticPath -Recurse -Force

# --- 4. Build do backend -----------------------------------------------------

Write-Step "Buildando o backend (mvnw clean package)"
Push-Location $BackendPath
try {
    $mvnArgs = @("clean", "package")
    if ($SkipTests) {
        $mvnArgs += "-DskipTests"
    }

    & "$BackendPath\mvnw.cmd" @mvnArgs
    if ($LASTEXITCODE -ne 0) { throw "mvnw clean package falhou." }
}
finally {
    Pop-Location
}

# --- 5. Resultado -------------------------------------------------------------

$jar = Get-ChildItem -Path (Join-Path $BackendPath "target") -Filter "Wartung-*.jar" |
    Where-Object { $_.Name -notlike "*sources*" } |
    Select-Object -First 1

if (-not $jar) {
    throw "JAR final nao encontrado em target/. Verifique a saida do Maven acima."
}

Write-Step "Build concluido"
Write-Host "JAR gerado: $($jar.FullName)" -ForegroundColor Green
Write-Host ""
Write-Host "Proximos passos na maquina de destino:" -ForegroundColor Yellow
Write-Host "  1. Copiar '$($jar.Name)' para a pasta do servico (ex.: C:\Wartung\wartung.jar)."
Write-Host "  2. Parar o servico no WinSW, substituir o JAR, iniciar de novo."
Write-Host "  3. Confirmar variaveis de ambiente (DB_*, JWT_SECRET, MAIL_*) no wartung-service.xml."
