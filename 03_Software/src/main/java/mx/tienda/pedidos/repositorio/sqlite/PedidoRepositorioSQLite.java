package mx.tienda.pedidos.repositorio.sqlite;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import mx.tienda.pedidos.excepciones.NoEncontradoException;
import mx.tienda.pedidos.excepciones.TiendaException;
import mx.tienda.pedidos.modelo.Cliente;
import mx.tienda.pedidos.modelo.EstadoPedido;
import mx.tienda.pedidos.modelo.LineaPedido;
import mx.tienda.pedidos.modelo.Pedido;
import mx.tienda.pedidos.repositorio.PedidoRepositorio;

/** Pedidos en SQLite. El pedido y sus líneas se guardan en una sola transacción. */
public class PedidoRepositorioSQLite implements PedidoRepositorio {

    private static final String SELECT_PEDIDO =
            "SELECT p.id, p.fecha, p.estado, p.subtotal, p.descuento, p.iva, p.total,"
            + " c.id AS cliente_id, c.nombre, c.telefono, c.correo"
            + " FROM pedidos p JOIN clientes c ON c.id = p.cliente_id";

    private final ConexionBD bd;

    public PedidoRepositorioSQLite(ConexionBD bd) {
        this.bd = bd;
    }

    @Override
    public Pedido guardar(Pedido pedido) {
        String sqlPedido = "INSERT INTO pedidos (cliente_id, fecha, estado, subtotal, descuento, iva, total)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?)";
        String sqlLinea = "INSERT INTO lineas_pedido (pedido_id, sku, nombre_producto, cantidad, precio_unitario)"
                + " VALUES (?, ?, ?, ?, ?)";
        try (Connection c = bd.abrir()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(sqlPedido)) {
                ps.setInt(1, pedido.getCliente().getId());
                ps.setString(2, pedido.getFecha().toString());
                ps.setString(3, pedido.getEstado().name());
                ps.setString(4, pedido.getSubtotal().toPlainString());
                ps.setString(5, pedido.getDescuento().toPlainString());
                ps.setString(6, pedido.getIva().toPlainString());
                ps.setString(7, pedido.getTotal().toPlainString());
                ps.executeUpdate();
                pedido.setId(ProductoRepositorioSQLite.ultimoId(c));

                try (PreparedStatement pl = c.prepareStatement(sqlLinea)) {
                    for (LineaPedido l : pedido.getLineas()) {
                        pl.setInt(1, pedido.getId());
                        pl.setString(2, l.getSku());
                        pl.setString(3, l.getNombreProducto());
                        pl.setInt(4, l.getCantidad());
                        pl.setString(5, l.getPrecioUnitario().toPlainString());
                        pl.addBatch();
                    }
                    pl.executeBatch();
                }
                c.commit();
                return pedido;
            } catch (SQLException e) {
                c.rollback();
                pedido.setId(0);
                throw e;
            }
        } catch (SQLException e) {
            throw new TiendaException("Error al guardar el pedido: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizarEstado(int pedidoId, EstadoPedido estado) {
        try (Connection c = bd.abrir();
             PreparedStatement ps = c.prepareStatement("UPDATE pedidos SET estado = ? WHERE id = ?")) {
            ps.setString(1, estado.name());
            ps.setInt(2, pedidoId);
            if (ps.executeUpdate() == 0) {
                throw new NoEncontradoException("No existe el pedido #" + pedidoId);
            }
        } catch (SQLException e) {
            throw new TiendaException("Error al actualizar el pedido: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Pedido> buscarPorId(int id) {
        List<Pedido> r = consultar(SELECT_PEDIDO + " WHERE p.id = ?", String.valueOf(id));
        return r.isEmpty() ? Optional.empty() : Optional.of(r.get(0));
    }

    @Override
    public List<Pedido> listar() {
        return consultar(SELECT_PEDIDO + " ORDER BY p.id");
    }

    @Override
    public List<Pedido> listarPorEstado(EstadoPedido estado) {
        return consultar(SELECT_PEDIDO + " WHERE p.estado = ? ORDER BY p.id", estado.name());
    }

    @Override
    public List<Pedido> listarPorCliente(int clienteId) {
        return consultar(SELECT_PEDIDO + " WHERE p.cliente_id = ? ORDER BY p.id", String.valueOf(clienteId));
    }

    private List<Pedido> consultar(String sql, String... parametros) {
        try (Connection c = bd.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setString(i + 1, parametros[i]);
            }
            List<Pedido> lista = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(c, rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new TiendaException("Error al consultar pedidos: " + e.getMessage(), e);
        }
    }

    private Pedido mapear(Connection c, ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(rs.getString("nombre"), rs.getString("telefono"), rs.getString("correo"));
        cliente.setId(rs.getInt("cliente_id"));
        int pedidoId = rs.getInt("id");

        Pedido.Builder b = Pedido.builder()
                .id(pedidoId)
                .cliente(cliente)
                .fecha(LocalDateTime.parse(rs.getString("fecha")))
                .estado(EstadoPedido.valueOf(rs.getString("estado")))
                .totales(new BigDecimal(rs.getString("subtotal")), new BigDecimal(rs.getString("descuento")),
                        new BigDecimal(rs.getString("iva")), new BigDecimal(rs.getString("total")));

        String sqlLineas = "SELECT sku, nombre_producto, cantidad, precio_unitario FROM lineas_pedido"
                + " WHERE pedido_id = ? ORDER BY id";
        try (PreparedStatement pl = c.prepareStatement(sqlLineas)) {
            pl.setInt(1, pedidoId);
            try (ResultSet rl = pl.executeQuery()) {
                while (rl.next()) {
                    b.agregarLinea(new LineaPedido(rl.getString("sku"), rl.getString("nombre_producto"),
                            rl.getInt("cantidad"), new BigDecimal(rl.getString("precio_unitario"))));
                }
            }
        }
        return b.build();
    }
}
