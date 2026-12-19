# Plan de instalación y despliegue

## 1. Entornos

| Entorno | Dónde | Para qué |
|---|---|---|
| Desarrollo | PC del desarrollador | Programar y correr pruebas (`mvn verify`) |
| Integración | GitHub Actions (`ubuntu-latest`, Java 17) | Construir, probar y medir calidad en cada push |
| Pruebas | Carpeta `despliegue/` (runner o local) | Desplegar el JAR y correr la prueba de humo |
| Distribución | GitHub Releases | Publicar la versión final descargable |

No se usa servidor de producción (no es necesario para el curso).

## 2. Requisitos

Java 17 o superior. Para compilar: Maven 3.8+. No requiere instalar base de datos.

## 3. Despliegue automático (pipeline)

1. Push a `main` → job `desplegar-pruebas` ejecuta `scripts/desplegar.sh` con el JAR recién construido.
2. `desplegar.sh` copia el JAR a `despliegue/versiones/`, lo activa como `actual.jar`, guarda cuál era el anterior y escribe en `historial.log`.
3. `verificar.sh` comprueba la versión (`--version`) y el flujo completo (`--demo` debe imprimir `DEMO OK`). Si falla, el job queda en rojo.
4. Push de una etiqueta `vX.Y.Z` → además se ejecuta `liberar`: revisa que la etiqueta coincida con el `pom.xml` y publica la release con el JAR y su SHA-256.

## 4. Despliegue manual en la PC de la tienda

1. Descargar `sistema-pedidos-1.0.0.jar` de la release.
2. (Opcional) Verificar integridad: `sha256sum sistema-pedidos-1.0.0.jar` y comparar con el `.sha256`.
3. Crear una carpeta, por ejemplo `SistemaPedidos/`, y poner el JAR ahí.
4. (Opcional) Crear `config/app.properties` a partir de `app.properties.example`.
5. Ejecutar `java -jar sistema-pedidos-1.0.0.jar`. La base `datos/tienda.db` se crea sola.
6. Verificar: `java -jar sistema-pedidos-1.0.0.jar --version`.

## 5. Criterio de éxito

La versión mostrada coincide con la liberada, `--demo` termina con `DEMO OK` y el menú abre.
