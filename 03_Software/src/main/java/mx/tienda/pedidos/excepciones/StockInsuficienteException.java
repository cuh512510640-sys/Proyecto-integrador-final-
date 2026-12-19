package mx.tienda.pedidos.excepciones;

/** Se pidió más piezas de las que hay en existencia (RN-04). */
public class StockInsuficienteException extends TiendaException {

    public StockInsuficienteException(String sku, int disponible, int solicitado) {
        super("Stock insuficiente para " + sku + ": hay " + disponible + " y se pidieron " + solicitado);
    }
}
