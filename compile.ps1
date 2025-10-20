# Script PowerShell para solo compilar TechStore (sin ejecutar)
# Autor: TechStore Team

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  TECHSTORE - Solo Compilacion" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "Compilando proyecto..." -ForegroundColor Yellow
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
Write-Host "========================================" -ForegroundColor Green
Write-Host "  COMPILACION EXITOSA" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""
Write-Host "El archivo JAR se encuentra en:" -ForegroundColor White
Write-Host "target\TechStore-1.0-SNAPSHOT.jar" -ForegroundColor Cyan
Write-Host ""
Write-Host "Para ejecutar la aplicacion use:" -ForegroundColor White
Write-Host "java -jar target\TechStore-1.0-SNAPSHOT.jar" -ForegroundColor Yellow
Write-Host ""
Write-Host "O ejecute el script:" -ForegroundColor White
Write-Host ".\run.ps1" -ForegroundColor Yellow
Write-Host ""

Read-Host "Presione Enter para salir"
