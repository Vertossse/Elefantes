package turbine.modelo;

import java.util.Date;

public abstract class Notificacion {
    private int idNotificacion;
    private final String asunto;
    private final String texto;
    private final Date fecha;
    private final Usuario usuarioResponsable;
    private final String detalle;
    private Archivo adjunto;

    protected Notificacion(String asunto, String texto, Date fecha, Usuario usuarioResponsable, String detalle) {
        this.asunto = asunto;
        this.texto = texto;
        this.fecha = fecha;
        this.usuarioResponsable = usuarioResponsable;
        this.detalle = detalle;
    }

    public int getIdNotificacion() {
        return idNotificacion;
    }

    public void setIdNotificacion(int idNotificacion) {
        this.idNotificacion = idNotificacion;
    }

    public String getAsunto() {
        return asunto;
    }

    public String getTexto() {
        return texto;
    }

    public Date getFecha() {
        return fecha;
    }

    public Usuario getUsuarioResponsable() {
        return usuarioResponsable;
    }

    public String getDetalle() {
        return detalle;
    }

    public Archivo getAdjunto() {
        return adjunto;
    }

    public void setAdjunto(Archivo adjunto) {
        this.adjunto = adjunto;
    }

    public abstract TipoNotificacion getTipo();
}
