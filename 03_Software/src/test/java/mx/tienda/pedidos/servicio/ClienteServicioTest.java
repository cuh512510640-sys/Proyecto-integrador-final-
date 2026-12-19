package mx.tienda.pedidos.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import mx.tienda.pedidos.excepciones.NoEncontradoException;
import mx.tienda.pedidos.excepciones.ValidacionException;
import mx.tienda.pedidos.modelo.Cliente;
import mx.tienda.pedidos.repositorio.memoria.ClienteRepositorioMemoria;

/** Pruebas de RF-04. */
class ClienteServicioTest {

    private ClienteServicio servicio;

    @BeforeEach
    void preparar() {
        servicio = new ClienteServicio(new ClienteRepositorioMemoria());
    }

    @Test
    void CP08_registraClienteSinCorreo() {
        Cliente c = servicio.registrar("  Ana López  ", "7711234567", "");
        assertEquals(1, c.getId());
        assertEquals("Ana López", c.getNombre());
        assertNull(c.getCorreo());
    }

    @Test
    void CP09_rechazaTelefonoRepetidoYDatosInvalidos() {
        servicio.registrar("Ana López", "7711234567", null);
        assertThrows(ValidacionException.class, () -> servicio.registrar("Otra Persona", "7711234567", null));
        assertThrows(ValidacionException.class, () -> servicio.registrar("Al", "7710000000", null));
        assertThrows(ValidacionException.class, () -> servicio.registrar("Luis Pérez", "7710000000", "correo-malo"));
    }

    @Test
    void obtenerClienteInexistenteLanzaError() {
        assertThrows(NoEncontradoException.class, () -> servicio.obtener(99));
    }
}
