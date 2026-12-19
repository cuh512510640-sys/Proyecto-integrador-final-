package mx.tienda.pedidos.servicio;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Resumen de ventas (RF-10). No cuenta pedidos cancelados.
 *
 * @param pedidosVendidos  pedidos que no están cancelados
 * @param totalVendido     suma de totales (con IVA)
 * @param piezasPorSku     piezas vendidas por SKU, de mayor a menor
 */
public record ReporteVentas(int pedidosVendidos, BigDecimal totalVendido, Map<String, Integer> piezasPorSku) {
}
