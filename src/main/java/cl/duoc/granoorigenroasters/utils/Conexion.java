package cl.duoc.granoorigenroasters.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {
    private Connection cone;

    public Conexion() {
        try {
            String url = "jdbc:mysql://localhost:3306/tostaduria_granoorigen";
            String user = "root";
            String pass = "";
            cone = DriverManager.getConnection(url, user, pass);
        } catch (Exception ex) {
            System.err.println(ex.getMessage());
        }
    }

    public Connection getCone() {
        return cone;
    }

    public Connection abrirConexion() throws SQLException {
        if (cone == null) {
            throw new SQLException("No se pudo conectar a la base de datos. Verifique que MySQL (XAMPP) esté encendido y que exista la base tostaduria_granoorigen.");
        }
        return cone;
    }
}
