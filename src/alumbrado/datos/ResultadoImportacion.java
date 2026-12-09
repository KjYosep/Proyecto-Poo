/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.datos;

import alumbrado.modelo.Fuente;
import alumbrado.modelo.Registro;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class ResultadoImportacion {
    private Fuente fuente;
    private File archivoOrigen;
    private final List<Registro> registros = new ArrayList<Registro>();
    private final List<String> errores = new ArrayList<String>();
    private final List<String> advertencias = new ArrayList<String>();
    private int filasLeidas;
    private int filasDelGrupo;

    public Fuente getFuente() {
        return fuente;
    }

    public void setFuente(Fuente fuente) {
        this.fuente = fuente;
    }

    public File getArchivoOrigen() {
        return archivoOrigen;
    }

    public void setArchivoOrigen(File archivoOrigen) {
        this.archivoOrigen = archivoOrigen;
    }

    public List<Registro> getRegistros() {
        return registros;
    }

    public List<String> getErrores() {
        return errores;
    }

    public List<String> getAdvertencias() {
        return advertencias;
    }

    public int getFilasLeidas() {
        return filasLeidas;
    }

    public void setFilasLeidas(int filasLeidas) {
        this.filasLeidas = filasLeidas;
    }

    public int getFilasDelGrupo() {
        return filasDelGrupo;
    }

    public void setFilasDelGrupo(int filasDelGrupo) {
        this.filasDelGrupo = filasDelGrupo;
    }

    public boolean esValida() {
        return errores.isEmpty() && fuente != null;
    }

    public String resumen() {
        StringBuilder sb = new StringBuilder();
        sb.append("Archivo: ").append(archivoOrigen == null ? "-" : archivoOrigen.getName()).append('\n');
        sb.append("Filas leidas (todo Bolivar): ").append(filasLeidas).append('\n');
        sb.append("Filas de los municipios del grupo: ").append(filasDelGrupo).append('\n');
        sb.append("Registros nuevos: ").append(registros.size()).append('\n');
        if (!advertencias.isEmpty()) {
            sb.append("\nAdvertencias:\n");
            for (String a : advertencias) {
                sb.append(" - ").append(a).append('\n');
            }
        }
        if (!errores.isEmpty()) {
            sb.append("\nERRORES (no se puede importar):\n");
            for (String e : errores) {
                sb.append(" - ").append(e).append('\n');
            }
        }
        return sb.toString();
    }
}
