package turbine.modelo;

import java.util.Date;

public class CorreoElectronico extends Notificacion {
    private final String correoOrigen;
    private final String correoDestino;

    public CorreoElectronico(String asunto, String texto, Date fecha, Usuario responsable, String detalle,
                             String correoOrigen, String correoDestino) {
        super(asunto, texto, fecha, responsable, detalle);
        this.correoOrigen = correoOrigen;
        this.correoDestino = correoDestino;
    }

    public String getCorreoOrigen() {
        return correoOrigen;
    }

    public String getCorreoDestino() {
        return correoDestino;
    }

    @Override
    public TipoNotificacion getTipo() {
        return TipoNotificacion.CORREO;
    }
}
