package mx.tienda.pedidos.validacion;

import java.math.BigDecimal;
import java.util.Set;
import java.util.regex.Pattern;

import mx.tienda.pedidos.excepciones.ValidacionException;

/**
 * Reglas de validación de entradas. Todas lanzan ValidacionException con un
 * mensaje claro para el usuario.
 */
public final class Validador {

    private static final Pattern SKU = Pattern.compile("[A-Z0-9-]{3,15}");
    private static final Pattern TELEFONO = Pattern.compile("\\d{10}");
    private static final Pattern CORREO = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    public static final BigDecimal PRECIO_MAXIMO = new BigDecimal("100000");
    public static final int STOCK_MAXIMO = 9999;
    public static final double TALLA_MINIMA = 22.0;
    public static final double TALLA_MAXIMA = 31.0;
    public static final int ML_MINIMO = 1;
    public static final int ML_MAXIMO = 500;
    public static final Set<String> CONCENTRACIONES = Set.of("EDT", "EDP", "PARFUM", "COLONIA");

    private Validador() {
    }

    public static String texto(String valor, String campo, int min, int max) {
        if (valor == null || valor.isBlank()) {
            throw new ValidacionException("El campo '" + campo + "' es obligatorio");
        }
        String limpio = valor.trim();
        if (limpio.length() < min || limpio.length() > max) {
            throw new ValidacionException("El campo '" + campo + "' debe tener entre " + min + " y " + max + " caracteres");
        }
        return limpio;
    }

    public static String sku(String valor) {
        String limpio = valor == null ? "" : valor.trim().toUpperCase();
        if (!SKU.matcher(limpio).matches()) {
            throw new ValidacionException("SKU inválido: usa de 3 a 15 letras, números o guiones (ej. TEN-001)");
        }
        return limpio;
    }

    public static BigDecimal precio(BigDecimal precio) {
        if (precio == null || precio.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidacionException("El precio debe ser mayor a 0");
        }
        if (precio.compareTo(PRECIO_MAXIMO) > 0) {
            throw new ValidacionException("El precio no puede ser mayor a $100,000");
        }
        if (precio.scale() > 2) {
            throw new ValidacionException("El precio admite máximo 2 decimales");
        }
        return precio;
    }

    public static int stock(int stock) {
        if (stock < 0 || stock > STOCK_MAXIMO) {
            throw new ValidacionException("El stock debe estar entre 0 y " + STOCK_MAXIMO);
        }
        return stock;
    }

    /** RN-07: talla mexicana de 22 a 31, de medio en medio. */
    public static double talla(double talla) {
        boolean enRango = talla >= TALLA_MINIMA && talla <= TALLA_MAXIMA;
        boolean medioNumero = (talla * 2) == Math.floor(talla * 2);
        if (!enRango || !medioNumero) {
            throw new ValidacionException("Talla inválida: debe ir de 22 a 31 en medios números (ej. 26.5)");
        }
        return talla;
    }

    public static int mililitros(int ml) {
        if (ml < ML_MINIMO || ml > ML_MAXIMO) {
            throw new ValidacionException("Los mililitros deben estar entre " + ML_MINIMO + " y " + ML_MAXIMO);
        }
        return ml;
    }

    public static String concentracion(String valor) {
        String limpio = valor == null ? "" : valor.trim().toUpperCase();
        if (!CONCENTRACIONES.contains(limpio)) {
            throw new ValidacionException("Concentración inválida: usa EDT, EDP, PARFUM o COLONIA");
        }
        return limpio;
    }

    public static String telefono(String valor) {
        String limpio = valor == null ? "" : valor.trim();
        if (!TELEFONO.matcher(limpio).matches()) {
            throw new ValidacionException("El teléfono debe tener exactamente 10 dígitos");
        }
        return limpio;
    }

    /** El correo es opcional; si se captura debe tener formato válido. */
    public static String correoOpcional(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        String limpio = valor.trim();
        if (!CORREO.matcher(limpio).matches()) {
            throw new ValidacionException("Correo inválido (ej. cliente@correo.com)");
        }
        return limpio;
    }
}
