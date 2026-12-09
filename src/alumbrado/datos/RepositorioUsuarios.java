/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.datos;

import alumbrado.excepcion.ArchivoDatosException;
import alumbrado.modelo.Rol;
import alumbrado.modelo.Usuario;
import java.io.File;
import java.io.UnsupportedEncodingException;
import java.nio.charset.Charset;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

public class RepositorioUsuarios {

    private static final String[] CABECERA = {"usuario", "nombre_completo", "rol", "sal", "hash"};
    private static final String CLAVE_INICIAL = "admin123";

    private final File archivo;
    private final List<Usuario> usuarios = new ArrayList<Usuario>();

    public RepositorioUsuarios(File archivo) throws ArchivoDatosException {
        this.archivo = archivo;
        if (!archivo.exists()) {
            crearPorDefecto();
        }
        cargar();
    }

    private void crearPorDefecto() throws ArchivoDatosException {
        List<String[]> filas = new ArrayList<String[]>();
        String sal = "s4l-alumbrado-2026";
        filas.add(new String[] {"admin", "Administrador del sistema", Rol.ADMINISTRADOR.name(), sal,
            calcularHash(sal, CLAVE_INICIAL)});
        CsvUtil.escribir(archivo, CABECERA, filas, false);
    }

    private void cargar() throws ArchivoDatosException {
        List<String[]> filas = CsvUtil.leer(archivo, Charset.forName("UTF-8"));
        usuarios.clear();
        for (int i = 1; i < filas.size(); i++) {
            String[] f = filas.get(i);
            usuarios.add(new Usuario(f[0], f[1], Rol.valueOf(f[2]), f[3], f[4]));
        }
    }

    public Usuario buscar(String nombreUsuario) {
        for (Usuario u : usuarios) {
            if (u.getNombreUsuario().equalsIgnoreCase(nombreUsuario)) {
                return u;
            }
        }
        return null;
    }

    public static String calcularHash(String sal, String clave) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest((sal + clave).getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException("UTF-8 no disponible", e);
        }
    }
}
