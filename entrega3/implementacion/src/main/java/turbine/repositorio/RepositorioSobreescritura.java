package turbine.repositorio;

import java.util.List;

public interface RepositorioSobreescritura<T> extends Repositorio<T> {
    void actualizar(int idEntidad, T entidad);

    void eliminarPuntual(int idEntidad);

    void eliminarFiltrado(List<Filtro<T>> filtros);
}
