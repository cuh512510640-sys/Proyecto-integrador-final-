package mx.tienda.pedidos.modelo;

import java.math.BigDecimal;

/** Par de tenis. La talla está en numeración mexicana (22 a 31, de medio en medio). */
public class Tenis extends Producto {

    private double talla;
    private String color;

    public Tenis(String sku, String nombre, String marca, BigDecimal precio, int stock,
                 double talla, String color) {
        super(sku, nombre, marca, precio, stock);
        this.talla = talla;
        this.color = color;
    }

    @Override
    public Categoria getCategoria() {
        return Categoria.TENIS;
    }

    @Override
    public String getDetalle() {
        return "talla " + talla + " " + color;
    }

    /** Se usa al crear una variante en otra talla (después de clonar). */
    public void setTalla(double talla) { this.talla = talla; }

    public double getTalla() { return talla; }
    public String getColor() { return color; }
}
