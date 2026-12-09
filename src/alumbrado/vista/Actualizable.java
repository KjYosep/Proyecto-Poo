/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.vista;

/** Las pantallas que muestran datos se redibujan cuando cambian los filtros o los datos (patron observador). */
public interface Actualizable {

    void actualizar();
}
