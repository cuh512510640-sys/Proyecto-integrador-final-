package mx.tienda.pedidos.servicio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import mx.tienda.pedidos.modelo.LineaPedido;

/**
 * Calcula los importes de un pedido. Está separada de PedidoServicio para que
 * las reglas de cobro se prueben solas y se cambien en un solo lugar.
 *
 * RN-01: 10 % de descuento si el subtotal es de $3,000 o más.
 * RN-02: IVA de 16 % sobre (subtotal - descuento).
 */
public class CalculadoraTotales {

    public static final BigDecimal UMBRAL_DESCUENTO = new BigDecimal("3000.00");
    public static final BigDecimal TASA_DESCUENTO = new BigDecimal("0.10");
    public static final BigDecimal TASA_IVA = new BigDecimal("0.16");

    /** Resultado del cálculo. */
    public record Totales(BigDecimal subtotal, BigDecimal descuento, BigDecimal iva, BigDecimal total) {
    }

    public Totales calcular(List<LineaPedido> lineas) {
        BigDecimal subtotal = lineas.stream()
                .map(LineaPedido::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal descuento = subtotal.compareTo(UMBRAL_DESCUENTO) >= 0
                ? subtotal.multiply(TASA_DESCUENTO)
                : BigDecimal.ZERO;

        BigDecimal base = subtotal.subtract(descuento);
        BigDecimal iva = base.multiply(TASA_IVA);
        BigDecimal total = base.add(iva);

        return new Totales(redondear(subtotal), redondear(descuento), redondear(iva), redondear(total));
    }

    private static BigDecimal redondear(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP);
    }
}
