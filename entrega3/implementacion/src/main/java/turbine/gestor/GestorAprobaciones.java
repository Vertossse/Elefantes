package turbine.gestor;

import java.util.List;
import turbine.modelo.Administrador;
import turbine.modelo.Cliente;
import turbine.modelo.EstadoSolicitud;
import turbine.modelo.Factura;
import turbine.modelo.SolicitudAprobacion;
import turbine.repositorio.Filtro;
import turbine.repositorio.RepositorioSolicitudes;
import turbine.util.CodigoRegla;
import turbine.util.ReglaDeNegocioException;

public class GestorAprobaciones {
    private final RepositorioSolicitudes repositorio;

    public GestorAprobaciones(RepositorioSolicitudes repositorio) {
        this.repositorio = repositorio;
    }

    /** Crea la solicitud pendiente; si la factura ya tiene una abierta o aprobada, la devuelve. */
    public synchronized SolicitudAprobacion solicitar(Cliente cliente, Factura factura, String texto) {
        for (SolicitudAprobacion s : delaFactura(factura)) {
            if (s.getEstado() != EstadoSolicitud.RECHAZADA) {
                return s;
            }
        }
        SolicitudAprobacion s = new SolicitudAprobacion(cliente, factura, texto);
        repositorio.agregar(s);
        return s;
    }

    public synchronized void aprobar(SolicitudAprobacion solicitud, Administrador aprobador) {
        if (!AutenticadorValidador.validarImporteEnUmbral(aprobador, solicitud.getFactura().getTotal())) {
            throw new ReglaDeNegocioException(CodigoRegla.APROBACION_PENDIENTE_DE_SUPERADMINISTRADOR,
                    "El importe supera el umbral del administrador: debe aprobarla el superadministrador.");
        }
        solicitud.setEstado(EstadoSolicitud.APROBADA);
    }

    public synchronized void rechazar(SolicitudAprobacion solicitud, Administrador aprobador) {
        solicitud.setEstado(EstadoSolicitud.RECHAZADA);
    }

    public synchronized boolean estaAprobada(Factura factura) {
        return delaFactura(factura).stream().anyMatch(s -> s.getEstado() == EstadoSolicitud.APROBADA);
    }

    public synchronized List<SolicitudAprobacion> listarPendiente() {
        Filtro<SolicitudAprobacion> pendiente = s -> s.getEstado() == EstadoSolicitud.PENDIENTE;
        return repositorio.buscarPorFiltrado(List.of(pendiente));
    }

    private List<SolicitudAprobacion> delaFactura(Factura factura) {
        Filtro<SolicitudAprobacion> mismaFactura = s -> s.getFactura() == factura;
        return repositorio.buscarPorFiltrado(List.of(mismaFactura));
    }
}
