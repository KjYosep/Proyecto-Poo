/*
 * Proyecto final POO - Sistema de informacion del alumbrado publico, Bolivar 2015-2025
 * Autores: Karol Josep Garcia Martinez - 6902510012 | Jose Monterrosa - 6902510006
 */
package alumbrado.modelo;

public class CambioBitacora {
    public static final String[] CABECERA = {"fecha_hora", "usuario", "id_registro", "valor_anterior", "valor_nuevo", "motivo"};

    private final String fechaHora;
    private final String usuario;
    private final String idRegistro;
    private final String valorAnterior;
    private final String valorNuevo;
    private final String motivo;

    public CambioBitacora(String fechaHora, String usuario, String idRegistro, String valorAnterior,
            String valorNuevo, String motivo) {
        this.fechaHora = fechaHora;
        this.usuario = usuario;
        this.idRegistro = idRegistro;
        this.valorAnterior = valorAnterior;
        this.valorNuevo = valorNuevo;
        this.motivo = motivo;
    }

    public String getFechaHora() {
        return fechaHora;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getIdRegistro() {
        return idRegistro;
    }

    public String getValorAnterior() {
        return valorAnterior;
    }

    public String getValorNuevo() {
        return valorNuevo;
    }

    public String getMotivo() {
        return motivo;
    }

    public String[] aFila() {
        return new String[] {fechaHora, usuario, idRegistro, valorAnterior, valorNuevo, motivo};
    }
}
