# Evidencias de ejecución del pipeline ✍️

Guardar aquí capturas (PNG) y llenar la tabla con enlaces reales a GitHub Actions.

| # | Evidencia | Commit | Enlace a la ejecución | Resultado | Captura |
|---|---|---|---|---|---|
| 1 | Primera ejecución exitosa (construcción, pruebas, calidad) | [`2452818`](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/commit/2452818) | [Run 50536730934](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/actions/runs/50536730934) | ✅ | `01_exitosa.png` |
| 2 | Ejecución fallida controlada (prueba rota a propósito) | [`30cca72`](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/commit/30cca72) | [Run 50539152524](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/actions/runs/50539152524) | ❌ | `02_fallida.png` |
| 3 | Corrección y ejecución exitosa posterior | [`5507b2c`](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/commit/5507b2c) | [Run 50539857355](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/actions/runs/50539857355) | ✅ | `03_correccion.png` |
| 4 | Pull request con revisión técnica y `revision-dependencias` ([PR #14](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/pull/14)) | [`67049d7`](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/commit/67049d7) | [Run 50546631270](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/actions/runs/50546631270) (intento 2) | ✅ | `04_pull_request.png` |
| 5 | Etiqueta v1.0.0: despliegue en pruebas y release publicada | [`c516865`](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/commit/c516865) | [Run 50547385540](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/actions/runs/50547385540) · [Release v1.0.0](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/releases/tag/v1.0.0) | ✅ | `05_release.png` |
| 6 | Rollback controlado v1.0.1 → v1.0.0 | — | [Run 50547806742](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/actions/runs/50547806742) | ✅ | `06_rollback.png` |
| 7 | Reporte de cobertura JaCoCo (artefacto `reportes-pruebas`) | [`c516865`](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/commit/c516865) | [Run 50547385540](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/actions/runs/50547385540) (sección Artifacts) | ✅ | `07_cobertura.png` |

> Nota: la primera corrida del PR #14 falló en `revision-dependencias` porque el repositorio no tenía activado el *Dependency graph*. Se activó en Settings → Advanced Security y el re-intento salió en verde.
