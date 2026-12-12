package cl.laboratoriodental.config;

import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Connection;

public class ConexionBD
{
    public static Connection getConnection() throws SQLException
    {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    private static final String URL = "jdbc:mariadb://localhost:3306/laboratorio_dental";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";
    private ConexionBD() {}
}