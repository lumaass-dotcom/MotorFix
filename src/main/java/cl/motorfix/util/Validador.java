package cl.motorfix.util;

import cl.motorfix.exception.ValidacionException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public final class Validador {

    public static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private Validador() { }

    public static String requerido(String valor, String campo) throws ValidacionException {
        if (valor == null || valor.trim().isEmpty()) {
            throw new ValidacionException("El campo \"" + campo + "\" es obligatorio.");
        }
        return valor.trim();
    }

    public static double decimalPositivo(String texto, String campo) throws ValidacionException {
        String limpio = requerido(texto, campo).replace(',', '.');
        double numero;
        try {
            numero = Double.parseDouble(limpio);
        } catch (NumberFormatException e) {
            throw new ValidacionException("El campo \"" + campo + "\" debe ser un número válido.");
        }
        if (numero <= 0) {
            throw new ValidacionException("El campo \"" + campo + "\" debe ser mayor que 0.");
        }
        return numero;
    }

    public static int enteroNoNegativo(String texto, String campo) throws ValidacionException {
        String limpio = requerido(texto, campo);
        int numero;
        try {
            numero = Integer.parseInt(limpio);
        } catch (NumberFormatException e) {
            throw new ValidacionException("El campo \"" + campo + "\" debe ser un número entero válido.");
        }
        if (numero < 0) {
            throw new ValidacionException("El campo \"" + campo + "\" no puede ser negativo.");
        }
        return numero;
    }

    public static String fecha(String texto) throws ValidacionException {
        String limpio = requerido(texto, "Fecha límite");
        try {
            LocalDate.parse(limpio, FORMATO_FECHA);
        } catch (DateTimeParseException e) {
            throw new ValidacionException("La fecha límite debe tener formato dd/MM/yyyy y ser una fecha real.");
        }
        return limpio;
    }
}
