/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.grafico;

import alumbrado.servicio.ConfiguracionAnalisis;
import java.io.IOException;
import java.util.List;
import javax.swing.JComponent;

/** Contrato de graficos: la vista y los reportes dependen de esta interfaz, no de la libreria concreta. */
public interface GeneradorGrafico {

    /** Evolucion anual de uno o varios municipios (RF-05). */
    JComponent panelTendencia(List<String> codigosDane, ConfiguracionAnalisis cfg);

    /** Comparacion de municipios en un anio (RF-06). */
    JComponent panelComparacion(List<String> codigosDane, int anio, ConfiguracionAnalisis cfg);

    byte[] pngTendencia(List<String> codigosDane, ConfiguracionAnalisis cfg, int ancho, int alto) throws IOException;

    byte[] pngComparacion(List<String> codigosDane, int anio, ConfiguracionAnalisis cfg, int ancho, int alto)
            throws IOException;
}
