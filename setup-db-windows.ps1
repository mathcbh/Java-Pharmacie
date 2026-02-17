# Script simple pour créer la base de données
# Usage: .\setup-db-simple.ps1

$password = Read-Host "Entrez le mot de passe PostgreSQL" -AsSecureString
$passwordPlain = [Runtime.InteropServices.Marshal]::PtrToStringAuto(
    [Runtime.InteropServices.Marshal]::SecureStringToBSTR($password)
)

$pgBin = "C:\Program Files\PostgreSQL\18\bin"
$createdb = Join-Path $pgBin "createdb.exe"
$psql = Join-Path $pgBin "psql.exe"

$env:PGPASSWORD = $passwordPlain

Write-Host "Création de la base de données..." -ForegroundColor Cyan
& $createdb -U postgres -h localhost -p 5433 sgpa
if ($LASTEXITCODE -ne 0) {
    Write-Host "Erreur lors de la création de la base de données" -ForegroundColor Red
    exit 1
}

Write-Host "Import du schéma..." -ForegroundColor Cyan
& $psql -U postgres -h localhost -p 5433 -d sgpa -f src/main/resources/schema.sql
if ($LASTEXITCODE -ne 0) {
    Write-Host "Erreur lors de l'import du schéma" -ForegroundColor Red
    exit 1
}

Write-Host "Import des données initiales..." -ForegroundColor Cyan
& $psql -U postgres -h localhost -p 5433 -d sgpa -f docker/init/02-data.sql
if ($LASTEXITCODE -ne 0) {
    Write-Host "Erreur lors de l'import des données" -ForegroundColor Red
    exit 1
}

Write-Host "Création du fichier .env..." -ForegroundColor Cyan
$envContent = @"
DB_URL=jdbc:postgresql://localhost:5433/sgpa
DB_USER=postgres
DB_PASSWORD=$passwordPlain
"@
$envContent | Out-File -FilePath ".env" -Encoding UTF8 -NoNewline

Write-Host "Terminé avec succès!" -ForegroundColor Green
$env:PGPASSWORD = $null
