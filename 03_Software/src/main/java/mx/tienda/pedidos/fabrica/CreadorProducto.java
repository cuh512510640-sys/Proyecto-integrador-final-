package mx.tienda.pedidos.fabrica;

import mx.tienda.pedidos.modelo.Categoria;
import mx.tienda.pedidos.modelo.Producto;
import mx.tienda.pedidos.validacion.Validador;

/**
 * Patrón Factory Method.
 *
 * Problema: el catálogo necesita crear productos de distintos tipos sin
 * llenarse de "if (categoria == TENIS) ... else ..." en cada lugar.
 *
 * Solución: esta clase define el algoritmo común para crear un producto
 * (validar los datos comunes y luego los propios), y deja a cada subclase
 * el "método fábrica" crearProducto(). Para agregar una nueva categoría
 * (por ejemplo, gorras) basta con crear otra subclase.
 */
public abstract class CreadorProducto {

    /** Devuelve el creador concreto según la categoría. */
    public static CreadorProducto para(Categoria categoria) {
        switch (categoria) {
            case TENIS:   return new CreadorTenis();
            case PERFUME: return new CreadorPerfume();
            default: throw new IllegalArgumentException("Categoría no soportada: " + categoria);
        }
    }

    /** Valida y crea el producto. */
    public final Producto crear(DatosProducto datos) {
        DatosProducto limpios = new DatosProducto(
                Validador.sku(datos.sku()),
                Validador.texto(datos.nombre(), "nombre", 2, 60),
                Validador.texto(datos.marca(), "marca", 2, 30),
                Validador.precio(datos.precio()),
                Validador.stock(datos.stock()),
                datos.talla(), datos.color(), datos.mililitros(), datos.concentracion());
        return crearProducto(limpios);
    }

    /** Método fábrica: cada subclase valida sus datos propios y crea su producto. */
    protected abstract Producto crearProducto(DatosProducto datos);
}
