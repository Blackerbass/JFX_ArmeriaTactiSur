package cl.duoc.armeria.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class ConexionBD {

    public static final String HOST = "localhost";
    public static final String PUERTO = "3306";
    public static final String NOMBRE_BD = "armeria_tactisur";
    public static final String USER = "root";
    public static final String PASSWORD = "root";

    private static final String URL_SERVIDOR = "jdbc:mysql://" + HOST + ":" + PUERTO
            + "/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Santiago";
    private static final String URL_BD = "jdbc:mysql://" + HOST + ":" + PUERTO + "/" + NOMBRE_BD
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Santiago";

    private ConexionBD() {
    }

    public static Connection obtenerConexion() throws SQLException {
        try (Connection connServidor = DriverManager.getConnection(URL_SERVIDOR, USER, PASSWORD);
             Statement stmt = connServidor.createStatement()) {
            stmt.executeUpdate(
                    "CREATE DATABASE IF NOT EXISTS " + NOMBRE_BD
                            + " CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci"
            );
        }
        return DriverManager.getConnection(URL_BD, USER, PASSWORD);
    }

    public static void cerrarConexion(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException e) {
                System.err.println("Error al cerrar conexión MySQL: " + e.getMessage());
            }
        }
    }
}
