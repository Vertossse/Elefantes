package turbine.modelo;

import java.util.Date;

public abstract class Movimiento {
    private int idMovimiento;
    private final Date fecha;
    private final Usuario encargado;
    private String detalle;

    protected Movimiento(Date fecha, Usuario encargado, String detalle) {
        this.fecha = fecha;
        this.encargado = encargado;
        this.detalle = detalle;
    }

    public int getIdMovimiento() {
        return idMovimiento;
    }

    public void setIdMovimiento(int idMovimiento) {
        this.idMovimiento = idMovimiento;
    }

    public Date getFecha() {
        return fecha;
    }

    public Usuario getEncargado() {
        return encargado;
    }

    public String getDetalle() {
        return detalle;
    }

    public abstract TipoMovimiento getTipo();
}
