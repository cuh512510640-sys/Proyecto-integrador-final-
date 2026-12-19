package mx.tienda.pedidos.repositorio.memoria;

import mx.tienda.pedidos.repositorio.ClienteRepositorio;
import mx.tienda.pedidos.repositorio.FabricaRepositorios;
import mx.tienda.pedidos.repositorio.PedidoRepositorio;
import mx.tienda.pedidos.repositorio.ProductoRepositorio;

/** Familia de repositorios en memoria (pruebas y modo demo). */
public class FabricaRepositoriosMemoria implements FabricaRepositorios {

    private final ProductoRepositorio productos = new ProductoRepositorioMemoria();
    private final ClienteRepositorio clientes = new ClienteRepositorioMemoria();
    private final PedidoRepositorio pedidos = new PedidoRepositorioMemoria();

    @Override
    public ProductoRepositorio productos() { return productos; }

    @Override
    public ClienteRepositorio clientes() { return clientes; }

    @Override
    public PedidoRepositorio pedidos() { return pedidos; }
}
