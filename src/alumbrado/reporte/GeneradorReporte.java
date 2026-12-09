/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.reporte;

import alumbrado.excepcion.ArchivoDatosException;
import java.io.File;

/** Contrato comun de los reportes (CSV, HTML...). Cada formato lo implementa a su manera (polimorfismo). */
public interface GeneradorReporte {

    String getNombre();

    String getExtension();

    void generar(SolicitudReporte solicitud, File destino) throws ArchivoDatosException;
}
