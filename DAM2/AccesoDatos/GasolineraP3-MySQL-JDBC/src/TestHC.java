import java.sql.*;

public class TestHC {
    public static void main(String[] args) {
        System.out.println("Probando conexión MySQL...\n");

        String url = "jdbc:mysql://127.0.0.1:3306/gasolinera?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";

        // Probar con root:root
        try (Connection conn = DriverManager.getConnection(url, "root", "root")) {
            System.out.println("✅ root:root FUNCIONA");
            try (Statement s = conn.createStatement(); ResultSet rs = s.executeQuery("SELECT 1")) {
                rs.next();
                System.out.println("  SELECT 1 = " + rs.getInt(1));
            }
        } catch (SQLException e) {
            System.out.println("❌ root:root falla: " + e.getMessage());
        }

        // Probar con gasolinera_app:usuario
        try (Connection conn = DriverManager.getConnection(url, "gasolinera_app", "usuario")) {
            System.out.println("✅ gasolinera_app:usuario FUNCIONA");
        } catch (SQLException e) {
            System.out.println("❌ gasolinera_app:usuario falla: " + e.getMessage());
        }
    }
}