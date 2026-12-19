# Registro de liberación

> ✍️ Completar con los datos reales de GitHub (ID de commit, enlaces a ejecuciones y a la release).

| Versión | Fecha | Commit | Ejecución del pipeline | Release | Contenido | Verificación |
|---|---|---|---|---|---|---|
| v1.0.0 | 2026-12-19 | [`c516865`](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/commit/c516865) | [Run 50547385540](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/actions/runs/50547385540) | [v1.0.0](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/releases/tag/v1.0.0) | RF-01 a RF-11, CI/CD, documentación, refactorización R-02 ([PR #14](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/pull/14)) | `desplegar-pruebas` en verde (DEMO OK) + JAR `sistema-pedidos-1.0.0.jar` publicado. ✍️ descarga y prueba manual del JAR |
| v1.0.1 | 2026-12-19 | [`4ca06d6`](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/commit/4ca06d6) | [Run 50547602705](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/actions/runs/50547602705) | [v1.0.1](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/releases/tag/v1.0.1) | Versión de parche usada para demostrar el rollback controlado | Pipeline en verde; se regresó a v1.0.0 con el [workflow Rollback](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/actions/runs/50547806742) |

## Notas de la versión v1.0.0

**Nuevo:** catálogo de tenis y perfumes, variantes, stock, clientes, pedidos con descuento e IVA, estados y cancelación, consultas y reporte de ventas, modo demo.
**Calidad:** 38 pruebas automatizadas, cobertura mínima 60 % (JaCoCo), revisión de dependencias en PR.
**Limitaciones:** ver [Liberacion_y_Mantenimiento.md](../01_Documentacion_Tecnica/06_Mantenimiento/Liberacion_y_Mantenimiento.md#6-limitaciones-y-defectos-conocidos).
