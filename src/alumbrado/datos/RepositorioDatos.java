/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.datos;

import alumbrado.excepcion.ArchivoDatosException;
import alumbrado.modelo.Cobertura;
import alumbrado.modelo.Fuente;
import alumbrado.modelo.Municipio;
import alumbrado.modelo.Registro;
import java.util.List;
import java.util.Map;

public interface RepositorioDatos {

    List<Municipio> getMunicipios();

    List<Registro> getRegistros();

    Map<String, Fuente> getFuentes();

    List<Cobertura> getCobertura();

    Registro buscarRegistro(int idRegistro);

    int siguienteIdRegistro();

    void agregarFuente(Fuente fuente);

    void agregarRegistros(List<Registro> nuevos);

    void guardar() throws ArchivoDatosException;
}
