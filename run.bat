@echo off
REM Script para compilar y ejecutar TechStore
REM Autor: TechStore Team

echo ========================================
echo   TECHSTORE - Compilacion y Ejecucion
echo ========================================
echo.

echo [1/2] Compilando proyecto...
echo.
call mvn clean package -q

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [ERROR] La compilacion fallo. Revise los errores arriba.
    pause
    exit /b 1
)

echo.
echo [2/2] Iniciando TechStore...
echo.
echo Presione Ctrl+C para detener la aplicacion
echo.

java -jar target\TechStore-1.0-SNAPSHOT.jar

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [ERROR] Error al ejecutar la aplicacion.
    pause
    exit /b 1
)

pause
