package persistencia.dao;

import dominio.TarjetaFidelizacion;
import persistencia.*;
import java.sql.*;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

/** DAO para TarjetaFidelizacion. Recibe Connection para transacciones. */
public class TarjetaFidelizacionDAO {

    private static final String INSERT = """
        INSERT INTO tarjeta_fidelizacion (numero, fecha_emision, cliente_id, fecha_asignacion)
        VALUES (?, ?, ?, ?)
        """;
    private static final String FIND_BY_ID = "SELECT * FROM tarjeta_fidelizacion WHERE id = ?";
    private static final String FIND_BY_NUMERO = "SELECT * FROM tarjeta_fidelizacion WHERE numero = ?";
    private static final String FIND_BY_CLIENTE = "SELECT * FROM tarjeta_fidelizacion WHERE cliente_id = ?";
    private static final String FIND_PRIMERA_LIBRE = """
        SELECT * FROM tarjeta_fidelizacion WHERE cliente_id IS NULL ORDER BY fecha_emision LIMIT 1
        """;
    private static final String FIND_ALL = "SELECT * FROM tarjeta_fidelizacion ORDER BY fecha_emision";
    private static final String UPDATE = """
        UPDATE tarjeta_fidelizacion SET numero=?, fecha_emision=?, cliente_id=?, fecha_asignacion=?
        WHERE id = ?
        """;
    private static final String ASIGNAR = """
        UPDATE tarjeta_fidelizacion SET cliente_id=?, fecha_asignacion=?
        WHERE id = ? AND cliente_id IS NULL
        """;
    private static final String LIBERAR = """
        UPDATE tarjeta_fidelizacion SET cliente_id=NULL, fecha_asignacion=NULL
        WHERE id = ? AND cliente_id IS NOT NULL
        """;
    private static final String DELETE = "DELETE FROM tarjeta_fidelizacion WHERE id = ?";

