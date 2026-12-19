#!/usr/bin/env bash
# Instala el sistema desde el código fuente (Linux, macOS o Git Bash en Windows).
# Requisitos: Java 17+ y Maven 3.8+.
# Uso: ./scripts/instalar.sh     (ejecutar desde la carpeta 03_Software)
set -euo pipefail
cd "$(dirname "$0")/.."

echo "1) Verificando Java y Maven..."
java -version
mvn -version | head -1

echo "2) Compilando y ejecutando pruebas..."
mvn -B -ntp clean verify

echo "3) Preparando configuración..."
if [ ! -f config/app.properties ]; then
  cp config/app.properties.example config/app.properties
  echo "   Se creó config/app.properties"
fi

JAR=$(ls target/sistema-pedidos-*.jar | grep -v original | head -1)
echo "4) Listo. Ejecuta:"
echo "   java -jar $JAR"
