package mx.tienda.pedidos.validacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import mx.tienda.pedidos.excepciones.ValidacionException;

/** Pruebas de validación de entradas y condiciones límite (RNF-03, RN-07). */
class ValidadorTest {

    @Test
    void CP03_tallaEnLimitesEsValidaYFueraDeRangoNo() {
        assertEquals(22.0, Validador.talla(22.0));
        assertEquals(31.0, Validador.talla(31.0));
        assertEquals(26.5, Validador.talla(26.5));
        assertThrows(ValidacionException.class, () -> Validador.talla(21.5));
        assertThrows(ValidacionException.class, () -> Validador.talla(31.5));
        assertThrows(ValidacionException.class, () -> Validador.talla(26.3));
    }

    @Test
    void CP04_precioDebeSerPositivoYConMaximoDosDecimales() {
        assertThrows(ValidacionException.class, () -> Validador.precio(BigDecimal.ZERO));
        assertThrows(ValidacionException.class, () -> Validador.precio(new BigDecimal("-10")));
        assertThrows(ValidacionException.class, () -> Validador.precio(new BigDecimal("100000.01")));
        assertThrows(ValidacionException.class, () -> Validador.precio(new BigDecimal("99.999")));
        assertEquals(new BigDecimal("0.01"), Validador.precio(new BigDecimal("0.01")));
    }

    @Test
    void telefonoDebeTenerDiezDigitos() {
        assertEquals("7711234567", Validador.telefono(" 7711234567 "));
        assertThrows(ValidacionException.class, () -> Validador.telefono("77112345"));
        assertThrows(ValidacionException.class, () -> Validador.telefono("77112345AB"));
    }

    @Test
    void correoEsOpcionalPeroConFormatoValido() {
        assertNull(Validador.correoOpcional("   "));
        assertEquals("a@b.com", Validador.correoOpcional("a@b.com"));
        assertThrows(ValidacionException.class, () -> Validador.correoOpcional("sin-arroba.com"));
    }

    @Test
    void skuSeNormalizaAMayusculasYRechazaCaracteresRaros() {
        assertEquals("TEN-001", Validador.sku("ten-001"));
        assertThrows(ValidacionException.class, () -> Validador.sku("T1"));
        assertThrows(ValidacionException.class, () -> Validador.sku("TEN 001"));
        assertThrows(ValidacionException.class, () -> Validador.sku(null));
    }

    @Test
    void textoObligatorioYStockYConcentracion() {
        assertThrows(ValidacionException.class, () -> Validador.texto("  ", "nombre", 2, 10));
        assertThrows(ValidacionException.class, () -> Validador.texto("abcdefghijk", "nombre", 2, 10));
        assertThrows(ValidacionException.class, () -> Validador.stock(-1));
        assertThrows(ValidacionException.class, () -> Validador.stock(10000));
        assertThrows(ValidacionException.class, () -> Validador.mililitros(0));
        assertEquals("EDP", Validador.concentracion("edp"));
        assertThrows(ValidacionException.class, () -> Validador.concentracion("XYZ"));
    }
}
