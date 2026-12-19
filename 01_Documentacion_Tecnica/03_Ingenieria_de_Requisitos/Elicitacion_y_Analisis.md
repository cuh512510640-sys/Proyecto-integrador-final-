# Registro de obtención (elicitación) y análisis de requisitos

> **Importante:** las secciones marcadas con ✍️ deben llenarse con lo que realmente se hizo y se obtuvo. No inventar respuestas.

## 1. Identificación de necesidades y partes interesadas

Partes interesadas: vendedor, encargado de tienda, clientes, docente y desarrollador (ver [Vision_y_Alcance.md](Vision_y_Alcance.md)). Necesidades detectadas al inicio: controlar stock, cobrar sin errores, saber el estado de cada pedido y ver qué se vende más.

## 2. Técnicas utilizadas

| ID | Técnica | Con quién / sobre qué | Fecha | Evidencia |
|---|---|---|---|---|
| E-01 | Entrevista semiestructurada | ✍️ Encargado o vendedor de la tienda (usuario real o simulado; indicarlo) | ✍️ | ✍️ notas o audio con permiso |
| O-01 | Observación del proceso de venta | ✍️ Cómo se toma y registra un pedido hoy | ✍️ | ✍️ fotos sin datos personales |
| D-01 | Análisis documental | ✍️ Notas/tickets de pedidos anteriores (sin datos personales) | ✍️ | ✍️ |

### 2.1 Guion de la entrevista E-01

1. ¿Cómo registran hoy un pedido, paso a paso?
2. ¿Qué datos piden al cliente?
3. ¿Qué productos venden y qué datos los distinguen (talla, color, mililitros, concentración)?
4. ¿Cómo saben cuánto stock queda? ¿Les ha pasado vender algo que ya no había?
5. ¿Manejan descuentos? ¿Desde qué monto y de cuánto?
6. ¿Los precios incluyen IVA?
7. ¿Qué pasos sigue un pedido después de registrarse (pago, envío, entrega)?
8. ¿Qué pasa cuando un cliente cancela? ¿Se puede cancelar después de enviar?
9. ¿Cuántas piezas del mismo producto suele llevar un cliente como máximo?
10. ¿Qué información les gustaría ver al final del día o del mes?
11. ¿En qué computadora lo usarían y con qué sistema operativo?

### 2.2 Resultados obtenidos ✍️

| Pregunta | Respuesta resumida | Requisito o regla que generó |
|---|---|---|
| 1 | ✍️ | RF-05 |
| 4 | ✍️ | RF-03, RN-04 |
| 5 | ✍️ | RN-01 |
| … | ✍️ | … |

## 3. Análisis

### 3.1 Clasificación y prioridad (MoSCoW)

- **Must:** RF-01 a RF-06, RNF-01, RNF-03, RNF-04, RNF-06 (sin ellos no hay proceso de venta).
- **Should:** RF-07 a RF-09, RNF-02, RNF-05.
- **Could:** RF-10, RF-11.
- **Won't (esta versión):** pagos en línea, facturación, tienda web, inicio de sesión.

### 3.2 Dependencias

- RF-05 depende de RF-01 (productos) y RF-04 (clientes).
- RF-06 depende de RF-05. RF-07/RF-08 dependen de RF-05. RF-10 depende de RF-05 y RF-08.
- RF-11 depende de RF-01.

### 3.3 Conflictos detectados y cómo se resolvieron

| Conflicto | Resolución |
|---|---|
| Se quiere permitir cancelar siempre vs. no perder mercancía ya enviada | RN-06: solo se cancela antes de ENVIADO |
| Descuento automático vs. margen de ganancia | RN-01: solo desde $3,000 y fijo en 10 % (configurable en código en una sola constante) |
| Registrar cada talla como producto aparte es tardado | RF-11: crear variantes por copia (patrón Prototype) |

### 3.4 Viabilidad

Técnica: Java y SQLite son conocidos y gratuitos. Económica: costo $0. Operativa: la interfaz de consola es simple y corre en cualquier PC con Java.

### 3.5 Reglas de negocio

RN-01 a RN-07, detalladas en el [SRS](SRS.md#4-reglas-de-negocio).

## 4. Modelado

- Historias de usuario y casos de uso: [Casos_de_Uso.md](Casos_de_Uso.md).
- Prototipo de pantallas: [Prototipos](../04_Diseno_de_Software/Prototipos/Prototipo_Consola.md).
