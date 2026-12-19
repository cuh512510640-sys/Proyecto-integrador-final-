package mx.tienda.pedidos;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Pruebas de lectura de configuración. */
class ConfiguracionTest {

    @TempDir
    Path carpeta;

    @Test
    void usaValoresPorDefectoSiNoHayArchivo() {
        Configuracion c = new Configuracion(carpeta.resolve("no-existe.properties"));
        assertEquals("sqlite", c.modo());
        assertEquals("datos/tienda.db", c.rutaBaseDatos());
    }

    @Test
    void leeModoYRutaDelArchivo() throws IOException {
        Path archivo = carpeta.resolve("app.properties");
        Files.writeString(archivo, "modo=memoria\nbd.ruta=otra/ruta.db\n");
        Configuracion c = new Configuracion(archivo);
        assertEquals("memoria", c.modo());
        assertEquals("otra/ruta.db", c.rutaBaseDatos());
    }
}
