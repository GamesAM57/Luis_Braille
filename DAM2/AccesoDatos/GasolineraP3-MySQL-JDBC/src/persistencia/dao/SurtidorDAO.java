package persistencia.dao;

import dominio.Surtidor;
import persistencia.*;
import java.sql.*;
import java.util.*;

/** DAO para Surtidor. Recibe Connection para transacciones. */
public class SurtidorDAO {

    private static final String INSERT = """
        INSERT INTO surtidor (estacion_id, codigo_equipo, numero_visible, tipo_combustible, estado_servicio)
        VALUES (?, ?, ?, ?, ?)
        """;
    private static final String FIND_BY_ID = "SELECT * FROM surtidor WHERE id = ?";
    private static final String FIND_BY_CODIGO = "SELECT * FROM surtidor WHERE codigo_equipo = ?";
    private static final String FIND_BY_ESTACION = "SELECT * FROM surtidor WHERE estacion_id = ? ORDER BY numero_visible";
    private static final String FIND_ALL = "SELECT * FROM surtidor ORDER BY estacion_id, numero_visible";
    private static final String UPDATE = """
        UPDATE surtidor SET codigo_equipo=?, numero_visible=?, tipo_combustible=?, estado_servicio=?
        WHERE id = ?
        """;
    private static final String DELETE = "DELETE FROM surtidor WHERE id = ?";

    public int insert(Surtidor s, Connection tx) throws DaoException {
        try (PreparedStatement ps = tx.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, s.getEstacionId());
            ps.setString(2, s.getCodigoEquipo());
            ps.setInt(3, s.getNumeroVisible());
            ps.setString(4, s.getTipoCombustible());
            ps.setString(5, s.getEstadoServicio());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    s.setId(id);
                    return id;
                }
                throw new DaoException("No se generó ID para surtidor");
            }
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new DuplicateKeyException("Surtidor duplicado (código equipo o número visible en estación)", ex);
        } catch (SQLException ex) {
            throw new DaoException("Error insertando surtidor", ex);
        }
    }

    public Surtidor findById(int id, Connection c) throws DaoException {
        try (PreparedStatement ps = c.prepareStatement(FIND_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
                throw new NotFoundException("Surtidor no encontrado: " + id);
            }
        } catch (SQLException ex) {
            throw new DaoException("Error buscando surtidor por id", ex);
        }
    }

    public Surtidor findByCodigo(String codigo, Connection c) throws DaoException {
        try (PreparedStatement ps = c.prepareStatement(FIND_BY_CODIGO)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
                return null;
            }
        } catch (SQLException ex) {
            throw new DaoException("Error buscando surtidor por código", ex);
        }
    }

    public List<Surtidor> findByEstacion(int estacionId, Connection c) throws DaoException {
        List<Surtidor> lista = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(FIND_BY_ESTACION)) {
            ps.setInt(1, estacionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapRow(rs));
                return lista;
            }
        } catch (SQLException ex) {
            throw new DaoException("Error listando surtidores por estación", ex);
        }
    }

    public List<Surtidor> findAll(Connection c) throws DaoException {
        List<Surtidor> lista = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(FIND_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapRow(rs));
            return lista;
        } catch (SQLException ex) {
            throw new DaoException("Error listando surtidores", ex);
        }
    }

    public void update(Surtidor s, Connection c) throws DaoException {
        try (PreparedStatement ps = c.prepareStatement(UPDATE)) {
            ps.setString(1, s.getCodigoEquipo());
            ps.setInt(2, s.getNumeroVisible());
            ps.setString(3, s.getTipoCombustible());
            ps.setString(4, s.getEstadoServicio());
            ps.setInt(5, s.getId());
            int rows = ps.executeUpdate();
            if (rows == 0) throw new NotFoundException("Surtidor no encontrado para actualizar: " + s.getId());
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new DuplicateKeyException("Código equipo o número visible duplicado", ex);
        } catch (SQLException ex) {
            throw new DaoException("Error actualizando surtidor", ex);
        }
    }

    public void delete(int id, Connection c) throws DaoException {
        try (PreparedStatement ps = c.prepareStatement(DELETE)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            if (rows == 0) throw new NotFoundException("Surtidor no encontrado para borrar: " + id);
        } catch (SQLException ex) {
            throw new DaoException("Error borrando surtidor", ex);
        }
    }

    private Surtidor mapRow(ResultSet rs) throws SQLException {
        Surtidor s = new Surtidor();
        s.setId(rs.getInt("id"));
        s.setEstacionId(rs.getInt("estacion_id"));
        s.setCodigoEquipo(rs.getString("codigo_equipo"));
        s.setNumeroVisible(rs.getInt("numero_visible"));
        s.setTipoCombustible(rs.getString("tipo_combustible"));
        s.setEstadoServicio(rs.getString("estado_servicio"));
        return s;
    }
}