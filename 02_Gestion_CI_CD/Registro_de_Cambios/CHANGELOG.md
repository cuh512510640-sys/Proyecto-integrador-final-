# Registro de cambios relevantes

Este registro se referencia desde el Excel de calidad (hoja *Gestión de cambios*) y desde el documento integrador.

| ID | Cambio | Justificación | Impacto | Referencia en el repositorio |
|---|---|---|---|---|
| CC-01 | Refactorización R-01: eliminar 3 dependencias circulares entre paquetes (nuevo paquete `validacion`, `Configuracion.crearFabrica`, versión por constructor en `MenuConsola`). | Los ciclos aumentaban el acoplamiento y rompían el estilo en capas (RNF-05). | Sin cambio de comportamiento; pruebas de regresión en verde. Diagrama de paquetes actualizado. | Incluida en la versión inicial: commit [`e53bc62`](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/commit/e53bc62) · [pipeline en verde](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/actions/runs/50536730934) |
| CC-02 | Corrección tras ejecución fallida controlada del pipeline (ver Evidencias). | Demostrar que una prueba fallida bloquea la liberación. | La versión no se publicó hasta corregir. | Rama `fix/demo-falla`. Commit que rompe: [`30cca72`](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/commit/30cca72) (IVA 0.16 → 0.15) · [ejecución en rojo](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/actions/runs/50539152524) · commit de corrección: [`5507b2c`](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/commit/5507b2c) · [ejecución en verde](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/actions/runs/50539857355) |
| CC-03 | Refactorización R-02: `PedidoServicio` recibe `ClienteServicio` por constructor. | Quitar dependencia oculta (acoplamiento). | Cambian constructores en `App`, `MenuConsola` y pruebas; comportamiento igual. | [PR #14](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/pull/14) (cierra issue [#13](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/issues/13)) · commit [`67049d7`](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/commit/67049d7) · [pipeline del PR en verde](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/actions/runs/50546631270) |
| CC-04 | ✍️ Cambio acordado en la validación de requisitos o aportación recibida de un compañero. | ✍️ | ✍️ | ✍️ |

## Versiones

- **v1.0.0** — primera versión liberada (incluye R-02). [Release](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/releases/tag/v1.0.0)
- **v1.0.1** — versión de parche usada para demostrar el rollback controlado v1.0.1 → v1.0.0. [Release](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/releases/tag/v1.0.1) · [Rollback](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/actions/runs/50547806742)
