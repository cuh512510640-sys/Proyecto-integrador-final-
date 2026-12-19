# Planeación del proyecto

Visión, problema, objetivos, usuarios y alcance: [Vision_y_Alcance.md](../03_Ingenieria_de_Requisitos/Vision_y_Alcance.md).

## 1. Análisis básico de viabilidad

| Tipo | Análisis | Resultado |
|---|---|---|
| Técnica | Java 17, Maven y SQLite son tecnologías vistas en el curso, estables y documentadas. | Viable |
| Económica | Todas las herramientas son gratuitas (JDK, Maven, SQLite, GitHub, GitHub Actions para repositorio público). Costo: $0. | Viable |
| Operativa | La tienda ya tiene una computadora; solo requiere instalar Java. La consola es sencilla para el flujo diario. | Viable |
| Tiempo | 37 Story Points estimados en 4 iteraciones. | Viable con alcance acotado (sin web ni facturación) |

## 2. Metodología: Kanban con estimación en Story Points

**Justificación:** es un proyecto individual con requisitos que se fueron aclarando, sin un equipo para ceremonias de Scrum. Kanban permite ver el flujo de trabajo, limitar el trabajo en curso y entregar de forma continua, lo que encaja con CI/CD. Los Story Points (usados en una actividad previa del curso) ayudan a estimar y a dividir en iteraciones.

**Cómo se aplicó:**

- Tablero con columnas: Backlog → Por hacer → En progreso (límite WIP = 2) → En revisión (PR) → Hecho.
- Cada historia de usuario es una tarjeta enlazada con su *issue* de GitHub.
- Una tarjeta pasa a "Hecho" solo si su PR pasó el pipeline (definición de terminado).
- **Evidencia:** enlace al tablero: https://trello.com/b/W1CrZreU/pif-sistema-de-pedidos-tienda-de-tenis-y-perfumes · issues de GitHub: https://github.com/cuh512510640-sys/Proyecto-integrador-final-/issues · ✍️ capturas en `Evidencias/`.

## 3. Cronograma por iteraciones

| Iteración | Historias | SP | Fechas ✍️ | Entregable |
|---|---|---|---|---|
| 1. Base y catálogo | HU-01, HU-02, HU-03, HU-11 | 11 | ✍️ | Catálogo con patrones Factory Method y Prototype |
| 2. Clientes y pedidos | HU-04, HU-05, HU-06 | 11 | ✍️ | Crear pedidos con totales (Builder) |
| 3. Estados y reportes | HU-07, HU-08, HU-09, HU-10 | 10 | ✍️ | Ciclo de vida del pedido, reporte, refactorización R-01 |
| 4. CI/CD y liberación | HU-12 | 5 | ✍️ | Pipeline, release v1.0.0, rollback, documentación |

## 4. Tecnologías y justificación

| Tecnología | Uso | Por qué se eligió |
|---|---|---|
| Java 17 (LTS) | Lenguaje | Orientado a objetos (permite aplicar los patrones del curso), multiplataforma, versión con soporte largo. Reutiliza el proyecto de patrones creacionales. |
| Maven | Construcción y dependencias | Estándar en Java, se integra directo con GitHub Actions. |
| SQLite (sqlite-jdbc) | Persistencia | Base de datos en un archivo, sin servidor ni configuración: ideal para una tienda pequeña. |
| JUnit 5 | Pruebas automatizadas | Estándar de pruebas en Java. |
| JaCoCo | Cobertura | Mide cobertura y puede bloquear el pipeline si baja del mínimo. |
| Git + GitHub | Control de versiones, issues, PR, releases | Gratuito y con CI/CD integrado. |
| GitHub Actions | CI/CD | Gratuito para repositorios públicos, configuración en YAML dentro del repo. |
| PlantUML | Diagramas UML | Diagramas como texto: se versionan junto al código. |
