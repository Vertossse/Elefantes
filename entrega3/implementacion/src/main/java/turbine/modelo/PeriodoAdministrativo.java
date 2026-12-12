package turbine.modelo;

import java.util.Calendar;
import java.util.Date;

public class PeriodoAdministrativo {
    private final int anyo;
    private final int trimestre;
    private EstadoPeriodo estado = EstadoPeriodo.ABIERTO;

    public PeriodoAdministrativo(int anyo, int trimestre) {
        this.anyo = anyo;
        this.trimestre = trimestre;
    }

    public boolean contieneFecha(Date fecha) {
        Calendar c = Calendar.getInstance();
        c.setTime(fecha);
        return c.get(Calendar.YEAR) == anyo && (c.get(Calendar.MONTH) / 3 + 1) == trimestre;
    }

    public boolean permiteEmitir(Date fecha) {
        return contieneFecha(fecha) && estado != EstadoPeriodo.CERRADO;
    }

    public void cerrar(Usuario usuario) {
        estado = EstadoPeriodo.CERRADO;
    }

    public void reabrir(Usuario usuario, String motivo) {
        estado = EstadoPeriodo.REABIERTOEXCEPCIONAL;
    }

    public int getAnyo() {
        return anyo;
    }

    public int getTrimestre() {
        return trimestre;
    }

    public EstadoPeriodo getEstado() {
        return estado;
    }
}
