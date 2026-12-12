package turbine.repositorio;

import turbine.modelo.Movimiento;

/** Solo agregar y buscar: los movimientos no se modifican ni se borran (AUD-01). */
public class RepositorioMovimiento extends RepositorioEnMemoria<Movimiento> {
    @Override
    protected void asignarId(Movimiento movimiento, int id) {
        movimiento.setIdMovimiento(id);
    }
}
