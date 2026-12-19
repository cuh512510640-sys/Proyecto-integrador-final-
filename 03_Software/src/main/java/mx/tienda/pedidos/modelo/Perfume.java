package mx.tienda.pedidos.modelo;

import java.math.BigDecimal;

/** Perfume. Se registra su contenido en mililitros y su concentración (EDT, EDP o PARFUM). */
public class Perfume extends Producto {

    private int mililitros;
    private String concentracion;

    public Perfume(String sku, String nombre, String marca, BigDecimal precio, int stock,
                   int mililitros, String concentracion) {
        super(sku, nombre, marca, precio, stock);
        this.mililitros = mililitros;
        this.concentracion = concentracion;
    }

    @Override
    public Categoria getCategoria() {
        return Categoria.PERFUME;
    }

    @Override
    public String getDetalle() {
        return mililitros + " ml " + concentracion;
    }

    /** Se usa al crear una variante en otra presentación (después de clonar). */
    public void setMililitros(int mililitros) { this.mililitros = mililitros; }

    public int getMililitros() { return mililitros; }
    public String getConcentracion() { return concentracion; }
}
