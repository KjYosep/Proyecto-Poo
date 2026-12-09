/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.vista;

import alumbrado.modelo.Concepto;
import alumbrado.modelo.Fuente;
import alumbrado.modelo.Registro;
import alumbrado.servicio.ContextoAplicacion;
import alumbrado.servicio.ValorMunicipal;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Frame;
import java.util.List;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

/** RF-07 y RF-12: muestra los registros que componen un valor y la fuente de cada uno. */
public class DialogoDetalle extends JDialog {

    private static final long serialVersionUID = 1L;

    public DialogoDetalle(Frame dueno, final ContextoAplicacion ctx, String codigoDane, int anio, Concepto concepto) {
        super(dueno, "Detalle: " + ctx.getConsulta().nombreMunicipio(codigoDane) + " - " + anio, true);
        List<Registro> regs = ctx.getConsulta().registrosDelValor(codigoDane, anio, concepto, ctx.getConfiguracion().getClases());
        final ModeloTablaRegistros modelo = new ModeloTablaRegistros(ctx.getConsulta());
        modelo.setFilas(regs);
        final JTable tabla = new JTable(modelo);
        TablasUtil.configurar(tabla);
        TablasUtil.rendererValor(tabla, 6);
        TablasUtil.anchos(tabla, 40, 110, 50, 230, 110, 90, 110, 120, 90, 90);

        ValorMunicipal v = ctx.getConsulta().valorMunicipal(codigoDane, anio, concepto, ctx.getConfiguracion().getClases());
        JLabel resumen = new JLabel("<html><b>Valor municipal (suma de empresas con dato): " + v.texto() + " " + concepto.getUnidad()
                + "</b> &nbsp; Empresas con dato: " + v.getEmpresasConDato() + " de " + v.getEmpresasEnFuente()
                + "<br>Clases de uso: " + ctx.getConfiguracion().getClases() + "</html>");
        resumen.setBorder(Estilo.margen(8, 10));

        final JTextArea fuente = new JTextArea(6, 40);
        fuente.setEditable(false);
        fuente.setLineWrap(true);
        fuente.setWrapStyleWord(true);
        fuente.setText("Seleccione un registro para ver su fuente.");
        final ContextoAplicacion c = ctx;
        tabla.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                int fila = tabla.getSelectedRow();
                if (fila < 0 || e.getValueIsAdjusting()) {
                    return;
                }
                Registro r = modelo.getFila(tabla.convertRowIndexToModel(fila));
                Fuente f = c.getConsulta().fuenteDe(r);
                fuente.setText(f == null ? "Sin fuente" : "Fuente: " + f.getIdFuente() + "\nReporte: " + f.getReporteSui()
                        + "\nConsulta: " + f.getReporteConsultado() + " (fecha " + f.getFechaConsulta() + ")\nURL: " + f.getUrlReporte()
                        + "\nArchivo conservado: " + f.getArchivoCrudo() + "\nSHA-256: " + f.getSha256());
            }
        });
        setLayout(new BorderLayout());
        add(resumen, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(new JScrollPane(fuente), BorderLayout.SOUTH);
        setPreferredSize(new Dimension(900, 460));
        pack();
        setLocationRelativeTo(dueno);
    }
}
