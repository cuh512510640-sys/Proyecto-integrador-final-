package mx.tienda.pedidos.repositorio;

import java.util.List;
import java.util.Optional;

import mx.tienda.pedidos.modelo.Cliente;

/** Acceso a datos de clientes. */
public interface ClienteRepositorio {

    Cliente guardar(Cliente cliente);

    Optional<Cliente> buscarPorId(int id);

    Optional<Cliente> buscarPorTelefono(String telefono);

    List<Cliente> listar();
}
