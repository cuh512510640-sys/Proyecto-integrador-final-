package mx.tienda.pedidos.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import mx.tienda.pedidos.repositorio.FabricaRepositorios;
import mx.tienda.pedidos.repositorio.memoria.FabricaRepositoriosMemoria;

/** Los datos ficticios se cargan una sola vez aunque la opción se use dos veces. */
class DatosDePruebaTest {

    @Test
    void cargaDiezRegistrosYNoDuplica() {
        FabricaRepositorios f = new FabricaRepositoriosMemoria();
        CatalogoServicio catalogo = new CatalogoServicio(f.productos());
        ClienteServicio clientes = new ClienteServicio(f.clientes());

        assertEquals(10, DatosDePrueba.cargar(catalogo, clientes));
        assertEquals(0, DatosDePrueba.cargar(catalogo, clientes));
        assertEquals(7, catalogo.listar().size());
        assertEquals(3, clientes.listar().size());
    }
}
