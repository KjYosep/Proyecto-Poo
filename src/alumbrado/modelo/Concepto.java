/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.modelo;

public enum Concepto {
    TOTAL_FACTURADO("Total Facturado", "COP"),
    CONSUMO("Consumo", "kWh");

    private final String etiqueta;
    private final String unidad;

    Concepto(String etiqueta, String unidad) {
        this.etiqueta = etiqueta;
        this.unidad = unidad;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public String getUnidad() {
        return unidad;
    }

    public static Concepto desdeEtiqueta(String texto) {
        String t = texto == null ? "" : texto.trim();
        for (Concepto c : values()) {
            if (c.etiqueta.equalsIgnoreCase(t)) {
                return c;
            }
        }
        throw new IllegalArgumentException("Concepto desconocido: " + texto);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
