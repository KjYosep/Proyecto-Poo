/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.pruebas;

import alumbrado.excepcion.ArchivoDatosException;
import alumbrado.modelo.Cobertura;
import alumbrado.modelo.Fuente;
import alumbrado.modelo.Municipio;
import alumbrado.modelo.Registro;
import alumbrado.datos.RepositorioDatos;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Implementacion en memoria de RepositorioDatos: permite probar los servicios con datos calculados a mano. */
public class RepositorioMemoria implements RepositorioDatos {

    private final List<Municipio> municipios = new ArrayList<Municipio>();
    private final List<Registro> registros = new ArrayList<Registro>();
    private final Map<String, Fuente> fuentes = new LinkedHashMap<String, Fuente>();

    public void agregarMunicipio(Municipio m) {
        municipios.add(m);
    }

    @Override
    public List<Municipio> getMunicipios() {
        return municipios;
    }

    @Override
    public List<Registro> getRegistros() {
        return registros;
    }

    @Override
    public Map<String, Fuente> getFuentes() {
        return fuentes;
    }

    @Override
    public List<Cobertura> getCobertura() {
        return new ArrayList<Cobertura>();
    }

    @Override
    public Registro buscarRegistro(int idRegistro) {
        for (Registro r : registros) {
            if (r.getIdRegistro() == idRegistro) {
                return r;
            }
        }
        return null;
    }

    @Override
    public int siguienteIdRegistro() {
        return registros.size() + 1;
    }

    @Override
    public void agregarFuente(Fuente fuente) {
        fuentes.put(fuente.getIdFuente(), fuente);
    }

    @Override
    public void agregarRegistros(List<Registro> nuevos) {
        registros.addAll(nuevos);
    }

    @Override
    public void guardar() throws ArchivoDatosException {
        // no persiste: solo para pruebas
    }
}
