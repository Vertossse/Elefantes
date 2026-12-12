package turbine.repositorio;

/** Patron Specification: un criterio de busqueda que se aplica a una entidad. */
public interface Filtro<T> {
    boolean aplicarFiltro(T entidad);
}
