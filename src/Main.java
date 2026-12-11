import dao.GimnasioDAO;
import model.ReservaClase;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        GimnasioDAO dao = new GimnasioDAO();
        Scanner sc = new Scanner(System.in);
        int opcion;

        do {
            System.out.println("\n=== GIMNASIO - RA2 JDBC ===");
            System.out.println("1. Probar conexión y mostrar metadatos");
            System.out.println("2. Crear esquema y cargar datos iniciales");
            System.out.println("3. Comprobar integridad referencial (FK)");
            System.out.println("4. Probar CRUD (insert, update, delete) y consultas");
            System.out.println("5. Comprobar cierre de recursos (try-with-resources)");
            System.out.println("6. Simular transacción con COMMIT (sin error)");
            System.out.println("7. Simular transacción con ROLLBACK (forzando error)");
            System.out.println("0. Salir");
            System.out.print("Elige una opción: ");

            while (!sc.hasNextInt()) {
                System.out.print("Introduce un número válido: ");
                sc.next();
            }
            opcion = sc.nextInt();
            sc.nextLine();

            try {
                switch (opcion) {
                    case 1 -> dao.mostrarMetadatos();
                    case 2 -> {
                        int s1 = dao.ejecutarScriptSQL("sql/esquema_mariadb.sql");
                        int s2 = dao.ejecutarScriptSQL("sql/datos_iniciales.sql");
                        System.out.println("[OK] sql/esquema_mariadb.sql: " + s1 + " sentencias ejecutadas.");
                        System.out.println("[OK] sql/datos_iniciales.sql: " + s2 + " sentencias ejecutadas.");
                    }
                    case 3 -> dao.probarIntegridadReferencial();
                    case 4 -> {
                        System.out.println("--- 1) INSERTAR reserva ---");
                        ReservaClase nueva = new ReservaClase(
                                0, "Zumba", "Sala Baile", 0.00,
                                "PENDIENTE", Date.valueOf(LocalDate.now()), 1
                        );
                        int idGen = dao.insertarReserva(nueva);
                        System.out.println("Insertada reserva con ID generado: " + idGen);

                        System.out.println("--- 2) ACTUALIZAR estado ---");
                        boolean act = dao.actualizarEstadoReserva(idGen, "CONFIRMADA");
                        System.out.println("Estado actualizado a CONFIRMADA? " + act);

                        System.out.println("--- 3) CONSULTAS ---");
                        System.out.println("Todas las reservas:");
                        for (ReservaClase r : dao.listarReservas()) {
                            System.out.println("  " + r);
                        }

                        System.out.print("Estado a filtrar (PENDIENTE / EN_CURSO / CONFIRMADA): ");
                        String filtro = sc.nextLine().trim().toUpperCase();
                        List<ReservaClase> filtradas = dao.filtrarPorEstado(filtro);
                        System.out.println("Reservas con estado " + filtro + " (" + filtradas.size() + "):");
                        for (ReservaClase r : filtradas) {
                            System.out.println("  " + r);
                        }

                        System.out.println("Búsqueda por ID " + idGen + ": " + dao.buscarPorId(idGen));

                        System.out.println("Resumen agregado por estado:");
                        dao.mostrarResumenPorEstado();

                        System.out.println("Listado con socio (JOIN):");
                        dao.listarReservasConSocio();

                        System.out.println("--- 4) ELIMINAR reserva de prueba ---");
                        boolean elim = dao.eliminarReserva(idGen);
                        System.out.println("Eliminada reserva ID " + idGen + "? " + elim);
                    }
                    case 5 -> dao.comprobarCierreRecursos();
                    case 6 -> dao.simularTransaccion(false);
                    case 7 -> dao.simularTransaccion(true);
                    case 0 -> System.out.println("Saliendo...");
                    default -> System.out.println("Opción no válida.");
                }
            } catch (Exception e) {
                System.out.println("[ERROR] " + e.getMessage());
            }
        } while (opcion != 0);

        sc.close();
    }
}
