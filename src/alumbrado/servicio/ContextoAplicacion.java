/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.servicio;

import alumbrado.datos.BitacoraCambios;
import alumbrado.datos.RepositorioCsv;
import alumbrado.datos.RepositorioDatos;
import alumbrado.datos.RepositorioUsuarios;
import alumbrado.excepcion.ArchivoDatosException;
import java.io.File;

/** Agrupa los servicios y la configuracion compartida por todas las pantallas. */
public class ContextoAplicacion {

    private final File carpetaProyecto;
    private final RepositorioDatos repositorio;
    private final ConfiguracionAnalisis configuracion = new ConfiguracionAnalisis();
    private final ServicioConsulta consulta;
    private final ServicioIndicadores indicadores;
    private final ServicioCobertura cobertura;
    private final ServicioAutenticacion autenticacion;
    private final ServicioGestionDatos gestion;

    public ContextoAplicacion(File carpetaProyecto) throws ArchivoDatosException {
        this.carpetaProyecto = carpetaProyecto;
        File depurado = new File(carpetaProyecto, "datos/depurado");
        this.repositorio = new RepositorioCsv(depurado);
        this.consulta = new ServicioConsulta(repositorio);
        this.indicadores = new ServicioIndicadores(consulta);
        this.cobertura = new ServicioCobertura(repositorio);
        this.autenticacion = new ServicioAutenticacion(new RepositorioUsuarios(new File(depurado, "usuario.csv")));
        this.gestion = new ServicioGestionDatos(repositorio, new BitacoraCambios(new File(depurado, "bitacora_cambios.csv")),
                autenticacion);
    }

    public static boolean esCarpetaValida(File carpeta) {
        return carpeta != null && new File(carpeta, "datos/depurado/registro.csv").isFile();
    }

    public File getCarpetaProyecto() {
        return carpetaProyecto;
    }

    public RepositorioDatos getRepositorio() {
        return repositorio;
    }

    public ConfiguracionAnalisis getConfiguracion() {
        return configuracion;
    }

    public ServicioConsulta getConsulta() {
        return consulta;
    }

    public ServicioIndicadores getIndicadores() {
        return indicadores;
    }

    public ServicioCobertura getCobertura() {
        return cobertura;
    }

    public ServicioAutenticacion getAutenticacion() {
        return autenticacion;
    }

    public ServicioGestionDatos getGestion() {
        return gestion;
    }
}
