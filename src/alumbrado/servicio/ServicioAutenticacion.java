/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.servicio;

import alumbrado.datos.RepositorioUsuarios;
import alumbrado.excepcion.AutenticacionException;
import alumbrado.modelo.Usuario;

public class ServicioAutenticacion {

    private final RepositorioUsuarios repositorio;
    private Usuario sesion;

    public ServicioAutenticacion(RepositorioUsuarios repositorio) {
        this.repositorio = repositorio;
    }

    public Usuario iniciarSesion(String nombreUsuario, String clave) throws AutenticacionException {
        if (nombreUsuario == null || nombreUsuario.trim().isEmpty() || clave == null || clave.isEmpty()) {
            throw new AutenticacionException("Escriba usuario y contraseña");
        }
        Usuario u = repositorio.buscar(nombreUsuario.trim());
        if (u == null || !u.getHash().equals(RepositorioUsuarios.calcularHash(u.getSal(), clave))) {
            throw new AutenticacionException("Usuario o contraseña incorrectos");
        }
        this.sesion = u;
        return u;
    }

    public void cerrarSesion() {
        this.sesion = null;
    }

    public Usuario getSesion() {
        return sesion;
    }

    public boolean haySesion() {
        return sesion != null;
    }

    public boolean puedeEditar() {
        return sesion != null && sesion.esAdministrador();
    }
}
