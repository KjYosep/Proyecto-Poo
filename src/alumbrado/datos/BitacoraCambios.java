/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.datos;

import alumbrado.excepcion.ArchivoDatosException;
import alumbrado.modelo.CambioBitacora;
import java.io.File;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;

public class BitacoraCambios {

    private final File archivo;

    public BitacoraCambios(File archivo) {
        this.archivo = archivo;
    }

    public void registrar(CambioBitacora cambio) throws ArchivoDatosException {
        List<String[]> una = new ArrayList<String[]>();
        una.add(cambio.aFila());
        CsvUtil.escribir(archivo, CambioBitacora.CABECERA, una, true);
    }

    public List<CambioBitacora> listar() throws ArchivoDatosException {
        List<CambioBitacora> lista = new ArrayList<CambioBitacora>();
        if (!archivo.exists()) {
            return lista;
        }
        List<String[]> filas = CsvUtil.leer(archivo, Charset.forName("UTF-8"));
        for (int i = 1; i < filas.size(); i++) {
            String[] f = filas.get(i);
            lista.add(new CambioBitacora(f[0], f[1], f[2], f[3], f[4], f[5]));
        }
        return lista;
    }
}
