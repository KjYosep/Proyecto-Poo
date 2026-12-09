/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.modelo;

public class Usuario {
    private final String nombreUsuario;
    private final String nombreCompleto;
    private final Rol rol;
    private final String sal;
    private final String hash;

    public Usuario(String nombreUsuario, String nombreCompleto, Rol rol, String sal, String hash) {
        this.nombreUsuario = nombreUsuario;
        this.nombreCompleto = nombreCompleto;
        this.rol = rol;
        this.sal = sal;
        this.hash = hash;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public Rol getRol() {
        return rol;
    }

    public String getSal() {
        return sal;
    }

    public String getHash() {
        return hash;
    }

    public boolean esAdministrador() {
        return rol == Rol.ADMINISTRADOR;
    }
}
