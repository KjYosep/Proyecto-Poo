/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.reporte;

import alumbrado.datos.CsvUtil;
import alumbrado.excepcion.ArchivoDatosException;
import alumbrado.modelo.Municipio;
import alumbrado.servicio.ConfiguracionAnalisis;
import alumbrado.servicio.ServicioCobertura;
import alumbrado.servicio.ServicioConsulta;
import alumbrado.servicio.ServicioIndicadores;
import alumbrado.servicio.ValorMunicipal;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.util.List;

public class ReporteCsv extends ReporteBase {

    public ReporteCsv(ServicioConsulta consulta, ServicioIndicadores indicadores) {
        super(consulta, indicadores);
    }

    @Override
    public String getExtension() {
        return "csv";
    }

    @Override
    public String getNombre() {
        return "CSV (abre en Excel)";
    }

    @Override
    public void generar(SolicitudReporte solicitud, File destino) throws ArchivoDatosException {
        List<String> codigos = solicitud.getCodigosDane();
        ConfiguracionAnalisis cfg = solicitud.getConfiguracion();
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(destino), "UTF-8"))) {
            pw.print('\uFEFF'); // BOM para que Excel respete las tildes
            fila(pw, "Reporte del sistema de alumbrado publico - Bolivar", "");
            fila(pw, "Autores", "Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006");
            fila(pw, "Generado", fechaGeneracion());
            fila(pw, "Municipios", nombres(codigos));
            fila(pw, "Periodo", cfg.getAnioDesde() + " - " + cfg.getAnioHasta());
            fila(pw, "Alcance", cfg.etiquetaAlcance());
            fila(pw, "Fuente", "SUI - Consolidado Energia por Empresa, Departamento y Municipio (ver datos/depurado/fuente.csv)");
            pw.println();
            pw.println("VALORES POR MUNICIPIO Y ANIO");
            StringBuilder cab = new StringBuilder("Municipio");
            for (Integer a : cfg.getAnios()) {
                cab.append(',').append(a);
            }
            pw.println(cab);
            for (String cod : codigos) {
                StringBuilder sb = new StringBuilder(CsvUtil.escapar(consulta.nombreMunicipio(cod)));
                for (ValorMunicipal v : consulta.serie(cod, cfg)) {
                    sb.append(',');
                    sb.append(v.tieneValor() ? String.format(java.util.Locale.US, "%.0f", v.getValor()) : v.texto());
                }
                pw.println(sb);
            }
            pw.println();
            pw.println("INDICADORES");
            pw.println("Municipio,Variacion acumulada %,Variacion desde primer dato,Promedio anual,Vigencias usadas");
            for (String cod : codigos) {
                String[] i = indicadoresDe(cod, cfg);
                pw.println(CsvUtil.unir(new String[] {consulta.nombreMunicipio(cod), i[0], i[1], i[2], i[3]}));
            }
            pw.println();
            pw.println("ADVERTENCIAS");
            for (String a : advertencias(codigos, cfg)) {
                pw.println(CsvUtil.escapar(a));
            }
        } catch (IOException e) {
            throw new ArchivoDatosException("No se pudo escribir el reporte: " + e.getMessage(), e);
        }
    }

    private void fila(PrintWriter pw, String a, String b) {
        pw.println(CsvUtil.unir(new String[] {a, b}));
    }
}
