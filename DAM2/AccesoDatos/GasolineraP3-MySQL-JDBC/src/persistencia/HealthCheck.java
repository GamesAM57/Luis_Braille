package persistencia;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Comprueba si la base de datos MySQL está accesible y responde.
 * Usado al arrancar la app para decidir modo (MySQL vs JSON/CSV).
 */
public class HealthCheck {

    /**
     * Ejecuta un "ping" simple: SELECT 1.
     *
     * @return true si la BD responde correctamente, false si hay cualquier error
     *         (red, credenciales, BD parada, etc.)
     */
    public static boolean check() {
        try {
            // Obtener conexión del singleton
            Connection conn = ConnectionManager.getInstance().getConnection();

            // try-with-resources: cierra Statement y ResultSet automáticamente
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT 1")) {

                // Ejecuta SELECT 1 (query más simple posible)
                // Si llega aquí, la BD está viva y accesible
                return rs.next(); // true si hay fila (siempre la hay con SELECT 1)
            }
        } catch (SQLException e) {
            // Cualquier error (red, auth, BD caída) → false
            return false;
        }
    }
}