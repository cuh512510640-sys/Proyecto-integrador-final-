package mx.tienda.pedidos.fabrica;

import mx.tienda.pedidos.modelo.Producto;
import mx.tienda.pedidos.modelo.Tenis;
import mx.tienda.pedidos.validacion.Validador;

/** Creador concreto de tenis (Factory Method). */
public class CreadorTenis extends CreadorProducto {

    @Override
    protected Producto crearProducto(DatosProducto d) {
        double talla = Validador.talla(d.talla());
        String color = Validador.texto(d.color(), "color", 3, 20);
        return new Tenis(d.sku(), d.nombre(), d.marca(), d.precio(), d.stock(), talla, color);
    }
}
