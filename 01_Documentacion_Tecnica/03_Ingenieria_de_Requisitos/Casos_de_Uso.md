# Historias de usuario y casos de uso

Diagrama: [01_casos_de_uso.png](../04_Diseno_de_Software/Diagramas_UML/01_casos_de_uso.png) · Backlog con Story Points: [Backlog.xlsx](Backlog.xlsx)

## 1. Catálogo de historias de usuario

| ID | Historia | Requisito | SP | Criterio de aceptación |
|---|---|---|---|---|
| HU-01 | Como encargado quiero registrar tenis y perfumes para tener mi catálogo en el sistema. | RF-01 | 5 | Producto válido aparece en catálogo; SKU repetido se rechaza. |
| HU-02 | Como vendedor quiero buscar productos por nombre o marca para responder rápido al cliente. | RF-02 | 2 | La búsqueda ignora mayúsculas. |
| HU-03 | Como encargado quiero actualizar el stock cuando llega mercancía. | RF-03 | 2 | No acepta negativos. |
| HU-04 | Como vendedor quiero registrar clientes para asociarles pedidos. | RF-04 | 3 | Teléfono de 10 dígitos y sin repetir. |
| HU-05 | Como vendedor quiero crear un pedido con varios productos para no anotarlo a mano. | RF-05 | 5 | Stock disminuye; sin stock no se guarda. |
| HU-06 | Como vendedor quiero que el total se calcule solo para no equivocarme al cobrar. | RF-06 | 3 | Descuento e IVA según RN-01 y RN-02. |
| HU-07 | Como vendedor quiero cambiar el estado del pedido para saber si ya se pagó o envió. | RF-07 | 3 | Solo transiciones válidas. |
| HU-08 | Como vendedor quiero cancelar un pedido y que regrese el stock. | RF-08 | 2 | Stock vuelve al valor previo. |
| HU-09 | Como vendedor quiero ver pedidos por estado o cliente. | RF-09 | 2 | Filtro correcto. |
| HU-10 | Como encargado quiero un reporte de ventas para saber qué resurtir. | RF-10 | 3 | No cuenta cancelados. |
| HU-11 | Como encargado quiero crear otra talla de un tenis copiando sus datos. | RF-11 | 2 | Variante con stock 0. |
| HU-12 | Como desarrollador quiero un pipeline CI/CD para que un error no llegue a la versión liberada. | RNF-05 | 5 | Prueba fallida bloquea la release. |

**Total:** 37 Story Points.

## 2. Casos de uso detallados

### CU-05 Crear pedido (RF-05, RF-06)

| Campo | Contenido |
|---|---|
| Actor | Vendedor |
| Precondiciones | El cliente está registrado. Hay productos en el catálogo. |
| Flujo principal | 1. El vendedor elige "Crear pedido". 2. Captura el número de cliente. 3. Captura SKU y cantidad de cada producto; deja el SKU vacío para terminar. 4. El sistema valida cantidades (RN-03) y stock (RN-04). 5. El sistema calcula subtotal, descuento, IVA y total (RN-01, RN-02). 6. Guarda el pedido en estado REGISTRADO y descuenta stock. 7. Muestra el detalle. |
| Flujos alternos | 2a. Cliente no existe: mensaje y fin. 3a. SKU repetido: se suman las cantidades. 4a. Cantidad fuera de 1..10: mensaje y no se guarda nada. 4b. Stock insuficiente: muestra stock disponible y no se guarda nada. 3b. Carrito vacío: mensaje. |
| Poscondiciones | Pedido guardado con número; stock actualizado. |

### CU-06 Cambiar estado de pedido (RF-07) / CU-07 Cancelar (RF-08)

| Campo | Contenido |
|---|---|
| Actor | Vendedor |
| Precondiciones | El pedido existe. |
| Flujo principal | 1. Elige "Cambiar estado". 2. Captura número de pedido. 3. El sistema muestra estado actual y permitidos. 4. Captura nuevo estado. 5. El sistema valida RN-05 y guarda. |
| Flujos alternos | 5a. Transición no permitida: mensaje con estados permitidos. 5b. Nuevo estado CANCELADO (extiende): se devuelve el stock (RN-06). |
| Poscondiciones | Pedido con estado nuevo; stock devuelto si se canceló. |

### CU-01 Registrar producto (RF-01)

| Campo | Contenido |
|---|---|
| Actor | Encargado de tienda |
| Precondiciones | Ninguna. |
| Flujo principal | 1. Elige "Registrar producto". 2. Indica tipo (T/P). 3. Captura SKU, nombre, marca, precio, stock. 4. Captura talla y color (tenis) o ml y concentración (perfume). 5. El sistema valida y guarda. |
| Flujos alternos | 5a. SKU repetido o dato inválido: mensaje; no se guarda. |
| Poscondiciones | Producto en catálogo. |

## 3. Escenarios de aceptación (Gherkin)

```gherkin
Escenario: Pedido con descuento
  Dado que TEN-001 cuesta $2,499.00 y PER-002 $890.00 con stock suficiente
  Cuando el vendedor crea un pedido con 1 TEN-001 y 1 PER-002
  Entonces el total es $3,538.12 y el stock de cada uno baja en 1

Escenario: Stock insuficiente
  Dado que TEN-004 tiene 3 piezas
  Cuando el vendedor pide 5
  Entonces ve "Stock insuficiente para TEN-004: hay 3 y se pidieron 5" y no se guarda nada

Escenario: Cancelar devuelve stock
  Dado un pedido REGISTRADO con 2 piezas de TEN-001
  Cuando el vendedor lo cancela
  Entonces el stock de TEN-001 aumenta en 2
```
