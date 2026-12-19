package mx.tienda.pedidos.servicio;

import java.util.List;

import mx.tienda.pedidos.excepciones.NoEncontradoException;
import mx.tienda.pedidos.excepciones.ValidacionException;
import mx.tienda.pedidos.fabrica.CreadorProducto;
import mx.tienda.pedidos.fabrica.DatosProducto;
import mx.tienda.pedidos.modelo.Categoria;
import mx.tienda.pedidos.modelo.Perfume;
import mx.tienda.pedidos.modelo.Producto;
import mx.tienda.pedidos.modelo.Tenis;
import mx.tienda.pedidos.validacion.Validador;
import mx.tienda.pedidos.repositorio.ProductoRepositorio;

/** Casos de uso del catálogo: RF-01, RF-02, RF-03 y RF-11. */
public class CatalogoServicio {

    private final ProductoRepositorio productos;

    public CatalogoServicio(ProductoRepositorio productos) {
        this.productos = productos;
    }

    /** RF-01: registrar un producto nuevo (usa Factory Method para crearlo). */
    public Producto registrar(Categoria categoria, DatosProducto datos) {
        Producto nuevo = CreadorProducto.para(categoria).crear(datos);
        if (productos.buscarPorSku(nuevo.getSku()).isPresent()) {
            throw new ValidacionException("Ya existe un producto con el SKU " + nuevo.getSku());
        }
        return productos.guardar(nuevo);
    }

    /** RF-02: catálogo completo. */
    public List<Producto> listar() {
        return productos.listar();
    }

    /** RF-02: búsqueda por nombre, marca o SKU. */
    public List<Producto> buscar(String texto) {
        String limpio = Validador.texto(texto, "texto de búsqueda", 1, 40);
        return productos.buscarPorTexto(limpio);
    }

    public Producto obtener(String sku) {
        return productos.buscarPorSku(Validador.sku(sku))
                .orElseThrow(() -> new NoEncontradoException("No existe el producto " + sku));
    }

    /** RF-03: actualizar existencias. */
    public Producto actualizarStock(String sku, int nuevoStock) {
        Producto p = obtener(sku);
        p.setStock(Validador.stock(nuevoStock));
        return productos.guardar(p);
    }

    /**
     * RF-11: crear una variante (otra talla u otra presentación) clonando un
     * producto existente (Prototype). La variante inicia con stock 0.
     *
     * @param valorVariante talla nueva para tenis o mililitros nuevos para perfume
     */
    public Producto crearVariante(String skuOriginal, String skuNuevo, double valorVariante) {
        Producto original = obtener(skuOriginal);
        String sku = Validador.sku(skuNuevo);
        if (productos.buscarPorSku(sku).isPresent()) {
            throw new ValidacionException("Ya existe un producto con el SKU " + sku);
        }
        Producto variante = original.clonar(sku);
        if (variante instanceof Tenis) {
            ((Tenis) variante).setTalla(Validador.talla(valorVariante));
        } else if (variante instanceof Perfume) {
            if (valorVariante != Math.floor(valorVariante)) {
                throw new ValidacionException("Los mililitros deben ser un número entero");
            }
            ((Perfume) variante).setMililitros(Validador.mililitros((int) valorVariante));
        }
        return productos.guardar(variante);
    }
}
