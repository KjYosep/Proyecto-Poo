/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.modelo;

public class Municipio {
    private final String codigoDane;
    private final String nombre;
    private final String departamento;
    private final String nombreEnSui;
    private final String origenCodigo;

    public Municipio(String codigoDane, String nombre, String departamento, String nombreEnSui, String origenCodigo) {
        this.codigoDane = codigoDane;
        this.nombre = nombre;
        this.departamento = departamento;
        this.nombreEnSui = nombreEnSui;
        this.origenCodigo = origenCodigo;
    }

    public String getCodigoDane() {
        return codigoDane;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDepartamento() {
        return departamento;
    }

    public String getNombreEnSui() {
        return nombreEnSui;
    }

    public String getOrigenCodigo() {
        return origenCodigo;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
