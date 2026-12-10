package cl.duoc.bibliotecamunicipal.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    private static final String URL = "jdbc:mysql://localhost:3306/biblioteca_municipal";
    private static final String USUARIO = "biblioteca_mun";
    private static final String CLAVE = "TU_CONTRASEÑA_AQUI"; // Reemplaza con tu clave local sin subirla si es sensible

    private ConexionBD() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
