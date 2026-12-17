package cl.motorfix.dao;

import cl.motorfix.exception.AccesoDatosException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Clase dedicada a la conexion: centraliza los parametros en UN solo lugar y expone
 * metodos para obtener y cerrar la conexion.
 * >>> Si tu MySQL tiene otra clave o puerto, cambia SOLO las constantes de abajo. <<<
 */
public final class ConexionBD {

    private static final String URL =
            "jdbc:mysql://localhost:3306/motorfix?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Santiago";
    private static final String USUARIO = "root";
    private static final String CLAVE = "root";

    private ConexionBD() { }

    /** Abre una nueva conexion. Quien la pide es responsable de cerrarla (try-with-resources). */
    public static Connection obtenerConexion() throws AccesoDatosException {
        try {
            return DriverManager.getConnection(URL, USUARIO, CLAVE);
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo conectar a MySQL. Revise que el servicio este activo, "
                    + "que exista la base 'motorfix' y las credenciales de ConexionBD.", e);
        }
    }

    /** Cierra la conexion sin lanzar excepcion (para usar en bloques finally). */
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
