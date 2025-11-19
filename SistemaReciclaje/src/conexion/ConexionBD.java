package conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    private static final String URL = "jdbc:mysql://localhost:3306/Sistema_Reciclaje?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root"; // Cambia por tu usuario
    private static final String PASSWORD = "Mjrn1096"; // Cambia por tu contraseña

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}