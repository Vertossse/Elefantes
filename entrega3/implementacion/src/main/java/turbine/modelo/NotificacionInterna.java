package turbine.modelo;

import java.util.Date;

public class NotificacionInterna extends Notificacion {
    private final Usuario usuarioReceptor;
    private boolean leida;

    public NotificacionInterna(String asunto, String texto, Date fecha, Usuario responsable, String detalle,
                               Usuario usuarioReceptor) {
        super(asunto, texto, fecha, responsable, detalle);
        this.usuarioReceptor = usuarioReceptor;
    }

    public void marcarLeida() {
        leida = true;
    }

    public Usuario getUsuarioReceptor() {
        return usuarioReceptor;
    }

    public boolean isLeida() {
        return leida;
    }

    @Override
    public TipoNotificacion getTipo() {
        return TipoNotificacion.INTERNA;
    }
}
