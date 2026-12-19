package mx.tienda.pedidos.servicio;

import java.math.BigDecimal;

import mx.tienda.pedidos.fabrica.DatosProducto;
import mx.tienda.pedidos.modelo.Categoria;

/**
 * Carga datos ficticios para probar el sistema. Pasa por los servicios, así
 * que también se validan. Si un SKU o teléfono ya existe, se omite.
 */
public final class DatosDePrueba {

    private DatosDePrueba() {
    }

    /** @return número de registros nuevos que se agregaron */
    public static int cargar(CatalogoServicio catalogo, ClienteServicio clientes) {
        int agregados = 0;
        DatosProducto[] tenis = {
            DatosProducto.tenis("TEN-001", "Air Runner 90", "Nike", new BigDecimal("2499.00"), 8, 26.5, "Blanco"),
            DatosProducto.tenis("TEN-002", "Classic Court", "Adidas", new BigDecimal("1799.00"), 12, 27.0, "Negro"),
            DatosProducto.tenis("TEN-003", "Street Pro Mid", "Puma", new BigDecimal("1599.00"), 5, 25.0, "Gris"),
            DatosProducto.tenis("TEN-004", "Retro Jogger", "New Balance", new BigDecimal("2199.00"), 3, 28.0, "Azul"),
        };
        DatosProducto[] perfumes = {
            DatosProducto.perfume("PER-001", "Noche Intensa", "Aromas MX", new BigDecimal("1350.00"), 10, 100, "EDP"),
            DatosProducto.perfume("PER-002", "Brisa Fresca", "Citrus Lab", new BigDecimal("890.00"), 15, 50, "EDT"),
            DatosProducto.perfume("PER-003", "Madera Oscura", "Aromas MX", new BigDecimal("1990.00"), 4, 100, "PARFUM"),
        };
        for (DatosProducto d : tenis) {
            agregados += intentar(() -> catalogo.registrar(Categoria.TENIS, d));
        }
        for (DatosProducto d : perfumes) {
            agregados += intentar(() -> catalogo.registrar(Categoria.PERFUME, d));
        }
        agregados += intentar(() -> clientes.registrar("Ana López Ruiz", "7711234567", "ana.lopez@correo.com"));
        agregados += intentar(() -> clientes.registrar("Carlos Méndez", "7719876543", null));
        agregados += intentar(() -> clientes.registrar("Luisa Hernández", "5512345678", "luisa.h@correo.com"));
        return agregados;
    }

    private static int intentar(Runnable accion) {
        try {
            accion.run();
            return 1;
        } catch (mx.tienda.pedidos.excepciones.ValidacionException yaExiste) {
            return 0;
        }
    }
}
