# Patrones, modularidad, acoplamiento, cohesión y refactorización

## 1. Patrones de diseño implementados

Este proyecto integra los cinco patrones creacionales de la actividad previa del curso, ahora aplicados al dominio de la tienda.

### 1.1 Factory Method — `fabrica/CreadorProducto.java`

- **Problema:** crear tenis o perfumes requiere validaciones distintas; sin el patrón, cada lugar que crea productos tendría `if (categoria == TENIS) … else …`.
- **Estructura:** `CreadorProducto` (creador abstracto) define `crear()`, que valida los datos comunes y llama al método fábrica `crearProducto()`. `CreadorTenis` y `CreadorPerfume` lo implementan.
- **Beneficio:** agregar una categoría (por ejemplo, gorras) es crear una subclase, sin modificar las existentes (principio abierto/cerrado).
- **Pruebas:** CP01, CP02, CP03.

### 1.2 Abstract Factory — `repositorio/FabricaRepositorios.java`

- **Problema:** los tres repositorios deben ser de la misma familia (todos SQLite o todos en memoria).
- **Estructura:** interfaz `FabricaRepositorios` con `productos()`, `clientes()`, `pedidos()`; implementaciones `FabricaRepositoriosSQLite` y `FabricaRepositoriosMemoria`. La elección se hace en `Configuracion.crearFabrica()`.
- **Beneficio:** los servicios dependen de interfaces (inversión de dependencias); las pruebas usan memoria y la app usa SQLite sin cambiar los servicios.

### 1.3 Singleton — `repositorio/sqlite/ConexionBD.java`

- **Problema:** toda la app debe usar la misma ruta de base de datos y crear el esquema una sola vez.
- **Estructura:** constructor privado, `getInstancia()` sincronizado, método `abrir()` que entrega conexiones.
- **Precaución:** el estado global dificulta pruebas en paralelo; por eso solo guarda configuración y las pruebas la reconfiguran con un archivo temporal.

### 1.4 Builder — `modelo/Pedido.java` (`Pedido.Builder`)

- **Problema:** un pedido tiene cliente, varias líneas, fecha, estado y cuatro importes; un constructor con 9 parámetros es fácil de usar mal.
- **Estructura:** métodos encadenados (`cliente()`, `agregarLinea()`, `totales()`) y `build()`, que valida que haya cliente y al menos una línea. El pedido resultante tiene líneas inmodificables.

### 1.5 Prototype — `modelo/Producto.clonar()`

- **Problema:** el mismo modelo de tenis se vende en varias tallas; capturar todo otra vez es lento y propenso a errores.
- **Estructura:** `Producto implements Cloneable`; `clonar(nuevoSku)` copia el objeto, pone stock en 0 y reinicia el id. Lo usa `CatalogoServicio.crearVariante()` (RF-11, CP15).

## 2. Acoplamiento y cohesión

| Componente | Responsabilidad | Dependencias | Cohesión | Acoplamiento | Oportunidad de mejora |
|---|---|---|---|---|---|
| `CalculadoraTotales` | Solo calcular importes del pedido | `LineaPedido` | **Alta (funcional):** todo el código trata de un cálculo | **Bajo:** solo recibe datos | Leer tasas de un archivo de configuración |
| `PedidoServicio` | Coordinar el caso de uso "pedido" | Interfaces de repositorio, `CalculadoraTotales`, `ClienteServicio` | **Alta:** todas sus operaciones son del ciclo del pedido | **Medio:** depende de interfaces, pero **crea internamente** `ClienteServicio` (dependencia oculta) | **R-02:** recibir `ClienteServicio` por constructor |
| `MenuConsola` | Entrada/salida de texto | Los tres servicios, `DatosProducto`, modelo | **Media (comunicacional):** muchas opciones distintas en una clase | **Medio:** conoce varios servicios, pero no conoce SQL ni reglas | Separar en una clase por submenú si crece |
| `ProductoRepositorioSQLite` | Traducir productos ↔ filas | `ConexionBD`, modelo | **Alta** | **Bajo** hacia el negocio (implementa interfaz) | Usar un pool de conexiones si hubiera más usuarios |
| `Validador` | Reglas de formato y rango | `ValidacionException` | **Alta (lógica)** | **Bajo** | — |

Principios aplicados: responsabilidad única (cada servicio un caso de uso, cálculo aparte), abierto/cerrado (Factory Method), inversión de dependencias (servicios → interfaces), DRY (validaciones en un solo lugar), y dependencias sin ciclos entre paquetes (RNF-05).

## 3. Refactorización R-01: eliminar dependencias circulares entre paquetes

**Motivo:** al dibujar el diagrama de paquetes de la primera versión se encontraron **tres ciclos**. Los ciclos hacen que un cambio en un paquete obligue a revisar el otro y contradicen el estilo en capas.

| Ciclo (antes) | Causa | Cambio (después) |
|---|---|---|
| `servicio` ⇄ `fabrica` | `Validador` vivía en `servicio` y lo usaba `fabrica` | `Validador` se movió al paquete nuevo `validacion` |
| `repositorio` ⇄ `memoria`/`sqlite` | El método estático `FabricaRepositorios.segunModo()` creaba las implementaciones dentro de la interfaz | La elección se movió a `Configuracion.crearFabrica()` (punto de arranque) |
| `ui` ⇄ raíz | `MenuConsola` llamaba a `Configuracion.version()` | La versión se pasa por el constructor de `MenuConsola` |

**Antes:** ![antes](R-01_paquetes_antes.png) **Después:** [08_paquetes.png](../04_Diseno_de_Software/Diagramas_UML/08_paquetes.png)

Código antes (fragmento de `FabricaRepositorios`):

```java
public interface FabricaRepositorios {
    ProductoRepositorio productos(); ClienteRepositorio clientes(); PedidoRepositorio pedidos();
    static FabricaRepositorios segunModo(String modo) {          // la interfaz conocía sus implementaciones
        if ("memoria".equalsIgnoreCase(modo)) return new FabricaRepositoriosMemoria();
        return new FabricaRepositoriosSQLite();
    }
}
```

Después: la interfaz solo declara los tres métodos y `Configuracion.crearFabrica(modo)` decide la familia.

**Pruebas de regresión:** las pruebas automatizadas que no usan SQLite se ejecutaron antes (35, todas aprobadas) y después del cambio (36, todas aprobadas; entre ambas corridas se agregó `DatosDePruebaTest`). La prueba `FabricaYSingletonTest` se actualizó para usar `Configuracion.crearFabrica`. Las pruebas con SQLite real (CP19, CP20) se verifican en el pipeline: la [primera ejecución en GitHub Actions](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/actions/runs/50536730934) corrió las 38 pruebas (incluidas CP19 y CP20) sin fallas.

**Nota de transparencia:** R-01 se hizo durante el desarrollo inicial con apoyo de IA (declarado en el documento integrador), antes de subir el código al repositorio.

## 4. Refactorización R-02 (hecha en el PR #14)

- **Problema:** `PedidoServicio` crea `new ClienteServicio(fabrica.clientes())` dentro de su constructor (dependencia oculta, acoplamiento a una clase concreta).
- **Cambio:** recibir `ClienteServicio` como parámetro del constructor; `App`, `MenuConsola` y las pruebas lo pasan.
- **Regresión:** el pipeline debe pasar las mismas pruebas antes y después.
- **Evidencia:** [PR #14](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/pull/14), commit [`67049d7`](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/commit/67049d7), [ejecución del pipeline en verde](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/actions/runs/50546631270). Registrado como CC-03 en `Registro_de_Cambios`.
