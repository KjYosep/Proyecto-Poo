/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.modelo;

public class Fuente {
    public static final String[] CABECERA = {
        "id_fuente", "reporte_sui", "url_reporte", "entidad", "anio", "periodo_codigo", "periodo", "ubicacion",
        "departamento_filtro", "reporte_consultado", "variable_sui", "fecha_consulta", "fecha_confirmada",
        "procedimiento", "archivo_original", "archivo_crudo", "sha256", "filas_bolivar"
    };

    private final String[] campos;

    public Fuente(String[] fila) {
        if (fila.length != CABECERA.length) {
            throw new IllegalArgumentException("Una fuente necesita " + CABECERA.length + " columnas y trae " + fila.length);
        }
        this.campos = fila.clone();
    }

    public String getIdFuente() {
        return campos[0];
    }

    public String getReporteSui() {
        return campos[1];
    }

    public String getUrlReporte() {
        return campos[2];
    }

    public String getEntidad() {
        return campos[3];
    }

    public int getAnio() {
        return Integer.parseInt(campos[4]);
    }

    public String getPeriodo() {
        return campos[6];
    }

    public String getUbicacion() {
        return campos[7];
    }

    public String getReporteConsultado() {
        return campos[9];
    }

    public String getFechaConsulta() {
        return campos[11];
    }

    public String getProcedimiento() {
        return campos[13];
    }

    public String getArchivoOriginal() {
        return campos[14];
    }

    public String getArchivoCrudo() {
        return campos[15];
    }

    public String getSha256() {
        return campos[16];
    }

    public String[] aFila() {
        return campos.clone();
    }

    @Override
    public String toString() {
        return getIdFuente() + " (consulta " + getFechaConsulta() + ")";
    }
}
