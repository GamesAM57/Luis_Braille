package persistencia.dao;

import dominio.Estacion;
import persistencia.*;
import java.sql.*;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

/** DAO para Estación. Recibe Connection para transacciones. */
public class EstacionDAO {

    private static final String INSERT = """
        INSERT INTO estacion (codigo, nombre_comercial, direccion, telefono, fecha_apertura)
        VALUES (?, ?, ?, ?, ?)
        """;
    private static final String FIND_BY_ID = "SELECT * FROM estacion WHERE id = ?";
    private static final String FIND_BY_CODIGO = "SELECT * FROM estacion WHERE codigo = ?";
    private static final String FIND_ALL = "SELECT * FROM estacion ORDER BY codigo";
    private static final String UPDATE = """
        UPDATE estacion SET codigo=?, nombre_comercial=?, direccion=?, telefono=?, fecha_apertura=?
        WHERE id = ?
        """;
    private static final String DELETE = "DELETE FROM estacion WHERE id = ?";

    public int insert(Estacion e, Connection tx) throws DaoException {
        try (PreparedStatement ps = tx.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, e.getCodigo());
            ps.setString(2, e.getNombreComercial());
            ps.setString(3, e.getDireccion());
            ps.setString(4, e.getTelefono());
            ps.setDate(5, Date.valueOf(e.getFechaApertura()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    e.setId(id);
                    return id;
                }
                throw new DaoException("No se generó ID para estación");
            }
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new DuplicateKeyException("Código de estación duplicado: " + e.getCodigo(), ex);
        } catch (SQLException ex) {
            throw new DaoException("Error insertando estación", ex);
        }
    }

    public Estacion findById(int id, Connection c) throws DaoException {
        try (PreparedStatement ps = c.prepareStatement(FIND_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
                throw new NotFoundException("Estación no encontrada: " + id);
            }
        } catch (SQLException ex) {
            throw new DaoException("Error buscando estación por id", ex);
        }
    }

    public Estacion findByCodigo(String codigo, Connection c) throws DaoException {
        try (PreparedStatement ps = c.prepareStatement(FIND_BY_CODIGO)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
                return null; // no exception, opcional
            }
        } catch (SQLException ex) {
            throw new DaoException("Error buscando estación por código", ex);
        }
    }

    public List<Estacion> findAll(Connection c) throws DaoException {
        List<Estacion> lista = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(FIND_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapRow(rs));
            return lista;
        } catch (SQLException ex) {
            throw new DaoException("Error listando estaciones", ex);
        }
    }

    public void update(Estacion e, Connection c) throws DaoException {
        try (PreparedStatement ps = c.prepareStatement(UPDATE)) {
            ps.setString(1, e.getCodigo());
            ps.setString(2, e.getNombreComercial());
            ps.setString(3, e.getDireccion());
            ps.setString(4, e.getTelefono());
            ps.setDate(5, Date.valueOf(e.getFechaApertura()));
            ps.setInt(6, e.getId());
            int rows = ps.executeUpdate();
            if (rows == 0) throw new NotFoundException("Estación no encontrada para actualizar: " + e.getId());
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new DuplicateKeyException("Código de estación duplicado: " + e.getCodigo(), ex);
        } catch (SQLException ex) {
            throw new DaoException("Error actualizando estación", ex);
        }
    }

    public void delete(int id, Connection c) throws DaoException {
        try (PreparedStatement ps = c.prepareStatement(DELETE)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            if (rows == 0) throw new NotFoundException("Estación no encontrada para borrar: " + id);
        } catch (SQLException ex) {
            throw new DaoException("Error borrando estación", ex);
        }
    }

    private Estacion mapRow(ResultSet rs) throws SQLException {
        Estacion e = new Estacion();
        e.setId(rs.getInt("id"));
        e.setCodigo(rs.getString("codigo"));
        e.setNombreComercial(rs.getString("nombre_comercial"));
        e.setDireccion(rs.getString("direccion"));
        e.setTelefono(rs.getString("telefono"));
        e.setFechaApertura(rs.getDate("fecha_apertura").toLocalDate());
        return e;
    }
}