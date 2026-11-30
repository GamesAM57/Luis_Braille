import persistencia.ConnectionManager;
import persistencia.dao.*;
import dominio.*;

import java.sql.Connection;
import java.time.LocalDate;

/** Test integración: Cliente + TarjetaFidelizacion (asignar/liberar, CHECK BD). */
public class TestClienteTarjeta {
    public static void main(String[] args) throws Exception {
        ConnectionManager cm = ConnectionManager.getInstance();

        // 1. Conexión normal
        try (Connection c = cm.getConnection()) {
            System.out.println("✅ Conexión normal OK");
        }

        // Variables entre bloques
        String uid = String.valueOf(System.currentTimeMillis()).substring(7);
        int clienteId = 0, tarjetaId = 0;

        // 2. Test Cliente CRUD
        Connection tx = cm.beginTx();
        try {
            ClienteDAO cliDAO = new ClienteDAO();
            TarjetaFidelizacionDAO tarDAO = new TarjetaFidelizacionDAO();

            // Insertar cliente
            Cliente cli = new Cliente("CLI" + uid, "Juan Test", "juan" + uid + "@test.com", "600111222");
            clienteId = cliDAO.insert(cli, tx);
            System.out.println("✅ Cliente insertado: id=" + clienteId);

            // Insertar tarjeta LIBRE (sin cliente)
            TarjetaFidelizacion tar = new TarjetaFidelizacion("TAR" + uid, LocalDate.of(2024, 1, 15));
            tarjetaId = tarDAO.insert(tar, tx);
            System.out.println("✅ Tarjeta libre insertada: id=" + tarjetaId + ", numero=" + tar.getNumero());

            cm.commit(tx);
            System.out.println("✅ Commit OK");

            // Verificar lectura tras commit
            try (Connection c2 = cm.getConnection()) {
                var cliLeido = cliDAO.findById(clienteId, c2);
                System.out.println("✅ Cliente leído: " + cliLeido);
                var tarLeida = tarDAO.findById(tarjetaId, c2);
                System.out.println("✅ Tarjeta leída: " + tarLeida);
            }

        } catch (Exception e) {
            cm.rollback(tx);
            System.err.println("❌ Rollback: " + e.getMessage());
            throw e;
        }

        // 3. Test ASIGNAR tarjeta a cliente (transacción atómica)
        System.out.println("\n--- Test ASIGNAR tarjeta ---");
        tx = cm.beginTx();
        try {
            TarjetaFidelizacionDAO tarDAO = new TarjetaFidelizacionDAO();

            boolean ok = tarDAO.asignarACliente(tarjetaId, clienteId, LocalDate.now(), tx);
            if (!ok) throw new Exception("Tarjeta no estaba libre o no existe");

            cm.commit(tx);
            System.out.println("✅ Asignar OK");

            // Verificar
            try (Connection c2 = cm.getConnection()) {
                var tar = tarDAO.findById(tarjetaId, c2);
                System.out.println("✅ Tarjeta asignada: " + tar);
                if (tar.getClienteId() != clienteId) throw new Exception("clienteId no coincide");
                if (tar.getFechaAsignacion() == null) throw new Exception("fechaAsignacion null");
            }

        } catch (Exception e) {
            cm.rollback(tx);
            System.err.println("❌ Rollback: " + e.getMessage());
            throw e;
        }

        // 4. Test LIBERAR tarjeta
        System.out.println("\n--- Test LIBERAR tarjeta ---");
        tx = cm.beginTx();
        try {
            TarjetaFidelizacionDAO tarDAO = new TarjetaFidelizacionDAO();

            boolean ok = tarDAO.liberar(tarjetaId, tx);
            if (!ok) throw new Exception("Tarjeta no estaba asignada o no existe");

            cm.commit(tx);
            System.out.println("✅ Liberar OK");

            // Verificar
            try (Connection c2 = cm.getConnection()) {
                var tar = tarDAO.findById(tarjetaId, c2);
                System.out.println("✅ Tarjeta liberada: " + tar);
                if (tar.getClienteId() != null) throw new Exception("clienteId no es null");
                if (tar.getFechaAsignacion() != null) throw new Exception("fechaAsignacion no es null");
            }

        } catch (Exception e) {
            cm.rollback(tx);
            System.err.println("❌ Rollback: " + e.getMessage());
            throw e;
        }

        // 5. Test CHECK BD: asignar tarjeta YA asignada (debe fallar)
        System.out.println("\n--- Test CHECK: asignar tarjeta ya asignada ---");
        tx = cm.beginTx();
        try {
            TarjetaFidelizacionDAO tarDAO = new TarjetaFidelizacionDAO();

            // Primero asignar
            tarDAO.asignarACliente(tarjetaId, clienteId, LocalDate.now(), tx);
            // Intentar asignar OTRA VEZ la misma tarjeta (sin liberar)
            boolean ok = tarDAO.asignarACliente(tarjetaId, clienteId, LocalDate.now(), tx);
            cm.commit(tx);

            if (ok) {
                System.err.println("❌ DEBERÍA HABER FALLADO (tarjeta ya asignada)");
            } else {
                System.out.println("✅ CHECK BD funcionó: rows=0 (tarjeta no estaba libre)");
            }

        } catch (Exception e) {
            cm.rollback(tx);
            System.err.println("❌ Error: " + e.getMessage());
            throw e;
        }

        // 6. Test findPrimeraLibre
        System.out.println("\n--- Test findPrimeraLibre ---");
        tx = cm.beginTx();
        try {
            TarjetaFidelizacionDAO tarDAO = new TarjetaFidelizacionDAO();

            // Crear otra tarjeta libre
            TarjetaFidelizacion tar2 = new TarjetaFidelizacion("TAR2" + uid, LocalDate.of(2024, 2, 1));
            int tar2Id = tarDAO.insert(tar2, tx);
            System.out.println("✅ Tarjeta 2 libre insertada: id=" + tar2Id);

            cm.commit(tx);

            // Buscar libre
            try (Connection c2 = cm.getConnection()) {
                var libre = tarDAO.findPrimeraLibre(c2);
                if (libre == null) throw new Exception("Debería haber tarjeta libre");
                System.out.println("✅ Primera libre: " + libre);
            }

        } catch (Exception e) {
            cm.rollback(tx);
            System.err.println("❌ Rollback: " + e.getMessage());
            throw e;
        }

        // 7. Test UNIQUE codigo cliente
        System.out.println("\n--- Test UNIQUE codigo cliente ---");
        tx = cm.beginTx();
        try {
            ClienteDAO cliDAO = new ClienteDAO();
            Cliente cli2 = new Cliente("CLI" + uid, "Otro", "otro@test.com", "600333444");
            cliDAO.insert(cli2, tx);
            cm.commit(tx);
            System.err.println("❌ DEBERÍA HABER FALLADO (codigo duplicado)");
        } catch (persistencia.DuplicateKeyException e) {
            cm.rollback(tx);
            System.out.println("✅ UNIQUE codigo funcionó: " + e.getMessage());
        } catch (Exception e) {
            cm.rollback(tx);
            System.err.println("❌ Error: " + e.getMessage());
            throw e;
        }

        System.out.println("\n🎉 TEST CLIENTE + TARJETA OK");
    }
}