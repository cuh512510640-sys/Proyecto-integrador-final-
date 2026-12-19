package mx.tienda.pedidos.fabrica;

import java.math.BigDecimal;

/**
 * Datos capturados para registrar un producto. Los campos de tenis (talla, color)
 * o de perfume (mililitros, concentración) se usan según la categoría.
 */
public record DatosProducto(
        String sku,
        String nombre,
        String marca,
        BigDecimal precio,
        int stock,
        double talla,
        String color,
        int mililitros,
        String concentracion) {

    public static DatosProducto tenis(String sku, String nombre, String marca, BigDecimal precio,
                                      int stock, double talla, String color) {
        return new DatosProducto(sku, nombre, marca, precio, stock, talla, color, 0, null);
    }

    public static DatosProducto perfume(String sku, String nombre, String marca, BigDecimal precio,
                                        int stock, int mililitros, String concentracion) {
        return new DatosProducto(sku, nombre, marca, precio, stock, 0, null, mililitros, concentracion);
    }
}
