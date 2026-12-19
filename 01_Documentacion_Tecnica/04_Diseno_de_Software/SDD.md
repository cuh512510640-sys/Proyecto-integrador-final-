# Documento de Diseño de Software (SDD)

**Sistema:** Sistema de Pedidos · **Versión:** v1.0.0 · Basado en IEEE 1016.

## 1. Arquitectura y estilo arquitectónico

**Estilo:** monolito en **capas** (presentación → negocio → acceso a datos), con el patrón **Repositorio** para aislar la base de datos.

![Arquitectura](Arquitectura/arquitectura_capas.png)

**Justificación:**

- Es una aplicación para una sola tienda y un solo equipo: microservicios o SOA agregarían complejidad sin beneficio.
- Las capas separan responsabilidades: la consola no sabe de SQL y las reglas de negocio no saben si los datos están en SQLite o en memoria.
- Gracias a las interfaces de repositorio, la capa de negocio se prueba sin base de datos (más rápido) y en el futuro se puede cambiar SQLite por otra base sin tocar los servicios.
- Se descartó MVC web porque el alcance no incluye interfaz web (R-03).

## 2. Módulos, responsabilidades e interfaces

| Paquete | Responsabilidad | Interfaces / clases clave | Depende de |
|---|---|---|---|
| `mx.tienda.pedidos` (raíz) | Arranque, configuración y armado de la app | `App`, `Configuracion` | ui, servicio, repositorio |
| `ui` | Leer datos del usuario y mostrar resultados | `MenuConsola` | servicio, fabrica, modelo |
| `servicio` | Casos de uso y reglas de negocio | `CatalogoServicio`, `ClienteServicio`, `PedidoServicio`, `CalculadoraTotales` | fabrica, validacion, repositorio, modelo |
| `fabrica` | Crear productos válidos | `CreadorProducto` (Factory Method) | validacion, modelo |
| `validacion` | Reglas de formato y rango de entradas | `Validador` | excepciones |
| `modelo` | Entidades del dominio | `Producto`, `Tenis`, `Perfume`, `Cliente`, `Pedido`, `EstadoPedido` | — |
| `repositorio` | Contratos de acceso a datos | `FabricaRepositorios`, `ProductoRepositorio`, `ClienteRepositorio`, `PedidoRepositorio` | modelo |
| `repositorio.sqlite` | Implementación con SQLite | `ConexionBD` (Singleton), `*RepositorioSQLite` | repositorio, modelo |
| `repositorio.memoria` | Implementación en memoria (pruebas, demo) | `*RepositorioMemoria` | repositorio, modelo |
| `excepciones` | Errores previsibles del negocio | `TiendaException` y subclases | modelo |

**Comunicación:** llamadas a métodos dentro del mismo proceso. La UI llama a servicios; los servicios llaman a repositorios por su interfaz; los repositorios SQLite usan JDBC. Los errores previsibles viajan como excepciones `TiendaException` y la UI las muestra.

Diagramas: [componentes](Diagramas_UML/06_componentes.png), [paquetes](Diagramas_UML/08_paquetes.png), [clases](Diagramas_UML/02_clases.png), [secuencia](Diagramas_UML/03_secuencia_crear_pedido.png).

## 3. Diseño de datos y persistencia

- Base SQLite en un archivo (`datos/tienda.db` por defecto). El esquema está en [`03_Software/database/schema.sql`](../../03_Software/database/schema.sql) y se crea solo al primer uso.
- **Herencia en una sola tabla** para productos: la tabla `productos` tiene columnas de tenis y de perfume y una columna `categoria`. Es más simple que dos tablas y suficiente para dos categorías.
- Importes guardados como texto decimal exacto (`BigDecimal`) para no perder centavos.
- Las líneas del pedido guardan el **precio del momento** de la venta: si luego cambia el precio, los pedidos viejos no cambian.
- El pedido y sus líneas se guardan en **una transacción** (si algo falla, no queda un pedido a medias).
- Modelo E-R: [modelo_entidad_relacion.png](Modelos_de_Datos/modelo_entidad_relacion.png). Diccionario: [Diccionario_de_Datos.md](Modelos_de_Datos/Diccionario_de_Datos.md).

## 4. Interfaz de usuario

Menú de consola numerado agrupado en Catálogo, Clientes, Pedidos y Otros. Cada error se muestra con `[!]` y el menú continúa. Prototipo y pantallas: [Prototipo_Consola.md](Prototipos/Prototipo_Consola.md).

## 5. Seguridad

| Riesgo | Control aplicado |
|---|---|
| Inyección SQL | 100 % de consultas con `PreparedStatement` (RNF-06, prueba CP20). |
| Datos inválidos o maliciosos | Validación centralizada en `Validador` y `CreadorProducto` antes de guardar. |
| Credenciales en el repositorio | No se usan; SQLite local sin contraseña. `config/app.properties` está en `.gitignore`. |
| Datos personales | Solo nombre, teléfono y correo opcional; datos de prueba ficticios. |
| Dependencias vulnerables | `dependency-review-action` en cada PR. |
| Integridad de la release | Se publica el SHA-256 del JAR. |

Limitación: no hay usuarios con contraseña (fuera de alcance); cualquiera con acceso a la PC puede usar el sistema.

## 6. Patrones implementados

| Patrón | Dónde | Problema que resuelve |
|---|---|---|
| Factory Method | `fabrica/CreadorProducto` y subclases | Crear tenis o perfumes con sus validaciones sin `if` repartidos. |
| Abstract Factory | `repositorio/FabricaRepositorios` | Usar siempre una familia coherente de repositorios (SQLite o memoria). |
| Singleton | `repositorio/sqlite/ConexionBD` | Una sola configuración de base de datos y esquema creado una vez. |
| Builder | `modelo/Pedido.Builder` | Construir pedidos con muchos datos y validar que estén completos. |
| Prototype | `modelo/Producto.clonar()` | Crear variantes de producto (otra talla o ml) copiando el original. |
| Repositorio | `repositorio/*` | Separar reglas de negocio del almacenamiento. |

Análisis completo: [Patrones_y_Calidad.md](../05_Patrones_y_Calidad_Interna/Patrones_y_Calidad.md).

## 7. Infraestructura y entorno de despliegue

- **Ejecución:** cualquier PC con Java 17+ (Windows o Linux). Un solo JAR con el driver de SQLite incluido.
- **CI/CD:** GitHub Actions en `ubuntu-latest` con Temurin 17.
- **Entorno de pruebas:** carpeta `despliegue/` creada por `scripts/desplegar.sh` (en el runner o en local).
- **Distribución:** GitHub Releases.
- Diagrama: [07_despliegue.png](Diagramas_UML/07_despliegue.png).

## 8. Diagramas incluidos y excluidos

| Diagrama | Incluido | Relación |
|---|---|---|
| Casos de uso | Sí | RF-01 a RF-11 |
| Clases | Sí | Estructura y patrones |
| Actividades | Sí (crear pedido) | RF-05, RF-06 |
| Secuencia | Sí (crear pedido) | RF-05, RF-06 |
| Máquina de estados | Sí (pedido) | RF-07, RF-08 |
| Componentes | Sí | Arquitectura |
| Despliegue | Sí | RNF-04, CI/CD |
| Paquetes | Sí | RNF-05 (sin ciclos) |
| Comunicación | **No** | Muestra la misma interacción que el diagrama de secuencia (mismos participantes y mensajes); repetirla no aporta información nueva. |

Fuentes editables: archivos `.puml` (PlantUML) junto a cada imagen.
