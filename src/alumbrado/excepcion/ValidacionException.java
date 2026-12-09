/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.excepcion;

import java.util.ArrayList;
import java.util.List;

public class ValidacionException extends Exception {
    private final List<String> errores;

    public ValidacionException(String mensaje) {
        super(mensaje);
        this.errores = new ArrayList<String>();
        this.errores.add(mensaje);
    }

    public ValidacionException(List<String> errores) {
        super(errores.isEmpty() ? "Datos invalidos" : errores.get(0));
        this.errores = new ArrayList<String>(errores);
    }

    public List<String> getErrores() {
        return errores;
    }
}
