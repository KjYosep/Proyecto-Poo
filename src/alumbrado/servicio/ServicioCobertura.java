/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.servicio;

import alumbrado.datos.RepositorioDatos;
import alumbrado.modelo.Cobertura;
import alumbrado.modelo.EstadoCobertura;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class ServicioCobertura {

    private final RepositorioDatos repositorio;

    public ServicioCobertura(RepositorioDatos repositorio) {
        this.repositorio = repositorio;
    }

    public List<Cobertura> todas() {
        return repositorio.getCobertura();
    }

    /** RF-11: lista de municipio-anio-concepto que NO tienen datos completos. */
    public List<Cobertura> faltantes() {
        List<Cobertura> l = new ArrayList<Cobertura>();
        for (Cobertura c : repositorio.getCobertura()) {
            if (c.getEstado() != EstadoCobertura.CON_DATOS) {
                l.add(c);
            }
        }
        return l;
    }

    public Map<EstadoCobertura, Integer> resumen() {
        Map<EstadoCobertura, Integer> m = new EnumMap<EstadoCobertura, Integer>(EstadoCobertura.class);
        for (EstadoCobertura e : EstadoCobertura.values()) {
            m.put(e, Integer.valueOf(0));
        }
        for (Cobertura c : repositorio.getCobertura()) {
            m.put(c.getEstado(), Integer.valueOf(m.get(c.getEstado()).intValue() + 1));
        }
        return m;
    }
}
