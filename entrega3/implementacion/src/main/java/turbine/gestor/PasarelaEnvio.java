package turbine.gestor;

import turbine.modelo.Notificacion;

/** Salida hacia el exterior (correo, WhatsApp). En esta implementacion siempre es simulada. */
public interface PasarelaEnvio {
    boolean enviar(Notificacion notificacion);
}
