package persistencia.dao;

import dominio.Cliente;
import persistencia.*;
import java.sql.*;
import java.util.*;

/** DAO para Cliente. Recibe Connection para transacciones. */
public class ClienteDAO {

    private static final String INSERT = """
        INSERT INTO cliente (codigo, nombre, email, telefono)
        VALUES (?, ?, ?, ?)
        """;
    private static final String FIND_BY_ID = "SELECT * FROM cliente WHERE id = ?";
    private static final String FIND_BY_CODIGO = "SELECT * FROM cliente WHERE codigo = ?";
    private static final String FIND_ALL = "SELECT * FROM cliente ORDER BY nombre";
    private static final String UPDATE = """
        UPDATE cliente SET codigo=?, nombre=?, email=?, telefono=?
        WHERE id = ?
        """;
    private static final String DELETE = "DELETE FROM cliente WHERE id = ?";

    public int insert(Cliente c, Connection tx) throws DaoException {
        try (PreparedStatement ps = tx.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getCodigo());
            ps.setString(2, c.getNombre());
            ps.setString(3, c.getEmail());
            if (c.getTelefono() != null) ps.setString(4, c.getTelefono());
            else ps.setNull(4, Types.VARCHAR);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    c.setId(id);
                    return id;
                }
                throw new DaoException("No se generó ID para cliente");
            }
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new DuplicateKeyException("Código de cliente duplicado: " + c.getCodigo(), ex);
        } catch (SQLException ex) {
            throw new DaoException("Error insertando cliente", ex);
        }
    }

    public Cliente findById(int id, Connection c) throws DaoException {
        try (PreparedStatement ps = c.prepareStatement(FIND_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
                throw new NotFoundException("Cliente no encontrado: " + id);
            }
        } catch (SQLException ex) {
            throw new DaoException("Error buscando cliente por id", ex);
        }
    }

    public Cliente findByCodigo(String codigo, Connection c) throws DaoException {
        try (PreparedStatement ps = c.prepareStatement(FIND_BY_CODIGO)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
                return null;
            }
        } catch (SQLException ex) {
            throw new DaoException("Error buscando cliente por código", ex);
        }
    }

    public List<Cliente> findAll(Connection c) throws DaoException {
        List<Cliente> lista = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(FIND_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapRow(rs));
            return lista;
        } catch (SQLException ex) {
            throw new DaoException("Error listando clientes", ex);
        }
    }

    public void update(Cliente c, Connection conn) throws DaoException {
        try (PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setString(1, c.getCodigo());
            ps.setString(2, c.getNombre());
            ps.setString(3, c.getEmail());
            if (c.getTelefono() != null) ps.setString(4, c.getTelefono());
            else ps.setNull(4, Types.VARCHAR);
            ps.setInt(5, c.getId());
            int rows = ps.executeUpdate();
            if (rows == 0) throw new NotFoundException("Cliente no encontrado para actualizar: " + c.getId());
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new DuplicateKeyException("Código de cliente duplicado: " + c.getCodigo(), ex);
        } catch (SQLException ex) {
            throw new DaoException("Error actualizando cliente", ex);
        }
    }

    public void delete(int id, Connection conn) throws DaoException {
        try (PreparedStatement ps = conn.prepareStatement(DELETE)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            if (rows == 0) throw new NotFoundException("Cliente no encontrado para borrar: " + id);
        } catch (SQLException ex) {
            throw new DaoException("Error borrando cliente", ex);
        }
    }

    private Cliente mapRow(ResultSet rs) throws SQLException {
        Cliente c = new Cliente();
        c.setId(rs.getInt("id"));
        c.setCodigo(rs.getString("codigo"));
        c.setNombre(rs.getString("nombre"));
        c.setEmail(rs.getString("email"));
        c.setTelefono(rs.getString("telefono"));
        return c;
    }
}