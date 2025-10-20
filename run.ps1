# Script PowerShell para compilar y ejecutar TechStore
# Autor: TechStore Team

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  TECHSTORE - Compilacion y Ejecucion" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "[1/2] Compilando proyecto..." -ForegroundColor Yellow
Write-Host ""

# Compilar el proyecto
mvn clean package

if ($LASTEXITCODE -ne 0) {
    Write-Host ""
    Write-Host "[ERROR] La compilacion fallo. Revise los errores arriba." -ForegroundColor Red
    Read-Host "Presione Enter para salir"
    exit 1
}

Write-Host ""
Write-Host "[2/2] Iniciando TechStore..." -ForegroundColor Yellow
Write-Host ""
Write-Host "Presione Ctrl+C para detener la aplicacion" -ForegroundColor Gray
Write-Host ""

# Ejecutar la aplicacion
java -jar target\TechStore-1.0-SNAPSHOT.jar

if ($LASTEXITCODE -ne 0) {
    Write-Host ""
    Write-Host "[ERROR] Error al ejecutar la aplicacion." -ForegroundColor Red
    Read-Host "Presione Enter para salir"
    exit 1
}

Read-Host "Presione Enter para salir"
