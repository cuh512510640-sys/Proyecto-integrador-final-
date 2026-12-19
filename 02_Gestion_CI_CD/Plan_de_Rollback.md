# Procedimiento de reversión (rollback)

## 1. Cuándo hacer rollback

Cuando una versión liberada tiene una falla grave (por ejemplo, calcula mal el total o no abre) y la corrección no puede liberarse de inmediato.

## 2. Rollback automatizado (entorno controlado en GitHub Actions)

1. Ir a la pestaña **Actions** → workflow **Rollback** → **Run workflow**.
2. Escribir la versión con problema (ej. `v1.0.1`) y la versión estable (ej. `v1.0.0`).
3. El workflow descarga ambos JAR de las releases, despliega la estable y luego la de problema (simulando el despliegue real), y ejecuta `scripts/rollback.sh`.
4. `rollback.sh` reactiva la versión anterior, la anota en `historial.log` y corre `verificar.sh` (versión correcta + `DEMO OK`).
5. Evidencia: enlace a la ejecución y captura del log.

## 3. Rollback manual (local o en la PC de la tienda)

```bash
cd 03_Software
./scripts/desplegar.sh ruta/sistema-pedidos-1.0.0.jar   # versión estable
./scripts/desplegar.sh ruta/sistema-pedidos-1.0.1.jar   # versión nueva
./scripts/rollback.sh                                   # regresa a 1.0.0 y la verifica
cat despliegue/historial.log
```

En la PC de la tienda sin scripts: cerrar la app y volver a ejecutar el JAR anterior (`java -jar sistema-pedidos-1.0.0.jar`). La base de datos es compatible porque el esquema no cambia entre versiones de parche.

## 4. Datos

Antes de cualquier rollback, respaldar `datos/tienda.db` (ver [Liberacion_y_Mantenimiento.md](../01_Documentacion_Tecnica/06_Mantenimiento/Liberacion_y_Mantenimiento.md#3-respaldo-y-recuperación)). Si una versión futura cambia el esquema, deberá incluir su script de reversión de base de datos.

## 5. Código

Para quitar el cambio del código: `git revert <commit>` en una rama `fix/…`, PR, pipeline en verde y nueva versión de parche.

## 6. Evidencia

| Fecha | De → a | Medio | Enlace a la ejecución | Resultado |
|---|---|---|---|---|
| 2026-12-19 | v1.0.1 → v1.0.0 | Workflow Rollback | [Run 50547806742](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/actions/runs/50547806742) | ✅ `ROLLBACK sistema-pedidos-1.0.1.jar -> sistema-pedidos-1.0.0.jar` y `[OK] Versión 1.0.0 verificada` |
