# Manual de usuario — Sistema de Pedidos (v1.0.0)

## 1. Propósito

Registrar productos (tenis y perfumes), clientes y pedidos de la tienda; calcular el total a cobrar; seguir el estado de cada pedido y ver un reporte de ventas.

## 2. Requisitos de uso

- Computadora con Windows o Linux y **Java 17 o superior** (comprobar con `java -version`).
- El archivo `sistema-pedidos-1.0.0.jar` (se descarga de la sección *Releases* del repositorio).

## 3. Cómo acceder

1. Pon el archivo `.jar` en una carpeta, por ejemplo `SistemaPedidos`.
2. Abre una terminal en esa carpeta. En Windows, escribe primero `chcp 65001` para ver bien los acentos.
3. Ejecuta: `java -jar sistema-pedidos-1.0.0.jar`
4. Aparece el menú principal:

![Menú principal de la versión 1.0.0](capturas/01_menu_principal.png)

La primera vez se crea la carpeta `datos/` con la base de datos. Para probar sin capturar nada, elige la opción **13. Cargar datos de prueba**.

## 4. Pantalla principal

El menú tiene cuatro grupos: **Catálogo** (1-5), **Clientes** (6-7), **Pedidos** (8-12) y **Otros** (13 y 0). Escribe el número de la opción y presiona Enter. Los mensajes que empiezan con `[!]` indican un error; el menú sigue abierto.

## 5. Funciones principales

### 5.1 Registrar un producto (opción 3)

1. Escribe `T` para tenis o `P` para perfume.
2. Captura SKU (ej. `TEN-010`), nombre, marca, precio **sin IVA** y stock inicial.
3. Tenis: talla de 22 a 31 en medios (ej. `26.5`) y color. Perfume: mililitros (1 a 500) y concentración (`EDT`, `EDP`, `PARFUM` o `COLONIA`).

![Registro de un tenis con la opción 3 y consulta con la opción 1](capturas/02_registrar_producto.png)

### 5.2 Ver y buscar productos (opciones 1 y 2)

La opción 2 busca por parte del nombre, la marca o el SKU, sin importar mayúsculas (ej. `nike`).

### 5.3 Actualizar stock y crear variantes (opciones 4 y 5)

- Opción 4: escribe el SKU y el nuevo total de piezas.
- Opción 5: copia un producto con otra talla (tenis) u otros mililitros (perfume). La variante empieza con stock 0; después usa la opción 4.

### 5.4 Registrar cliente (opción 6)

Nombre completo, teléfono de 10 dígitos y correo (opcional, Enter para omitir). El sistema muestra el **número de cliente**; anótalo para crear pedidos. La opción 7 lista los clientes.

### 5.5 Crear un pedido (opción 8)

1. Escribe el número de cliente.
2. Escribe el SKU y la cantidad de cada producto (máximo 10 piezas por producto).
3. Deja el SKU vacío y presiona Enter para terminar.
4. El sistema muestra el detalle con subtotal, descuento, IVA y total.

**Reglas:** compras de $3,000 o más (subtotal) tienen 10 % de descuento; el IVA es 16 %. Si un producto no tiene suficiente stock, el pedido no se guarda.

![Pedido con descuento e IVA creado con la opción 8](capturas/03_crear_pedido.png)

### 5.6 Seguir un pedido (opciones 9, 10 y 11)

- Opción 9: lista pedidos (Enter = todos, o escribe un estado).
- Opción 10: detalle de un pedido.
- Opción 11: cambia el estado. Flujo: REGISTRADO → PAGADO → ENVIADO → ENTREGADO. Se puede **CANCELAR** solo si está REGISTRADO o PAGADO; al cancelar, el stock regresa.

### 5.7 Reporte de ventas (opción 12)

Muestra pedidos vendidos, total vendido y piezas por producto. No cuenta pedidos cancelados.

## 6. Ejemplo completo

1. Opción 13 (carga datos de prueba).
2. Opción 8 → cliente `1` → `TEN-001` cantidad `1` → `PER-002` cantidad `1` → Enter.
3. Resultado: total **$3,538.12** (subtotal $3,389.00, descuento $338.90, IVA $488.02).
4. Opción 11 → pedido `1` → `PAGADO`.
5. Opción 12 → aparece 1 pedido vendido por $3,538.12.

## 7. Errores frecuentes

| Mensaje | Causa | Solución |
|---|---|---|
| `'java' no se reconoce…` | Java no instalado o no está en el PATH | Instalar Java 17+ (Temurin) y abrir otra terminal |
| `[!] Escribe un número válido` | Se escribió texto donde va un número | Escribir solo dígitos |
| `[!] SKU inválido…` | SKU con espacios o muy corto | Usar 3-15 letras, números o guiones |
| `[!] Talla inválida…` | Talla fuera de 22-31 o no es medio número | Ej. 25, 25.5, 26 |
| `[!] Stock insuficiente…` | Se pidió más de lo disponible | Bajar la cantidad o actualizar stock |
| `[!] No se puede pasar un pedido de … a …` | Cambio de estado no permitido | Usar uno de los estados permitidos que se muestran |
| `[!] Ya hay un cliente registrado con el teléfono…` | Teléfono repetido | Buscar al cliente en la opción 7 |
| Acentos como `?` | Consola de Windows sin UTF-8 | Ejecutar `chcp 65001` antes |

## 8. Limitaciones conocidas

Un solo usuario a la vez; sin contraseñas; no factura ni cobra en línea. Respalda el archivo `datos/tienda.db` copiándolo con la app cerrada.
