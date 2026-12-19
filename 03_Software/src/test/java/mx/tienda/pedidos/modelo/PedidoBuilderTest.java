package mx.tienda.pedidos.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

/** Pruebas del patrón Builder y de la máquina de estados del pedido. */
class PedidoBuilderTest {

    private final Cliente cliente = new Cliente("Ana López", "7711234567", null);
    private final LineaPedido linea = new LineaPedido("PER-001", "Brisa", 2, new BigDecimal("100.00"));

    @Test
    void construyePedidoConValoresPorDefecto() {
        Pedido p = Pedido.builder().cliente(cliente).agregarLinea(linea).build();
        assertEquals(EstadoPedido.REGISTRADO, p.getEstado());
        assertEquals(2, p.totalPiezas());
        assertEquals(new BigDecimal("200.00"), linea.subtotal());
    }

    @Test
    void noPermiteConstruirSinClienteOSinLineas() {
        assertThrows(IllegalStateException.class, () -> Pedido.builder().agregarLinea(linea).build());
        assertThrows(IllegalStateException.class, () -> Pedido.builder().cliente(cliente).build());
    }

    @Test
    void lasLineasNoSePuedenModificarDesdeAfuera() {
        Pedido p = Pedido.builder().cliente(cliente).agregarLinea(linea).build();
        assertThrows(UnsupportedOperationException.class, () -> p.getLineas().add(linea));
    }

    @Test
    void estadosFinalesNoTienenSiguiente() {
        assertTrue(EstadoPedido.REGISTRADO.puedeCambiarA(EstadoPedido.CANCELADO));
        assertFalse(EstadoPedido.ENTREGADO.puedeCambiarA(EstadoPedido.CANCELADO));
        assertTrue(EstadoPedido.CANCELADO.siguientesPermitidos().isEmpty());
    }
}
