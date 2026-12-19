# Visión y alcance

**Proyecto:** Sistema de Pedidos para una tienda de tenis y perfumes
**Autor:** Yahir Peña Hernández · **Versión del documento:** 1.0 · **Versión del software:** v1.0.0

## 1. Problema

La tienda vende tenis y perfumes y registra los pedidos a mano (libreta, notas del celular y mensajes). Esto provoca:

- Ventas de productos que ya no hay en existencia, porque el stock no se actualiza al vender.
- Errores al calcular descuentos e IVA.
- No se sabe en qué estado está cada pedido (pagado, enviado, entregado).
- No hay un resumen de lo vendido ni de los productos que más salen.

## 2. Justificación

Un sistema sencillo, sin costo y que funcione en la computadora de la tienda reduce errores de stock y de cobro, ordena el seguimiento de pedidos y da información para decidir qué productos resurtir.

## 3. Propuesta de solución

Aplicación de escritorio en consola, hecha en Java, que guarda la información en una base de datos local SQLite. Permite manejar el catálogo, los clientes y los pedidos, calcula los totales automáticamente y controla el estado de cada pedido.

## 4. Objetivos

**General:** desarrollar un sistema de pedidos funcional, verificable y mantenible que controle el catálogo, el stock y el ciclo de vida de los pedidos de la tienda.

**Específicos:**

1. Registrar y consultar productos de dos categorías (tenis y perfumes) con validación de datos.
2. Registrar clientes sin duplicar teléfonos.
3. Crear pedidos que verifiquen stock y calculen subtotal, descuento, IVA y total sin errores.
4. Controlar los estados del pedido y devolver el stock cuando se cancela.
5. Generar un reporte de ventas.
6. Automatizar construcción, pruebas, calidad y liberación con un pipeline CI/CD.

## 5. Usuarios y partes interesadas

| Parte interesada | Rol | Interés principal |
|---|---|---|
| Vendedor | Usuario directo | Registrar pedidos rápido y sin errores de cobro |
| Encargado de tienda | Usuario directo (administra catálogo) | Controlar stock, ver ventas |
| Clientes de la tienda | Indirecto | Recibir su pedido correcto y a tiempo |
| Docente de Ingeniería de Software | Evaluador | Producto verificable y documentado |
| Desarrollador (autor) | Construye y mantiene | Código claro, probado y fácil de cambiar |

## 6. Alcance

**Incluye (v1.0.0):** RF-01 a RF-11 del [SRS](SRS.md): catálogo, variantes, stock, clientes, pedidos, totales, estados, cancelación, consultas y reporte de ventas.

**No incluye:** pagos en línea, facturación electrónica (CFDI), tienda web, varias sucursales, usuarios con contraseña, envío de notificaciones.

## 7. Límites y restricciones

- R-01: Java 17 o superior.
- R-02: Base de datos local SQLite (sin servidor).
- R-03: Interfaz de consola (texto).
- R-04: Herramientas gratuitas, sin costo de infraestructura.
- R-05: Desarrollo individual con fecha límite del curso.
