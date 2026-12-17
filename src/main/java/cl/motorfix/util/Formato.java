package cl.motorfix.util;

import java.text.NumberFormat;
import java.util.Locale;

public final class Formato {
    private static final NumberFormat FORMATO_CLP = NumberFormat.getNumberInstance(Locale.forLanguageTag("es-CL"));

    static {
        FORMATO_CLP.setMaximumFractionDigits(0);
    }

    private Formato() { }

    public static String moneda(double monto) {
        return "$ " + FORMATO_CLP.format(monto);
    }
}
