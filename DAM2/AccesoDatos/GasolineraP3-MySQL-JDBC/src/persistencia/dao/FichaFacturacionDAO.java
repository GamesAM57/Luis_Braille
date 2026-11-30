package persistencia.dao;

import dominio.FichaFacturacion;
import persistencia.*;
import java.sql.*;
import java.util.*;

/** DAO para FichaFacturación. Recibe Connection para transacciones. */
public class FichaFacturacionDAO {

    private static final String INSERT = """
        INSERT INTO ficha_facturacion (estacion_id, codigo_configuracion, serie_ticket, siguiente_numero, texto_pie)
        VALUES (?, ?, ?, ?, ?)
        """;
    private static final String FIND_BY_ID = "SELECT * FROM ficha_facturacion WHERE id = ?";
    private static final String FIND_BY_ESTACION = "SELECT * FROM ficha_facturacion WHERE estacion_id = ?";
    private static final String FIND_ALL = "SELECT * FROM ficha_facturacion ORDER BY id";
    private static final String UPDATE = """
        UPDATE ficha_facturacion SET codigo_configuracion=?, serie_ticket=?, siguiente_numero=?, texto_pie=?
        WHERE id = ?
        """;
    private static final String DELETE = "DELETE FROM ficha_facturacion WHERE id = ?";

    public int insert(FichaFacturacion f, Connection tx) throws DaoException {
        try (PreparedStatement ps = tx.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, f.getEstacionId());
            ps.setString(2, f.getCodigoConfiguracion());
            ps.setString(3, f.getSerieTicket());
            ps.setInt(4, f.getSiguienteNumero());
            ps.setString(5, f.getTextoPie());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    f.setId(id);
                    return id;
                }
                throw new DaoException("No se generó ID para ficha facturación");
            }
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new DuplicateKeyException("Ficha facturación duplicada (estación, código o serie)", ex);
        } catch (SQLException ex) {
            throw new DaoException("Error insertando ficha facturación", ex);
        }
    }

    public FichaFacturacion findById(int id, Connection c) throws DaoException {
        try (PreparedStatement ps = c.prepareStatement(FIND_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
                throw new NotFoundException("Ficha facturación no encontrada: " + id);
            }
        } catch (SQLException ex) {
            throw new DaoException("Error buscando ficha por id", ex);
        }
    }

    public FichaFacturacion findByEstacionId(int estacionId, Connection c) throws DaoException {
        try (PreparedStatement ps = c.prepareStatement(FIND_BY_ESTACION)) {
            ps.setInt(1, estacionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
                return null;
            }
        } catch (SQLException ex) {
            throw new DaoException("Error buscando ficha por estación", ex);
        }
    }

    public List<FichaFacturacion> findAll(Connection c) throws DaoException {
        List<FichaFacturacion> lista = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(FIND_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapRow(rs));
            return lista;
        } catch (SQLException ex) {
            throw new DaoException("Error listando fichas facturación", ex);
        }
    }

    public void update(FichaFacturacion f, Connection c) throws DaoException {
        try (PreparedStatement ps = c.prepareStatement(UPDATE)) {
            ps.setString(1, f.getCodigoConfiguracion());
            ps.setString(2, f.getSerieTicket());
            ps.setInt(3, f.getSiguienteNumero());
            ps.setString(4, f.getTextoPie());
            ps.setInt(5, f.getId());
            int rows = ps.executeUpdate();
            if (rows == 0) throw new NotFoundException("Ficha no encontrada para actualizar: " + f.getId());
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new DuplicateKeyException("Código/serie de ficha duplicado", ex);
        } catch (SQLException ex) {
            throw new DaoException("Error actualizando ficha facturación", ex);
        }
    }

    public void delete(int id, Connection c) throws DaoException {
        try (PreparedStatement ps = c.prepareStatement(DELETE)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            if (rows == 0) throw new NotFoundException("Ficha no encontrada para borrar: " + id);
        } catch (SQLException ex) {
            throw new DaoException("Error borrando ficha facturación", ex);
        }
    }

    private FichaFacturacion mapRow(ResultSet rs) throws SQLException {
        FichaFacturacion f = new FichaFacturacion();
        f.setId(rs.getInt("id"));
        f.setEstacionId(rs.getInt("estacion_id"));
        f.setCodigoConfiguracion(rs.getString("codigo_configuracion"));
        f.setSerieTicket(rs.getString("serie_ticket"));
        f.setSiguienteNumero(rs.getInt("siguiente_numero"));
        f.setTextoPie(rs.getString("texto_pie"));
        return f;
    }
}