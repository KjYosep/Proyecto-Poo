/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.app;

import alumbrado.excepcion.ArchivoDatosException;
import alumbrado.grafico.GeneradorGrafico;
import alumbrado.grafico.GeneradorGraficoJFreeChart;
import alumbrado.reporte.GeneradorReporte;
import alumbrado.reporte.ReporteCsv;
import alumbrado.reporte.ReporteHtml;
import alumbrado.servicio.ContextoAplicacion;
import alumbrado.vista.VentanaPrincipal;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Clase principal: ensambla los servicios y abre la ventana. Uso: java -jar Alumbrado.jar [carpeta_del_proyecto] */
public class Principal {

    public static void main(String[] args) {
        final File indicada = args.length > 0 ? new File(args[0]) : null;
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                iniciar(indicada);
            }
        });
    }

    private static File buscarCarpeta(File indicada) {
        File[] candidatas = {indicada, new File("."), new File(".."), new File(System.getProperty("user.dir"))};
        for (File c : candidatas) {
            if (ContextoAplicacion.esCarpetaValida(c)) {
                return c;
            }
        }
        JOptionPane.showMessageDialog(null, "No encuentro la carpeta datos/depurado.\nSeleccione la carpeta raíz del proyecto.");
        JFileChooser fc = new JFileChooser();
        fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (fc.showOpenDialog(null) == JFileChooser.APPROVE_OPTION && ContextoAplicacion.esCarpetaValida(fc.getSelectedFile())) {
            return fc.getSelectedFile();
        }
        return null;
    }

    private static void iniciar(File indicada) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // se usa el aspecto por defecto
        }
        File carpeta = buscarCarpeta(indicada);
        if (carpeta == null) {
            JOptionPane.showMessageDialog(null, "No se pudo abrir el sistema sin la carpeta de datos.", "Alumbrado público", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            ContextoAplicacion ctx = new ContextoAplicacion(carpeta);
            GeneradorGrafico graficos = new GeneradorGraficoJFreeChart(ctx.getConsulta());
            List<GeneradorReporte> reportes = new ArrayList<GeneradorReporte>();
            reportes.add(new ReporteHtml(ctx.getConsulta(), ctx.getIndicadores(), ctx.getCobertura(), graficos));
            reportes.add(new ReporteCsv(ctx.getConsulta(), ctx.getIndicadores()));
            new VentanaPrincipal(ctx, graficos, reportes).setVisible(true);
        } catch (ArchivoDatosException e) {
            JOptionPane.showMessageDialog(null, "Error al cargar los datos:\n" + e.getMessage(), "Alumbrado público", JOptionPane.ERROR_MESSAGE);
        }
    }
}
