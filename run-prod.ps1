# Arranca contra PostgreSQL remota (perfil prod).
# Opción A: define env vars en la terminal
# Opción B: crea run-prod.local.ps1 (gitignored) con tus secretos y este script lo carga

$ErrorActionPreference = "Stop"

$localSecrets = Join-Path $PSScriptRoot "run-prod.local.ps1"
if (Test-Path $localSecrets) {
    . $localSecrets
}

$env:SPRING_PROFILES_ACTIVE = "prod"
if (-not $env:JPA_DDL_AUTO) { $env:JPA_DDL_AUTO = "update" }

if (-not $env:DB_URL -or -not $env:DB_USER -or -not $env:DB_PASSWORD) {
    Write-Host @"
Faltan DB_URL / DB_USER / DB_PASSWORD.

Crea run-prod.local.ps1 (no se sube al repo) con:

  `$env:DB_URL = "jdbc:postgresql://HOST:5432/DB?sslmode=require"
  `$env:DB_USER = "usuario"
  `$env:DB_PASSWORD = "password"

O exporta esas variables en esta terminal y vuelve a ejecutar .\run-prod.ps1
"@ -ForegroundColor Yellow
    exit 1
}

Write-Host "Arrancando con perfil prod..." -ForegroundColor Cyan
Write-Host "DB_URL=$env:DB_URL"
Write-Host "DB_USER=$env:DB_USER"

if (Test-Path ".\mvnw.cmd") {
    .\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=prod"
} elseif (Get-Command mvn -ErrorAction SilentlyContinue) {
    mvn spring-boot:run "-Dspring-boot.run.profiles=prod"
} else {
    Write-Host "No se encontro mvnw ni mvn en PATH." -ForegroundColor Red
    exit 1
}
