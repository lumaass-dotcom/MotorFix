package cl.motorfix.exception;

/**
 * Error de la capa de persistencia. Envuelve la SQLException para que las capas superiores
 * (repositorio y controlador) no dependan de JDBC ni del motor de base de datos.
 */
public class AccesoDatosException extends Exception {
    public AccesoDatosException(String mensaje) {
        super(mensaje);
    }

    public AccesoDatosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
