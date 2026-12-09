/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.modelo;

public enum ClaseUso {
    ESTRATO_1("Estrato 1"),
    ESTRATO_2("Estrato 2"),
    ESTRATO_3("Estrato 3"),
    ESTRATO_4("Estrato 4"),
    ESTRATO_5("Estrato 5"),
    ESTRATO_6("Estrato 6"),
    TOTAL_RESIDENCIAL("Total Residencial"),
    INDUSTRIAL("Industrial"),
    COMERCIAL("Comercial"),
    OFICIAL("Oficial"),
    OTROS("Otros"),
    TOTAL_NO_RESIDENCIAL("Total No Residencial");

    private final String etiqueta;

    ClaseUso(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public boolean esTotal() {
        return this == TOTAL_RESIDENCIAL || this == TOTAL_NO_RESIDENCIAL;
    }

    public static ClaseUso desdeEtiqueta(String texto) {
        String t = texto == null ? "" : texto.trim();
        for (ClaseUso c : values()) {
            if (c.etiqueta.equalsIgnoreCase(t)) {
                return c;
            }
        }
        throw new IllegalArgumentException("Clase de uso desconocida: " + texto);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
