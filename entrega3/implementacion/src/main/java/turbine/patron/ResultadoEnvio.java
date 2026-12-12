package turbine.patron;

import turbine.modelo.EstadoMensaje;
import turbine.modelo.Notificacion;

public record ResultadoEnvio(Notificacion notificacion, EstadoMensaje estado) {
    public boolean correcto() {
        return estado == EstadoMensaje.ENVIADO;
    }
}
