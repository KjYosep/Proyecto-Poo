/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.modelo;

public class Cobertura {
    private final String codigoDane;
    private final int anio;
    private final Concepto concepto;
    private final int filasEmpresa;
    private final int valoresDisponibles;
    private final EstadoCobertura estado;

    public Cobertura(String codigoDane, int anio, Concepto concepto, int filasEmpresa, int valoresDisponibles) {
        this.codigoDane = codigoDane;
        this.anio = anio;
        this.concepto = concepto;
        this.filasEmpresa = filasEmpresa;
        this.valoresDisponibles = valoresDisponibles;
        if (filasEmpresa == 0) {
            this.estado = EstadoCobertura.SIN_REGISTRO_EN_FUENTE;
        } else if (valoresDisponibles == 0) {
            this.estado = EstadoCobertura.SOLO_ND;
        } else {
            this.estado = EstadoCobertura.CON_DATOS;
        }
    }

    public String getCodigoDane() {
        return codigoDane;
    }

    public int getAnio() {
        return anio;
    }

    public Concepto getConcepto() {
        return concepto;
    }

    public int getFilasEmpresa() {
        return filasEmpresa;
    }

    public int getValoresDisponibles() {
        return valoresDisponibles;
    }

    public EstadoCobertura getEstado() {
        return estado;
    }
}
