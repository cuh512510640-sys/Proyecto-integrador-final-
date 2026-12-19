package mx.tienda.pedidos.repositorio.sqlite;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import mx.tienda.pedidos.excepciones.TiendaException;

/**
 * Patrón Singleton.
 *
 * Problema: toda la aplicación debe usar la misma configuración de base de
 * datos (ruta del archivo) y el esquema solo debe crearse una vez.
 *
 * Solución: una sola instancia compartida que guarda la ruta, crea el
 * esquema la primera vez y entrega conexiones a los repositorios SQLite.
 */
public final class ConexionBD {

    private static final String RECURSO_ESQUEMA = "/db/schema.sql";
    private static ConexionBD instancia;

    private String url = "jdbc:sqlite:datos/tienda.db";
    private boolean esquemaListo = false;

    private ConexionBD() {
    }

    public static synchronized ConexionBD getInstancia() {
        if (instancia == null) {
            instancia = new ConexionBD();
        }
        return instancia;
    }

    /** Cambia el archivo de base de datos (se usa al iniciar y en las pruebas). */
    public synchronized void configurar(String rutaArchivo) {
        try {
            Path ruta = Path.of(rutaArchivo).toAbsolutePath();
            if (ruta.getParent() != null) {
                Files.createDirectories(ruta.getParent());
            }
            this.url = "jdbc:sqlite:" + ruta;
            this.esquemaListo = false;
        } catch (IOException e) {
            throw new TiendaException("No se pudo crear la carpeta de la base de datos: " + rutaArchivo, e);
        }
    }

    public synchronized Connection abrir() throws SQLException {
        Connection conexion = DriverManager.getConnection(url);
        try (Statement st = conexion.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
        if (!esquemaListo) {
            crearEsquema(conexion);
            esquemaListo = true;
        }
        return conexion;
    }

    public String getUrl() {
        return url;
    }

    private void crearEsquema(Connection conexion) throws SQLException {
        String script;
        try (InputStream in = ConexionBD.class.getResourceAsStream(RECURSO_ESQUEMA)) {
            if (in == null) {
                throw new TiendaException("No se encontró el esquema " + RECURSO_ESQUEMA);
            }
            script = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new TiendaException("No se pudo leer el esquema de la base de datos", e);
        }
        try (Statement st = conexion.createStatement()) {
            for (String sentencia : script.split(";")) {
                if (!sentencia.isBlank()) {
                    st.execute(sentencia);
                }
            }
        }
    }
}
