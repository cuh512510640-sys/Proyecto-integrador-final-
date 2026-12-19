package mx.tienda.pedidos.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import mx.tienda.pedidos.excepciones.NoEncontradoException;
import mx.tienda.pedidos.excepciones.ValidacionException;
import mx.tienda.pedidos.fabrica.DatosProducto;
import mx.tienda.pedidos.modelo.Categoria;
import mx.tienda.pedidos.modelo.Perfume;
import mx.tienda.pedidos.modelo.Producto;
import mx.tienda.pedidos.modelo.Tenis;
import mx.tienda.pedidos.repositorio.memoria.ProductoRepositorioMemoria;

/** Pruebas de RF-01, RF-02, RF-03 y RF-11 (Factory Method y Prototype). */
class CatalogoServicioTest {

    private CatalogoServicio catalogo;

    @BeforeEach
    void preparar() {
        catalogo = new CatalogoServicio(new ProductoRepositorioMemoria());
    }

    private Producto registrarTenis(String sku, int stock) {
        return catalogo.registrar(Categoria.TENIS,
                DatosProducto.tenis(sku, "Air Runner", "Nike", new BigDecimal("2499.00"), stock, 26.5, "Blanco"));
    }

    @Test
    void CP01_registraTenisYPerfumeConLaFabricaCorrecta() {
        Producto t = registrarTenis("ten-001", 5);
        Producto p = catalogo.registrar(Categoria.PERFUME,
                DatosProducto.perfume("PER-001", "Brisa", "Citrus", new BigDecimal("890"), 3, 50, "edt"));
        assertTrue(t instanceof Tenis);
        assertTrue(p instanceof Perfume);
        assertEquals("TEN-001", t.getSku());
        assertEquals("EDT", ((Perfume) p).getConcentracion());
        assertEquals(2, catalogo.listar().size());
    }

    @Test
    void CP02_rechazaSkuDuplicado() {
        registrarTenis("TEN-001", 5);
        assertThrows(ValidacionException.class, () -> registrarTenis("TEN-001", 2));
    }

    @Test
    void CP05_buscaPorMarcaSinImportarMayusculas() {
        registrarTenis("TEN-001", 5);
        assertEquals(1, catalogo.buscar("NIKE").size());
        assertEquals(0, catalogo.buscar("puma").size());
    }

    @Test
    void CP21_actualizaStockYRechazaNegativoOProductoInexistente() {
        registrarTenis("TEN-001", 5);
        assertEquals(20, catalogo.actualizarStock("TEN-001", 20).getStock());
        assertThrows(ValidacionException.class, () -> catalogo.actualizarStock("TEN-001", -3));
        assertThrows(NoEncontradoException.class, () -> catalogo.actualizarStock("TEN-999", 3));
    }

    @Test
    void CP15_creaVarianteClonandoSinAlterarElOriginal() {
        Producto original = registrarTenis("TEN-001", 5);
        Producto variante = catalogo.crearVariante("TEN-001", "TEN-001-27", 27.0);

        assertNotSame(original, variante);
        assertEquals("TEN-001-27", variante.getSku());
        assertEquals(0, variante.getStock());
        assertEquals(27.0, ((Tenis) variante).getTalla());
        assertEquals(26.5, ((Tenis) catalogo.obtener("TEN-001")).getTalla());
        assertEquals(5, catalogo.obtener("TEN-001").getStock());
        assertEquals(original.getNombre(), variante.getNombre());
    }

    @Test
    void varianteDePerfumeCambiaMililitrosYValidaTalla() {
        catalogo.registrar(Categoria.PERFUME,
                DatosProducto.perfume("PER-001", "Brisa", "Citrus", new BigDecimal("890"), 3, 50, "EDT"));
        Producto v = catalogo.crearVariante("PER-001", "PER-001-100", 100);
        assertEquals(100, ((Perfume) v).getMililitros());

        registrarTenis("TEN-001", 5);
        assertThrows(ValidacionException.class, () -> catalogo.crearVariante("TEN-001", "TEN-001-40", 40));
        assertThrows(ValidacionException.class, () -> catalogo.crearVariante("TEN-001", "PER-001", 27));
    }
}
