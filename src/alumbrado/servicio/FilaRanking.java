/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.servicio;

/** Una posicion del ranking o de la tabla de participacion. */
public class FilaRanking {
    private final int posicion;
    private final String codigoDane;
    private final String nombre;
    private final double valor;
    private final double participacion;

    public FilaRanking(int posicion, String codigoDane, String nombre, double valor, double participacion) {
        this.posicion = posicion;
        this.codigoDane = codigoDane;
        this.nombre = nombre;
        this.valor = valor;
        this.participacion = participacion;
    }

    public int getPosicion() {
        return posicion;
    }

    public String getCodigoDane() {
        return codigoDane;
    }

    public String getNombre() {
        return nombre;
    }

    public double getValor() {
        return valor;
    }

    public double getParticipacion() {
        return participacion;
    }
}
