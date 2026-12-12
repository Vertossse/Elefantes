package turbine.patron;

import turbine.gestor.GestorNotificaciones;
import turbine.modelo.Contacto;
import turbine.modelo.EstadoMensaje;
import turbine.modelo.Factura;
import turbine.modelo.Notificacion;
import turbine.modelo.PDF;
import turbine.modelo.TipoNotificacion;
import turbine.modelo.Usuario;

public class CanalCorreo implements CanalEnvio {
    private final GestorNotificaciones notificaciones;

    public CanalCorreo(GestorNotificaciones notificaciones) {
        this.notificaciones = notificaciones;
    }

    @Override
    public ResultadoEnvio transmitir(Factura factura, Contacto contacto, PDF pdf, Usuario usuario) {
        Notificacion n = notificaciones.registrarNotificacion(TipoNotificacion.CORREO,
                "Factura " + factura.getNumeroSerieCompleto(),
                "Adjuntamos la factura " + factura.getNumeroSerieCompleto() + " por " + factura.getTotal()
                        + " " + factura.getMoneda() + ".",
                null, pdf, usuario, contacto.getEmail());
        boolean ok = notificaciones.enviarNotificacion(n);
        return new ResultadoEnvio(n, ok ? EstadoMensaje.ENVIADO : EstadoMensaje.FALLIDOREBOTADO);
    }
}
