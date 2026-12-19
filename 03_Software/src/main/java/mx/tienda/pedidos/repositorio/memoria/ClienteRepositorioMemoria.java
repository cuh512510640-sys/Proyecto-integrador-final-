package mx.tienda.pedidos.repositorio.memoria;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import mx.tienda.pedidos.modelo.Cliente;
import mx.tienda.pedidos.repositorio.ClienteRepositorio;

/** Clientes guardados en memoria. */
public class ClienteRepositorioMemoria implements ClienteRepositorio {

    private final Map<Integer, Cliente> porId = new LinkedHashMap<>();
    private int siguienteId = 1;

    @Override
    public Cliente guardar(Cliente cliente) {
        if (cliente.getId() == 0) {
            cliente.setId(siguienteId++);
        }
        porId.put(cliente.getId(), cliente);
        return cliente;
    }

    @Override
    public Optional<Cliente> buscarPorId(int id) {
        return Optional.ofNullable(porId.get(id));
    }

    @Override
    public Optional<Cliente> buscarPorTelefono(String telefono) {
        return porId.values().stream().filter(c -> c.getTelefono().equals(telefono)).findFirst();
    }

    @Override
    public List<Cliente> listar() {
        return new ArrayList<>(porId.values());
    }
}
