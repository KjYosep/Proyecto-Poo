/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.grafico;

import alumbrado.modelo.Concepto;
import alumbrado.modelo.Municipio;
import alumbrado.servicio.ConfiguracionAnalisis;
import alumbrado.servicio.ServicioConsulta;
import alumbrado.servicio.ValorMunicipal;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Paint;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.ChartUtilities;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

/** Implementacion con JFreeChart. Los vacios en las lineas son ND o sin registro, nunca cero. */
public class GeneradorGraficoJFreeChart implements GeneradorGrafico {

    private static final Color[] PALETA = {new Color(0x1F77B4), new Color(0xD95F02), new Color(0x2CA02C),
        new Color(0xB2182B), new Color(0x7B3294), new Color(0x8C564B), new Color(0xE377C2), new Color(0x555555),
        new Color(0x17A2B8)};
    private static final double ESCALA = 1_000_000.0;

    private final ServicioConsulta consulta;

    public GeneradorGraficoJFreeChart(ServicioConsulta consulta) {
        this.consulta = consulta;
    }

    private Color color(String codigoDane) {
        List<Municipio> ms = consulta.municipios();
        for (int i = 0; i < ms.size(); i++) {
            if (ms.get(i).getCodigoDane().equals(codigoDane)) {
                return PALETA[i % PALETA.length];
            }
        }
        return Color.GRAY;
    }

    private String unidadEjeY(ConfiguracionAnalisis cfg) {
        return cfg.getConcepto() == Concepto.TOTAL_FACTURADO ? "Millones de COP" : "Millones de kWh (GWh)";
    }

    public JFreeChart crearTendencia(List<String> codigos, ConfiguracionAnalisis cfg) {
        DefaultCategoryDataset ds = new DefaultCategoryDataset();
        final List<Color> colores = new ArrayList<Color>();
        for (String cod : codigos) {
            String nombre = consulta.nombreMunicipio(cod);
            for (ValorMunicipal v : consulta.serie(cod, cfg)) {
                Double y = v.tieneValor() ? Double.valueOf(v.getValor().doubleValue() / ESCALA) : null;
                ds.addValue(y, nombre, String.valueOf(v.getAnio()));
            }
            colores.add(color(cod));
        }
        JFreeChart chart = ChartFactory.createLineChart("Evolución anual - " + cfg.getConcepto().getEtiqueta(),
                "Año", unidadEjeY(cfg), ds, PlotOrientation.VERTICAL, true, true, false);
        chart.addSubtitle(new org.jfree.chart.title.TextTitle(
                "Clase de uso: " + cfg.getClases() + " | los huecos son ND o sin registro (no son cero)",
                new Font("SansSerif", Font.ITALIC, 11)));
        estilo(chart);
        CategoryPlot plot = chart.getCategoryPlot();
        LineAndShapeRenderer r = new LineAndShapeRenderer(true, true);
        r.setDrawOutlines(true);
        for (int i = 0; i < colores.size(); i++) {
            r.setSeriesPaint(i, colores.get(i));
            r.setSeriesStroke(i, new BasicStroke(2.2f));
        }
        plot.setRenderer(r);
        return chart;
    }

    public JFreeChart crearComparacion(List<String> codigos, int anio, ConfiguracionAnalisis cfg) {
        DefaultCategoryDataset ds = new DefaultCategoryDataset();
        final List<String> orden = new ArrayList<String>();
        List<String> sinDato = new ArrayList<String>();
        for (String cod : codigos) {
            ValorMunicipal v = consulta.valorMunicipal(cod, anio, cfg);
            if (v.tieneValor()) {
                ds.addValue(v.getValor().doubleValue() / ESCALA, "Valor", consulta.nombreMunicipio(cod));
                orden.add(cod);
            } else {
                sinDato.add(consulta.nombreMunicipio(cod) + " (" + v.texto() + ")");
            }
        }
        JFreeChart chart = ChartFactory.createBarChart("Comparación " + anio + " - " + cfg.getConcepto().getEtiqueta(),
                "Municipio", unidadEjeY(cfg), ds, PlotOrientation.VERTICAL, false, true, false);
        String sub = sinDato.isEmpty() ? "Todos los municipios elegidos tienen dato"
                : "Sin dato (no incluidos en las barras): " + sinDato;
        chart.addSubtitle(new org.jfree.chart.title.TextTitle(sub, new Font("SansSerif", Font.ITALIC, 11)));
        estilo(chart);
        CategoryPlot plot = chart.getCategoryPlot();
        plot.getDomainAxis().setCategoryLabelPositions(CategoryLabelPositions.UP_45);
        BarRenderer br = new BarRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Paint getItemPaint(int row, int column) {
                return column < orden.size() ? color(orden.get(column)) : Color.GRAY;
            }
        };
        br.setBarPainter(new org.jfree.chart.renderer.category.StandardBarPainter());
        br.setShadowVisible(false);
        br.setDrawBarOutline(false);
        plot.setRenderer(br);
        return chart;
    }

    private void formatoNumerico(CategoryPlot plot) {
        org.jfree.chart.axis.NumberAxis eje = (org.jfree.chart.axis.NumberAxis) plot.getRangeAxis();
        eje.setNumberFormatOverride(new java.text.DecimalFormat("#,##0",
                new java.text.DecimalFormatSymbols(new java.util.Locale("es", "CO"))));
    }

    private void estilo(JFreeChart chart) {
        chart.setBackgroundPaint(Color.WHITE);
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(new Color(0xCCCCCC));
        plot.setOutlineVisible(false);
        formatoNumerico(plot);
        plot.getDomainAxis().setTickLabelFont(new Font("SansSerif", Font.PLAIN, 11));
    }

    @Override
    public JComponent panelTendencia(List<String> codigosDane, ConfiguracionAnalisis cfg) {
        return new ChartPanel(crearTendencia(codigosDane, cfg));
    }

    @Override
    public JComponent panelComparacion(List<String> codigosDane, int anio, ConfiguracionAnalisis cfg) {
        return new ChartPanel(crearComparacion(codigosDane, anio, cfg));
    }

    @Override
    public byte[] pngTendencia(List<String> codigosDane, ConfiguracionAnalisis cfg, int ancho, int alto)
            throws IOException {
        return png(crearTendencia(codigosDane, cfg), ancho, alto);
    }

    @Override
    public byte[] pngComparacion(List<String> codigosDane, int anio, ConfiguracionAnalisis cfg, int ancho, int alto)
            throws IOException {
        return png(crearComparacion(codigosDane, anio, cfg), ancho, alto);
    }

    private byte[] png(JFreeChart chart, int ancho, int alto) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ChartUtilities.writeChartAsPNG(out, chart, ancho, alto);
        return out.toByteArray();
    }
}
