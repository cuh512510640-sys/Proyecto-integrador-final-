package mx.tienda.pedidos.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import mx.tienda.pedidos.modelo.LineaPedido;

/** Pruebas unitarias de RF-06, RN-01 y RN-02. */
class CalculadoraTotalesTest {

    private final CalculadoraTotales calc = new CalculadoraTotales();

    private static LineaPedido linea(String precio, int cantidad) {
        return new LineaPedido("TEN-001", "Producto", cantidad, new BigDecimal(precio));
    }

    @Test
    void CP06_sinDescuentoCuandoSubtotalEsMenorA3000() {
        CalculadoraTotales.Totales t = calc.calcular(List.of(linea("2999.99", 1)));
        assertEquals(new BigDecimal("2999.99"), t.subtotal());
        assertEquals(new BigDecimal("0.00"), t.descuento());
        assertEquals(new BigDecimal("480.00"), t.iva());
        assertEquals(new BigDecimal("3479.99"), t.total());
    }

    @Test
    void CP07_descuentoDe10PorCientoJustoEnElLimiteDe3000() {
        CalculadoraTotales.Totales t = calc.calcular(List.of(linea("1500.00", 2)));
        assertEquals(new BigDecimal("3000.00"), t.subtotal());
        assertEquals(new BigDecimal("300.00"), t.descuento());
        assertEquals(new BigDecimal("432.00"), t.iva());
        assertEquals(new BigDecimal("3132.00"), t.total());
    }

    @Test
    void sumaVariasLineasYRedondeaADosDecimales() {
        CalculadoraTotales.Totales t = calc.calcular(List.of(linea("2499.00", 1), linea("890.00", 1)));
        assertEquals(new BigDecimal("3389.00"), t.subtotal());
        assertEquals(new BigDecimal("338.90"), t.descuento());
        assertEquals(new BigDecimal("488.02"), t.iva());
        assertEquals(new BigDecimal("3538.12"), t.total());
    }
}
