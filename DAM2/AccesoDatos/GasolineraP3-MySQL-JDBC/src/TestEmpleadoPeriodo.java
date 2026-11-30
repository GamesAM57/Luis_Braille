import persistencia.ConnectionManager;
import persistencia.dao.*;
import dominio.*;

import java.sql.Connection;
import java.time.LocalDate;

/** Test integración: Empleado + PeriodoFuncion (triggers: no solape, no ciclos). */
public class TestEmpleadoPeriodo {
    public static void main(String[] args) throws Exception {
        ConnectionManager cm = ConnectionManager.getInstance();

        // Variables para usar entre bloques
        int estId = 1;
        int id1 = 0, id2 = 0;
        String uid = String.valueOf(System.currentTimeMillis()).substring(7);

        // 1. Conexión normal
        try (Connection c = cm.getConnection()) {
            System.out.println("✅ Conexión normal OK");
        }

        // 2. Test Empleado CRUD
        Connection tx = cm.beginTx();
        try {
            EmpleadoDAO empDAO = new EmpleadoDAO();
            PeriodoFuncionDAO perDAO = new PeriodoFuncionDAO();

            // Insertar empleado 1 (sin supervisor)
            Empleado emp1 = new Empleado(estId, null, "EMP" + uid + "A", "DOC" + uid + "A", "Juan Pérez", "juan@test.com", LocalDate.of(2023, 1, 15));
            id1 = empDAO.insert(emp1, tx);
            System.out.println("✅ Empleado 1 insertado: id=" + id1);

            // Insertar empleado 2 (supervisor = emp1)
            Empleado emp2 = new Empleado(estId, id1, "EMP" + uid + "B", "DOC" + uid + "B", "María López", "maria@test.com", LocalDate.of(2023, 3, 1));
            id2 = empDAO.insert(emp2, tx);
            System.out.println("✅ Empleado 2 insertado: id=" + id2 + " (supervisor=" + id1 + ")");

            // Insertar periodo CAJERO para emp1
            PeriodoFuncion p1 = new PeriodoFuncion(id1, "CAJERO", LocalDate.of(2023, 1, 15), LocalDate.of(2023, 12, 31));
            int pid1 = perDAO.insert(p1, tx);
            System.out.println("✅ Periodo CAJERO emp1: id=" + pid1);

            // Insertar periodo EXPENDEDOR para emp1 (función distinta, misma fecha OK)
            PeriodoFuncion p2 = new PeriodoFuncion(id1, "EXPENDEDOR", LocalDate.of(2023, 6, 1), null);
            int pid2 = perDAO.insert(p2, tx);
            System.out.println("✅ Periodo EXPENDEDOR emp1: id=" + pid2);

            cm.commit(tx);
            System.out.println("✅ Commit OK");

            // Verificar lectura tras commit
            try (Connection c2 = cm.getConnection()) {
                var emp = empDAO.findById(id1, c2);
                System.out.println("✅ Empleado leído: " + emp);
                var periodos = perDAO.findByEmpleado(id1, c2);
                System.out.println("✅ Periodos emp1: " + periodos.size());
                for (var p : periodos) System.out.println("   - " + p);
            }

        } catch (Exception e) {
            cm.rollback(tx);
            System.err.println("❌ Rollback: " + e.getMessage());
            throw e;
        }

        // 3. Test trigger NO SOLAPE (debe fallar) - usar MISMO empleado (id1)
        System.out.println("\n--- Test trigger NO SOLAPE ---");
        tx = cm.beginTx();
        try {
            PeriodoFuncionDAO perDAO = new PeriodoFuncionDAO();
            // emp1 (id1) ya tiene CAJERO 2023-01-15 a 2023-12-31
            // Intentar otro CAJERO solapado
            PeriodoFuncion pSolape = new PeriodoFuncion(id1, "CAJERO", LocalDate.of(2023, 6, 1), LocalDate.of(2023, 7, 1));
            perDAO.insert(pSolape, tx);
            cm.commit(tx);
            System.err.println("❌ DEBERÍA HABER FALLADO (solape)");
        } catch (persistencia.IntegrityException e) {
            cm.rollback(tx);
            System.out.println("✅ Trigger no-solape funcionó: " + e.getMessage());
        } catch (Exception e) {
            cm.rollback(tx);
            System.err.println("❌ Error inesperado: " + e.getMessage());
            throw e;
        }

        // 4. Test trigger NO AUTOSUPERVISIÓN (debe fallar en UPDATE)
        System.out.println("\n--- Test trigger NO AUTOSUPERVISIÓN ---");
        tx = cm.beginTx();
        try {
            EmpleadoDAO empDAO = new EmpleadoDAO();
            // emp1 (id1) intenta ponerse a sí mismo como supervisor via UPDATE
            Empleado emp1 = empDAO.findById(id1, tx);
            emp1.setSupervisorId(id1); // autosupervisión
            empDAO.update(emp1, tx);
            cm.commit(tx);
            System.err.println("❌ DEBERÍA HABER FALLADO (autosupervisión)");
        } catch (persistencia.IntegrityException e) {
            cm.rollback(tx);
            System.out.println("✅ Trigger no-autosupervisión funcionó: " + e.getMessage());
        } catch (Exception e) {
            cm.rollback(tx);
            System.err.println("❌ Error inesperado: " + e.getMessage());
            throw e;
        }

        // 5. Test trigger NO CICLOS (debe fallar en UPDATE)
        System.out.println("\n--- Test trigger NO CICLOS ---");
        tx = cm.beginTx();
        try {
            EmpleadoDAO empDAO = new EmpleadoDAO();
            // Crear emp3 (supervisor = emp2 = id2)
            Empleado emp3 = new Empleado(estId, id2, "EMP" + uid + "C", "DOC" + uid + "C", "Carlos", "carlos@test.com", LocalDate.now());
            int id3 = empDAO.insert(emp3, tx);
            System.out.println("   Empleado 3 insertado: id=" + id3 + " (supervisor=" + id2 + ")");

            // Ahora: emp1 (id1) -> emp2 (id2, supervisor=id1) -> emp3 (id3, supervisor=id2)
            // Intentar crear ciclo: emp2.supervisor = emp3, emp3.supervisor = emp2
            Empleado e2 = empDAO.findById(id2, tx);
            e2.setSupervisorId(id3);
            empDAO.update(e2, tx); // emp2's supervisor = emp3
            Empleado e3 = empDAO.findById(id3, tx);
            e3.setSupervisorId(id2);
            empDAO.update(e3, tx); // emp3's supervisor = emp2 → CICLO!
            cm.commit(tx);
            System.err.println("❌ DEBERÍA HABER FALLADO (ciclo)");
        } catch (persistencia.IntegrityException e) {
            cm.rollback(tx);
            System.out.println("✅ Trigger no-ciclos funcionó: " + e.getMessage());
        } catch (Exception e) {
            cm.rollback(tx);
            System.err.println("❌ Error inesperado: " + e.getMessage());
            throw e;
        }

        System.out.println("\n🎉 TEST EMPLEADO + PERIODO OK");
    }
}