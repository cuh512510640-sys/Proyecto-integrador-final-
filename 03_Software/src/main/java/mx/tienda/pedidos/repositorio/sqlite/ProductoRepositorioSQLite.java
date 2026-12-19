package mx.tienda.pedidos.repositorio.sqlite;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import mx.tienda.pedidos.excepciones.TiendaException;
import mx.tienda.pedidos.modelo.Categoria;
import mx.tienda.pedidos.modelo.Perfume;
import mx.tienda.pedidos.modelo.Producto;
import mx.tienda.pedidos.modelo.Tenis;
import mx.tienda.pedidos.repositorio.ProductoRepositorio;

/**
 * Productos en SQLite. Todas las consultas usan PreparedStatement para
 * evitar inyección SQL (RNF-06).
 */
public class ProductoRepositorioSQLite implements ProductoRepositorio {

    private static final String COLUMNAS =
            "id, sku, categoria, nombre, marca, precio, stock, talla, color, mililitros, concentracion";

    private final ConexionBD bd;

    public ProductoRepositorioSQLite(ConexionBD bd) {
        this.bd = bd;
    }

    @Override
    public Producto guardar(Producto p) {
        String sql = p.getId() == 0
                ? "INSERT INTO productos (sku, categoria, nombre, marca, precio, stock, talla, color, mililitros, concentracion)"
                  + " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)"
                : "UPDATE productos SET sku = ?, categoria = ?, nombre = ?, marca = ?, precio = ?, stock = ?,"
                  + " talla = ?, color = ?, mililitros = ?, concentracion = ? WHERE id = ?";
        try (Connection c = bd.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getSku());
            ps.setString(2, p.getCategoria().name());
            ps.setString(3, p.getNombre());
            ps.setString(4, p.getMarca());
            ps.setString(5, p.getPrecio().toPlainString());
            ps.setInt(6, p.getStock());
            if (p instanceof Tenis) {
                Tenis t = (Tenis) p;
                ps.setDouble(7, t.getTalla());
                ps.setString(8, t.getColor());
                ps.setNull(9, Types.INTEGER);
                ps.setNull(10, Types.VARCHAR);
            } else {
                Perfume f = (Perfume) p;
                ps.setNull(7, Types.REAL);
                ps.setNull(8, Types.VARCHAR);
                ps.setInt(9, f.getMililitros());
                ps.setString(10, f.getConcentracion());
            }
            if (p.getId() != 0) {
                ps.setInt(11, p.getId());
            }
            ps.executeUpdate();
            if (p.getId() == 0) {
                p.setId(ultimoId(c));
            }
            return p;
        } catch (SQLException e) {
            throw new TiendaException("Error al guardar el producto " + p.getSku() + ": " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Producto> buscarPorSku(String sku) {
        List<Producto> r = consultar("SELECT " + COLUMNAS + " FROM productos WHERE sku = ?", sku);
        return r.isEmpty() ? Optional.empty() : Optional.of(r.get(0));
    }

    @Override
    public List<Producto> buscarPorTexto(String texto) {
        String patron = "%" + texto.toLowerCase() + "%";
        return consultar("SELECT " + COLUMNAS + " FROM productos"
                + " WHERE lower(nombre) LIKE ? OR lower(marca) LIKE ? OR lower(sku) LIKE ? ORDER BY sku",
                patron, patron, patron);
    }

    @Override
    public List<Producto> listar() {
        return consultar("SELECT " + COLUMNAS + " FROM productos ORDER BY sku");
    }

    private List<Producto> consultar(String sql, String... parametros) {
        try (Connection c = bd.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setString(i + 1, parametros[i]);
            }
            List<Producto> lista = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new TiendaException("Error al consultar productos: " + e.getMessage(), e);
        }
    }

    private Producto mapear(ResultSet rs) throws SQLException {
        Categoria categoria = Categoria.valueOf(rs.getString("categoria"));
        BigDecimal precio = new BigDecimal(rs.getString("precio"));
        Producto p;
        if (categoria == Categoria.TENIS) {
            p = new Tenis(rs.getString("sku"), rs.getString("nombre"), rs.getString("marca"), precio,
                    rs.getInt("stock"), rs.getDouble("talla"), rs.getString("color"));
        } else {
            p = new Perfume(rs.getString("sku"), rs.getString("nombre"), rs.getString("marca"), precio,
                    rs.getInt("stock"), rs.getInt("mililitros"), rs.getString("concentracion"));
        }
        p.setId(rs.getInt("id"));
        return p;
    }

    static int ultimoId(Connection c) throws SQLException {
        try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT last_insert_rowid()")) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
