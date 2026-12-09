/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.servicio;

import alumbrado.modelo.Concepto;
import alumbrado.modelo.Constantes;
import alumbrado.modelo.Municipio;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Indicadores I-1 a I-8 del documento de requerimientos. */
public class ServicioIndicadores {

    private static final double UMBRAL_DESVIACIONES = 3.5; // puntaje z modificado de Iglewicz y Hoaglin
    private static final double FACTOR_MAD = 1.4826; // MAD -> desviacion equivalente en datos normales

    private final ServicioConsulta consulta;

    public ServicioIndicadores(ServicioConsulta consulta) {
        this.consulta = consulta;
    }

    /** I-2: variacion porcentual entre t-1 y t. */
    public ResultadoIndicador variacionAnual(String cod, int anio, ConfiguracionAnalisis cfg) {
        String n = "Variación anual " + anio;
        if (anio <= Constantes.ANIO_MIN) {
            return ResultadoIndicador.noCalculable(n, "no existe el año anterior a " + Constantes.ANIO_MIN);
        }
        return variacion(n, consulta.valorMunicipal(cod, anio - 1, cfg), consulta.valorMunicipal(cod, anio, cfg));
    }

    /** I-3: variacion 2015-2025 (o del rango configurado). */
    public ResultadoIndicador variacionAcumulada(String cod, ConfiguracionAnalisis cfg) {
        return variacion("Variación acumulada " + cfg.getAnioDesde() + "-" + cfg.getAnioHasta(),
                consulta.valorMunicipal(cod, cfg.getAnioDesde(), cfg), consulta.valorMunicipal(cod, cfg.getAnioHasta(), cfg));
    }

    /** I-3 variante: desde el primer anio con dato del rango hasta el ultimo anio con dato. */
    public ResultadoIndicador variacionDesdePrimerDato(String cod, ConfiguracionAnalisis cfg) {
        ValorMunicipal primero = null;
        ValorMunicipal ultimo = null;
        for (ValorMunicipal v : consulta.serie(cod, cfg)) {
            if (v.tieneValor()) {
                if (primero == null) {
                    primero = v;
                }
                ultimo = v;
            }
        }
        if (primero == null) {
            return ResultadoIndicador.noCalculable("Variación desde primer dato", "no hay ningún año con dato");
        }
        ResultadoIndicador r = variacion("Variación " + primero.getAnio() + "-" + ultimo.getAnio()
                + " (desde el primer año con dato)", primero, ultimo);
        return r;
    }

    private ResultadoIndicador variacion(String nombre, ValorMunicipal ini, ValorMunicipal fin) {
        if (!ini.tieneValor()) {
            return ResultadoIndicador.noCalculable(nombre, "el año " + ini.getAnio() + " es "
                    + (ini.getEmpresasEnFuente() == 0 ? "'sin registro en la fuente'" : "'no disponible (ND)'"));
        }
        if (!fin.tieneValor()) {
            return ResultadoIndicador.noCalculable(nombre, "el año " + fin.getAnio() + " es "
                    + (fin.getEmpresasEnFuente() == 0 ? "'sin registro en la fuente'" : "'no disponible (ND)'"));
        }
        if (ini.getValor().doubleValue() == 0) {
            return ResultadoIndicador.noCalculable(nombre, "el valor del año " + ini.getAnio() + " es cero (division por cero)");
        }
        double v = (fin.getValor().doubleValue() - ini.getValor().doubleValue()) / ini.getValor().doubleValue() * 100.0;
        return ResultadoIndicador.calculado(nombre, v, 2);
    }

    /** I-4: promedio de los anios con dato, informando cuantas vigencias se usaron. */
    public ResultadoIndicador promedio(String cod, ConfiguracionAnalisis cfg) {
        double suma = 0;
        int n = 0;
        for (ValorMunicipal v : consulta.serie(cod, cfg)) {
            if (v.tieneValor()) {
                suma += v.getValor().doubleValue();
                n++;
            }
        }
        if (n == 0) {
            return ResultadoIndicador.noCalculable("Promedio anual", "no hay años con dato en el período");
        }
        return ResultadoIndicador.calculado("Promedio anual", suma / n, n);
    }

