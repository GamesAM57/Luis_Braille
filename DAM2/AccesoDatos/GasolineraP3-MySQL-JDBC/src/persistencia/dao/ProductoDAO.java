package persistencia.dao;

import dominio.Producto;
import dominio.ProductoEnvasado;
import dominio.ProductoGranel;
import persistencia.*;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

/** DAO para Producto (polimórfico: ENVASADO / GRANEL). Recibe Connection para transacciones. */
public class ProductoDAO {

    private static final String INSERT = """
        INSERT INTO producto (referencia, descripcion, precio_venta, estado, modalidad, formato_envase, precision_pesada)
        VALUES (?, ?, ?, ?, ?, ?, ?)
        """;
    private static final String FIND_BY_ID = "SELECT * FROM producto WHERE id = ?";
    private static final String FIND_BY_REFERENCIA = "SELECT * FROM producto WHERE referencia = ?";
    private static final String FIND_ALL = "SELECT * FROM producto ORDER BY referencia";
    private static final String FIND_BY_MODALIDAD = "SELECT * FROM producto WHERE modalidad = ? ORDER BY referencia";
    private static final String UPDATE = """
        UPDATE producto SET referencia=?, descripcion=?, precio_venta=?, estado=?, modalidad=?, formato_envase=?, precision_pesada=?
        WHERE id = ?
        """;
    private static final String DELETE = "DELETE FROM producto WHERE id = ?";

    public int insert(Producto p, Connection tx) throws DaoException {
        try (PreparedStatement ps = tx.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getReferencia());
            ps.setString(2, p.getDescripcion());
            ps.setBigDecimal(3, p.getPrecioVenta());
            ps.setString(4, p.getEstado());
            ps.setString(5, p.getModalidad());

            if (p instanceof ProductoEnvasado env) {
                ps.setString(6, env.getFormatoEnvase());
                ps.setNull(7, Types.DECIMAL);
            } else if (p instanceof ProductoGranel gran) {
                ps.setNull(6, Types.VARCHAR);
                ps.setBigDecimal(7, gran.getPrecisionPesada());
            } else {
                throw new DaoException("Subclase Producto no soportada: " + p.getClass().getName());
            }

            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    p.setId(id);
                    return id;
                }
                throw new DaoException("No se generó ID para producto");
            }
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new DuplicateKeyException("Referencia de producto duplicada: " + p.getReferencia(), ex);
        } catch (SQLException ex) {
            if ("45000".equals(ex.getSQLState())) {
                throw new IntegrityException(ex.getMessage(), ex);
            }
            throw new DaoException("Error insertando producto", ex);
        }
    }

    public Producto findById(int id, Connection c) throws DaoException {
        try (PreparedStatement ps = c.prepareStatement(FIND_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
                throw new NotFoundException("Producto no encontrado: " + id);
            }
        } catch (SQLException ex) {
            throw new DaoException("Error buscando producto por id", ex);
        }
    }

    public Producto findByReferencia(String referencia, Connection c) throws DaoException {
        try (PreparedStatement ps = c.prepareStatement(FIND_BY_REFERENCIA)) {
            ps.setString(1, referencia);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
                return null;
            }
        } catch (SQLException ex) {
            throw new DaoException("Error buscando producto por referencia", ex);
        }
    }

    public List<Producto> findAll(Connection c) throws DaoException {
        List<Producto> lista = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(FIND_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapRow(rs));
            return lista;
        } catch (SQLException ex) {
            throw new DaoException("Error listando productos", ex);
        }
    }

    public List<Producto> findByModalidad(String modalidad, Connection c) throws DaoException {
        List<Producto> lista = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(FIND_BY_MODALIDAD)) {
            ps.setString(1, modalidad);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapRow(rs));
                return lista;
            }
        } catch (SQLException ex) {
            throw new DaoException("Error listando productos por modalidad", ex);
        }
    }

    public void update(Producto p, Connection conn) throws DaoException {
        try (PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setString(1, p.getReferencia());
            ps.setString(2, p.getDescripcion());
            ps.setBigDecimal(3, p.getPrecioVenta());
            ps.setString(4, p.getEstado());
            ps.setString(5, p.getModalidad());

            if (p instanceof ProductoEnvasado env) {
                ps.setString(6, env.getFormatoEnvase());
                ps.setNull(7, Types.DECIMAL);
            } else if (p instanceof ProductoGranel gran) {
                ps.setNull(6, Types.VARCHAR);
                ps.setBigDecimal(7, gran.getPrecisionPesada());
            } else {
                throw new DaoException("Subclase Producto no soportada: " + p.getClass().getName());
            }

            ps.setInt(8, p.getId());
            int rows = ps.executeUpdate();
            if (rows == 0) throw new NotFoundException("Producto no encontrado para actualizar: " + p.getId());
        } catch (SQLIntegrityConstraintViolationException ex) {
            if ("45000".equals(ex.getSQLState())) {
                throw new IntegrityException(ex.getMessage(), ex);
            }
            throw new DuplicateKeyException("Referencia de producto duplicada: " + p.getReferencia(), ex);
        } catch (SQLException ex) {
            if ("45000".equals(ex.getSQLState())) {
                throw new IntegrityException(ex.getMessage(), ex);
            }
            throw new DaoException("Error actualizando producto", ex);
        }
    }

    public void delete(int id, Connection conn) throws DaoException {
        try (PreparedStatement ps = conn.prepareStatement(DELETE)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            if (rows == 0) throw new NotFoundException("Producto no encontrado para borrar: " + id);
        } catch (SQLException ex) {
            if ("45000".equals(ex.getSQLState())) {
                throw new IntegrityException(ex.getMessage(), ex);
            }
            throw new DaoException("Error borrando producto", ex);
        }
    }

    private Producto mapRow(ResultSet rs) throws SQLException, DaoException {
        String modalidad = rs.getString("modalidad");
        Producto p;

        if ("ENVASADO".equals(modalidad)) {
            p = new ProductoEnvasado();
            ((ProductoEnvasado) p).setFormatoEnvase(rs.getString("formato_envase"));
        } else if ("GRANEL".equals(modalidad)) {
            p = new ProductoGranel();
            BigDecimal prec = rs.getBigDecimal("precision_pesada");
            ((ProductoGranel) p).setPrecisionPesada(prec);
        } else {
            throw new DaoException("Modalidad desconocida en BD: " + modalidad);
        }

        p.setId(rs.getInt("id"));
        p.setReferencia(rs.getString("referencia"));
        p.setDescripcion(rs.getString("descripcion"));
        p.setPrecioVenta(rs.getBigDecimal("precio_venta"));
        p.setEstado(rs.getString("estado"));
        p.setModalidad(modalidad);

        return p;
    }
}