package turbine.gestor;

import java.util.Date;
import java.util.function.Supplier;
import turbine.modelo.Archivo;
import turbine.modelo.CorreoElectronico;
import turbine.modelo.Notificacion;
import turbine.modelo.NotificacionInterna;
import turbine.modelo.TipoNotificacion;
import turbine.modelo.Usuario;
import turbine.modelo.WhatsApp;
import turbine.repositorio.RepositorioNotificacion;

/** Patron Factory Method: crearNotificacion (privado) decide la subclase segun el tipo. */
public class GestorNotificaciones {
    public static final String CORREO_ORIGEN = "facturacion@turbine.example";
    public static final String TELEFONO_ORIGEN = "+34000000000";

    private final RepositorioNotificacion repositorio;
    private final PasarelaEnvio pasarela;
    private final Supplier<Date> reloj;

    public GestorNotificaciones(RepositorioNotificacion repositorio, PasarelaEnvio pasarela, Supplier<Date> reloj) {
        this.repositorio = repositorio;
        this.pasarela = pasarela;
        this.reloj = reloj;
    }

    /** Crea la notificacion segun el tipo y la guarda. Recibe ademas el responsable y el destino. */
    public Notificacion registrarNotificacion(TipoNotificacion tipo, String asunto, String texto, String detalle,
                                              Archivo archivo, Usuario responsable, String destino) {
        Notificacion n = crearNotificacion(tipo, asunto, texto, detalle, responsable, destino);
        n.setAdjunto(archivo);
        repositorio.agregar(n);
        return n;
    }

    private Notificacion crearNotificacion(TipoNotificacion tipo, String asunto, String texto, String detalle,
                                           Usuario responsable, String destino) {
        Date ahora = reloj.get();
        switch (tipo) {
            case CORREO:
                return new CorreoElectronico(asunto, texto, ahora, responsable, detalle, CORREO_ORIGEN, destino);
            case WHATSAPP:
                return new WhatsApp(asunto, texto, ahora, responsable, detalle, TELEFONO_ORIGEN, destino);
            case INTERNA:
                return new NotificacionInterna(asunto, texto, ahora, responsable, detalle, responsable);
            default:
                throw new IllegalArgumentException("Tipo de notificacion no soportado: " + tipo);
        }
    }

    /** Devuelve true si la pasarela acepto el envio. */
    public boolean enviarNotificacion(Notificacion notificacion) {
        return pasarela.enviar(notificacion);
    }
}
