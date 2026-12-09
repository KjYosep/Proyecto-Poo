/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.servicio;

import alumbrado.datos.BitacoraCambios;
import alumbrado.datos.ImportadorSui;
import alumbrado.datos.RepositorioDatos;
import alumbrado.datos.ResultadoImportacion;
import alumbrado.datos.ValidadorDatos;
import alumbrado.excepcion.ArchivoDatosException;
import alumbrado.excepcion.AutenticacionException;
import alumbrado.excepcion.ValidacionException;
import alumbrado.modelo.CambioBitacora;
import alumbrado.modelo.Registro;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/** RF-08/09: importar y corregir. Solo el administrador; todo cambio queda en la bitacora. */
public class ServicioGestionDatos {

    private final RepositorioDatos repositorio;
    private final BitacoraCambios bitacora;
    private final ServicioAutenticacion autenticacion;
    private final ValidadorDatos validador = new ValidadorDatos();
    private final ImportadorSui importador;

    public ServicioGestionDatos(RepositorioDatos repositorio, BitacoraCambios bitacora, ServicioAutenticacion autenticacion) {
        this.repositorio = repositorio;
        this.bitacora = bitacora;
        this.autenticacion = autenticacion;
        this.importador = new ImportadorSui(repositorio);
    }

    private void exigirAdministrador() throws AutenticacionException {
        if (!autenticacion.puedeEditar()) {
            throw new AutenticacionException("Solo el administrador puede modificar los datos");
        }
    }

    /** Paso 1: analiza el archivo y devuelve el resultado SIN guardar nada. */
    public ResultadoImportacion previsualizar(File archivo, String fechaConsulta) throws AutenticacionException {
        exigirAdministrador();
        return importador.analizar(archivo, fechaConsulta);
    }

    /** Paso 2: confirma e incorpora los registros al repositorio y a los CSV. */
    public void confirmarImportacion(ResultadoImportacion res) throws AutenticacionException, ValidacionException,
            ArchivoDatosException {
        exigirAdministrador();
        if (!res.esValida()) {
            throw new ValidacionException(res.getErrores());
        }
        repositorio.agregarFuente(res.getFuente());
        repositorio.agregarRegistros(res.getRegistros());
        repositorio.guardar();
        bitacora.registrar(new CambioBitacora(ahora(), autenticacion.getSesion().getNombreUsuario(), "-",
                "-", "IMPORTACION " + res.getFuente().getIdFuente() + " (" + res.getRegistros().size() + " registros)",
                "Importación del archivo " + res.getArchivoOrigen().getName()));
    }

    public void corregirValor(int idRegistro, Double nuevoValor, String motivo) throws AutenticacionException,
            ValidacionException, ArchivoDatosException {
        exigirAdministrador();
        Registro r = repositorio.buscarRegistro(idRegistro);
        if (r == null) {
            throw new ValidacionException("No existe el registro " + idRegistro);
        }
        List<String> errores = validador.validarCorreccion(nuevoValor, motivo);
        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }
        String anterior = r.getValorTexto().isEmpty() ? "ND" : r.getValorTexto();
        r.corregir(nuevoValor);
        repositorio.guardar();
        bitacora.registrar(new CambioBitacora(ahora(), autenticacion.getSesion().getNombreUsuario(),
                String.valueOf(idRegistro), anterior, r.getValorTexto().isEmpty() ? "ND" : r.getValorTexto(), motivo.trim()));
    }

    public List<CambioBitacora> historial() throws ArchivoDatosException {
        return bitacora.listar();
    }

    private String ahora() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
    }
}
