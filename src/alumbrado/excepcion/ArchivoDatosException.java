/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.excepcion;

public class ArchivoDatosException extends Exception {
    public ArchivoDatosException(String mensaje) {
        super(mensaje);
    }

    public ArchivoDatosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
