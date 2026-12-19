package mx.tienda.pedidos.servicio;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import mx.tienda.pedidos.excepciones.NoEncontradoException;
import mx.tienda.pedidos.excepciones.StockInsuficienteException;
import mx.tienda.pedidos.excepciones.TransicionInvalidaException;
import mx.tienda.pedidos.excepciones.ValidacionException;
import mx.tienda.pedidos.modelo.Cliente;
import mx.tienda.pedidos.modelo.EstadoPedido;
import mx.tienda.pedidos.modelo.LineaPedido;
import mx.tienda.pedidos.modelo.Pedido;
import mx.tienda.pedidos.modelo.Producto;
import mx.tienda.pedidos.validacion.Validador;
import mx.tienda.pedidos.repositorio.FabricaRepositorios;
import mx.tienda.pedidos.repositorio.PedidoRepositorio;
import mx.tienda.pedidos.repositorio.ProductoRepositorio;

/**
 * Casos de uso de pedidos: RF-05 a RF-10.
 *
 * Esta clase coordina: valida reglas de negocio y delega los cálculos
 * (CalculadoraTotales) y el acceso a datos (repositorios).
 */
public class PedidoServicio {

    /** RN-03: máximo de piezas del mismo producto en un pedido. */
    public static final int MAX_PIEZAS_POR_PRODUCTO = 10;

    private final ProductoRepositorio productos;
    private final PedidoRepositorio pedidos;
    private final ClienteServicio clientes;
    private final CalculadoraTotales calculadora;

    /**
     * R-02: ClienteServicio se recibe por constructor (inyección de dependencias)
     * en lugar de crearse aquí dentro, para quitar la dependencia oculta.
     */
    public PedidoServicio(FabricaRepositorios fabrica, ClienteServicio clientes, CalculadoraTotales calculadora) {
        this.productos = fabrica.productos();
        this.pedidos = fabrica.pedidos();
        this.clientes = clientes;
        this.calculadora = calculadora;
    }

    /**
     * RF-05 y RF-06: crea un pedido, revisa stock de todos los productos antes
     * de descontar (no deja pedidos a medias) y calcula los totales.
     *
     * @param skuCantidad SKU de cada producto y piezas pedidas
     */
    public Pedido crearPedido(int clienteId, Map<String, Integer> skuCantidad) {
        Cliente cliente = clientes.obtener(clienteId);
        if (skuCantidad == null || skuCantidad.isEmpty()) {
            throw new ValidacionException("El pedido debe tener al menos un producto");
        }

        // 1) Validar todo antes de modificar algo
        List<Producto> encontrados = new ArrayList<>();
        List<Integer> cantidades = new ArrayList<>();
        for (Map.Entry<String, Integer> e : skuCantidad.entrySet()) {
            int cantidad = e.getValue() == null ? 0 : e.getValue();
            if (cantidad < 1 || cantidad > MAX_PIEZAS_POR_PRODUCTO) {
                throw new ValidacionException("La cantidad de " + e.getKey()
                        + " debe estar entre 1 y " + MAX_PIEZAS_POR_PRODUCTO);
            }
            Producto p = productos.buscarPorSku(Validador.sku(e.getKey()))
                    .orElseThrow(() -> new NoEncontradoException("No existe el producto " + e.getKey()));
            if (!p.hayStock(cantidad)) {
                throw new StockInsuficienteException(p.getSku(), p.getStock(), cantidad);
            }
            encontrados.add(p);
            cantidades.add(cantidad);
        }

        // 2) Armar el pedido con Builder
        Pedido.Builder builder = Pedido.builder().cliente(cliente);
        List<LineaPedido> lineas = new ArrayList<>();
        for (int i = 0; i < encontrados.size(); i++) {
            Producto p = encontrados.get(i);
            LineaPedido linea = new LineaPedido(p.getSku(), p.getNombre(), cantidades.get(i), p.getPrecio());
            lineas.add(linea);
            builder.agregarLinea(linea);
        }
        CalculadoraTotales.Totales t = calculadora.calcular(lineas);
        Pedido pedido = builder.totales(t.subtotal(), t.descuento(), t.iva(), t.total()).build();

        // 3) Guardar pedido y descontar stock
        pedidos.guardar(pedido);
        for (int i = 0; i < encontrados.size(); i++) {
            Producto p = encontrados.get(i);
            p.descontarStock(cantidades.get(i));
            productos.guardar(p);
        }
        return pedido;
    }

    /** RF-07 y RF-08: cambia el estado; si se cancela, regresa el stock (RN-06). */
    public Pedido cambiarEstado(int pedidoId, EstadoPedido nuevo) {
        Pedido pedido = obtener(pedidoId);
        EstadoPedido actual = pedido.getEstado();
        if (!actual.puedeCambiarA(nuevo)) {
            throw new TransicionInvalidaException(actual, nuevo);
        }
        if (nuevo == EstadoPedido.CANCELADO) {
            for (LineaPedido l : pedido.getLineas()) {
                productos.buscarPorSku(l.getSku()).ifPresent(p -> {
                    p.devolverStock(l.getCantidad());
                    productos.guardar(p);
                });
            }
        }
        pedidos.actualizarEstado(pedidoId, nuevo);
        pedido.setEstado(nuevo);
        return pedido;
    }

    public Pedido obtener(int pedidoId) {
        return pedidos.buscarPorId(pedidoId)
                .orElseThrow(() -> new NoEncontradoException("No existe el pedido #" + pedidoId));
    }

    /** RF-09 */
    public List<Pedido> listar() {
        return pedidos.listar();
    }

    /** RF-09 */
    public List<Pedido> listarPorEstado(EstadoPedido estado) {
        return pedidos.listarPorEstado(estado);
    }

    /** RF-09 */
    public List<Pedido> listarPorCliente(int clienteId) {
        clientes.obtener(clienteId);
        return pedidos.listarPorCliente(clienteId);
    }

    /** RF-10: total vendido y productos más vendidos (sin cancelados). */
    public ReporteVentas reporteVentas() {
        int vendidos = 0;
        BigDecimal total = BigDecimal.ZERO;
        Map<String, Integer> piezas = new HashMap<>();
        for (Pedido p : pedidos.listar()) {
            if (p.getEstado() == EstadoPedido.CANCELADO) {
                continue;
            }
            vendidos++;
            total = total.add(p.getTotal());
            for (LineaPedido l : p.getLineas()) {
                piezas.merge(l.getSku(), l.getCantidad(), Integer::sum);
            }
        }
        Map<String, Integer> ordenado = new LinkedHashMap<>();
        piezas.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .forEach(e -> ordenado.put(e.getKey(), e.getValue()));
        return new ReporteVentas(vendidos, total, ordenado);
    }
}
