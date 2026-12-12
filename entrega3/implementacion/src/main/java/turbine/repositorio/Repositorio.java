package turbine.repositorio;

import java.util.List;

/** Patron Repository: aisla el almacenamiento de la logica de los gestores. */
public interface Repositorio<T> {
    void agregar(T entidad);

    T buscarPuntual(int idEntidad);

    List<T> buscarPorFiltrado(List<Filtro<T>> listaFiltros);
}
