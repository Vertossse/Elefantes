package turbine.gestor;

import java.util.Date;
import java.util.List;
import java.util.function.Supplier;
import turbine.modelo.EnvioComunicacion;
import turbine.modelo.EstadoMensaje;
import turbine.modelo.Contacto;
import turbine.modelo.Factura;
import turbine.modelo.GeneracionFactura;
import turbine.modelo.Movimiento;
import turbine.modelo.Notificacion;
import turbine.modelo.TipoMovimiento;
import turbine.modelo.Usuario;
import turbine.repositorio.Filtro;
import turbine.repositorio.RepositorioMovimiento;

/** Patron Factory Method: crearMovimiento (privado) decide la subclase; registrarMovimiento la guarda. */
public class GestorMovimientos {
    /** Datos de un envio; las clases finales no los reciben en registrarMovimiento. */
    public record DatosEnvio(Notificacion notificacion, Factura factura, Contacto contacto,
                             EstadoMensaje estado, boolean esReintento, int numeroIntento) {
    }

    private final RepositorioMovimiento repositorio;
    private final Supplier<Date> reloj;

    public GestorMovimientos(RepositorioMovimiento repositorio, Supplier<Date> reloj) {
        this.repositorio = repositorio;
        this.reloj = reloj;
    }

    public void registrarMovimiento(TipoMovimiento tipo, Usuario usuario, Object datos) {
        repositorio.agregar(crearMovimiento(tipo, usuario, datos));
    }

    private Movimiento crearMovimiento(TipoMovimiento tipo, Usuario usuario, Object datos) {
        switch (tipo) {
            case GENERACIONFACTURA:
                return new GeneracionFactura(reloj.get(), usuario, (Factura) datos);
            case ENVIOCOMUNICACION:
                DatosEnvio d = (DatosEnvio) datos;
                return new EnvioComunicacion(reloj.get(), usuario, d.notificacion(), d.factura(), d.contacto(),
                        d.estado(), d.esReintento(), d.numeroIntento());
            default:
                throw new IllegalArgumentException("Tipo de movimiento no soportado: " + tipo);
        }
    }

    public List<Movimiento> recuperarMovimientos(List<Filtro<Movimiento>> listaFiltros) {
        return repositorio.buscarPorFiltrado(listaFiltros);
    }
}
