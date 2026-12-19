package mx.tienda.pedidos.excepciones;

/** Se buscó un producto, cliente o pedido que no existe. */
public class NoEncontradoException extends TiendaException {

    public NoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
