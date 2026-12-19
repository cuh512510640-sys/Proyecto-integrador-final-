package mx.tienda.pedidos.repositorio.sqlite;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import mx.tienda.pedidos.fabrica.DatosProducto;
import mx.tienda.pedidos.modelo.Categoria;
import mx.tienda.pedidos.modelo.EstadoPedido;
import mx.tienda.pedidos.modelo.Pedido;
import mx.tienda.pedidos.modelo.Tenis;
import mx.tienda.pedidos.servicio.CalculadoraTotales;
import mx.tienda.pedidos.servicio.CatalogoServicio;
import mx.tienda.pedidos.servicio.ClienteServicio;
import mx.tienda.pedidos.servicio.PedidoServicio;

/**
 * Pruebas de integración con SQLite real en un archivo temporal:
 * RNF-01 (persistencia) y RNF-06 (consultas parametrizadas).
 */
class RepositoriosSQLiteTest {

    @TempDir
    Path carpeta;

    @BeforeEach
    void preparar() {
        ConexionBD.getInstancia().configurar(carpeta.resolve("prueba.db").toString());
    }

    @Test
    void CP19_rnf01_losDatosSiguenAhiAlAbrirDeNuevoLaBase() {
        FabricaRepositoriosSQLite primera = new FabricaRepositoriosSQLite();
        new CatalogoServicio(primera.productos()).registrar(Categoria.TENIS,
                DatosProducto.tenis("TEN-001", "Air Runner", "Nike", new BigDecimal("2499.00"), 3, 26.5, "Blanco"));
        ClienteServicio clientesPrimera = new ClienteServicio(primera.clientes());
        int clienteId = clientesPrimera.registrar("Ana López", "7711234567", "ana@correo.com").getId();
        Map<String, Integer> carrito = new LinkedHashMap<>();
        carrito.put("TEN-001", 2);
        int pedidoId = new PedidoServicio(primera, clientesPrimera, new CalculadoraTotales()).crearPedido(clienteId, carrito).getId();

        // Simula cerrar y volver a abrir la aplicación
        FabricaRepositoriosSQLite segunda = new FabricaRepositoriosSQLite();
        PedidoServicio pedidos = new PedidoServicio(segunda, new ClienteServicio(segunda.clientes()), new CalculadoraTotales());
        Pedido leido = pedidos.obtener(pedidoId);

        assertEquals("Ana López", leido.getCliente().getNombre());
        assertEquals(1, leido.getLineas().size());
        assertEquals(new BigDecimal("4998.00"), leido.getSubtotal());
        assertEquals(1, segunda.productos().buscarPorSku("TEN-001").orElseThrow().getStock());
        assertEquals(26.5, ((Tenis) segunda.productos().buscarPorSku("TEN-001").orElseThrow()).getTalla());

        pedidos.cambiarEstado(pedidoId, EstadoPedido.CANCELADO);
        assertEquals(EstadoPedido.CANCELADO, new FabricaRepositoriosSQLite().pedidos().buscarPorId(pedidoId).orElseThrow().getEstado());
        assertEquals(3, new FabricaRepositoriosSQLite().productos().buscarPorSku("TEN-001").orElseThrow().getStock());
    }

    @Test
    void CP20_rnf06_textoConSqlMaliciosoSeGuardaComoTextoNormal() {
        FabricaRepositoriosSQLite fabrica = new FabricaRepositoriosSQLite();
        CatalogoServicio catalogo = new CatalogoServicio(fabrica.productos());
        catalogo.registrar(Categoria.PERFUME,
                DatosProducto.perfume("PER-001", "x'); DROP TABLE productos;--", "Marca", new BigDecimal("100"), 1, 50, "EDT"));

        assertEquals(1, catalogo.listar().size());
        assertEquals(1, catalogo.buscar("drop table").size());
        assertTrue(catalogo.buscar("' OR '1'='1").isEmpty());
    }
}
