package mx.tienda.pedidos.excepciones;

import mx.tienda.pedidos.modelo.EstadoPedido;

/** Cambio de estado no permitido por el flujo del pedido (RN-05). */
public class TransicionInvalidaException extends TiendaException {

    public TransicionInvalidaException(EstadoPedido actual, EstadoPedido nuevo) {
        super("No se puede pasar un pedido de " + actual + " a " + nuevo
                + ". Permitidos: " + actual.siguientesPermitidos());
    }
}