    public int insert(TarjetaFidelizacion t, Connection tx) throws DaoException {
        try (PreparedStatement ps = tx.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, t.getNumero());
            ps.setDate(2, Date.valueOf(t.getFechaEmision()));
            if (t.getClienteId() != null) ps.setInt(3, t.getClienteId());
            else ps.setNull(3, Types.INTEGER);
            if (t.getFechaAsignacion() != null) ps.setDate(4, Date.valueOf(t.getFechaAsignacion()));
            else ps.setNull(4, Types.DATE);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    t.setId(id);
                    return id;
                }
                throw new DaoException("No se generó ID para tarjeta");
            }
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new DuplicateKeyException("Número de tarjeta duplicado: " + t.getNumero(), ex);
        } catch (SQLException ex) {
            if ("45000".equals(ex.getSQLState())) {
                throw new IntegrityException(ex.getMessage(), ex);
            }
            throw new DaoException("Error insertando tarjeta", ex);
        }
    }

    public TarjetaFidelizacion findById(int id, Connection c) throws DaoException {
        try (PreparedStatement ps = c.prepareStatement(FIND_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
                throw new NotFoundException("Tarjeta no encontrada: " + id);
            }
        } catch (SQLException ex) {
            throw new DaoException("Error buscando tarjeta por id", ex);
        }
    }

    public TarjetaFidelizacion findByNumero(String numero, Connection c) throws DaoException {
        try (PreparedStatement ps = c.prepareStatement(FIND_BY_NUMERO)) {
            ps.setString(1, numero);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
                return null;
            }
        } catch (SQLException ex) {
            throw new DaoException("Error buscando tarjeta por número", ex);
        }
    }

    public TarjetaFidelizacion findByCliente(int clienteId, Connection c) throws DaoException {
        try (PreparedStatement ps = c.prepareStatement(FIND_BY_CLIENTE)) {
            ps.setInt(1, clienteId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
                return null;
            }
        } catch (SQLException ex) {
            throw new DaoException("Error buscando tarjeta por cliente", ex);
        }
    }

    public TarjetaFidelizacion findPrimeraLibre(Connection c) throws DaoException {
        try (PreparedStatement ps = c.prepareStatement(FIND_PRIMERA_LIBRE);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return mapRow(rs);
            return null;
        } catch (SQLException ex) {
            throw new DaoException("Error buscando tarjeta libre", ex);
        }
    }

    public List<TarjetaFidelizacion> findAll(Connection c) throws DaoException {
        List<TarjetaFidelizacion> lista = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(FIND_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapRow(rs));
            return lista;
        } catch (SQLException ex) {
            throw new DaoException("Error listando tarjetas", ex);
        }
    }

    public void update(TarjetaFidelizacion t, Connection conn) throws DaoException {
        try (PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setString(1, t.getNumero());
            ps.setDate(2, Date.valueOf(t.getFechaEmision()));
            if (t.getClienteId() != null) ps.setInt(3, t.getClienteId());
            else ps.setNull(3, Types.INTEGER);
            if (t.getFechaAsignacion() != null) ps.setDate(4, Date.valueOf(t.getFechaAsignacion()));
            else ps.setNull(4, Types.DATE);
            ps.setInt(5, t.getId());
            int rows = ps.executeUpdate();
            if (rows == 0) throw new NotFoundException("Tarjeta no encontrada para actualizar: " + t.getId());
        } catch (SQLIntegrityConstraintViolationException ex) {
            if ("45000".equals(ex.getSQLState())) {
                throw new IntegrityException(ex.getMessage(), ex);
            }
            throw new DuplicateKeyException("Número de tarjeta duplicado: " + t.getNumero(), ex);
        } catch (SQLException ex) {
            if ("45000".equals(ex.getSQLState())) {
                throw new IntegrityException(ex.getMessage(), ex);
            }
            throw new DaoException("Error actualizando tarjeta", ex);
        }
    }

    /** Asigna tarjeta libre a cliente (UPDATE atómico, respeta CHECK BD). */
    public boolean asignarACliente(int tarjetaId, int clienteId, LocalDate fecha, Connection tx) throws DaoException {
        try (PreparedStatement ps = tx.prepareStatement(ASIGNAR)) {
            ps.setInt(1, clienteId);
            ps.setDate(2, Date.valueOf(fecha));
            ps.setInt(3, tarjetaId);
            int rows = ps.executeUpdate();
            return rows > 0; // false = tarjeta no estaba libre o no existe
        } catch (SQLException ex) {
            if ("45000".equals(ex.getSQLState())) {
                throw new IntegrityException(ex.getMessage(), ex);
            }
            throw new DaoException("Error asignando tarjeta", ex);
        }
    }

    /** Libera tarjeta asignada (UPDATE atómico, respeta CHECK BD). */
    public boolean liberar(int tarjetaId, Connection tx) throws DaoException {
        try (PreparedStatement ps = tx.prepareStatement(LIBERAR)) {
            ps.setInt(1, tarjetaId);
            int rows = ps.executeUpdate();
            return rows > 0; // false = tarjeta no estaba asignada o no existe
        } catch (SQLException ex) {
            if ("45000".equals(ex.getSQLState())) {
                throw new IntegrityException(ex.getMessage(), ex);
            }
            throw new DaoException("Error liberando tarjeta", ex);
        }
    }

    public void delete(int id, Connection conn) throws DaoException {
        try (PreparedStatement ps = conn.prepareStatement(DELETE)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            if (rows == 0) throw new NotFoundException("Tarjeta no encontrada para borrar: " + id);
        } catch (SQLException ex) {
            throw new DaoException("Error borrando tarjeta", ex);
        }
    }

    private TarjetaFidelizacion mapRow(ResultSet rs) throws SQLException {
        TarjetaFidelizacion t = new TarjetaFidelizacion();
        t.setId(rs.getInt("id"));
        t.setNumero(rs.getString("numero"));
        t.setFechaEmision(rs.getDate("fecha_emision").toLocalDate());
        Integer cliId = rs.getInt("cliente_id");
        t.setClienteId(rs.wasNull() ? null : cliId);
        LocalDate fAsig = rs.getDate("fecha_asignacion") != null ? rs.getDate("fecha_asignacion").toLocalDate() : null;
        t.setFechaAsignacion(fAsig);
        return t;
    }
}