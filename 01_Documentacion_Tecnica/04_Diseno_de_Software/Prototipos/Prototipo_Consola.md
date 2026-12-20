# Prototipo de interfaz (consola)

Se diseñó primero en texto, se revisó en la validación de requisitos y luego se implementó en `ui/MenuConsola`. Las capturas reales de la versión final están en `04_Manual_de_Usuario/capturas/` (menú principal, registro de producto y creación de pedido).

## Menú principal

```
==============================================
  Sistema de Pedidos - Tienda de Tenis y Perfumes
  Versión 1.0.0
==============================================

--- CATÁLOGO ---------------  --- PEDIDOS -----------------
 1. Ver catálogo                 8. Crear pedido
 2. Buscar producto              9. Ver pedidos
 3. Registrar producto          10. Ver detalle de un pedido
 4. Actualizar stock            11. Cambiar estado de pedido
 5. Crear variante de producto  12. Reporte de ventas
--- CLIENTES ---------------  --- OTROS -------------------
 6. Registrar cliente           13. Cargar datos de prueba
 7. Ver clientes                 0. Salir
Opción:
```

## Crear pedido

```
Opción: 8
Número de cliente: 1
  Agrega productos. Deja el SKU vacío para terminar.
  SKU: TEN-001
  Cantidad: 2
  SKU: PER-003
  Cantidad: 1
  SKU:
  Pedido creado.
  Pedido #1  2026-12-19  cliente: Ana López Ruiz  piezas: 3  total: $7,295.47  [REGISTRADO]
    TEN-001  Air Runner 90                x2   $  4,998.00
    PER-003  Madera Oscura                x1   $  1,990.00
    Subtotal  $  6,988.00
    Descuento $    698.80
    IVA 16%   $  1,006.27
    TOTAL     $  7,295.47
```

## Mensaje de error (la app no se cierra)

```
  SKU: TEN-004
  Cantidad: 5
  SKU:
  [!] Stock insuficiente para TEN-004: hay 3 y se pidieron 5
```

Decisiones de diseño: opciones numeradas y agrupadas por tema; cada pantalla pide un dato a la vez con un ejemplo de formato; los errores empiezan con `[!]`; los importes con separador de miles y 2 decimales.
