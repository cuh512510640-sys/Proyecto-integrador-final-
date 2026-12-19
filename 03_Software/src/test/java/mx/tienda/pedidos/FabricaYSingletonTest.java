package mx.tienda.pedidos;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import mx.tienda.pedidos.repositorio.FabricaRepositorios;
import mx.tienda.pedidos.repositorio.memoria.FabricaRepositoriosMemoria;
import mx.tienda.pedidos.repositorio.memoria.ProductoRepositorioMemoria;
import mx.tienda.pedidos.repositorio.sqlite.ConexionBD;
import mx.tienda.pedidos.repositorio.sqlite.FabricaRepositoriosSQLite;

/** Pruebas de Abstract Factory y Singleton. */
class FabricaYSingletonTest {

    @Test
    void laFabricaEntregaUnaFamiliaCompletaSegunElModo() {
        FabricaRepositorios memoria = Configuracion.crearFabrica("MEMORIA");
        assertTrue(memoria instanceof FabricaRepositoriosMemoria);
        assertTrue(memoria.productos() instanceof ProductoRepositorioMemoria);
        assertTrue(Configuracion.crearFabrica("sqlite") instanceof FabricaRepositoriosSQLite);
    }

    @Test
    void conexionBDSiempreEsLaMismaInstancia() {
        assertSame(ConexionBD.getInstancia(), ConexionBD.getInstancia());
    }
}
