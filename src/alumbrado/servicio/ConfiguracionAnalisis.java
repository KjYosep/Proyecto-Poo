/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.servicio;

import alumbrado.modelo.ClaseUso;
import alumbrado.modelo.Concepto;
import alumbrado.modelo.Constantes;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/** Parametros del analisis: concepto, clases de uso (aproximacion) y rango de anios. */
public class ConfiguracionAnalisis {

    private Concepto concepto = Concepto.TOTAL_FACTURADO;
    private Set<ClaseUso> clases = EnumSet.of(ClaseUso.OFICIAL, ClaseUso.OTROS);
    private int anioDesde = Constantes.ANIO_MIN;
    private int anioHasta = Constantes.ANIO_MAX;

    public Concepto getConcepto() {
        return concepto;
    }

    public void setConcepto(Concepto concepto) {
        this.concepto = concepto;
    }

    public Set<ClaseUso> getClases() {
        return Collections.unmodifiableSet(clases);
    }

    public void setClases(Set<ClaseUso> nuevas) {
        if (nuevas == null || nuevas.isEmpty()) {
            throw new IllegalArgumentException("Debe seleccionar al menos una clase de uso");
        }
        this.clases = EnumSet.copyOf(nuevas);
    }

    public int getAnioDesde() {
        return anioDesde;
    }

    public int getAnioHasta() {
        return anioHasta;
    }

    public void setRango(int desde, int hasta) {
        if (desde > hasta) {
            throw new IllegalArgumentException("El intervalo de años está invertido: " + desde + " > " + hasta);
        }
        if (desde < Constantes.ANIO_MIN || hasta > Constantes.ANIO_MAX) {
            throw new IllegalArgumentException("Los años deben estar entre " + Constantes.ANIO_MIN + " y " + Constantes.ANIO_MAX);
        }
        this.anioDesde = desde;
        this.anioHasta = hasta;
    }

    public List<Integer> getAnios() {
        List<Integer> l = new ArrayList<Integer>();
        for (int a = anioDesde; a <= anioHasta; a++) {
            l.add(Integer.valueOf(a));
        }
        return l;
    }

    public ConfiguracionAnalisis conConcepto(Concepto otro) {
        ConfiguracionAnalisis c = new ConfiguracionAnalisis();
        c.concepto = otro;
        c.clases = EnumSet.copyOf(this.clases);
        c.anioDesde = this.anioDesde;
        c.anioHasta = this.anioHasta;
        return c;
    }

    /** Texto que se muestra en pantalla y reportes: la clase usada es una aproximacion, no el gasto total. */
    public String etiquetaAlcance() {
        StringBuilder sb = new StringBuilder();
        for (ClaseUso c : clases) {
            if (sb.length() > 0) {
                sb.append(" + ");
            }
            sb.append(c.getEtiqueta());
        }
        return concepto.getEtiqueta() + " de la clase de uso: " + sb
                + " (aproximación; no es el gasto total del alumbrado público)";
    }
}
