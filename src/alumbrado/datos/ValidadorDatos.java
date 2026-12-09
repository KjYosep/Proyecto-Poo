/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.datos;

import alumbrado.modelo.Constantes;
import alumbrado.modelo.Registro;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class ValidadorDatos {

    public List<String> validar(Registro r, Set<String> codigosValidos) {
        List<String> errores = new ArrayList<String>();
        if (r.getAnio() < Constantes.ANIO_MIN || r.getAnio() > Constantes.ANIO_MAX) {
            errores.add("Año fuera del rango " + Constantes.ANIO_MIN + "-" + Constantes.ANIO_MAX + ": " + r.getAnio());
        }
        if (!codigosValidos.contains(r.getCodigoDane())) {
            errores.add("Municipio inexistente: " + r.getCodigoDane());
        }
        if (r.getEmpresa() == null || r.getEmpresa().trim().isEmpty()) {
            errores.add("Empresa vacía");
        }
        if (r.getValor() != null) {
            double v = r.getValor().doubleValue();
            if (Double.isNaN(v) || Double.isInfinite(v)) {
                errores.add("Valor no numérico");
            } else if (v < 0) {
                errores.add("Valor negativo: " + v);
            }
        }
        return errores;
    }

    public List<String> validarCorreccion(Double nuevoValor, String motivo) {
        List<String> errores = new ArrayList<String>();
        if (motivo == null || motivo.trim().length() < 5) {
            errores.add("El motivo de la corrección es obligatorio (mínimo 5 caracteres)");
        }
        if (nuevoValor != null) {
            double v = nuevoValor.doubleValue();
            if (Double.isNaN(v) || Double.isInfinite(v)) {
                errores.add("El nuevo valor no es un número válido");
            } else if (v < 0) {
                errores.add("El nuevo valor no puede ser negativo");
            }
        }
        return errores;
    }
}
