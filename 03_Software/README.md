# 03_Software — Código del Sistema de Pedidos

## Estructura

```
03_Software/
├── pom.xml                    Construcción con Maven (versión 1.0.0)
├── src/main/java/mx/tienda/pedidos/
│   ├── App.java               Arranque (--version, --demo, --config)
│   ├── Configuracion.java     Lee config y elige la fábrica de repositorios
│   ├── ui/                    Menú de consola
│   ├── servicio/              Casos de uso y reglas de negocio
│   ├── fabrica/               Factory Method de productos
│   ├── validacion/            Validación de entradas
│   ├── modelo/                Entidades (Producto, Pedido con Builder, ...)
│   ├── excepciones/           Errores previsibles
│   └── repositorio/           Interfaces + sqlite/ (Singleton) + memoria/
├── src/main/resources/        version.properties (lo llena Maven)
├── src/test/java/             38 pruebas JUnit 5
├── config/                    app.properties.example
├── database/                  schema.sql (se empaqueta en el JAR)
└── scripts/                   instalar, desplegar, verificar, rollback
```

## Instalar y ejecutar desde el código

Requisitos: Java 17+ y Maven 3.8+.

```bash
cd 03_Software
./scripts/instalar.sh          # Windows: scripts\instalar.bat
java -jar target/sistema-pedidos-1.0.0.jar
```

## Ejecutar desde la release

Descargar `sistema-pedidos-1.0.0.jar` de *Releases* y ejecutar `java -jar sistema-pedidos-1.0.0.jar`.

## Configuración

`config/app.properties` (copiar de `app.properties.example`):

| Clave | Valores | Por defecto |
|---|---|---|
| `modo` | `sqlite` o `memoria` | `sqlite` |
| `bd.ruta` | ruta del archivo de base | `datos/tienda.db` |

Otra ruta: `java -jar sistema-pedidos-1.0.0.jar --config otra/ruta.properties`.

## Pruebas

```bash
mvn verify        # pruebas + reporte de cobertura en target/site/jacoco/index.html
java -jar target/sistema-pedidos-1.0.0.jar --demo   # prueba de humo del flujo completo
```

## Base de datos

SQLite en un archivo. El esquema (`database/schema.sql`) se aplica solo al abrir la base. Para cargar datos ficticios: opción 13 del menú.
