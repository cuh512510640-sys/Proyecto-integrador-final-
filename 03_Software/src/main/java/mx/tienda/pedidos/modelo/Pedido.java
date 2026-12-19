package mx.tienda.pedidos.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Pedido de un cliente.
 *
 * Patrón Builder: un pedido tiene varios datos obligatorios y opcionales
 * (líneas, totales, fecha, estado). El Builder evita un constructor con
 * muchos parámetros y valida que el pedido quede completo antes de crearse.
 */
public class Pedido {

    private int id;
    private final Cliente cliente;
    private final List<LineaPedido> lineas;
    private final LocalDateTime fecha;
    private EstadoPedido estado;
    private final BigDecimal subtotal;
    private final BigDecimal descuento;
    private final BigDecimal iva;
    private final BigDecimal total;

    private Pedido(Builder b) {
        this.id = b.id;
        this.cliente = b.cliente;
        this.lineas = Collections.unmodifiableList(new ArrayList<>(b.lineas));
        this.fecha = b.fecha;
        this.estado = b.estado;
        this.subtotal = b.subtotal;
        this.descuento = b.descuento;
        this.iva = b.iva;
        this.total = b.total;
    }

    public static Builder builder() {
        return new Builder();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Cliente getCliente() { return cliente; }
    public List<LineaPedido> getLineas() { return lineas; }
    public LocalDateTime getFecha() { return fecha; }
    public EstadoPedido getEstado() { return estado; }
    public void setEstado(EstadoPedido estado) { this.estado = estado; }
    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getDescuento() { return descuento; }
    public BigDecimal getIva() { return iva; }
    public BigDecimal getTotal() { return total; }

    public int totalPiezas() {
        return lineas.stream().mapToInt(LineaPedido::getCantidad).sum();
    }

    @Override
    public String toString() {
        return String.format("Pedido #%d  %s  cliente: %s  piezas: %d  total: $%,.2f  [%s]",
                id, fecha.toLocalDate(), cliente.getNombre(), totalPiezas(), total, estado);
    }

    /** Constructor paso a paso del pedido. */
    public static class Builder {
        private int id;
        private Cliente cliente;
        private final List<LineaPedido> lineas = new ArrayList<>();
        private LocalDateTime fecha = LocalDateTime.now();
        private EstadoPedido estado = EstadoPedido.REGISTRADO;
        private BigDecimal subtotal = BigDecimal.ZERO;
        private BigDecimal descuento = BigDecimal.ZERO;
        private BigDecimal iva = BigDecimal.ZERO;
        private BigDecimal total = BigDecimal.ZERO;

        public Builder id(int id) { this.id = id; return this; }
        public Builder cliente(Cliente cliente) { this.cliente = cliente; return this; }
        public Builder agregarLinea(LineaPedido linea) { this.lineas.add(linea); return this; }
        public Builder fecha(LocalDateTime fecha) { this.fecha = fecha; return this; }
        public Builder estado(EstadoPedido estado) { this.estado = estado; return this; }

        public Builder totales(BigDecimal subtotal, BigDecimal descuento, BigDecimal iva, BigDecimal total) {
            this.subtotal = subtotal;
            this.descuento = descuento;
            this.iva = iva;
            this.total = total;
            return this;
        }

        public Pedido build() {
            if (cliente == null) {
                throw new IllegalStateException("El pedido necesita un cliente");
            }
            if (lineas.isEmpty()) {
                throw new IllegalStateException("El pedido necesita al menos un producto");
            }
            return new Pedido(this);
        }
    }
}
