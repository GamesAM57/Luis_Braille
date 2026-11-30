package persistencia;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Singleton que gestiona las conexiones JDBC a MySQL.
 * Usa DriverManager simple (sin pool) - suficiente para práctica académica.
 */
public class ConnectionManager {

    // Instancia única (patrón Singleton)
    private static ConnectionManager instance;

    // Parámetros de conexión
    private String url;
    private String user;
    private String password;

    /**
     * Constructor privado - carga configuración al crear la instancia.
     * Orden de prioridad:
     *   1. db.properties (archivo local, no en git)
     *   2. Variables de entorno del sistema (JDBC_URL, JDBC_USER, JDBC_PASSWORD)
     */
    private ConnectionManager() {
        cargarConfiguracion();
    }

    /**
     * Devuelve la instancia única (thread-safe básico).
     */
    public static synchronized ConnectionManager getInstance() {
        if (instance == null) {
            instance = new ConnectionManager();
        }
        return instance;
    }

    /**
     * Abre y devuelve una NUEVA conexión JDBC (autocommit=true).
     * Quien llama es responsable de cerrarla (try-with-resources).
     */
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    /**
     * Abre una conexión con autocommit=false para transacción manual.
     * Quien llama DEBE llamar commit() o rollback() y cerrar la conexión.
     */
    public Connection beginTx() throws SQLException {
        Connection c = DriverManager.getConnection(url, user, password);
        c.setAutoCommit(false);
        return c;
    }

    /** Commit y cierra la conexión de transacción. */
    public void commit(Connection c) throws SQLException {
        if (c != null && !c.isClosed()) {
            c.commit();
            c.close();
        }
    }

    /** Rollback y cierra la conexión de transacción. */
    public void rollback(Connection c) throws SQLException {
        if (c != null && !c.isClosed()) {
            c.rollback();
            c.close();
        }
    }

    /**
     * Carga parámetros desde db.properties o variables de entorno.
     * Lanza RuntimeException si no encuentra configuración válida.
     */
    private void cargarConfiguracion() {
        Properties props = new Properties();

        // 1. Intentar leer db.properties (archivo junto al jar/proyecto)
        try (InputStream in = new FileInputStream("db.properties")) {
            props.load(in);
        } catch (IOException ignored) {
            // No existe db.properties → seguimos a variables de entorno
        }

        // 2. Leer de Properties (archivo) o fallback a System.getenv()
        this.url      = props.getProperty("jdbc.url",      System.getenv("JDBC_URL"));
        this.user     = props.getProperty("jdbc.user",     System.getenv("JDBC_USER"));
        this.password = props.getProperty("jdbc.password", System.getenv("JDBC_PASSWORD"));

        // Validar que tenemos lo mínimo
        if (url == null || user == null || password == null) {
            throw new IllegalStateException(
                "Configuración JDBC incompleta. " +
                "Crea db.properties basado en db.properties.template " +
                "o define variables de entorno JDBC_URL, JDBC_USER, JDBC_PASSWORD"
            );
        }
    }
}