#!/usr/bin/env bash
# Despliega un JAR en el entorno de pruebas local (carpeta despliegue/) y lo verifica.
# Guarda cuál era la versión anterior para poder hacer rollback.
#
# Uso: ./scripts/desplegar.sh ruta/al/sistema-pedidos-X.Y.Z.jar
set -euo pipefail
cd "$(dirname "$0")/.."

JAR_NUEVO="${1:?Indica la ruta del JAR a desplegar}"
DESTINO="despliegue"
mkdir -p "$DESTINO/versiones"

NOMBRE=$(basename "$JAR_NUEVO")
VERSION=$(echo "$NOMBRE" | sed -E 's/sistema-pedidos-(.*)\.jar/\1/')

# Recordar la versión que estaba activa (si había una)
if [ -f "$DESTINO/actual.txt" ]; then
  cp "$DESTINO/actual.txt" "$DESTINO/anterior.txt"
fi

cp "$JAR_NUEVO" "$DESTINO/versiones/$NOMBRE"
cp "$DESTINO/versiones/$NOMBRE" "$DESTINO/actual.jar"
echo "$NOMBRE" > "$DESTINO/actual.txt"
echo "$(date '+%Y-%m-%d %H:%M:%S') DESPLIEGUE $NOMBRE" >> "$DESTINO/historial.log"

./scripts/verificar.sh "$VERSION"
