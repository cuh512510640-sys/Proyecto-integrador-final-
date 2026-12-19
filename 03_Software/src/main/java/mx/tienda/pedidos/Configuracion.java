package mx.tienda.pedidos;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import mx.tienda.pedidos.repositorio.FabricaRepositorios;
import mx.tienda.pedidos.repositorio.memoria.FabricaRepositoriosMemoria;
import mx.tienda.pedidos.repositorio.sqlite.FabricaRepositoriosSQLite;

/**
 * Lee la configuración desde config/app.properties (si existe).
 * Si no existe, usa valores por defecto: modo sqlite y base en datos/tienda.db.
 */
public class Configuracion {

    private final Properties props = new Properties();

    public Configuracion(Path archivo) {
        props.setProperty("modo", "sqlite");
        props.setProperty("bd.ruta", "datos/tienda.db");
        if (archivo != null && Files.exists(archivo)) {
            try (Reader r = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
                props.load(r);
            } catch (IOException e) {
                System.err.println("No se pudo leer " + archivo + ", se usan valores por defecto.");
            }
        }
    }

    public String modo() {
        return props.getProperty("modo").trim();
    }

    public String rutaBaseDatos() {
        return props.getProperty("bd.ruta").trim();
    }

    /**
     * Elige la familia de repositorios (Abstract Factory) según el modo.
     * Esta decisión vive aquí, en el punto de arranque, para que el paquete
     * repositorio no dependa de sus propias implementaciones.
     */
    public static FabricaRepositorios crearFabrica(String modo) {
        if ("memoria".equalsIgnoreCase(modo)) {
            return new FabricaRepositoriosMemoria();
        }
        return new FabricaRepositoriosSQLite();
    }

    /** Versión del JAR (la escribe Maven en version.properties al compilar). */
    public static String version() {
        try (InputStream in = Configuracion.class.getResourceAsStream("/version.properties")) {
            if (in == null) {
                return "desarrollo";
            }
            Properties p = new Properties();
            p.load(in);
            String v = p.getProperty("version", "desarrollo");
            return v.startsWith("${") ? "desarrollo" : v;
        } catch (IOException e) {
            return "desarrollo";
        }
    }
}
