package mx.tienda.pedidos.repositorio.sqlite;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import mx.tienda.pedidos.excepciones.TiendaException;
import mx.tienda.pedidos.modelo.Cliente;
import mx.tienda.pedidos.repositorio.ClienteRepositorio;

/** Clientes en SQLite. */
public class ClienteRepositorioSQLite implements ClienteRepositorio {

    private final ConexionBD bd;

    public ClienteRepositorioSQLite(ConexionBD bd) {
        this.bd = bd;
    }

    @Override
    public Cliente guardar(Cliente cliente) {
        String sql = "INSERT INTO clientes (nombre, telefono, correo) VALUES (?, ?, ?)";
        try (Connection c = bd.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getTelefono());
            ps.setString(3, cliente.getCorreo());
            ps.executeUpdate();
            cliente.setId(ProductoRepositorioSQLite.ultimoId(c));
            return cliente;
        } catch (SQLException e) {
            throw new TiendaException("Error al guardar el cliente: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Cliente> buscarPorId(int id) {
        List<Cliente> r = consultar("SELECT * FROM clientes WHERE id = ?", String.valueOf(id));
        return r.isEmpty() ? Optional.empty() : Optional.of(r.get(0));
    }

    @Override
    public Optional<Cliente> buscarPorTelefono(String telefono) {
        List<Cliente> r = consultar("SELECT * FROM clientes WHERE telefono = ?", telefono);
        return r.isEmpty() ? Optional.empty() : Optional.of(r.get(0));
    }

    @Override
    public List<Cliente> listar() {
        return consultar("SELECT * FROM clientes ORDER BY id");
    }

    private List<Cliente> consultar(String sql, String... parametros) {
        try (Connection c = bd.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setString(i + 1, parametros[i]);
            }
            List<Cliente> lista = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Cliente cl = new Cliente(rs.getString("nombre"), rs.getString("telefono"), rs.getString("correo"));
                    cl.setId(rs.getInt("id"));
                    lista.add(cl);
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new TiendaException("Error al consultar clientes: " + e.getMessage(), e);
        }
    }
}
