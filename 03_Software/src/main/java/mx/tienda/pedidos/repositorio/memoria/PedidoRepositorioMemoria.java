package mx.tienda.pedidos.repositorio.memoria;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import mx.tienda.pedidos.excepciones.NoEncontradoException;
import mx.tienda.pedidos.modelo.EstadoPedido;
import mx.tienda.pedidos.modelo.Pedido;
import mx.tienda.pedidos.repositorio.PedidoRepositorio;

/** Pedidos guardados en memoria. */
public class PedidoRepositorioMemoria implements PedidoRepositorio {

    private final Map<Integer, Pedido> porId = new LinkedHashMap<>();
    private int siguienteId = 1;

    @Override
    public Pedido guardar(Pedido pedido) {
        if (pedido.getId() == 0) {
            pedido.setId(siguienteId++);
        }
        porId.put(pedido.getId(), pedido);
        return pedido;
    }

    @Override
    public void actualizarEstado(int pedidoId, EstadoPedido estado) {
        Pedido p = porId.get(pedidoId);
        if (p == null) {
            throw new NoEncontradoException("No existe el pedido #" + pedidoId);
        }
        p.setEstado(estado);
    }

    @Override
    public Optional<Pedido> buscarPorId(int id) {
        return Optional.ofNullable(porId.get(id));
    }

    @Override
    public List<Pedido> listar() {
        return new ArrayList<>(porId.values());
    }

    @Override
    public List<Pedido> listarPorEstado(EstadoPedido estado) {
        return porId.values().stream().filter(p -> p.getEstado() == estado).collect(Collectors.toList());
    }

    @Override
    public List<Pedido> listarPorCliente(int clienteId) {
        return porId.values().stream().filter(p -> p.getCliente().getId() == clienteId).collect(Collectors.toList());
    }
}
