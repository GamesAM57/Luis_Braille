import persistencia.ConnectionManager;
import persistencia.dao.*;
import dominio.*;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/** Test integración: Producto polimórfico (Envasado/Granel) + trigger inmutabilidad modalidad + trigger historial precio. */
public class TestProductoPolimorfico {
    public static void main(String[] args) throws Exception {
        ConnectionManager cm = ConnectionManager.getInstance();

        // 1. Conexión normal
        try (Connection c = cm.getConnection()) {
            System.out.println("✅ Conexión normal OK");
        }

        String uid = String.valueOf(System.currentTimeMillis()).substring(7);
        int envId = 0, granId = 0;

        // 2. Test INSERT Envasado y Granel
        Connection tx = cm.beginTx();
        try {
            ProductoDAO pDAO = new ProductoDAO();

            // Producto Envasado
            ProductoEnvasado env = new ProductoEnvasado("REF-ENV-" + uid, "Aceite 5L", new BigDecimal("25.50"), "ACTIVO", "Garrafa 5L");
            envId = pDAO.insert(env, tx);
            System.out.println("✅ Producto Envasado insertado: id=" + envId + ", ref=" + env.getReferencia());

            // Producto Granel
            ProductoGranel gran = new ProductoGranel("REF-GRA-" + uid, "Gasolina 95", new BigDecimal("1.65"), "ACTIVO", new BigDecimal("0.500"));
            granId = pDAO.insert(gran, tx);
            System.out.println("✅ Producto Granel insertado: id=" + granId + ", ref=" + gran.getReferencia());

            cm.commit(tx);
            System.out.println("✅ Commit OK");

            // Verificar lectura polimórfica (findById)
            try (Connection c2 = cm.getConnection()) {
                Producto p1 = pDAO.findById(envId, c2);
                System.out.println("✅ Leído polimórfico 1: " + p1.getClass().getSimpleName() + " -> " + p1);
                if (!(p1 instanceof ProductoEnvasado)) throw new Exception("Debería ser ProductoEnvasado");

                Producto p2 = pDAO.findById(granId, c2);
                System.out.println("✅ Leído polimórfico 2: " + p2.getClass().getSimpleName() + " -> " + p2);
                if (!(p2 instanceof ProductoGranel)) throw new Exception("Debería ser ProductoGranel");
            }

        } catch (Exception e) {
            cm.rollback(tx);
            System.err.println("❌ Rollback: " + e.getMessage());
            throw e;
        }

        // 3. Test Polimorfismo: validarCantidad y calcularImporte
        System.out.println("\n--- Test Polimorfismo cantidad e importe ---");
        try (Connection c = cm.getConnection()) {
            ProductoDAO pDAO = new ProductoDAO();
            Producto p1 = pDAO.findById(envId, c);
            Producto p2 = pDAO.findById(granId, c);

            // Envasado: requiere entero positivo
            boolean v1 = p1.validarCantidad(new BigDecimal("2.0")); // true (entero)
            boolean v2 = p1.validarCantidad(new BigDecimal("2.5")); // false (decimal)
            System.out.println("✅ Envasado validarCantidad(2.0): " + v1 + " (esperado true)");
            System.out.println("✅ Envasado validarCantidad(2.5): " + v2 + " (esperado false)");
            if (!v1 || v2) throw new Exception("Fallo validación envasado");

            BigDecimal imp1 = p1.calcularImporte(new BigDecimal("3")); // 3 * 25.50 = 76.50
            System.out.println("✅ Envasado calcularImporte(3): " + imp1);
            if (imp1.compareTo(new BigDecimal("76.50")) != 0) throw new Exception("Importe envasado incorrecto");

            // Granel: requiere múltiplo de precisionPesada (0.500)
            boolean g1 = p2.validarCantidad(new BigDecimal("1.500")); // true (múltiplo de 0.5)
            boolean g2 = p2.validarCantidad(new BigDecimal("1.250")); // false
            System.out.println("✅ Granel validarCantidad(1.500): " + g1 + " (esperado true)");
            System.out.println("✅ Granel validarCantidad(1.250): " + g2 + " (esperado false)");
            if (!g1 || g2) throw new Exception("Fallo validación granel");

            BigDecimal imp2 = p2.calcularImporte(new BigDecimal("10.5")); // 10.5 * 1.65 = 17.325 -> redondeo 17.33
            System.out.println("✅ Granel calcularImporte(10.5): " + imp2);
        }

        // 4. Test Trigger: Inmutabilidad de Modalidad (debe fallar)
        System.out.println("\n--- Test Trigger: Inmutabilidad Modalidad ---");
        tx = cm.beginTx();
        try {
            ProductoDAO pDAO = new ProductoDAO();
            Producto p = pDAO.findById(envId, tx);
            p.setModalidad("GRANEL"); // Cambiar modalidad de ENVASADO a GRANEL
            pDAO.update(p, tx);
            cm.commit(tx);
            System.err.println("❌ DEBERÍA HABER FALLADO (inmutabilidad modalidad)");
        } catch (persistencia.IntegrityException e) {
            cm.rollback(tx);
            System.out.println("✅ Trigger inmutabilidad modalidad funcionó: " + e.getMessage());
        } catch (Exception e) {
            cm.rollback(tx);
            System.err.println("❌ Error inesperado: " + e.getMessage());
            throw e;
        }

        // 5. Test Trigger: Historial de precios (AFTER UPDATE ON producto)
        System.out.println("\n--- Test Trigger: Historial Precios ---");
        tx = cm.beginTx();
        try {
            ProductoDAO pDAO = new ProductoDAO();
            Producto p = pDAO.findById(envId, tx);
            BigDecimal precioAnterior = p.getPrecioVenta();
            p.setPrecioVenta(new BigDecimal("29.99")); // Cambio de precio
            pDAO.update(p, tx);
            cm.commit(tx);
            System.out.println("✅ Precio actualizado de " + precioAnterior + " a 29.99");

            // Verificar tabla historial_precio
            try (Connection c2 = cm.getConnection();
                 PreparedStatement ps = c2.prepareStatement("SELECT * FROM historial_precio WHERE producto_id = ? ORDER BY id DESC LIMIT 1")) {
                ps.setInt(1, envId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("✅ Historial registrado correctamente: anterior=" + rs.getBigDecimal("precio_anterior") + ", nuevo=" + rs.getBigDecimal("precio_nuevo"));
                    } else {
                        throw new Exception("No se encontró registro en historial_precio");
                    }
                }
            }

        } catch (Exception e) {
            cm.rollback(tx);
            System.err.println("❌ Rollback: " + e.getMessage());
            throw e;
        }

        System.out.println("\n🎉 TEST PRODUCTO POLIMÓRFICO OK");
    }
}