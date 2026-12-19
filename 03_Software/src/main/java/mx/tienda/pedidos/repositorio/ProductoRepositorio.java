package mx.tienda.pedidos.repositorio;

import java.util.List;
import java.util.Optional;

import mx.tienda.pedidos.modelo.Producto;

/** Acceso a datos de productos. La capa de servicio solo conoce esta interfaz. */
public interface ProductoRepositorio {

    /** Inserta el producto si es nuevo (id = 0) o lo actualiza si ya existe. */
    Producto guardar(Producto producto);

    Optional<Producto> buscarPorSku(String sku);

    /** Busca por coincidencia parcial en nombre, marca o SKU (sin distinguir mayúsculas). */
    List<Producto> buscarPorTexto(String texto);

    List<Producto> listar();
}
