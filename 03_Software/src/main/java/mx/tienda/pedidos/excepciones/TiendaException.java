package mx.tienda.pedidos.excepciones;

/**
 * Error previsible del negocio. La interfaz lo atrapa y muestra el mensaje
 * al usuario sin cerrar la aplicación (RNF-03).
 */
public class TiendaException extends RuntimeException {

    public TiendaException(String mensaje) {
        super(mensaje);
    }

    public TiendaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
