package persistencia.dao;

import dominio.AcuerdoSuministro;
import persistencia.*;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

/** DAO para AcuerdoSuministro. Recibe Connection para transacciones. */
public class AcuerdoSuministroDAO {

    private static final String INSERT = """
        INSERT INTO acuerdo_suministro (proveedor_id, producto_id, referencia_proveedor, precio_compra, plazo_entrega_dias)
        VALUES (?, ?, ?, ?, ?)
        """;
    private static final String FIND_BY_ID = "SELECT * FROM acuerdo_suministro WHERE id = ?";
    private static final String FIND_BY_PROVEEDOR = "SELECT * FROM acuerdo_suministro WHERE proveedor_id = ?";
    private static final String FIND_BY_PRODUCTO = "SELECT * FROM acuerdo_suministro WHERE producto_id = ?";
    private static final String FIND_BY_PROV_PROD = "SELECT * FROM acuerdo_suministro WHERE proveedor_id = ? AND producto_id = ?";
    private static final String FIND_ALL = "SELECT * FROM acuerdo_suministro ORDER BY proveedor_id, producto_id";
    private static final String UPDATE = """
        UPDATE acuerdo_suministro SET proveedor_id=?, producto_id=?, referencia_proveedor=?, precio_compra=?, plazo_entrega_dias=?
        WHERE id = ?
        """;
    private static final String DELETE = "DELETE FROM acuerdo_suministro WHERE id = ?";

    public int insert(AcuerdoSuministro a, Connection tx) throws DaoException {
        try (PreparedStatement ps = tx.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, a.getProveedorId());
            ps.setInt(2, a.getProductoId());
            ps.setString(3, a.getReferenciaProveedor());
            ps.setBigDecimal(4, a.getPrecioCompra());
            ps.setInt(5, a.getPlazoEntregaDias());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    a.setId(id);
                    return id;
                }
                throw new DaoException("No se generó ID para acuerdo");
            }
        } catch (SQLIntegrityConstraintViolationException ex) {
            if ("45000".equals(ex.getSQLState())) {
                throw new IntegrityException(ex.getMessage(), ex);
            }
            throw new DuplicateKeyException("Acuerdo duplicado (proveedor+producto): " + a.getProveedorId() + "-" + a.getProductoId(), ex);
        } catch (SQLException ex) {
            if ("45000".equals(ex.getSQLState())) {
                throw new IntegrityException(ex.getMessage(), ex);
            }
            throw new DaoException("Error insertando acuerdo", ex);
        }
    }

    public AcuerdoSuministro findById(int id, Connection c) throws DaoException {
        try (PreparedStatement ps = c.prepareStatement(FIND_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
                throw new NotFoundException("Acuerdo no encontrado: " + id);
            }
        } catch (SQLException ex) {
            throw new DaoException("Error buscando acuerdo por id", ex);
        }
    }

    public List<AcuerdoSuministro> findByProveedor(int proveedorId, Connection c) throws DaoException {
        List<AcuerdoSuministro> lista = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(FIND_BY_PROVEEDOR)) {
            ps.setInt(1, proveedorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapRow(rs));
                return lista;
            }
        } catch (SQLException ex) {
            throw new DaoException("Error listando acuerdos por proveedor", ex);
        }
    }

    public List<AcuerdoSuministro> findByProducto(int productoId, Connection c) throws DaoException {
        List<AcuerdoSuministro> lista = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(FIND_BY_PRODUCTO)) {
            ps.setInt(1, productoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapRow(rs));
                return lista;
            }
        } catch (SQLException ex) {
            throw new DaoException("Error listando acuerdos por producto", ex);
        }
    }

    public AcuerdoSuministro findByProveedorProducto(int proveedorId, int productoId, Connection c) throws DaoException {
        try (PreparedStatement ps = c.prepareStatement(FIND_BY_PROV_PROD)) {
            ps.setInt(1, proveedorId);
            ps.setInt(2, productoId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
                return null;
            }
        } catch (SQLException ex) {
            throw new DaoException("Error buscando acuerdo por proveedor+producto", ex);
        }
    }

    public List<AcuerdoSuministro> findAll(Connection c) throws DaoException {
        List<AcuerdoSuministro> lista = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(FIND_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapRow(rs));
            return lista;
        } catch (SQLException ex) {
            throw new DaoException("Error listando acuerdos", ex);
        }
    }

    /**
     * Update que captura triggers BD (no dejar proveedor/producto sin acuerdos).
     * Lanza IntegrityException si trigger falla (SQLState 45000).
     */
    public void update(AcuerdoSuministro a, Connection conn) throws DaoException {
        try (PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setInt(1, a.getProveedorId());
            ps.setInt(2, a.getProductoId());
            ps.setString(3, a.getReferenciaProveedor());
            ps.setBigDecimal(4, a.getPrecioCompra());
            ps.setInt(5, a.getPlazoEntregaDias());
            ps.setInt(6, a.getId());
            int rows = ps.executeUpdate();
            if (rows == 0) throw new NotFoundException("Acuerdo no encontrado para actualizar: " + a.getId());
        } catch (SQLIntegrityConstraintViolationException ex) {
            if ("45000".equals(ex.getSQLState())) {
                throw new IntegrityException(ex.getMessage(), ex);
            }
            throw new DuplicateKeyException("Acuerdo duplicado (proveedor+producto)", ex);
        } catch (SQLException ex) {
            if ("45000".equals(ex.getSQLState())) {
                throw new IntegrityException(ex.getMessage(), ex);
            }
            throw new DaoException("Error actualizando acuerdo", ex);
        }
    }

    /**
     * Delete que captura trigger BD (no borrar último acuerdo de proveedor/producto).
     * Lanza IntegrityException si trigger falla (SQLState 45000).
     */
    public void delete(int id, Connection conn) throws DaoException {
        try (PreparedStatement ps = conn.prepareStatement(DELETE)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            if (rows == 0) throw new NotFoundException("Acuerdo no encontrado para borrar: " + id);
        } catch (SQLException ex) {
            if ("45000".equals(ex.getSQLState())) {
                throw new IntegrityException(ex.getMessage(), ex);
            }
            throw new DaoException("Error borrando acuerdo", ex);
        }
    }

    private AcuerdoSuministro mapRow(ResultSet rs) throws SQLException {
        AcuerdoSuministro a = new AcuerdoSuministro();
        a.setId(rs.getInt("id"));
        a.setProveedorId(rs.getInt("proveedor_id"));
        a.setProductoId(rs.getInt("producto_id"));
        a.setReferenciaProveedor(rs.getString("referencia_proveedor"));
        a.setPrecioCompra(rs.getBigDecimal("precio_compra"));
        a.setPlazoEntregaDias(rs.getInt("plazo_entrega_dias"));
        return a;
    }
}