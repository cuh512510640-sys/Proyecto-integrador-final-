# Sistema de Pedidos — Tienda de Tenis y Perfumes

![CI-CD](https://github.com/cuh512510640-sys/Proyecto-integrador-final-/actions/workflows/ci-cd.yml/badge.svg)

Aplicación de consola en **Java 17 + SQLite** para registrar productos (tenis y perfumes), clientes y pedidos; calcula descuento e IVA, controla stock y estados del pedido y genera un reporte de ventas.

Práctica Integradora Final de Ingeniería de Software · Yahir Peña Hernández · Versión **v1.0.0**

## Inicio rápido

```bash
# Opción A: release (solo Java 17+)
java -jar sistema-pedidos-1.0.0.jar          # descárgalo en Releases

# Opción B: desde el código (Java 17+ y Maven)
cd 03_Software
./scripts/instalar.sh                        # Windows: scripts\instalar.bat
java -jar target/sistema-pedidos-1.0.0.jar
```

Prueba rápida sin guardar nada: `java -jar sistema-pedidos-1.0.0.jar --demo`. En el menú, la opción **13** carga datos ficticios.

Configuración, ejecución y pruebas en detalle: [03_Software/README.md](03_Software/README.md).

## Pruebas

```bash
cd 03_Software && mvn verify
```

38 pruebas JUnit (unitarias, integración con SQLite, regresión, rendimiento y seguridad) + cobertura con JaCoCo (mínimo 60 %). Se ejecutan en cada push en GitHub Actions.

## Entregables

| # | Entregable | Ubicación |
|---|---|---|
| 1 | Documentación técnica (documento integrador) | [01_Documentacion_Tecnica/01_Documento_Integrador.pdf](01_Documentacion_Tecnica/01_Documento_Integrador.pdf) · [fuente .md](01_Documentacion_Tecnica/01_Documento_Integrador.md) |
| 1.1 | Visión y planeación | [02_Vision_y_Planeacion](01_Documentacion_Tecnica/02_Vision_y_Planeacion/) |
| 1.2 | Ingeniería de requisitos (SRS, casos de uso, backlog, validación) | [03_Ingenieria_de_Requisitos](01_Documentacion_Tecnica/03_Ingenieria_de_Requisitos/) |
| 1.3-1.4 | SDD, arquitectura, UML, datos, prototipos | [04_Diseno_de_Software](01_Documentacion_Tecnica/04_Diseno_de_Software/) |
| 1.5 | Patrones, acoplamiento, cohesión, refactorización | [05_Patrones_y_Calidad_Interna](01_Documentacion_Tecnica/05_Patrones_y_Calidad_Interna/) |
| 1.6 | Liberación y mantenimiento | [06_Mantenimiento](01_Documentacion_Tecnica/06_Mantenimiento/) |
| 2 | Repositorio y CI/CD | [02_Gestion_CI_CD](02_Gestion_CI_CD/) · [ci-cd.yml](.github/workflows/ci-cd.yml) · [rollback.yml](.github/workflows/rollback.yml) |
| 3 | Producto de software | [03_Software](03_Software/) · Release `v1.0.0` |
| 4 | Manual de usuario | [04_Manual_de_Usuario/Manual_de_Usuario.pdf](04_Manual_de_Usuario/Manual_de_Usuario.pdf) |
| 5 | Registro de pruebas, trazabilidad y calidad | [05_Pruebas_y_Calidad/Registro_de_Calidad.xlsx](05_Pruebas_y_Calidad/Registro_de_Calidad.xlsx) |
| 6 | Video demostrativo | [06_Video_Demostrativo/Demostracion.mp4](06_Video_Demostrativo/Demostracion.mp4) o artefacto de la release |
| 7 | Informe de colaboración técnica | [07_Colaboracion_Tecnica/Informe_de_Colaboracion.pdf](07_Colaboracion_Tecnica/Informe_de_Colaboracion.pdf) |

## Tecnologías

Java 17 · Maven · SQLite (sqlite-jdbc) · JUnit 5 · JaCoCo · GitHub Actions · PlantUML

## Licencia

[MIT](LICENSE). Uso de IA declarado en el documento integrador (sección 7).
