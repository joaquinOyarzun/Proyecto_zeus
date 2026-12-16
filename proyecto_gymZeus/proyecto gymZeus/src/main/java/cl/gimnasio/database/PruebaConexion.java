package cl.gimnasio.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PruebaConexion {
    public static void main(String[] args) {
        // Comprueba la conexión y las tablas antes de abrir JavaFX.
        String sql = "SELECT (SELECT COUNT(*) FROM cliente), "
                + "(SELECT COUNT(*) FROM membresia), "
                + "(SELECT ultimo FROM secuencia_membresia WHERE id=1)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                int ultimo = rs.getInt(3);
                if (rs.wasNull()) {
                    throw new SQLException("Falta inicializar la secuencia de membresías.");
                }
                System.out.println("Conexión correcta a MySQL.");
                System.out.println("Clientes: " + rs.getInt(1));
                System.out.println("Membresías: " + rs.getInt(2));
                System.out.println("Último código: " + ultimo);
            }
        } catch (SQLException e) {
            System.err.println("Error de conexión: " + e.getMessage());
            System.exit(1);
        }
    }
}
