package mx.tienda.pedidos.repositorio.sqlite;

import mx.tienda.pedidos.repositorio.ClienteRepositorio;
import mx.tienda.pedidos.repositorio.FabricaRepositorios;
import mx.tienda.pedidos.repositorio.PedidoRepositorio;
import mx.tienda.pedidos.repositorio.ProductoRepositorio;

/** Familia de repositorios que guardan en SQLite (modo normal de la aplicación). */
public class FabricaRepositoriosSQLite implements FabricaRepositorios {

    private final ConexionBD conexion = ConexionBD.getInstancia();
    private final ProductoRepositorio productos = new ProductoRepositorioSQLite(conexion);
    private final ClienteRepositorio clientes = new ClienteRepositorioSQLite(conexion);
    private final PedidoRepositorio pedidos = new PedidoRepositorioSQLite(conexion);

    @Override
    public ProductoRepositorio productos() { return productos; }

    @Override
    public ClienteRepositorio clientes() { return clientes; }

    @Override
    public PedidoRepositorio pedidos() { return pedidos; }
}
