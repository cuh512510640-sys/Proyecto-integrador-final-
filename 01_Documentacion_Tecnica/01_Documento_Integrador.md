# Documento integrador — Práctica Integradora Final

**Sistema de Pedidos para una Tienda de Tenis y Perfumes** · Versión del software: **v1.0.0**
**Asignatura:** Ingeniería de Software · **Estudiante:** Yahir Peña Hernández · **Fecha:** ✍️

## Índice

1. Visión, contexto y planeación
2. Ingeniería de requisitos
3. Diseño de software (SDD) y diagramas UML
4. Patrones, modularidad, acoplamiento, cohesión y refactorización
5. Liberación, operación y mantenimiento
6. CI/CD y evidencias
7. Declaración de uso de IA
8. Conclusiones individuales
9. Referencias

## 1. Visión, contexto y planeación

La tienda registra pedidos a mano, lo que causa ventas sin stock, errores de cobro y falta de seguimiento. Se desarrolló una aplicación Java de consola con base SQLite que controla catálogo, clientes, pedidos, totales y estados.

- Problema, justificación, objetivos, usuarios, alcance y restricciones: [Vision_y_Alcance](03_Ingenieria_de_Requisitos/Vision_y_Alcance.md)
- Viabilidad, metodología (Kanban + Story Points), cronograma y tecnologías: [Planeacion](02_Vision_y_Planeacion/Planeacion.md)

## 2. Ingeniería de requisitos

11 requisitos funcionales, 6 no funcionales medibles, 5 restricciones y 7 reglas de negocio. Todos con ID, origen, prioridad, criterio de aceptación y estado.

