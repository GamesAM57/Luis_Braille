package persistencia.dao;

import dominio.PeriodoFuncion;
import persistencia.*;
import java.sql.*;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

/** DAO para PeriodoFuncion. Recibe Connection para transacciones. */
public class PeriodoFuncionDAO {

    private static final String INSERT = """
        INSERT INTO periodo_funcion (empleado_id, funcion, fecha_inicio, fecha_fin)
        VALUES (?, ?, ?, ?)
        """;
    private static final String FIND_BY_ID = "SELECT * FROM periodo_funcion WHERE id = ?";
    private static final String FIND_BY_EMPLEADO = "SELECT * FROM periodo_funcion WHERE empleado_id = ? ORDER BY fecha_inicio";
    private static final String FIND_BY_EMPLEADO_FUNCION = "SELECT * FROM periodo_funcion WHERE empleado_id = ? AND funcion = ? ORDER BY fecha_inicio";
    private static final String FIND_ALL = "SELECT * FROM periodo_funcion ORDER BY empleado_id, fecha_inicio";
    private static final String UPDATE = """
        UPDATE periodo_funcion SET empleado_id=?, funcion=?, fecha_inicio=?, fecha_fin=?
        WHERE id = ?
        """;
    private static final String DELETE = "DELETE FROM periodo_funcion WHERE id = ?";

    public int insert(PeriodoFuncion p, Connection tx) throws DaoException {
        try (PreparedStatement ps = tx.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.getEmpleadoId());
            ps.setString(2, p.getFuncion());
            ps.setDate(3, Date.valueOf(p.getFechaInicio()));
            if (p.getFechaFin() != null) ps.setDate(4, Date.valueOf(p.getFechaFin()));
            else ps.setNull(4, Types.DATE);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    p.setId(id);
                    return id;
                }
                throw new DaoException("No se generó ID para periodo_funcion");
            }
        } catch (SQLIntegrityConstraintViolationException ex) {
            // Trigger sp_comprobar_periodo lanza SQLState 45000
            if ("45000".equals(ex.getSQLState())) {
                throw new IntegrityException(ex.getMessage(), ex);
            }
            throw new DuplicateKeyException("Periodo duplicado (empleado+función)", ex);
        } catch (SQLException ex) {
            if ("45000".equals(ex.getSQLState())) {
                throw new IntegrityException(ex.getMessage(), ex);
            }
            throw new DaoException("Error insertando periodo_funcion", ex);
        }
    }

    public PeriodoFuncion findById(int id, Connection c) throws DaoException {
        try (PreparedStatement ps = c.prepareStatement(FIND_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
                throw new NotFoundException("PeriodoFuncion no encontrado: " + id);
            }
        } catch (SQLException ex) {
            throw new DaoException("Error buscando periodo por id", ex);
        }
    }

    public List<PeriodoFuncion> findByEmpleado(int empleadoId, Connection c) throws DaoException {
        List<PeriodoFuncion> lista = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(FIND_BY_EMPLEADO)) {
            ps.setInt(1, empleadoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapRow(rs));
                return lista;
            }
        } catch (SQLException ex) {
            throw new DaoException("Error listando periodos por empleado", ex);
        }
    }

    public List<PeriodoFuncion> findByEmpleadoFuncion(int empleadoId, String funcion, Connection c) throws DaoException {
        List<PeriodoFuncion> lista = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(FIND_BY_EMPLEADO_FUNCION)) {
            ps.setInt(1, empleadoId);
            ps.setString(2, funcion);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapRow(rs));
                return lista;
            }
        } catch (SQLException ex) {
            throw new DaoException("Error listando periodos por empleado+función", ex);
        }
    }

    public List<PeriodoFuncion> findAll(Connection c) throws DaoException {
        List<PeriodoFuncion> lista = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(FIND_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapRow(rs));
            return lista;
        } catch (SQLException ex) {
            throw new DaoException("Error listando periodos", ex);
        }
    }

    public void update(PeriodoFuncion p, Connection c) throws DaoException {
        try (PreparedStatement ps = c.prepareStatement(UPDATE)) {
            ps.setInt(1, p.getEmpleadoId());
            ps.setString(2, p.getFuncion());
            ps.setDate(3, Date.valueOf(p.getFechaInicio()));
            if (p.getFechaFin() != null) ps.setDate(4, Date.valueOf(p.getFechaFin()));
            else ps.setNull(4, Types.DATE);
            ps.setInt(5, p.getId());
            int rows = ps.executeUpdate();
            if (rows == 0) throw new NotFoundException("PeriodoFuncion no encontrado para actualizar: " + p.getId());
        } catch (SQLIntegrityConstraintViolationException ex) {
            if ("45000".equals(ex.getSQLState())) {
                throw new IntegrityException(ex.getMessage(), ex);
            }
            throw new DuplicateKeyException("Periodo duplicado", ex);
        } catch (SQLException ex) {
            if ("45000".equals(ex.getSQLState())) {
                throw new IntegrityException(ex.getMessage(), ex);
            }
            throw new DaoException("Error actualizando periodo_funcion", ex);
        }
    }

    public void delete(int id, Connection c) throws DaoException {
        try (PreparedStatement ps = c.prepareStatement(DELETE)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            if (rows == 0) throw new NotFoundException("PeriodoFuncion no encontrado para borrar: " + id);
        } catch (SQLException ex) {
            throw new DaoException("Error borrando periodo_funcion", ex);
        }
    }

    private PeriodoFuncion mapRow(ResultSet rs) throws SQLException {
        PeriodoFuncion p = new PeriodoFuncion();
        p.setId(rs.getInt("id"));
        p.setEmpleadoId(rs.getInt("empleado_id"));
        p.setFuncion(rs.getString("funcion"));
        p.setFechaInicio(rs.getDate("fecha_inicio").toLocalDate());
        LocalDate fin = rs.getDate("fecha_fin") != null ? rs.getDate("fecha_fin").toLocalDate() : null;
        p.setFechaFin(fin);
        return p;
    }
}