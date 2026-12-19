package mx.tienda.pedidos.servicio;

import java.util.List;

import mx.tienda.pedidos.excepciones.NoEncontradoException;
import mx.tienda.pedidos.excepciones.ValidacionException;
import mx.tienda.pedidos.modelo.Cliente;
import mx.tienda.pedidos.validacion.Validador;
import mx.tienda.pedidos.repositorio.ClienteRepositorio;

/** Casos de uso de clientes: RF-04. */
public class ClienteServicio {

    private final ClienteRepositorio clientes;

    public ClienteServicio(ClienteRepositorio clientes) {
        this.clientes = clientes;
    }

    /** RF-04: registrar cliente. El teléfono no puede repetirse. */
    public Cliente registrar(String nombre, String telefono, String correo) {
        String n = Validador.texto(nombre, "nombre", 3, 60);
        String t = Validador.telefono(telefono);
        String c = Validador.correoOpcional(correo);
        if (clientes.buscarPorTelefono(t).isPresent()) {
            throw new ValidacionException("Ya hay un cliente registrado con el teléfono " + t);
        }
        return clientes.guardar(new Cliente(n, t, c));
    }

    public List<Cliente> listar() {
        return clientes.listar();
    }

    public Cliente obtener(int id) {
        return clientes.buscarPorId(id)
                .orElseThrow(() -> new NoEncontradoException("No existe el cliente #" + id));
    }
}
