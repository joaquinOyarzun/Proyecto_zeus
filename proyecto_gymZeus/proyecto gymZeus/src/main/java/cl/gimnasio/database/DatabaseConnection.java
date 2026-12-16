package cl.gimnasio.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection {
    // Configurar estos valores mediante variables de entorno.
    private static final String URL = System.getenv().getOrDefault(
            "GIMZEUS_DB_URL", "jdbc:mysql://localhost:3306/gimzeus");
    private static final String USER = System.getenv().getOrDefault("GIMZEUS_DB_USER", "root");
    private static final String PASSWORD = System.getenv().getOrDefault("GIMZEUS_DB_PASSWORD", "");

    private DatabaseConnection() { }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Falta el conector MySQL. Recarga las dependencias de Maven.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void cerrarConexion(Connection conexion) throws SQLException {
        if (conexion != null) conexion.close();
    }
}
