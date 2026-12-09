/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.servicio;

import java.util.Locale;

/** Formato de numeros con convencion colombiana (punto para miles, coma decimal). */
public final class Formato {

    private static final Locale CO = new Locale("es", "CO");

    private Formato() {
    }

    public static String numero(double v) {
        return String.format(CO, "%,.0f", Double.valueOf(v));
    }

    public static String decimal(double v, int decimales) {
        return String.format(CO, "%,." + decimales + "f", Double.valueOf(v));
    }

    public static String porcentaje(double v) {
        return String.format(CO, "%+.2f", Double.valueOf(v)) + " %";
    }

    public static String participacion(double v) {
        return String.format(CO, "%.1f", Double.valueOf(v)) + " %";
    }
}
