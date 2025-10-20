#!/bin/bash
# Script para compilar y ejecutar TechStore
# Autor: TechStore Team

echo "========================================"
echo "  TECHSTORE - Compilacion y Ejecucion"
echo "========================================"
echo ""

echo "[1/2] Compilando proyecto..."
echo ""
mvn clean package -q

if [ $? -ne 0 ]; then
    echo ""
    echo "[ERROR] La compilacion fallo. Revise los errores arriba."
    exit 1
fi

echo ""
echo "[2/2] Iniciando TechStore..."
echo ""
echo "Presione Ctrl+C para detener la aplicacion"
echo ""

java -jar target/TechStore-1.0-SNAPSHOT.jar

if [ $? -ne 0 ]; then
    echo ""
    echo "[ERROR] Error al ejecutar la aplicacion."
    exit 1
fi
