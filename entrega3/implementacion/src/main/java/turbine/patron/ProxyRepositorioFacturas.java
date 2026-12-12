package turbine.patron;

import java.util.List;
import turbine.modelo.Factura;
import turbine.modelo.Usuario;
import turbine.gestor.AutenticadorValidador;
import turbine.repositorio.Filtro;
import turbine.repositorio.RepositorioFacturas;
import turbine.repositorio.RepositorioSobreescritura;
import turbine.util.CodigoRegla;
import turbine.util.ReglaDeNegocioException;

/**
 * Patron Proxy: mismo contrato que el repositorio real, pero comprueba antes que el usuario
 * puede ver la factura de ese cliente (USU-04). El usuario activo se guarda por hilo.
 */
public class ProxyRepositorioFacturas implements RepositorioSobreescritura<Factura> {
    private final RepositorioFacturas real;
    private final ThreadLocal<Usuario> actor = new ThreadLocal<>();

    public ProxyRepositorioFacturas(RepositorioFacturas real) {
        this.real = real;
    }

    public void establecerActor(Usuario usuario) {
        actor.set(usuario);
    }

    private boolean permitido(Factura f) {
        return AutenticadorValidador.comprobarPermisos(actor.get(), f.getClienteAsociado());
    }

    private void comprobar(Factura f) {
        if (!permitido(f)) {
            throw new ReglaDeNegocioException(CodigoRegla.SIN_PERMISO,
                    "El usuario no tiene acceso a las facturas de este cliente.");
        }
    }

    @Override
    public void agregar(Factura factura) {
        comprobar(factura);
        real.agregar(factura);
    }

    @Override
    public Factura buscarPuntual(int idEntidad) {
        Factura f = real.buscarPuntual(idEntidad);
        if (f != null) {
            comprobar(f);
        }
        return f;
    }

    @Override
    public List<Factura> buscarPorFiltrado(List<Filtro<Factura>> listaFiltros) {
        return real.buscarPorFiltrado(listaFiltros).stream().filter(this::permitido).toList();
    }

    @Override
    public void actualizar(int idEntidad, Factura factura) {
        comprobar(factura);
        real.actualizar(idEntidad, factura);
    }

    @Override
    public void eliminarPuntual(int idEntidad) {
        Factura f = real.buscarPuntual(idEntidad);
        if (f != null) {
            comprobar(f);
            real.eliminarPuntual(idEntidad);
        }
    }

    @Override
    public void eliminarFiltrado(List<Filtro<Factura>> filtros) {
        for (Factura f : buscarPorFiltrado(filtros)) {
            real.eliminarPuntual(f.getIdFactura());
        }
    }
}
