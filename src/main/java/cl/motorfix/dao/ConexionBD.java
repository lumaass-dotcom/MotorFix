package cl.motorfix.dao;

import cl.motorfix.exception.AccesoDatosException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** SOLO CONEXION A LA BASE DE DATOS NO TOCARR!!
 *  NO OLVIDAR LA CONTRASEÑA!!
 *  EL USUARIO TEMPORAL ES root**/


public final class ConexionBD {

    private static final String URL =
            "jdbc:mysql://localhost:3306/motorfix?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Santiago";
    private static final String USUARIO = "root";
    private static final String CLAVE = "1234";

    private ConexionBD() { }

    public static Connection obtenerConexion() throws AccesoDatosException {
        try {
            return DriverManager.getConnection(URL, USUARIO, CLAVE);
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo conectar a la base de Datos MySQL. Revise que el servicio este activo, "
                    + "que exista la base 'motorfix' y las credenciales de ConexionBD.", e);
        }
    }

    public static void cerrarConexion(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                System.err.println("Error al cerrar la conexion: " + e.getMessage());
            }
        }
    }
}
