package mx.tienda.pedidos.repositorio.memoria;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import mx.tienda.pedidos.modelo.Producto;
import mx.tienda.pedidos.repositorio.ProductoRepositorio;

/** Productos guardados en un mapa (se pierden al cerrar la aplicación). */
public class ProductoRepositorioMemoria implements ProductoRepositorio {

    private final Map<String, Producto> porSku = new LinkedHashMap<>();
    private int siguienteId = 1;

    @Override
    public Producto guardar(Producto producto) {
        if (producto.getId() == 0) {
            producto.setId(siguienteId++);
        }
        porSku.put(producto.getSku(), producto);
        return producto;
    }

    @Override
    public Optional<Producto> buscarPorSku(String sku) {
        return Optional.ofNullable(porSku.get(sku));
    }

    @Override
    public List<Producto> buscarPorTexto(String texto) {
        String t = texto.toLowerCase(Locale.ROOT);
        return porSku.values().stream()
                .filter(p -> p.getNombre().toLowerCase(Locale.ROOT).contains(t)
                        || p.getMarca().toLowerCase(Locale.ROOT).contains(t)
                        || p.getSku().toLowerCase(Locale.ROOT).contains(t))
                .collect(Collectors.toList());
    }

    @Override
    public List<Producto> listar() {
        return new ArrayList<>(porSku.values());
    }
}
