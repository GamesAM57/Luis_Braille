import persistencia.ConnectionManager;
import persistencia.dao.*;
import dominio.*;

import java.math.BigDecimal;
import java.sql.Connection;

/** Test integración: Proveedor + AcuerdoSuministro (trigger: no borrar último acuerdo). */
public class TestProveedorAcuerdo {
    public static void main(String[] args) throws Exception {
        ConnectionManager cm = ConnectionManager.getInstance();

        // 1. Conexión normal
        try (Connection c = cm.getConnection()) {
            System.out.println("✅ Conexión normal OK");
        }

        String uid = String.valueOf(System.currentTimeMillis()).substring(7);
        int provId = 0, prodId = 0, acuerdoId = 0;

        // 2. Test alta Proveedor + Producto previo + Acuerdo
        Connection tx = cm.beginTx();
        try {
            ProveedorDAO provDAO = new ProveedorDAO();
            ProductoDAO prodDAO = new ProductoDAO();
            AcuerdoSuministroDAO acuDAO = new AcuerdoSuministroDAO();

            // Insertar proveedor (fiscal único con uid)
            Proveedor prov = new Proveedor("PROV-" + uid, "FISCAL-" + uid, "Distribuciones S.L.", "contacto@dist.com");
            provId = provDAO.insert(prov, tx);
            System.out.println("✅ Proveedor insertado: id=" + provId);

            // Insertar producto necesario para el acuerdo (necesitamos un producto en BD)
            ProductoEnvasado prod = new ProductoEnvasado("REF-PROV-" + uid, "Agua 1.5L", new BigDecimal("1.00"), "ACTIVO", "Botella 1.5L");
            prodId = prodDAO.insert(prod, tx);
            System.out.println("✅ Producto insertado para acuerdo: id=" + prodId);

            // Insertar acuerdo de suministro (primer acuerdo del proveedor y del producto)
            AcuerdoSuministro acu = new AcuerdoSuministro(provId, prodId, "REF-PROV-AGUA", new BigDecimal("0.75"), 5);
            acuerdoId = acuDAO.insert(acu, tx);
            System.out.println("✅ Acuerdo insertado: id=" + acuerdoId);

            cm.commit(tx);
            System.out.println("✅ Commit OK");

        } catch (Exception e) {
            cm.rollback(tx);
            System.err.println("❌ Rollback: " + e.getMessage());
            throw e;
        }

        // 3. Test Trigger: No se puede borrar el último acuerdo de un proveedor/producto
        System.out.println("\n--- Test Trigger: Borrar último acuerdo (debe fallar) ---");
        tx = cm.beginTx();
        try {
            AcuerdoSuministroDAO acuDAO = new AcuerdoSuministroDAO();
            acuDAO.delete(acuerdoId, tx); // es el único acuerdo de este proveedor y producto
            cm.commit(tx);
            System.err.println("❌ DEBERÍA HABER FALLADO (borrar último acuerdo)");
        } catch (persistencia.IntegrityException e) {
            cm.rollback(tx);
            System.out.println("✅ Trigger no-borrar-último-acuerdo funcionó: " + e.getMessage());
        } catch (Exception e) {
            cm.rollback(tx);
            System.err.println("❌ Error inesperado: " + e.getMessage());
            throw e;
        }

        System.out.println("\n🎉 TEST PROVEEDOR + ACUERDO OK");
    }
}