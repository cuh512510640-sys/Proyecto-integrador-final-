# Especificación de Requisitos de Software (SRS)

**Sistema:** Sistema de Pedidos – Tienda de Tenis y Perfumes · **Versión del SRS:** 1.0 · **Software:** v1.0.0

Estructura basada en ISO/IEC/IEEE 29148. Cada requisito tiene identificador, descripción, origen, prioridad (MoSCoW), criterio de aceptación y estado. La trazabilidad completa está en [Registro_de_Calidad.xlsx](../../05_Pruebas_y_Calidad/Registro_de_Calidad.xlsx) (hoja *Trazabilidad*).

Origen: **E-01** = entrevista al encargado de la tienda, **O-01** = observación del proceso de venta, **D-01** = análisis de notas de pedidos, **A** = decisión de análisis/diseño. Ver [Elicitacion_y_Analisis.md](Elicitacion_y_Analisis.md).

## 1. Requisitos funcionales

| ID | Descripción | Origen | Prioridad | Criterio de aceptación | Estado |
|---|---|---|---|---|---|
| RF-01 | Registrar un producto de categoría tenis (talla, color) o perfume (ml, concentración) con SKU, nombre, marca, precio y stock. | E-01 | Must | Un producto válido aparece en el catálogo; un SKU repetido o un dato inválido se rechaza con mensaje. | Implementado |
| RF-02 | Consultar el catálogo completo y buscar por nombre, marca o SKU sin distinguir mayúsculas. | O-01 | Must | Buscar "nike" muestra los productos de marca Nike; una búsqueda sin coincidencias muestra "No hay productos". | Implementado |
| RF-03 | Actualizar el stock de un producto. | E-01 | Must | El nuevo stock queda guardado; un valor negativo o mayor a 9,999 se rechaza. | Implementado |
| RF-04 | Registrar clientes con nombre, teléfono de 10 dígitos y correo opcional. | E-01 | Must | Se asigna número de cliente; un teléfono repetido o con formato incorrecto se rechaza. | Implementado |
| RF-05 | Crear un pedido con uno o varios productos para un cliente registrado. | E-01, O-01 | Must | El pedido queda en estado REGISTRADO y el stock de cada producto disminuye en la cantidad pedida. | Implementado |
| RF-06 | Calcular subtotal, descuento (RN-01), IVA (RN-02) y total del pedido. | D-01 | Must | Para TEN-001 ($2,499) + PER-002 ($890): subtotal $3,389.00, descuento $338.90, IVA $488.02, total $3,538.12. | Implementado |
| RF-07 | Cambiar el estado del pedido siguiendo el flujo RN-05. | E-01 | Should | Solo se permiten las transiciones de RN-05; otra transición muestra los estados permitidos. | Implementado |
| RF-08 | Cancelar un pedido y devolver su stock (RN-06). | E-01 | Should | Al cancelar, el stock de cada producto vuelve al valor previo al pedido. | Implementado |
| RF-09 | Consultar pedidos (todos, por estado o por cliente) y ver el detalle de uno. | O-01 | Should | Filtrar por PAGADO muestra solo pedidos pagados. | Implementado |
| RF-10 | Generar reporte de ventas: número de pedidos, total vendido y piezas por producto, sin contar cancelados. | E-01 | Could | Un pedido cancelado no suma al total vendido. | Implementado |
| RF-11 | Crear una variante de un producto (otra talla u otros ml) copiando sus datos. | E-01 | Could | La variante tiene SKU nuevo, stock 0 y el resto de datos igual; el original no cambia. | Implementado |

## 2. Requisitos no funcionales (medibles)

| ID | Tipo | Descripción y métrica | Origen | Prioridad | Cómo se verifica | Estado |
|---|---|---|---|---|---|---|
| RNF-01 | Confiabilidad | El 100 % de productos, clientes y pedidos guardados se recuperan al cerrar y volver a abrir la aplicación. | E-01 | Must | Prueba automatizada CP19 con SQLite real | Implementado |
| RNF-02 | Rendimiento | Crear un pedido de 10 líneas con 1,000 productos en catálogo tarda menos de 500 ms. | A | Should | Prueba automatizada CP18 | Implementado |
| RNF-03 | Robustez | El 100 % de las entradas inválidas definidas en los casos de prueba se rechazan con un mensaje claro y la aplicación sigue abierta. | O-01 | Must | CP03, CP04, CP09, CP11, CP12, CP14 y prueba manual CP22 | Implementado |
| RNF-04 | Portabilidad | Se distribuye como un solo JAR que corre con Java 17+ en Windows y Linux, sin instalar base de datos aparte. | R-01, R-02 | Must | CP23 (Windows) y pipeline en Ubuntu (CP24) | Implementado |
| RNF-05 | Mantenibilidad | Cobertura de líneas de las capas de negocio y datos ≥ 60 % (JaCoCo) y 0 dependencias circulares entre paquetes. | A | Should | Etapa de calidad del pipeline; diagrama de paquetes | Implementado |
| RNF-06 | Seguridad | El 100 % de las consultas SQL usan parámetros (PreparedStatement) y el repositorio no contiene credenciales. | A | Must | CP20 (texto con SQL malicioso) y revisión de código | Implementado |

## 3. Restricciones

R-01 Java 17+ · R-02 SQLite local · R-03 interfaz de consola · R-04 herramientas gratuitas · R-05 desarrollo individual. (Detalle en [Vision_y_Alcance.md](Vision_y_Alcance.md).)

## 4. Reglas de negocio

| ID | Regla | Requisitos |
|---|---|---|
| RN-01 | Si el subtotal es de $3,000.00 o más, se aplica 10 % de descuento. | RF-06 |
| RN-02 | El IVA es 16 % sobre (subtotal − descuento). Importes redondeados a 2 decimales. | RF-06 |
| RN-03 | Máximo 10 piezas del mismo producto por pedido; mínimo 1. | RF-05 |
| RN-04 | No se puede vender más piezas que el stock disponible; si falta stock en un producto, no se guarda nada del pedido. | RF-05 |
| RN-05 | Estados: REGISTRADO → PAGADO → ENVIADO → ENTREGADO; REGISTRADO o PAGADO → CANCELADO. | RF-07 |
| RN-06 | Al cancelar, se devuelve el stock de todos los productos del pedido. Un pedido ENVIADO ya no se cancela. | RF-08 |
| RN-07 | Talla de tenis: 22 a 31 (numeración mexicana) en medios números. Perfume: 1 a 500 ml; concentración EDT, EDP, PARFUM o COLONIA. | RF-01, RF-11 |