| Actividad | Documento |
|---|---|
| Identificación y obtención | [Elicitacion_y_Analisis](03_Ingenieria_de_Requisitos/Elicitacion_y_Analisis.md) |
| Análisis (MoSCoW, dependencias, conflictos, reglas) | [Elicitacion_y_Analisis](03_Ingenieria_de_Requisitos/Elicitacion_y_Analisis.md#3-análisis) |
| Modelado (12 historias, casos de uso, escenarios) | [Casos_de_Uso](03_Ingenieria_de_Requisitos/Casos_de_Uso.md) |
| Especificación | [SRS](03_Ingenieria_de_Requisitos/SRS.md) |
| Validación | [Validacion_de_Requisitos](03_Ingenieria_de_Requisitos/Validacion_de_Requisitos.md) |
| Gestión (backlog, cambios, trazabilidad) | [Backlog.xlsx](03_Ingenieria_de_Requisitos/Backlog.xlsx), [CHANGELOG](../02_Gestion_CI_CD/Registro_de_Cambios/CHANGELOG.md), hoja *Trazabilidad* de [Registro_de_Calidad.xlsx](../05_Pruebas_y_Calidad/Registro_de_Calidad.xlsx) |

## 3. Diseño

Monolito en capas con patrón Repositorio. Detalle de módulos, datos, interfaz, seguridad, patrones e infraestructura en el [SDD](04_Diseno_de_Software/SDD.md).

Diagramas (PNG + SVG + fuente PlantUML): casos de uso, clases, secuencia, actividades, máquina de estados, componentes, despliegue y paquetes en [Diagramas_UML](04_Diseno_de_Software/Diagramas_UML/); arquitectura en [Arquitectura](04_Diseno_de_Software/Arquitectura/); modelo E-R y diccionario en [Modelos_de_Datos](04_Diseno_de_Software/Modelos_de_Datos/); prototipo en [Prototipos](04_Diseno_de_Software/Prototipos/). Se excluyó el diagrama de comunicación (justificación en el SDD, sección 8).

## 4. Patrones y calidad interna

Cinco patrones creacionales aplicados al dominio (Factory Method, Abstract Factory, Singleton, Builder, Prototype), análisis de acoplamiento y cohesión de cinco componentes y la refactorización R-01 (eliminar tres dependencias circulares) con pruebas de regresión: [Patrones_y_Calidad](05_Patrones_y_Calidad_Interna/Patrones_y_Calidad.md).

## 5. Liberación, operación y mantenimiento

Versión final, respaldo, limitaciones, mantenimiento y evolución: [Liberacion_y_Mantenimiento](06_Mantenimiento/Liberacion_y_Mantenimiento.md). Despliegue: [Plan_de_Despliegue](../02_Gestion_CI_CD/Plan_de_Despliegue.md). Rollback: [Plan_de_Rollback](../02_Gestion_CI_CD/Plan_de_Rollback.md). Registro de liberación: [Registro_de_Liberacion](../02_Gestion_CI_CD/Registro_de_Liberacion.md).

## 6. CI/CD

Pipeline en [`.github/workflows/ci-cd.yml`](../.github/workflows/ci-cd.yml) con etapas de construcción, pruebas, calidad (JaCoCo ≥ 60 %), seguridad (revisión de dependencias en PR), despliegue en entorno de pruebas con prueba de humo y liberación en GitHub Releases. Rollback en [`.github/workflows/rollback.yml`](../.github/workflows/rollback.yml). Diagrama: [Diagrama_CI_CD.png](../02_Gestion_CI_CD/Diagrama_CI_CD.png). Evidencias: [Evidencias_de_Ejecucion](../02_Gestion_CI_CD/Evidencias_de_Ejecucion/README.md).

## 7. Declaración de uso de IA

Se utilizó Claude (Anthropic), un asistente de IA, durante todo el proyecto. Lo que hizo la IA, por indicación del estudiante:

- **Código y pruebas:** primera versión del código Java, las 38 pruebas JUnit, el pipeline (`ci-cd.yml` y `rollback.yml`), los diagramas PlantUML y los borradores de esta documentación. Detectó las dependencias circulares de la refactorización R-01 y escribió el cambio de la refactorización R-02 (PR #14).
- **Repositorio y pipeline:** subió el proyecto a GitHub, hizo la ejecución fallida controlada (IVA 0.15) y su corrección, creó los issues #1 a #13, abrió y unió el PR #14, publicó las versiones v1.0.0 y v1.0.1 y lanzó el rollback. Activó el *Dependency graph* del repositorio con autorización del estudiante.
- **Registros y evidencias:** llenó el CHANGELOG, el registro de liberación, el Excel de calidad con los resultados reales del pipeline y las capturas de las evidencias. Ejecutó las pruebas manuales CP22 y CP23 con el JAR de la release y generó las capturas de consola del manual y los PDF.
- **Tablero:** movió las tarjetas del tablero de Trello y les agregó los enlaces a los issues y a las ejecuciones.

Todo lo anterior se verificó con resultados reales: ejecuciones de GitHub Actions en verde (y en rojo en la falla controlada), la release publicada con su SHA-256 y la ejecución del JAR en Windows.

✍️ Describir qué revisaste tú y cómo lo verificaste (por ejemplo: leí cada clase, revisé el PR #14, probé el menú, comparé los totales con la calculadora). La entrevista, la validación de requisitos, el video, la revisión del compañero y las aportaciones de colaboración son trabajo del estudiante.

## 8. Conclusiones individuales ✍️

_Escribir en primera persona (media página): qué aprendiste al integrar requisitos, diseño, pruebas y CI/CD; qué fue lo más difícil; qué harías diferente; cómo te sirve en tu trabajo o en la tienda._

## 9. Referencias

Anderson, D. J. (2010). *Kanban: Successful evolutionary change for your technology business*. Blue Hole Press.

Fowler, M. (2018). *Refactoring: Improving the design of existing code* (2.ª ed.). Addison-Wesley.

Gamma, E., Helm, R., Johnson, R., & Vlissides, J. (1994). *Design patterns: Elements of reusable object-oriented software*. Addison-Wesley.

GitHub. (s. f.). *GitHub Actions documentation*. https://docs.github.com/actions

IEEE. (2009). *IEEE standard for information technology—Systems design—Software design descriptions* (IEEE Std 1016-2009). https://doi.org/10.1109/IEEESTD.2009.5167255

ISO/IEC/IEEE. (2018). *Systems and software engineering—Life cycle processes—Requirements engineering* (ISO/IEC/IEEE 29148:2018).

Sommerville, I. (2016). *Software engineering* (10.ª ed.). Pearson.

SQLite. (s. f.). *SQLite documentation*. https://www.sqlite.org/docs.html
