package cl.motorfix.model;

/** Interfaz: contrato para todo lo que puede cobrarse al cliente. */
public interface Facturable {
    /** Costo total final a cobrar (cada tipo de servicio lo calcula distinto). */
    double calcularCostoTotal();
}
