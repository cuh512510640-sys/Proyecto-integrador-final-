# Diccionario de datos

Fuente: [`03_Software/database/schema.sql`](../../../03_Software/database/schema.sql). Modelo: [modelo_entidad_relacion.png](modelo_entidad_relacion.png).

**Modelo lógico:** Cliente (1) — realiza — (0..N) Pedido (1) — contiene — (1..N) LíneaPedido (N) — se refiere a — (1) Producto. Producto es una generalización de Tenis y Perfume.

## productos

| Campo | Tipo | Nulo | Restricción | Descripción |
|---|---|---|---|---|
| id | INTEGER | No | PK autoincremental | Identificador interno |
| sku | TEXT | No | UNIQUE; 3-15 car. A-Z, 0-9, guion | Código del producto |
| categoria | TEXT | No | TENIS o PERFUME | Tipo de producto |
| nombre | TEXT | No | 2-60 car. | Nombre comercial |
| marca | TEXT | No | 2-30 car. | Marca |
| precio | TEXT | No | Decimal > 0 y ≤ 100,000, 2 decimales | Precio sin IVA |
| stock | INTEGER | No | 0 a 9,999 | Piezas disponibles |
| talla | REAL | Sí | 22 a 31 en medios (solo tenis) | Talla mexicana |
| color | TEXT | Sí | 3-20 car. (solo tenis) | Color |
| mililitros | INTEGER | Sí | 1 a 500 (solo perfume) | Contenido |
| concentracion | TEXT | Sí | EDT, EDP, PARFUM, COLONIA | Concentración del perfume |

## clientes

| Campo | Tipo | Nulo | Restricción | Descripción |
|---|---|---|---|---|
| id | INTEGER | No | PK | Número de cliente |
| nombre | TEXT | No | 3-60 car. | Nombre completo |
| telefono | TEXT | No | UNIQUE; 10 dígitos | Teléfono |
| correo | TEXT | Sí | formato usuario@dominio | Correo opcional |

## pedidos

| Campo | Tipo | Nulo | Restricción | Descripción |
|---|---|---|---|---|
| id | INTEGER | No | PK | Número de pedido |
| cliente_id | INTEGER | No | FK → clientes.id | Cliente |
| fecha | TEXT | No | ISO-8601 (AAAA-MM-DDThh:mm:ss) | Fecha y hora de registro |
| estado | TEXT | No | REGISTRADO, PAGADO, ENVIADO, ENTREGADO, CANCELADO | Estado actual |
| subtotal | TEXT | No | Decimal 2 dec. | Suma de líneas |
| descuento | TEXT | No | Decimal 2 dec. | RN-01 |
| iva | TEXT | No | Decimal 2 dec. | RN-02 |
| total | TEXT | No | Decimal 2 dec. | Subtotal − descuento + IVA |

Índices: `idx_pedidos_estado`, `idx_pedidos_cliente`.

## lineas_pedido

| Campo | Tipo | Nulo | Restricción | Descripción |
|---|---|---|---|---|
| id | INTEGER | No | PK | Identificador |
| pedido_id | INTEGER | No | FK → pedidos.id, ON DELETE CASCADE | Pedido |
| sku | TEXT | No | — | SKU vendido (sin FK para conservar historial) |
| nombre_producto | TEXT | No | — | Nombre al momento de la venta |
| cantidad | INTEGER | No | 1 a 10 (RN-03) | Piezas |
| precio_unitario | TEXT | No | Decimal 2 dec. | Precio al momento de la venta |

Índice: `idx_lineas_pedido`.
