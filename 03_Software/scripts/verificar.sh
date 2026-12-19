#!/usr/bin/env bash
# Prueba de humo de la versión desplegada en despliegue/actual.jar.
# Revisa que la versión sea la esperada y que el flujo principal funcione (--demo).
# Uso: ./scripts/verificar.sh 1.0.0
set -euo pipefail
cd "$(dirname "$0")/.."

ESPERADA="${1:?Indica la versión esperada}"
JAR="despliegue/actual.jar"

SALIDA_VERSION=$(java -jar "$JAR" --version)
echo "$SALIDA_VERSION"
if [[ "$SALIDA_VERSION" != *"v$ESPERADA"* ]]; then
  echo "[X] Versión incorrecta: se esperaba $ESPERADA"
  exit 1
fi

SALIDA_DEMO=$(java -jar "$JAR" --demo)
echo "$SALIDA_DEMO"
if [[ "$SALIDA_DEMO" != *"DEMO OK"* ]]; then
  echo "[X] La demo falló"
  exit 1
fi

echo "[OK] Versión $ESPERADA verificada"
