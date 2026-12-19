package mx.tienda.pedidos.repositorio;

import java.util.List;
import java.util.Optional;

import mx.tienda.pedidos.modelo.EstadoPedido;
import mx.tienda.pedidos.modelo.Pedido;

/** Acceso a datos de pedidos y sus líneas. */
public interface PedidoRepositorio {

    /** Guarda un pedido nuevo con todas sus líneas y le asigna id. */
    Pedido guardar(Pedido pedido);

    void actualizarEstado(int pedidoId, EstadoPedido estado);

    Optional<Pedido> buscarPorId(int id);

    List<Pedido> listar();

    List<Pedido> listarPorEstado(EstadoPedido estado);

    List<Pedido> listarPorCliente(int clienteId);
}
