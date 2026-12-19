package mx.tienda.pedidos.fabrica;

import mx.tienda.pedidos.modelo.Perfume;
import mx.tienda.pedidos.modelo.Producto;
import mx.tienda.pedidos.validacion.Validador;

/** Creador concreto de perfumes (Factory Method). */
public class CreadorPerfume extends CreadorProducto {

    @Override
    protected Producto crearProducto(DatosProducto d) {
        int ml = Validador.mililitros(d.mililitros());
        String concentracion = Validador.concentracion(d.concentracion());
        return new Perfume(d.sku(), d.nombre(), d.marca(), d.precio(), d.stock(), ml, concentracion);
    }
}
