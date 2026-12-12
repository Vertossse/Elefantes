package turbine.patron;

import turbine.gestor.GestorNotificaciones;
import turbine.modelo.Contacto;
import turbine.modelo.EstadoMensaje;
import turbine.modelo.Factura;
import turbine.modelo.Notificacion;
import turbine.modelo.PDF;
import turbine.modelo.TipoNotificacion;
import turbine.modelo.Usuario;

/** El envio por WhatsApp es simulado (CU-13, flujo alternativo 4). */
public class CanalWhatsApp implements CanalEnvio {
    private final GestorNotificaciones notificaciones;

    public CanalWhatsApp(GestorNotificaciones notificaciones) {
        this.notificaciones = notificaciones;
    }

    @Override
    public ResultadoEnvio transmitir(Factura factura, Contacto contacto, PDF pdf, Usuario usuario) {
        Notificacion n = notificaciones.registrarNotificacion(TipoNotificacion.WHATSAPP,
                "Factura " + factura.getNumeroSerieCompleto(),
                "Su factura " + factura.getNumeroSerieCompleto() + " esta disponible.",
                null, pdf, usuario, contacto.getTelefono());
        boolean ok = notificaciones.enviarNotificacion(n);
        return new ResultadoEnvio(n, ok ? EstadoMensaje.ENVIADO : EstadoMensaje.FALLIDOREBOTADO);
    }
}
