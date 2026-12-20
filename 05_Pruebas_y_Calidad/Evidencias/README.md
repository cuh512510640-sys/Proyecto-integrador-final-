# Evidencias de pruebas

Capturas de las pruebas ejecutadas. Están enlazadas desde la hoja *Resultados* del Excel.

| Prueba | Qué muestra | Evidencia |
|---|---|---|
| CP01–CP21 | Las 38 pruebas JUnit en verde (resumen de Surefire) y la cobertura de JaCoCo cumplida en el release v1.0.0 | [Job de pruebas](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/actions/runs/50547385540/job/155968532722) · `../../02_Gestion_CI_CD/Evidencias_de_Ejecucion/07_cobertura.png` |
| CP22 | Flujo completo en consola con errores: letras en un número, stock insuficiente y cambio de estado no permitido muestran `[!]` y el menú sigue; el pedido válido se guarda | `CP22_flujo_con_errores.png` |
| CP23 | Instalación y ejecución en Windows 11 con el JAR descargado de la release v1.0.0 (SHA-256 verificado): `--version` devuelve 1.0.0 y el menú abre | `CP23_instalacion_windows.png` |
| CP24 | Prueba de humo del despliegue (`--version` y `--demo`) | [Job de despliegue](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/actions/runs/50547385540/job/155968700949) |

Notas de CP22 y CP23:
- Se ejecutaron el 2026-12-19 con `sistema-pedidos-1.0.0.jar` de la release v1.0.0 (SHA-256 `487aea63…3c3148`, igual al publicado), sobre Windows 11 y Java 25 (Temurin).
- En la captura de CP22 las repeticiones del menú principal se resumen como "(menú principal)" para que quepa en una imagen; lo tecleado se ve en amarillo.
- Con Java 22 o superior, la librería de SQLite imprime un aviso `WARNING: A restricted method in java.lang.System has been called`. Es solo un aviso de la JVM y no afecta al funcionamiento.
