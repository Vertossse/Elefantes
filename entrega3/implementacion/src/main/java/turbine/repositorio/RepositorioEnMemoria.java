package turbine.repositorio;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Almacenamiento en memoria: sustituye a la base de datos del ER en esta implementacion. */
public abstract class RepositorioEnMemoria<T> implements Repositorio<T> {
    protected final Map<Integer, T> datos = new LinkedHashMap<>();
    private int ultimoId;

    protected abstract void asignarId(T entidad, int id);

    @Override
    public synchronized void agregar(T entidad) {
        int id = ++ultimoId;
        asignarId(entidad, id);
        datos.put(id, entidad);
    }

    @Override
    public synchronized T buscarPuntual(int idEntidad) {
        return datos.get(idEntidad);
    }

    @Override
    public synchronized List<T> buscarPorFiltrado(List<Filtro<T>> listaFiltros) {
        List<T> resultado = new ArrayList<>();
        for (T e : datos.values()) {
            boolean cumple = true;
            for (Filtro<T> filtro : listaFiltros) {
                cumple &= filtro.aplicarFiltro(e);
            }
            if (cumple) {
                resultado.add(e);
            }
        }
        return resultado;
    }

    public synchronized int total() {
        return datos.size();
    }
}
