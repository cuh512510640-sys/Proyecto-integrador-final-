#!/usr/bin/env bash
# Regresa el entorno de pruebas a la versión anterior y la verifica.
# Uso: ./scripts/rollback.sh
set -euo pipefail
cd "$(dirname "$0")/.."

DESTINO="despliegue"
if [ ! -f "$DESTINO/anterior.txt" ]; then
  echo "[!] No hay versión anterior registrada. Nada que revertir."
  exit 1
fi

ANTERIOR=$(cat "$DESTINO/anterior.txt")
ACTUAL=$(cat "$DESTINO/actual.txt")
VERSION=$(echo "$ANTERIOR" | sed -E 's/sistema-pedidos-(.*)\.jar/\1/')

echo "Rollback: $ACTUAL -> $ANTERIOR"
cp "$DESTINO/versiones/$ANTERIOR" "$DESTINO/actual.jar"
echo "$ANTERIOR" > "$DESTINO/actual.txt"
echo "$ACTUAL" > "$DESTINO/anterior.txt"
echo "$(date '+%Y-%m-%d %H:%M:%S') ROLLBACK $ACTUAL -> $ANTERIOR" >> "$DESTINO/historial.log"

./scripts/verificar.sh "$VERSION"
