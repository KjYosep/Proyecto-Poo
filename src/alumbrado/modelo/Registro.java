/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.modelo;

import java.math.BigDecimal;

public class Registro {
    private final int idRegistro;
    private final String codigoDane;
    private final int anio;
    private final String empresa;
    private final Concepto concepto;
    private final ClaseUso claseUso;
    private Double valor;
    private EstadoDato estado;
    private final String unidad;
    private final String idFuente;
    private TipoDato tipoDato;

    public Registro(int idRegistro, String codigoDane, int anio, String empresa, Concepto concepto,
            ClaseUso claseUso, Double valor, String idFuente, TipoDato tipoDato) {
        this.idRegistro = idRegistro;
        this.codigoDane = codigoDane;
        this.anio = anio;
        this.empresa = empresa;
        this.concepto = concepto;
        this.claseUso = claseUso;
        this.valor = valor;
        this.estado = estadoDe(valor);
        this.unidad = concepto.getUnidad();
        this.idFuente = idFuente;
        this.tipoDato = tipoDato;
    }

    public static EstadoDato estadoDe(Double valor) {
        if (valor == null) {
            return EstadoDato.ND;
        }
        return valor.doubleValue() == 0.0 ? EstadoDato.CERO : EstadoDato.VALOR;
    }

    public int getIdRegistro() {
        return idRegistro;
    }

    public String getCodigoDane() {
        return codigoDane;
    }

    public int getAnio() {
        return anio;
    }

    public String getEmpresa() {
        return empresa;
    }

    public Concepto getConcepto() {
        return concepto;
    }

    public ClaseUso getClaseUso() {
        return claseUso;
    }

    public Double getValor() {
        return valor;
    }

    public String getValorTexto() {
        return valor == null ? "" : BigDecimal.valueOf(valor.doubleValue()).stripTrailingZeros().toPlainString();
    }

    public EstadoDato getEstado() {
        return estado;
    }

    public String getUnidad() {
        return unidad;
    }

    public String getIdFuente() {
        return idFuente;
    }

    public TipoDato getTipoDato() {
        return tipoDato;
    }

    public boolean tieneValor() {
        return estado != EstadoDato.ND;
    }

    public void corregir(Double nuevoValor) {
        this.valor = nuevoValor;
        this.estado = estadoDe(nuevoValor);
        this.tipoDato = TipoDato.CORREGIDO;
    }

    public String clave() {
        return codigoDane + "|" + anio + "|" + empresa + "|" + concepto + "|" + claseUso;
    }
}
