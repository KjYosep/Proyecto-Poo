/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.servicio;

/** Resultado de un indicador: un numero o, si no es calculable, el motivo. Nunca se divide por cero. */
public class ResultadoIndicador {
    private final String nombre;
    private final Double valor;
    private final String motivo;
    private final int vigencias;

    private ResultadoIndicador(String nombre, Double valor, String motivo, int vigencias) {
        this.nombre = nombre;
        this.valor = valor;
        this.motivo = motivo;
        this.vigencias = vigencias;
    }

    public static ResultadoIndicador calculado(String nombre, double valor, int vigencias) {
        return new ResultadoIndicador(nombre, Double.valueOf(valor), "", vigencias);
    }

    public static ResultadoIndicador noCalculable(String nombre, String motivo) {
        return new ResultadoIndicador(nombre, null, motivo, 0);
    }

    public String getNombre() {
        return nombre;
    }

    public boolean esCalculable() {
        return valor != null;
    }

    public Double getValor() {
        return valor;
    }

    public String getMotivo() {
        return motivo;
    }

    public int getVigencias() {
        return vigencias;
    }

    public String formatoPorcentaje() {
        return valor == null ? "No calculable: " + motivo : Formato.porcentaje(valor.doubleValue());
    }

    @Override
    public String toString() {
        return nombre + ": " + (valor == null ? "no calculable (" + motivo + ")" : valor);
    }
}
