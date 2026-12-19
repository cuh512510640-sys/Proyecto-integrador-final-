package mx.tienda.pedidos.modelo;

import java.math.BigDecimal;

/**
 * Renglón de un pedido. Guarda el precio del momento de la venta para que
 * un cambio de precio posterior no altere pedidos anteriores.
 */
public class LineaPedido {

    private final String sku;
    private final String nombreProducto;
    private final int cantidad;
    private final BigDecimal precioUnitario;

    public LineaPedido(String sku, String nombreProducto, int cantidad, BigDecimal precioUnitario) {
        this.sku = sku;
        this.nombreProducto = nombreProducto;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
    }

    public BigDecimal subtotal() {
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }

    public String getSku() { return sku; }
    public String getNombreProducto() { return nombreProducto; }
    public int getCantidad() { return cantidad; }
    public BigDecimal getPrecioUnitario() { return precioUnitario; }
}
