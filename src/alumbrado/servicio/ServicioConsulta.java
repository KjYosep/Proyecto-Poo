/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.servicio;

import alumbrado.datos.RepositorioDatos;
import alumbrado.modelo.ClaseUso;
import alumbrado.modelo.Concepto;
import alumbrado.modelo.Fuente;
import alumbrado.modelo.Municipio;
import alumbrado.modelo.Registro;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ServicioConsulta {

    private final RepositorioDatos repositorio;

    public ServicioConsulta(RepositorioDatos repositorio) {
        this.repositorio = repositorio;
    }

    public RepositorioDatos getRepositorio() {
        return repositorio;
    }

    public List<Municipio> municipios() {
        return repositorio.getMunicipios();
    }

    public Municipio municipio(String codigoDane) {
        for (Municipio m : repositorio.getMunicipios()) {
            if (m.getCodigoDane().equals(codigoDane)) {
                return m;
            }
        }
        return null;
    }

    public String nombreMunicipio(String codigoDane) {
        Municipio m = municipio(codigoDane);
        return m == null ? codigoDane : m.getNombre();
    }

    /** RF-01/02/03: filtra por municipio (null = todos), rango de anios y texto libre. */
    public List<Registro> filtrar(String codigoDane, int anioDesde, int anioHasta, String texto) {
        String t = texto == null ? "" : texto.trim().toLowerCase();
        List<Registro> salida = new ArrayList<Registro>();
        for (Registro r : repositorio.getRegistros()) {
            if (codigoDane != null && !r.getCodigoDane().equals(codigoDane)) {
                continue;
            }
            if (r.getAnio() < anioDesde || r.getAnio() > anioHasta) {
                continue;
            }
            if (!t.isEmpty() && !coincide(r, t)) {
                continue;
            }
            salida.add(r);
        }
        return salida;
    }

    private boolean coincide(Registro r, String t) {
        return r.getEmpresa().toLowerCase().contains(t)
                || r.getClaseUso().getEtiqueta().toLowerCase().contains(t)
                || r.getConcepto().getEtiqueta().toLowerCase().contains(t)
                || nombreMunicipio(r.getCodigoDane()).toLowerCase().contains(t)
                || r.getEstado().name().toLowerCase().contains(t)
                || r.getIdFuente().toLowerCase().contains(t);
    }

    /** Registros que componen el valor municipal (para el detalle, RF-07). */
    public List<Registro> registrosDelValor(String codigoDane, int anio, Concepto concepto, Set<ClaseUso> clases) {
        List<Registro> salida = new ArrayList<Registro>();
        for (Registro r : repositorio.getRegistros()) {
            if (r.getCodigoDane().equals(codigoDane) && r.getAnio() == anio && r.getConcepto() == concepto
                    && clases.contains(r.getClaseUso())) {
                salida.add(r);
            }
        }
        return salida;
    }

    /** Regla de datos 4: suma de los valores disponibles de todas las empresas; si todas son ND, no hay valor. */
    public ValorMunicipal valorMunicipal(String codigoDane, int anio, Concepto concepto, Set<ClaseUso> clases) {
        double suma = 0;
        boolean hayValor = false;
        Set<String> empresasFuente = new HashSet<String>();
        Set<String> empresasConDato = new HashSet<String>();
        for (Registro r : repositorio.getRegistros()) {
            if (!r.getCodigoDane().equals(codigoDane) || r.getAnio() != anio || r.getConcepto() != concepto) {
                continue;
            }
            empresasFuente.add(r.getEmpresa());
            if (clases.contains(r.getClaseUso()) && r.tieneValor()) {
                suma += r.getValor().doubleValue();
                hayValor = true;
                empresasConDato.add(r.getEmpresa());
            }
        }
        return new ValorMunicipal(codigoDane, anio, hayValor ? Double.valueOf(suma) : null,
                empresasConDato.size(), empresasFuente.size());
    }

    public ValorMunicipal valorMunicipal(String codigoDane, int anio, ConfiguracionAnalisis cfg) {
        return valorMunicipal(codigoDane, anio, cfg.getConcepto(), cfg.getClases());
    }

    public List<ValorMunicipal> serie(String codigoDane, ConfiguracionAnalisis cfg) {
        List<ValorMunicipal> serie = new ArrayList<ValorMunicipal>();
        for (Integer anio : cfg.getAnios()) {
            serie.add(valorMunicipal(codigoDane, anio.intValue(), cfg));
        }
        return serie;
    }

    public Fuente fuenteDe(Registro r) {
        return repositorio.getFuentes().get(r.getIdFuente());
    }
}
