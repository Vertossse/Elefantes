package turbine.repositorio;

import java.util.List;
import turbine.modelo.Factura;

public class RepositorioFacturas extends RepositorioEnMemoria<Factura> implements RepositorioSobreescritura<Factura> {
    @Override
    protected void asignarId(Factura factura, int id) {
        factura.setIdFactura(id);
    }

    @Override
    public synchronized void actualizar(int idEntidad, Factura factura) {
        datos.put(idEntidad, factura);
    }

    @Override
    public synchronized void eliminarPuntual(int idEntidad) {
        datos.remove(idEntidad);
    }

    @Override
    public synchronized void eliminarFiltrado(List<Filtro<Factura>> filtros) {
        for (Factura f : buscarPorFiltrado(filtros)) {
            datos.remove(f.getIdFactura());
        }
    }
}
