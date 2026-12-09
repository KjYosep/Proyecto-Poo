/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.reporte;

import alumbrado.datos.RepositorioDatos;
import alumbrado.modelo.Cobertura;
import alumbrado.modelo.EstadoCobertura;
import alumbrado.servicio.Atipico;
import alumbrado.servicio.ConfiguracionAnalisis;
import alumbrado.servicio.ResultadoIndicador;
import alumbrado.servicio.ServicioCobertura;
import alumbrado.servicio.ServicioConsulta;
import alumbrado.servicio.ServicioIndicadores;
import alumbrado.servicio.ValorMunicipal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/** Parte comun de los reportes: recolecta las lineas de datos y advertencias; las subclases solo dan formato. */
public abstract class ReporteBase implements GeneradorReporte {

    protected final ServicioConsulta consulta;
    protected final ServicioIndicadores indicadores;
    protected final ServicioCobertura cobertura;
    protected final RepositorioDatos repositorio;

    protected ReporteBase(ServicioConsulta consulta, ServicioIndicadores indicadores) {
        this.consulta = consulta;
        this.indicadores = indicadores;
        this.cobertura = new ServicioCobertura(consulta.getRepositorio());
        this.repositorio = consulta.getRepositorio();
    }

    protected String fechaGeneracion() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date());
    }

    protected String nombres(List<String> codigos) {
        StringBuilder sb = new StringBuilder();
        for (String c : codigos) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(consulta.nombreMunicipio(c));
        }
        return sb.toString();
    }

    protected List<String> advertencias(List<String> codigos, ConfiguracionAnalisis cfg) {
        List<String> adv = new ArrayList<String>();
        adv.add("La clase de uso seleccionada es una aproximacion: el SUI usado no trae una columna de alumbrado publico.");
        adv.add("Unidades inferidas: Total Facturado en COP y Consumo en kWh (no declaradas por la fuente). Valores nominales, sin ajuste por inflacion.");
        adv.add("Un valor municipal es la suma de las empresas con dato; ND y 'sin registro' NO se tratan como cero.");
        for (Cobertura c : cobertura.faltantes()) {
            if (codigos.contains(c.getCodigoDane()) && c.getAnio() >= cfg.getAnioDesde() && c.getAnio() <= cfg.getAnioHasta()
                    && c.getConcepto() == cfg.getConcepto()) {
                adv.add(consulta.nombreMunicipio(c.getCodigoDane()) + " " + c.getAnio() + ": "
                        + (c.getEstado() == EstadoCobertura.SIN_REGISTRO_EN_FUENTE ? "sin registro en la fuente" : "solo ND"));
            }
        }
        for (String cod : codigos) {
            for (ValorMunicipal v : consulta.serie(cod, cfg)) {
                if (v.getEstado() == EstadoCobertura.SOLO_ND && !adv.contains(consulta.nombreMunicipio(cod) + " " + v.getAnio()
                        + ": ND para la clase seleccionada")) {
                    adv.add(consulta.nombreMunicipio(cod) + " " + v.getAnio() + ": ND para la clase seleccionada");
                }
            }
        }
        for (Atipico a : indicadores.atipicosDelPeriodo(cfg)) {
            if (codigos.contains(a.getCodigoDane())) {
                adv.add(String.format("Alerta de atipico: %s %d, precio implicito %.0f COP/kWh vs mediana %.0f (%.1f desviaciones). No se corrigio.",
                        a.getNombre(), a.getAnio(), a.getPrecio(), a.getMediana(), a.getDesviaciones()));
            }
        }
        return adv;
    }

    protected String[] indicadoresDe(String cod, ConfiguracionAnalisis cfg) {
        ResultadoIndicador acum = indicadores.variacionAcumulada(cod, cfg);
        ResultadoIndicador prom = indicadores.promedio(cod, cfg);
        ResultadoIndicador desde = indicadores.variacionDesdePrimerDato(cod, cfg);
        return new String[] {
            acum.esCalculable() ? String.format("%.2f", acum.getValor()) : "No calculable: " + acum.getMotivo(),
            desde.esCalculable() ? desde.getNombre() + " = " + String.format("%.2f", desde.getValor()) : "-",
            prom.esCalculable() ? String.format("%.0f", prom.getValor()) : "No calculable",
            prom.esCalculable() ? String.valueOf(prom.getVigencias()) : "0"};
    }
}
