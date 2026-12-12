package turbine.modelo;

import java.util.Date;

public class WhatsApp extends Notificacion {
    private final String telefonoOrigen;
    private final String telefonoDestino;

    public WhatsApp(String asunto, String texto, Date fecha, Usuario responsable, String detalle,
                    String telefonoOrigen, String telefonoDestino) {
        super(asunto, texto, fecha, responsable, detalle);
        this.telefonoOrigen = telefonoOrigen;
        this.telefonoDestino = telefonoDestino;
    }

    public String getTelefonoOrigen() {
        return telefonoOrigen;
    }

    public String getTelefonoDestino() {
        return telefonoDestino;
    }

    @Override
    public TipoNotificacion getTipo() {
        return TipoNotificacion.WHATSAPP;
    }
}
