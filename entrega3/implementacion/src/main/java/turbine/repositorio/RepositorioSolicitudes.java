package turbine.repositorio;

import turbine.modelo.SolicitudAprobacion;

public class RepositorioSolicitudes extends RepositorioEnMemoria<SolicitudAprobacion> {
    @Override
    protected void asignarId(SolicitudAprobacion solicitud, int id) {
        solicitud.setIdSolicitud(id);
    }
}
