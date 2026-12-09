/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.servicio;

import alumbrado.modelo.EstadoCobertura;

/** Valor de un municipio en un anio (suma de empresas con dato) con su estado explicito. */
public class ValorMunicipal {
    private final String codigoDane;
    private final int anio;
    private final Double valor;
    private final int empresasConDato;
    private final int empresasEnFuente;
    private final EstadoCobertura estado;

    public ValorMunicipal(String codigoDane, int anio, Double valor, int empresasConDato, int empresasEnFuente) {
        this.codigoDane = codigoDane;
        this.anio = anio;
        this.valor = valor;
        this.empresasConDato = empresasConDato;
        this.empresasEnFuente = empresasEnFuente;
        if (empresasEnFuente == 0) {
            this.estado = EstadoCobertura.SIN_REGISTRO_EN_FUENTE;
        } else if (valor == null) {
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

    /** null cuando no hay dato (ND o sin registro). */
    public Double getValor() {
        return valor;
    }

    public boolean tieneValor() {
        return valor != null;
    }

    public int getEmpresasConDato() {
        return empresasConDato;
    }

    public int getEmpresasEnFuente() {
        return empresasEnFuente;
    }

    public EstadoCobertura getEstado() {
        return estado;
    }

    /** Texto para tablas: distingue cero real, ND y sin registro. */
    public String texto() {
        if (estado == EstadoCobertura.SIN_REGISTRO_EN_FUENTE) {
            return "Sin registro";
        }
        if (valor == null) {
            return "ND";
        }
        return Formato.numero(valor.doubleValue());
    }
}
