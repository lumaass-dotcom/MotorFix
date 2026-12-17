package cl.motorfix.util;

import cl.motorfix.exception.ValidacionException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValidadorTest {

    @Test
    void rechazaDatosInvalidos() {
        assertThrows(ValidacionException.class, () -> Validador.requerido("  ", "Patente"));
        assertThrows(ValidacionException.class, () -> Validador.decimalPositivo("0", "Costo"));
        assertThrows(ValidacionException.class, () -> Validador.decimalPositivo("-5", "Costo"));
        assertThrows(ValidacionException.class, () -> Validador.decimalPositivo("abc", "Costo"));
        assertThrows(ValidacionException.class, () -> Validador.enteroNoNegativo("-1", "Stock"));
        assertThrows(ValidacionException.class, () -> Validador.fecha("31/02/2027"));
        assertThrows(ValidacionException.class, () -> Validador.fecha("2027-01-01"));
    }

    @Test
    void aceptaDatosCorrectos() throws ValidacionException {
        assertEquals("AB1234", Validador.requerido(" AB1234 ", "Patente"));
        assertEquals(1500.5, Validador.decimalPositivo("1500,5", "Costo"), 0.0001);
        assertEquals(0, Validador.enteroNoNegativo("0", "Stock"));
        assertEquals("15/01/2027", Validador.fecha("15/01/2027"));
    }
}
