package mx.tienda.pedidos.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import mx.tienda.pedidos.excepciones.NoEncontradoException;
import mx.tienda.pedidos.excepciones.StockInsuficienteException;
import mx.tienda.pedidos.excepciones.TransicionInvalidaException;
import mx.tienda.pedidos.excepciones.ValidacionException;
import mx.tienda.pedidos.fabrica.DatosProducto;
import mx.tienda.pedidos.modelo.Categoria;
import mx.tienda.pedidos.modelo.EstadoPedido;
import mx.tienda.pedidos.modelo.Pedido;
import mx.tienda.pedidos.repositorio.FabricaRepositorios;
import mx.tienda.pedidos.repositorio.memoria.FabricaRepositoriosMemoria;

/**
 * Pruebas de integración de servicios (catálogo + clientes + pedidos) en
 * memoria: RF-05 a RF-10, RN-03 a RN-06 y RNF-02. También sirven como
 * pruebas de regresión de las refactorizaciones R-01 y R-02.
 */
class PedidoServicioTest {

    private CatalogoServicio catalogo;
    private PedidoServicio pedidos;
    private int clienteId;

    @BeforeEach
    void preparar() {
        FabricaRepositorios fabrica = new FabricaRepositoriosMemoria();
        catalogo = new CatalogoServicio(fabrica.productos());
        ClienteServicio clientes = new ClienteServicio(fabrica.clientes());
        pedidos = new PedidoServicio(fabrica, clientes, new CalculadoraTotales());

        catalogo.registrar(Categoria.TENIS,
                DatosProducto.tenis("TEN-001", "Air Runner", "Nike", new BigDecimal("2499.00"), 3, 26.5, "Blanco"));
        catalogo.registrar(Categoria.PERFUME,
                DatosProducto.perfume("PER-002", "Brisa Fresca", "Citrus", new BigDecimal("890.00"), 15, 50, "EDT"));
        clienteId = clientes.registrar("Ana López", "7711234567", null).getId();
    }

    private static Map<String, Integer> carrito(Object... skuCantidad) {
        Map<String, Integer> m = new LinkedHashMap<>();
        for (int i = 0; i < skuCantidad.length; i += 2) {
            m.put((String) skuCantidad[i], (Integer) skuCantidad[i + 1]);
        }
        return m;
    }

    @Test
    void CP10_creaPedidoCalculaTotalesYDescuentaStock() {
        Pedido p = pedidos.crearPedido(clienteId, carrito("TEN-001", 1, "PER-002", 1));

        assertEquals(1, p.getId());
        assertEquals(EstadoPedido.REGISTRADO, p.getEstado());
        assertEquals(new BigDecimal("3538.12"), p.getTotal());
        assertEquals(2, catalogo.obtener("TEN-001").getStock());
        assertEquals(14, catalogo.obtener("PER-002").getStock());
    }

    @Test
    void CP11_stockInsuficienteNoModificaNada() {
        assertThrows(StockInsuficienteException.class,
                () -> pedidos.crearPedido(clienteId, carrito("PER-002", 2, "TEN-001", 4)));
        assertEquals(15, catalogo.obtener("PER-002").getStock(), "No debe descontar parcialmente");
        assertEquals(0, pedidos.listar().size());
    }

    @Test
    void CP12_rechazaCantidadFueraDeRangoYPedidoVacio() {
        assertThrows(ValidacionException.class, () -> pedidos.crearPedido(clienteId, carrito("PER-002", 11)));
        assertThrows(ValidacionException.class, () -> pedidos.crearPedido(clienteId, carrito("PER-002", 0)));
        assertThrows(ValidacionException.class, () -> pedidos.crearPedido(clienteId, carrito()));
        assertEquals(10, pedidos.crearPedido(clienteId, carrito("PER-002", 10)).totalPiezas());
    }

    @Test
    void rechazaClienteOProductoInexistente() {
        assertThrows(NoEncontradoException.class, () -> pedidos.crearPedido(99, carrito("PER-002", 1)));
        assertThrows(NoEncontradoException.class, () -> pedidos.crearPedido(clienteId, carrito("XXX-999", 1)));
    }

    @Test
    void CP13_sigueElFlujoDeEstadosHastaEntregado() {
        int id = pedidos.crearPedido(clienteId, carrito("PER-002", 1)).getId();
        pedidos.cambiarEstado(id, EstadoPedido.PAGADO);
        pedidos.cambiarEstado(id, EstadoPedido.ENVIADO);
        assertEquals(EstadoPedido.ENTREGADO, pedidos.cambiarEstado(id, EstadoPedido.ENTREGADO).getEstado());
        assertEquals(1, pedidos.listarPorEstado(EstadoPedido.ENTREGADO).size());
    }

    @Test
    void CP14_rechazaTransicionesNoPermitidas() {
        int id = pedidos.crearPedido(clienteId, carrito("PER-002", 1)).getId();
        assertThrows(TransicionInvalidaException.class, () -> pedidos.cambiarEstado(id, EstadoPedido.ENVIADO));
        pedidos.cambiarEstado(id, EstadoPedido.PAGADO);
        pedidos.cambiarEstado(id, EstadoPedido.ENVIADO);
        assertThrows(TransicionInvalidaException.class, () -> pedidos.cambiarEstado(id, EstadoPedido.CANCELADO));
    }

    @Test
    void CP16_cancelarDevuelveElStock() {
        int id = pedidos.crearPedido(clienteId, carrito("TEN-001", 2)).getId();
        assertEquals(1, catalogo.obtener("TEN-001").getStock());
        pedidos.cambiarEstado(id, EstadoPedido.CANCELADO);
        assertEquals(3, catalogo.obtener("TEN-001").getStock());
    }

    @Test
    void CP17_reporteNoCuentaPedidosCancelados() {
        pedidos.crearPedido(clienteId, carrito("PER-002", 2));
        int cancelado = pedidos.crearPedido(clienteId, carrito("TEN-001", 1)).getId();
        pedidos.cambiarEstado(cancelado, EstadoPedido.CANCELADO);

        ReporteVentas r = pedidos.reporteVentas();
        assertEquals(1, r.pedidosVendidos());
        assertEquals(new BigDecimal("2064.80"), r.totalVendido());
        assertEquals(Map.of("PER-002", 2), r.piezasPorSku());
        assertEquals(2, pedidos.listarPorCliente(clienteId).size());
    }

    @Test
    void CP18_rnf02_pedidoDeDiezLineasConMilProductosEnMenosDe500ms() {
        for (int i = 0; i < 1000; i++) {
            catalogo.registrar(Categoria.PERFUME, DatosProducto.perfume(String.format("P-%04d", i),
                    "Perfume " + i, "Marca", new BigDecimal("100.00"), 50, 100, "EDT"));
        }
        Map<String, Integer> diez = new LinkedHashMap<>();
        for (int i = 0; i < 10; i++) {
            diez.put(String.format("P-%04d", i * 97), 2);
        }
        long inicio = System.nanoTime();
        Pedido p = pedidos.crearPedido(clienteId, diez);
        long ms = (System.nanoTime() - inicio) / 1_000_000;

        assertEquals(10, p.getLineas().size());
        assertTrue(ms < 500, "Tardó " + ms + " ms");
    }
}
