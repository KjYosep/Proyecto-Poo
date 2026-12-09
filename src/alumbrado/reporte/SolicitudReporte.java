/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.reporte;

import alumbrado.servicio.ConfiguracionAnalisis;
import java.util.ArrayList;
import java.util.List;

public class SolicitudReporte {
    private final List<String> codigosDane;
    private final ConfiguracionAnalisis configuracion;
    private final int anioComparacion;

    public SolicitudReporte(List<String> codigosDane, ConfiguracionAnalisis configuracion, int anioComparacion) {
        if (codigosDane == null || codigosDane.isEmpty()) {
            throw new IllegalArgumentException("Seleccione al menos un municipio");
        }
        this.codigosDane = new ArrayList<String>(codigosDane);
        this.configuracion = configuracion;
        this.anioComparacion = anioComparacion;
    }

    public List<String> getCodigosDane() {
        return codigosDane;
    }

    public ConfiguracionAnalisis getConfiguracion() {
        return configuracion;
    }

    public int getAnioComparacion() {
        return anioComparacion;
    }
}
