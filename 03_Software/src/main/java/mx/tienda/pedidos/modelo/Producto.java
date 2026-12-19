package mx.tienda.pedidos.modelo;

import java.math.BigDecimal;

/**
 * Producto que se vende en la tienda (tenis o perfume).
 *
 * Patrón Prototype: un producto puede clonarse para crear una variante
 * (por ejemplo, el mismo modelo de tenis en otra talla) sin volver a
 * capturar todos sus datos.
 */
public abstract class Producto implements Cloneable {

    private int id;
    private String sku;
    private String nombre;
    private String marca;
    private BigDecimal precio;
    private int stock;

    protected Producto(String sku, String nombre, String marca, BigDecimal precio, int stock) {
        this.sku = sku;
        this.nombre = nombre;
        this.marca = marca;
        this.precio = precio;
        this.stock = stock;
    }

    /** Categoría del producto: TENIS o PERFUME. */
    public abstract Categoria getCategoria();

    /** Texto corto con los datos propios de la categoría (talla, mililitros, etc.). */
    public abstract String getDetalle();

    /**
     * Crea una copia del producto con un nuevo SKU y stock en cero (Prototype).
     * El id se reinicia porque la copia aún no está guardada.
     */
    public Producto clonar(String nuevoSku) {
        try {
            Producto copia = (Producto) super.clone();
            copia.id = 0;
            copia.sku = nuevoSku;
            copia.stock = 0;
            return copia;
        } catch (CloneNotSupportedException e) {
            throw new IllegalStateException("No se pudo clonar el producto", e);
        }
    }

    public boolean hayStock(int cantidad) {
        return stock >= cantidad;
    }

    public void descontarStock(int cantidad) {
        if (!hayStock(cantidad)) {
            throw new IllegalStateException("Stock insuficiente para " + sku);
        }
        stock -= cantidad;
    }

    public void devolverStock(int cantidad) {
        stock += cantidad;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getSku() { return sku; }
    public String getNombre() { return nombre; }
    public String getMarca() { return marca; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    @Override
    public String toString() {
        return String.format("%-10s %-8s %-28s %-12s %s  $%,.2f  stock: %d",
                sku, getCategoria(), nombre, marca, getDetalle(), precio, stock);
    }
}
