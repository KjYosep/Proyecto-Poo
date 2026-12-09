/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.servicio;

/** Alerta I-8: precio implicito alejado de la mediana del grupo. No se corrige ni se elimina. */
public class Atipico {
    private final String codigoDane;
    private final String nombre;
    private final int anio;
    private final double precio;
    private final double mediana;
    private final double desviaciones;

    public Atipico(String codigoDane, String nombre, int anio, double precio, double mediana, double desviaciones) {
        this.codigoDane = codigoDane;
        this.nombre = nombre;
        this.anio = anio;
        this.precio = precio;
        this.mediana = mediana;
        this.desviaciones = desviaciones;
    }

    public String getCodigoDane() {
        return codigoDane;
    }

    public String getNombre() {
        return nombre;
    }

    public int getAnio() {
        return anio;
    }

    public double getPrecio() {
        return precio;
    }

    public double getMediana() {
        return mediana;
    }

    public double getDesviaciones() {
        return desviaciones;
    }
}
