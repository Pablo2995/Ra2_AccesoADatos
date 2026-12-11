package dao;

import config.ConfigBD;
import model.ReservaClase;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GimnasioDAO {

    public void mostrarMetadatos() throws SQLException, IOException {
        try (Connection conn = ConfigBD.obtenerConexion()) {
            DatabaseMetaData meta = conn.getMetaData();
            System.out.println("Conexión establecida correctamente.");
            System.out.println("SGBD: " + meta.getDatabaseProductName() + " " + meta.getDatabaseProductVersion());
            System.out.println("Driver: " + meta.getDriverName() + " " + meta.getDriverVersion());
            System.out.println("URL: " + meta.getURL());
            System.out.println("Usuario: " + meta.getUserName());
        }
    }

    public int ejecutarScriptSQL(String rutaArchivo) throws SQLException, IOException {
        String contenido = Files.readString(Path.of(rutaArchivo));
        String[] sentencias = contenido.split(";");
        int ejecutadas = 0;

        try (Connection conn = ConfigBD.obtenerConexion();
             Statement st = conn.createStatement()) {
            for (String sql : sentencias) {
                String limpia = sql.trim();
                if (!limpia.isEmpty() && !limpia.toUpperCase().startsWith("USE ")) {
                    st.execute(limpia);
                    ejecutadas++;
                }
            }
        }
        return ejecutadas;
    }

    public void probarIntegridadReferencial() {
        String sql = "INSERT INTO reservas_clase (actividad, sala, precio_extra, estado, fecha_reserva, id_socio) " +
                     "VALUES ('Yoga', 'Sala Zen', 0.00, 'CONFIRMADA', CURRENT_DATE, 9999)";
        System.out.println("Intentando insertar reserva con id_socio = 9999 (inexistente)...");
        try (Connection conn = ConfigBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.executeUpdate();
            System.out.println("[AVISO] Se insertó cuando debería haber fallado.");
        } catch (SQLException | IOException e) {
            System.out.println("[OK] Rechazada correctamente por integridad referencial.");
            if (e instanceof SQLException sqlEx) {
                System.out.println("     Código: " + sqlEx.getErrorCode() + " | SQLState: " + sqlEx.getSQLState());
            }
        }
    }

    public int insertarReserva(ReservaClase r) throws SQLException, IOException {
        String sql = "INSERT INTO reservas_clase (actividad, sala, precio_extra, estado, fecha_reserva, id_socio) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConfigBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, r.getActividad());
            ps.setString(2, r.getSala());
            ps.setDouble(3, r.getPrecioExtra());
            ps.setString(4, r.getEstado());
            ps.setDate(5, r.getFechaReserva());
            ps.setInt(6, r.getIdSocio());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int idGenerado = rs.getInt(1);
                    r.setId(idGenerado);
                    return idGenerado;
                }
            }
        }
        return -1;
    }

    public boolean actualizarEstadoReserva(int id, String nuevoEstado) throws SQLException, IOException {
        String sql = "UPDATE reservas_clase SET estado = ? WHERE id = ?";
        try (Connection conn = ConfigBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminarReserva(int id) throws SQLException, IOException {
        String sql = "DELETE FROM reservas_clase WHERE id = ?";
        try (Connection conn = ConfigBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public List<ReservaClase> listarReservas() throws SQLException, IOException {
        List<ReservaClase> lista = new ArrayList<>();
        String sql = "SELECT * FROM reservas_clase ORDER BY id";
        try (Connection conn = ConfigBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearReserva(rs));
            }
        }
        return lista;
    }

    public List<ReservaClase> filtrarPorEstado(String estado) throws SQLException, IOException {
        List<ReservaClase> lista = new ArrayList<>();
        String sql = "SELECT * FROM reservas_clase WHERE estado = ? ORDER BY id";
        try (Connection conn = ConfigBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, estado);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearReserva(rs));
                }
            }
        }
        return lista;
    }

    public ReservaClase buscarPorId(int id) throws SQLException, IOException {
        String sql = "SELECT * FROM reservas_clase WHERE id = ?";
        try (Connection conn = ConfigBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearReserva(rs);
                }
            }
        }
        return null;
    }

    public void mostrarResumenPorEstado() throws SQLException, IOException {
        String sql = "SELECT estado, COUNT(*) AS total, COALESCE(SUM(precio_extra), 0) AS importe " +
                     "FROM reservas_clase GROUP BY estado ORDER BY estado";
        try (Connection conn = ConfigBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                System.out.printf("  Estado=%s | Total=%d | Extras=%.2f%n",
                        rs.getString("estado"),
                        rs.getInt("total"),
                        rs.getDouble("importe"));
            }
        }
    }

    public void listarReservasConSocio() throws SQLException, IOException {
        String sql = "SELECT r.id, r.actividad, r.sala, r.precio_extra, r.estado, s.nombre AS socio " +
                     "FROM reservas_clase r INNER JOIN socios s ON r.id_socio = s.id ORDER BY r.id";
        try (Connection conn = ConfigBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                System.out.printf("  #%d [%s - %s] (%s, %.2f EUR) -> Socio: %s%n",
                        rs.getInt("id"),
                        rs.getString("actividad"),
                        rs.getString("sala"),
                        rs.getString("estado"),
                        rs.getDouble("precio_extra"),
                        rs.getString("socio"));
            }
        }
    }

    public void comprobarCierreRecursos() throws SQLException, IOException {
        Connection connRef;
        PreparedStatement psRef;
        ResultSet rsRef;

        try (Connection conn = ConfigBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM socios");
             ResultSet rs = ps.executeQuery()) {
            connRef = conn;
            psRef = ps;
            rsRef = rs;

            if (rs.next()) {
                System.out.println("Total de socios consultados: " + rs.getInt(1));
            }
            System.out.println("DENTRO del try-with-resources:");
            System.out.println("  Connection cerrada?        " + conn.isClosed());
            System.out.println("  PreparedStatement cerrado? " + ps.isClosed());
            System.out.println("  ResultSet cerrado?         " + rs.isClosed());
        }

        System.out.println("FUERA del try-with-resources (cierre automático en orden inverso):");
        System.out.println("  Connection cerrada?        " + connRef.isClosed());
        System.out.println("  PreparedStatement cerrado? " + psRef.isClosed());
        System.out.println("  ResultSet cerrado?         " + rsRef.isClosed());
    }

    public void mostrarContadores() throws SQLException, IOException {
        String sql = "SELECT (SELECT COUNT(*) FROM socios) AS socios, " +
                     "(SELECT COUNT(*) FROM reservas_clase) AS reservas";
        try (Connection conn = ConfigBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                System.out.println("Socios: " + rs.getInt("socios") +
                                   " | Reservas: " + rs.getInt("reservas"));
            }
        }
    }

    public void simularTransaccion(boolean forzarError) throws SQLException, IOException {
        System.out.print("Antes -> ");
        mostrarContadores();

        String sqlSocio = "INSERT INTO socios (nombre, dni, cuota_mensual, activo) VALUES (?, ?, ?, ?)";
        String sqlReserva = "INSERT INTO reservas_clase (actividad, sala, precio_extra, estado, fecha_reserva, id_socio) " +
                            "VALUES (?, ?, ?, ?, CURRENT_DATE, ?)";

        try (Connection conn = ConfigBD.obtenerConexion()) {
            conn.setAutoCommit(false);
            try {
                int idSocioNuevo;
                try (PreparedStatement psSocio = conn.prepareStatement(sqlSocio, Statement.RETURN_GENERATED_KEYS)) {
                    psSocio.setString(1, "Elena Castro");
                    psSocio.setString(2, "99887766Z");
                    psSocio.setDouble(3, 44.00);
                    psSocio.setBoolean(4, true);
                    psSocio.executeUpdate();

                    try (ResultSet rs = psSocio.getGeneratedKeys()) {
                        rs.next();
                        idSocioNuevo = rs.getInt(1);
                    }
                }

                if (forzarError) {
                    throw new SQLException("Fallo forzado para probar el rollback de la transacción.");
                }

                int idReservaNueva;
                try (PreparedStatement psRes = conn.prepareStatement(sqlReserva, Statement.RETURN_GENERATED_KEYS)) {
                    psRes.setString(1, "BodyPump");
                    psRes.setString(2, "Sala Fitness");
                    psRes.setDouble(3, 5.00);
                    psRes.setString(4, "CONFIRMADA");
                    psRes.setInt(5, idSocioNuevo);
                    psRes.executeUpdate();

                    try (ResultSet rs = psRes.getGeneratedKeys()) {
                        rs.next();
                        idReservaNueva = rs.getInt(1);
                    }
                }

                conn.commit();
                System.out.println("[OK] Transacción confirmada (COMMIT). Socio ID=" + idSocioNuevo +
                                   ", Reserva ID=" + idReservaNueva);
            } catch (SQLException e) {
                conn.rollback();
                System.out.println("[TRANSACCIÓN DESHECHA - ROLLBACK] " + e.getMessage());
            } finally {
                conn.setAutoCommit(true);
            }
        }

        System.out.print("Después -> ");
        mostrarContadores();
    }

    private ReservaClase mapearReserva(ResultSet rs) throws SQLException {
        return new ReservaClase(
                rs.getInt("id"),
                rs.getString("actividad"),
                rs.getString("sala"),
                rs.getDouble("precio_extra"),
                rs.getString("estado"),
                rs.getDate("fecha_reserva"),
                rs.getInt("id_socio")
        );
    }
}
