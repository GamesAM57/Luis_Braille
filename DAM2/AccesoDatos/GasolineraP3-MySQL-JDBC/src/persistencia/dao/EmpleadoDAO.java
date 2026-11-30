package persistencia.dao;

import dominio.Empleado;
import persistencia.*;
import java.sql.*;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

/** DAO para Empleado. Recibe Connection para transacciones. */
public class EmpleadoDAO {

    private static final String INSERT = """
        INSERT INTO empleado (estacion_id, supervisor_id, numero_interno, documento, nombre, contacto, fecha_incorporacion)
        VALUES (?, ?, ?, ?, ?, ?, ?)
        """;
    private static final String FIND_BY_ID = "SELECT * FROM empleado WHERE id = ?";
    private static final String FIND_BY_NUMERO = "SELECT * FROM empleado WHERE numero_interno = ?";
    private static final String FIND_BY_DOCUMENTO = "SELECT * FROM empleado WHERE documento = ?";
    private static final String FIND_BY_ESTACION = "SELECT * FROM empleado WHERE estacion_id = ? ORDER BY nombre";
    private static final String FIND_ALL = "SELECT * FROM empleado ORDER BY nombre";
    private static final String UPDATE = """
        UPDATE empleado SET estacion_id=?, supervisor_id=?, numero_interno=?, documento=?, nombre=?, contacto=?, fecha_incorporacion=?
        WHERE id = ?
        """;
    private static final String DELETE = "DELETE FROM empleado WHERE id = ?";

    public int insert(Empleado e, Connection tx) throws DaoException {
        try (PreparedStatement ps = tx.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, e.getEstacionId());
            if (e.getSupervisorId() != null) ps.setInt(2, e.getSupervisorId());
            else ps.setNull(2, Types.INTEGER);
            ps.setString(3, e.getNumeroInterno());
            ps.setString(4, e.getDocumento());
            ps.setString(5, e.getNombre());
            ps.setString(6, e.getContacto());
            ps.setDate(7, Date.valueOf(e.getFechaIncorporacion()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    e.setId(id);
                    return id;
                }
                throw new DaoException("No se generó ID para empleado");
            }
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new DuplicateKeyException("Empleado duplicado (número interno o documento)", ex);
        } catch (SQLException ex) {
            throw new DaoException("Error insertando empleado", ex);
        }
    }

    public Empleado findById(int id, Connection c) throws DaoException {
        try (PreparedStatement ps = c.prepareStatement(FIND_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
                throw new NotFoundException("Empleado no encontrado: " + id);
            }
        } catch (SQLException ex) {
            throw new DaoException("Error buscando empleado por id", ex);
        }
    }

    public Empleado findByNumeroInterno(String numero, Connection c) throws DaoException {
        try (PreparedStatement ps = c.prepareStatement(FIND_BY_NUMERO)) {
            ps.setString(1, numero);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
                return null;
            }
        } catch (SQLException ex) {
            throw new DaoException("Error buscando empleado por número interno", ex);
        }
    }

    public Empleado findByDocumento(String documento, Connection c) throws DaoException {
        try (PreparedStatement ps = c.prepareStatement(FIND_BY_DOCUMENTO)) {
            ps.setString(1, documento);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
                return null;
            }
        } catch (SQLException ex) {
            throw new DaoException("Error buscando empleado por documento", ex);
        }
    }

    public List<Empleado> findByEstacion(int estacionId, Connection c) throws DaoException {
        List<Empleado> lista = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(FIND_BY_ESTACION)) {
            ps.setInt(1, estacionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapRow(rs));
                return lista;
            }
        } catch (SQLException ex) {
            throw new DaoException("Error listando empleados por estación", ex);
        }
    }

    public List<Empleado> findAll(Connection c) throws DaoException {
        List<Empleado> lista = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(FIND_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapRow(rs));
            return lista;
        } catch (SQLException ex) {
            throw new DaoException("Error listando empleados", ex);
        }
    }

    public void update(Empleado e, Connection c) throws DaoException {
        try (PreparedStatement ps = c.prepareStatement(UPDATE)) {
            ps.setInt(1, e.getEstacionId());
            if (e.getSupervisorId() != null) ps.setInt(2, e.getSupervisorId());
            else ps.setNull(2, Types.INTEGER);
            ps.setString(3, e.getNumeroInterno());
            ps.setString(4, e.getDocumento());
            ps.setString(5, e.getNombre());
            ps.setString(6, e.getContacto());
            ps.setDate(7, Date.valueOf(e.getFechaIncorporacion()));
            ps.setInt(8, e.getId());
            int rows = ps.executeUpdate();
            if (rows == 0) throw new NotFoundException("Empleado no encontrado para actualizar: " + e.getId());
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new DuplicateKeyException("Empleado duplicado (número interno o documento)", ex);
        } catch (SQLException ex) {
            // MySQL trigger lanza SQLState 45000 para autosupervisión/ciclos
            if ("45000".equals(ex.getSQLState())) {
                throw new IntegrityException(ex.getMessage(), ex);
            }
            throw new DaoException("Error actualizando empleado", ex);
        }
    }

    public void delete(int id, Connection c) throws DaoException {
        try (PreparedStatement ps = c.prepareStatement(DELETE)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            if (rows == 0) throw new NotFoundException("Empleado no encontrado para borrar: " + id);
        } catch (SQLException ex) {
            throw new DaoException("Error borrando empleado", ex);
        }
    }

    private Empleado mapRow(ResultSet rs) throws SQLException {
        Empleado e = new Empleado();
        e.setId(rs.getInt("id"));
        e.setEstacionId(rs.getInt("estacion_id"));
        Integer supId = rs.getInt("supervisor_id");
        e.setSupervisorId(rs.wasNull() ? null : supId);
        e.setNumeroInterno(rs.getString("numero_interno"));
        e.setDocumento(rs.getString("documento"));
        e.setNombre(rs.getString("nombre"));
        e.setContacto(rs.getString("contacto"));
        e.setFechaIncorporacion(rs.getDate("fecha_incorporacion").toLocalDate());
        return e;
    }
}