import persistencia.ConnectionManager;
import persistencia.dao.*;
import dominio.*;

import java.sql.Connection;
import java.time.LocalDate;

/** Test rápido de integración: Estación + FichaFacturación + Surtidor en transacción. */
public class TestDAOs {
    public static void main(String[] args) throws Exception {
        ConnectionManager cm = ConnectionManager.getInstance();

        // 1. Conexión normal (health check)
        try (Connection c = cm.getConnection()) {
            System.out.println("✅ Conexión normal OK");
        }

        // 2. Transacción: insertar Estación + FichaFacturación + Surtidor
        Connection tx = cm.beginTx();
        try {
            EstacionDAO estDAO = new EstacionDAO();
            FichaFacturacionDAO fichaDAO = new FichaFacturacionDAO();
            SurtidorDAO surtDAO = new SurtidorDAO();

            String uid = String.valueOf(System.currentTimeMillis()).substring(7); // últimos 6 dígitos
            Estacion est = new Estacion("EST" + uid, "Estación Test", "Calle Falsa 123", "900111222", LocalDate.of(2024, 1, 15));
            int idEst = estDAO.insert(est, tx);
            System.out.println("✅ Estación insertada: id=" + idEst);

            FichaFacturacion ficha = new FichaFacturacion(idEst, "CFG" + uid, "Z", 1, "Gracias por su visita");
            int idFicha = fichaDAO.insert(ficha, tx);
            System.out.println("✅ FichaFacturación insertada: id=" + idFicha);

            Surtidor surt = new Surtidor(idEst, "SUR" + uid, 99, "DIESEL", "EN_SERVICIO");
            int idSurt = surtDAO.insert(surt, tx);
            System.out.println("✅ Surtidor insertado: id=" + idSurt);

            // Verificar lectura en la misma transacción
            Estacion leida = estDAO.findById(idEst, tx);
            System.out.println("✅ Leída en tx: " + leida);

            cm.commit(tx);
            System.out.println("✅ Commit OK");

            // Verificar persistencia tras commit
            try (Connection c2 = cm.getConnection()) {
                Estacion persistida = estDAO.findById(idEst, c2);
                System.out.println("✅ Persistida tras commit: " + persistida);
                var fichas = fichaDAO.findByEstacionId(idEst, c2);
                System.out.println("✅ Ficha vinculada: " + fichas);
                var surtidores = surtDAO.findByEstacion(idEst, c2);
                System.out.println("✅ Surtidores: " + surtidores.size());
            }

        } catch (Exception e) {
            cm.rollback(tx);
            System.err.println("❌ Rollback: " + e.getMessage());
            throw e;
        }

        System.out.println("\n🎉 TEST INTEGRACIÓN OK");
    }
}