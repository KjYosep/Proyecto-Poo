/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.reporte;

import alumbrado.excepcion.ArchivoDatosException;
import alumbrado.grafico.GeneradorGrafico;
import alumbrado.servicio.ConfiguracionAnalisis;
import alumbrado.servicio.FilaRanking;
import alumbrado.servicio.ServicioCobertura;
import alumbrado.servicio.ServicioConsulta;
import alumbrado.servicio.ServicioIndicadores;
import alumbrado.servicio.ValorMunicipal;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.util.List;

/** HTML autocontenido (grafico embebido en base64). Se imprime a PDF desde el navegador. */
public class ReporteHtml extends ReporteBase {

    private final GeneradorGrafico graficos;

    public ReporteHtml(ServicioConsulta consulta, ServicioIndicadores indicadores, ServicioCobertura cobertura,
            GeneradorGrafico graficos) {
        super(consulta, indicadores);
        this.graficos = graficos;
    }

    @Override
    public String getExtension() {
        return "html";
    }

    @Override
    public String getNombre() {
        return "HTML (imprimible a PDF)";
    }

    private static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    @Override
    public void generar(SolicitudReporte solicitud, File destino) throws ArchivoDatosException {
        List<String> codigos = solicitud.getCodigosDane();
        ConfiguracionAnalisis cfg = solicitud.getConfiguracion();
        int anioComp = solicitud.getAnioComparacion();
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(destino), "UTF-8"))) {
            pw.println("<!DOCTYPE html><html lang='es'><head><meta charset='UTF-8'><title>Reporte alumbrado publico - Bolivar</title>");
            pw.println("<style>body{font-family:Arial,sans-serif;margin:32px;color:#222}h1{font-size:22px}h2{font-size:16px;margin-top:28px;"
                    + "border-bottom:2px solid #2E6DA4;padding-bottom:4px}table{border-collapse:collapse;font-size:12px;width:100%}"
                    + "th,td{border:1px solid #ccc;padding:4px 6px;text-align:right}th{background:#eef3f8}td:first-child,th:first-child"
                    + "{text-align:left}.nd{color:#999;font-style:italic}.adv{background:#fff8e1;border-left:4px solid #f0ad4e;padding:8px 14px}"
                    + "small{color:#666}@media print{body{margin:12px}}</style></head><body>");
            pw.println("<h1>Sistema de informacion del alumbrado publico - Bolivar 2015-2025</h1>");
            pw.println("<p><small>Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006 &middot; Generado: "
                    + fechaGeneracion() + "</small></p>");
            pw.println("<p><b>Municipios:</b> " + esc(nombres(codigos)) + "<br><b>Periodo:</b> " + cfg.getAnioDesde() + " - "
                    + cfg.getAnioHasta() + "<br><b>Alcance:</b> " + esc(cfg.etiquetaAlcance())
                    + "<br><b>Fuente:</b> SUI (Superservicios), Consolidado Energia por Empresa, Departamento y Municipio; "
                    + consulta.getRepositorio().getFuentes().size() + " archivos con huella SHA-256 en datos/depurado/fuente.csv.</p>");

            pw.println("<h2>Valores por municipio y anio (" + cfg.getConcepto().getUnidad() + ")</h2><table><tr><th>Municipio</th>");
            for (Integer a : cfg.getAnios()) {
                pw.println("<th>" + a + "</th>");
            }
            pw.println("</tr>");
            for (String cod : codigos) {
                pw.println("<tr><td>" + esc(consulta.nombreMunicipio(cod)) + "</td>");
                for (ValorMunicipal v : consulta.serie(cod, cfg)) {
                    pw.println(v.tieneValor() ? "<td>" + v.texto() + "</td>" : "<td class='nd'>" + v.texto() + "</td>");
                }
                pw.println("</tr>");
            }
            pw.println("</table>");

            pw.println("<h2>Indicadores</h2><table><tr><th>Municipio</th><th>Variacion acumulada %</th><th>Desde primer dato</th>"
                    + "<th>Promedio anual</th><th>Vigencias</th></tr>");
            for (String cod : codigos) {
                String[] i = indicadoresDe(cod, cfg);
                pw.println("<tr><td>" + esc(consulta.nombreMunicipio(cod)) + "</td><td>" + esc(i[0]) + "</td><td>" + esc(i[1])
                        + "</td><td>" + esc(i[2]) + "</td><td>" + i[3] + "</td></tr>");
            }
            pw.println("</table>");

            pw.println("<h2>Ranking y participacion " + anioComp + "</h2><table><tr><th>Puesto</th><th>Municipio</th>"
                    + "<th>Valor</th><th>Participacion %</th></tr>");
            for (FilaRanking f : indicadores.ranking(anioComp, cfg)) {
                pw.println(String.format("<tr><td>%d</td><td>%s</td><td>%,.0f</td><td>%.1f</td></tr>", f.getPosicion(),
                        esc(f.getNombre()), f.getValor(), f.getParticipacion()));
            }
            pw.println("</table><p><small>La participacion se calcula sobre la suma de los 9 municipios del grupo con dato, no sobre el departamento.</small></p>");

            pw.println("<h2>Graficos</h2><img alt='Evolucion anual' src='data:image/png;base64," + b64(graficos.pngTendencia(codigos, cfg, 900, 420))
                    + "'><br><img alt='Comparacion' src='data:image/png;base64," + b64(graficos.pngComparacion(codigos, anioComp, cfg, 900, 420)) + "'>");

            pw.println("<h2>Fuentes y trazabilidad</h2><table><tr><th>Fuente</th><th>Anio</th><th>Reporte</th><th>Fecha consulta</th><th>SHA-256</th></tr>");
            for (alumbrado.modelo.Fuente f : consulta.getRepositorio().getFuentes().values()) {
                pw.println("<tr><td>" + esc(f.getIdFuente()) + "</td><td>" + f.getAnio() + "</td><td>" + esc(f.getReporteConsultado())
                        + "</td><td>" + esc(f.getFechaConsulta()) + "</td><td style='font-size:9px'>" + esc(f.getSha256()) + "</td></tr>");
            }
            pw.println("</table>");

            pw.println("<h2>Advertencias y limitaciones</h2><div class='adv'><ul>");
            for (String a : advertencias(codigos, cfg)) {
                pw.println("<li>" + esc(a) + "</li>");
            }
            pw.println("</ul></div></body></html>");
        } catch (IOException e) {
            throw new ArchivoDatosException("No se pudo escribir el reporte: " + e.getMessage(), e);
        }
    }

    private static String b64(byte[] bytes) {
        return java.util.Base64.getEncoder().encodeToString(bytes);
    }
}