    /** I-5 + I-6: ranking descendente con participacion sobre la suma de los municipios del grupo con dato. */
    public List<FilaRanking> ranking(int anio, ConfiguracionAnalisis cfg) {
        List<ValorMunicipal> conDato = new ArrayList<ValorMunicipal>();
        double total = 0;
        for (Municipio m : consulta.municipios()) {
            ValorMunicipal v = consulta.valorMunicipal(m.getCodigoDane(), anio, cfg);
            if (v.tieneValor()) {
                conDato.add(v);
                total += v.getValor().doubleValue();
            }
        }
        Collections.sort(conDato, new Comparator<ValorMunicipal>() {
            @Override
            public int compare(ValorMunicipal a, ValorMunicipal b) {
                return Double.compare(b.getValor().doubleValue(), a.getValor().doubleValue());
            }
        });
        List<FilaRanking> filas = new ArrayList<FilaRanking>();
        int pos = 1;
        for (ValorMunicipal v : conDato) {
            double part = total == 0 ? 0 : v.getValor().doubleValue() / total * 100.0;
            filas.add(new FilaRanking(pos++, v.getCodigoDane(), consulta.nombreMunicipio(v.getCodigoDane()),
                    v.getValor().doubleValue(), part));
        }
        return filas;
    }

    /** Municipios que quedan fuera del ranking de un anio, con el motivo. */
    public Map<String, String> excluidosDelRanking(int anio, ConfiguracionAnalisis cfg) {
        Map<String, String> m = new LinkedHashMap<String, String>();
        for (Municipio mu : consulta.municipios()) {
            ValorMunicipal v = consulta.valorMunicipal(mu.getCodigoDane(), anio, cfg);
            if (!v.tieneValor()) {
                m.put(mu.getNombre(), v.getEstado().name());
            }
        }
        return m;
    }

    /** I-7: precio implicito = Total Facturado / Consumo (misma clase de uso, mismo anio). */
    public ResultadoIndicador precioImplicito(String cod, int anio, ConfiguracionAnalisis cfg) {
        String n = "Precio implícito " + anio + " (COP/kWh)";
        ValorMunicipal tf = consulta.valorMunicipal(cod, anio, Concepto.TOTAL_FACTURADO, cfg.getClases());
        ValorMunicipal co = consulta.valorMunicipal(cod, anio, Concepto.CONSUMO, cfg.getClases());
        if (!tf.tieneValor() || !co.tieneValor()) {
            return ResultadoIndicador.noCalculable(n, "falta Total Facturado o Consumo");
        }
        if (co.getValor().doubleValue() <= 0) {
            return ResultadoIndicador.noCalculable(n, "el consumo es cero");
        }
        return ResultadoIndicador.calculado(n, tf.getValor().doubleValue() / co.getValor().doubleValue(), 1);
    }

    /** I-8: precio implicito con puntaje z modificado > 3,5 (mediana y MAD) de la mediana del grupo en ese anio. */
    public List<Atipico> atipicos(int anio, ConfiguracionAnalisis cfg) {
        List<String> codigos = new ArrayList<String>();
        List<Double> precios = new ArrayList<Double>();
        for (Municipio m : consulta.municipios()) {
            ResultadoIndicador p = precioImplicito(m.getCodigoDane(), anio, cfg);
            if (p.esCalculable()) {
                codigos.add(m.getCodigoDane());
                precios.add(p.getValor());
            }
        }
        List<Atipico> lista = new ArrayList<Atipico>();
        if (precios.size() < 4) {
            return lista;
        }
        double med = mediana(precios);
        List<Double> desv = new ArrayList<Double>();
        for (Double p : precios) {
            desv.add(Double.valueOf(Math.abs(p.doubleValue() - med)));
        }
        double mad = mediana(desv) * FACTOR_MAD;
        if (mad == 0) {
            return lista;
        }
        for (int i = 0; i < precios.size(); i++) {
            double z = Math.abs(precios.get(i).doubleValue() - med) / mad;
            if (z > UMBRAL_DESVIACIONES) {
                lista.add(new Atipico(codigos.get(i), consulta.nombreMunicipio(codigos.get(i)), anio,
                        precios.get(i).doubleValue(), med, z));
            }
        }
        return lista;
    }

    public List<Atipico> atipicosDelPeriodo(ConfiguracionAnalisis cfg) {
        List<Atipico> todos = new ArrayList<Atipico>();
        for (Integer a : cfg.getAnios()) {
            todos.addAll(atipicos(a.intValue(), cfg));
        }
        return todos;
    }

    static double mediana(List<Double> valores) {
        List<Double> o = new ArrayList<Double>(valores);
        Collections.sort(o);
        int n = o.size();
        if (n % 2 == 1) {
            return o.get(n / 2).doubleValue();
        }
        return (o.get(n / 2 - 1).doubleValue() + o.get(n / 2).doubleValue()) / 2.0;
    }
}
