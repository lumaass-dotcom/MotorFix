package cl.motorfix.exception;

/** Error de validacion de datos ingresados por el usuario (campo vacio, numero invalido, fecha invalida...). */
public class ValidacionException extends Exception {
    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
