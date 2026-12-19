# Liberación, operación y mantenimiento

## 1. Versión final

**v1.0.0** — etiqueta `v1.0.0` en GitHub y release con `sistema-pedidos-1.0.0.jar` y su `.sha256`. La versión está en `03_Software/pom.xml` y el pipeline revisa que coincida con la etiqueta.

## 2. Instalación, despliegue y reversión

- Instalación desde código y desde release: [README de 03_Software](../../03_Software/README.md).
- Plan de despliegue: [Plan_de_Despliegue.md](../../02_Gestion_CI_CD/Plan_de_Despliegue.md).
- Rollback: [Plan_de_Rollback.md](../../02_Gestion_CI_CD/Plan_de_Rollback.md).

## 3. Respaldo y recuperación

Todos los datos están en un archivo: `datos/tienda.db`.

- **Respaldo:** cerrar la app y copiar el archivo, por ejemplo `datos/respaldos/tienda-AAAA-MM-DD.db`. Frecuencia recomendada: diaria al cierre.
- **Recuperación:** cerrar la app, reemplazar `datos/tienda.db` por el respaldo y abrir de nuevo.
- ✍️ Evidencia: captura de un respaldo y una recuperación probados.

## 4. Validación y aceptación

Se valida contra los criterios de aceptación del SRS. Resultado en la hoja *Aceptación* de [Registro_de_Calidad.xlsx](../../05_Pruebas_y_Calidad/Registro_de_Calidad.xlsx).

## 5. Registro de liberación

[Registro_de_Liberacion.md](../../02_Gestion_CI_CD/Registro_de_Liberacion.md).

## 6. Limitaciones y defectos conocidos

| ID | Limitación | Impacto | Alternativa |
|---|---|---|---|
| L-01 | Un solo usuario a la vez (SQLite local, sin red). | No sirve para varias cajas. | Migrar a una base con servidor. |
| L-02 | Sin inicio de sesión ni roles. | Cualquiera con acceso a la PC puede usarlo. | Agregar usuarios con contraseña cifrada. |
| L-03 | Guardar el pedido y descontar stock son dos operaciones; si la PC se apaga justo entre ambas, el stock podría no descontarse. | Bajo (ventana de milisegundos). | Hacer ambas en una sola transacción compartida. |
| L-04 | En consolas de Windows sin UTF-8 los acentos pueden verse como "?". | Solo visual. | Ejecutar `chcp 65001` antes de abrir la app. |
| L-05 | El listado de pedidos consulta las líneas de cada pedido por separado. | Lento con miles de pedidos. | Una sola consulta con JOIN. |

Defectos encontrados durante pruebas: ver hoja *Defectos* del registro de calidad.

## 7. Mantenimiento básico

- **Correctivo:** cada falla se registra como *issue* con etiqueta `bug`, se corrige en una rama `fix/…`, pasa por PR y pipeline, y se libera como versión de parche (v1.0.1).
- **Versionado:** SemVer — MAYOR (cambio incompatible), MENOR (función nueva), PARCHE (corrección).
- **Dependencias:** revisar cada semestre versiones de sqlite-jdbc y JUnit; el PR pasa por `dependency-review`.
- **Dónde cambiar reglas:** descuento e IVA en `CalculadoraTotales`; límites de datos en `Validador`; máximo de piezas en `PedidoServicio.MAX_PIEZAS_POR_PRODUCTO`.

## 8. Evolución futura

1. Inicio de sesión con roles (vendedor / encargado).
2. Exportar el reporte de ventas a CSV o Excel.
3. Alerta de stock bajo.
4. Interfaz gráfica (JavaFX) o web reutilizando la misma capa de servicios.
5. Facturación electrónica (CFDI) mediante un proveedor autorizado.
