package mx.tienda.pedidos.modelo;

import java.util.EnumSet;
import java.util.Set;

/**
 * Estados del pedido y transiciones permitidas (RN-05).
 *
 * REGISTRADO -> PAGADO | CANCELADO
 * PAGADO     -> ENVIADO | CANCELADO
 * ENVIADO    -> ENTREGADO
 * ENTREGADO y CANCELADO son estados finales.
 */
public enum EstadoPedido {
    REGISTRADO,
    PAGADO,
    ENVIADO,
    ENTREGADO,
    CANCELADO;

    public Set<EstadoPedido> siguientesPermitidos() {
        switch (this) {
            case REGISTRADO: return EnumSet.of(PAGADO, CANCELADO);
            case PAGADO:     return EnumSet.of(ENVIADO, CANCELADO);
            case ENVIADO:    return EnumSet.of(ENTREGADO);
            default:         return EnumSet.noneOf(EstadoPedido.class);
        }
    }

    public boolean puedeCambiarA(EstadoPedido nuevo) {
        return siguientesPermitidos().contains(nuevo);
    }
}
