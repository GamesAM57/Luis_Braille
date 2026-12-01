package persistencia.dao;

import dominio.Proveedor;
import dominio.AcuerdoSuministro;
import persistencia.*;
import java.sql.*;
import java.util.*;

/** DAO para Proveedor. Recibe Connection para transacciones. */
public class ProveedorDAO {

    private static final String INSERT = """
        INSERT INTO proveedor (codigo, identificacion_fiscal, razon_social, contacto)
        VALUES (?, ?, ?, ?)
        """;
    private static final String FIND_BY_ID = "SELECT * FROM proveedor WHERE id = ?";
    private static final String FIND_BY_CODIGO = "SELECT * FROM proveedor WHERE codigo = ?";
    private static final String FIND_BY_FISCAL = "SELECT * FROM proveedor WHERE identificacion_fiscal = ?";
    private static final String FIND_ALL = "SELECT * FROM proveedor ORDER BY razon_social";
    private static final String UPDATE = """
        UPDATE proveedor SET codigo=?, identificacion_fiscal=?, razon_social=?, contacto=?
        WHERE id = ?
        """;
    private static final String DELETE = "DELETE FROM proveedor WHERE id = ?";

    public int insert(Proveedor p, Connection tx) throws DaoException {
        try (PreparedStatement ps = tx.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getIdentificacionFiscal());
            ps.setString(3, p.getRazonSocial());
            ps.setString(4, p.getContacto());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    p.setId(id);
                    return id;
                }
                throw new DaoException("No se generó ID para proveedor");
            }
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new DuplicateKeyException("Proveedor duplicado (código o identificación fiscal): " + p.getCodigo(), ex);
        } catch (SQLException ex) {
            throw new DaoException("Error insertando proveedor", ex);
        }
    }

    /**
     * Inserta Proveedor y su primer AcuerdoSuministro en la misma transacción.
     * Regla de negocio: todo proveedor debe tener al menos un acuerdo.
     */
    public int insertConAcuerdo(Proveedor p, AcuerdoSuministro a, Connection tx) throws DaoException {
        int provId = insert(p, tx);
        a.setProveedorId(provId);
        return provId;
    }

    public Proveedor findById(int id, Connection c) throws DaoException {
        try (PreparedStatement ps = c.prepareStatement(FIND_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
                throw new NotFoundException("Proveedor no encontrado: " + id);
            }
        } catch (SQLException ex) {
            throw new DaoException("Error buscando proveedor por id", ex);
        }
    }

    public Proveedor findByCodigo(String codigo, Connection c) throws DaoException {
        try (PreparedStatement ps = c.prepareStatement(FIND_BY_CODIGO)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
                return null;
            }
        } catch (SQLException ex) {
            throw new DaoException("Error buscando proveedor por código", ex);
        }
    }

    public Proveedor findByIdentificacionFiscal(String fiscal, Connection c) throws DaoException {
        try (PreparedStatement ps = c.prepareStatement(FIND_BY_FISCAL)) {
            ps.setString(1, fiscal);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
                return null;
            }
        } catch (SQLException ex) {
            throw new DaoException("Error buscando proveedor por identificación fiscal", ex);
        }
    }

    public List<Proveedor> findAll(Connection c) throws DaoException {
        List<Proveedor> lista = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(FIND_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapRow(rs));
            return lista;
        } catch (SQLException ex) {
            throw new DaoException("Error listando proveedores", ex);
        }
    }

    public void update(Proveedor p, Connection c) throws DaoException {
        try (PreparedStatement ps = c.prepareStatement(UPDATE)) {
            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getIdentificacionFiscal());
            ps.setString(3, p.getRazonSocial());
            ps.setString(4, p.getContacto());
            ps.setInt(5, p.getId());
            int rows = ps.executeUpdate();
            if (rows == 0) throw new NotFoundException("Proveedor no encontrado para actualizar: " + p.getId());
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new DuplicateKeyException("Proveedor duplicado (código o identificación fiscal): " + p.getCodigo(), ex);
        } catch (SQLException ex) {
            throw new DaoException("Error actualizando proveedor", ex);
        }
    }

    public void delete(int id, Connection c) throws DaoException {
        try (PreparedStatement ps = c.prepareStatement(DELETE)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            if (rows == 0) throw new NotFoundException("Proveedor no encontrado para borrar: " + id);
        } catch (SQLException ex) {
            if ("45000".equals(ex.getSQLState())) {
                throw new IntegrityException(ex.getMessage(), ex);
            }
            throw new DaoException("Error borrando proveedor", ex);
        }
    }

    private Proveedor mapRow(ResultSet rs) throws SQLException {
        Proveedor p = new Proveedor();
        p.setId(rs.getInt("id"));
        p.setCodigo(rs.getString("codigo"));
        p.setIdentificacionFiscal(rs.getString("identificacion_fiscal"));
        p.setRazonSocial(rs.getString("razon_social"));
        p.setContacto(rs.getString("contacto"));
        return p;
    }
}