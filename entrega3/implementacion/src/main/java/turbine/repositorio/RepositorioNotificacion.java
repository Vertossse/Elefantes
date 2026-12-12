package turbine.repositorio;

import turbine.modelo.Notificacion;

public class RepositorioNotificacion extends RepositorioEnMemoria<Notificacion> {
    @Override
    protected void asignarId(Notificacion notificacion, int id) {
        notificacion.setIdNotificacion(id);
    }
}
