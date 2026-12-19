package mx.tienda.pedidos.excepciones;

/** Dato capturado que no cumple las reglas (vacío, fuera de rango, formato incorrecto). */
public class ValidacionException extends TiendaException {

    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
