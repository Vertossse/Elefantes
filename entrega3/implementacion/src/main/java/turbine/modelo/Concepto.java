package turbine.modelo;

public class Concepto {
    private final int idConcepto;
    private final String nombre;
    private final String descripcionPorDefecto;
    private final double precioBase;
    private final double impuestoPorDefecto;
    private boolean activo = true;

    public Concepto(int idConcepto, String nombre, String descripcionPorDefecto, double precioBase, double impuestoPorDefecto) {
        this.idConcepto = idConcepto;
        this.nombre = nombre;
        this.descripcionPorDefecto = descripcionPorDefecto;
        this.precioBase = precioBase;
        this.impuestoPorDefecto = impuestoPorDefecto;
    }

    public int getIdConcepto() {
        return idConcepto;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcionPorDefecto() {
        return descripcionPorDefecto;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public double getImpuestoPorDefecto() {
        return impuestoPorDefecto;
    }

    public boolean isActivo() {
        return activo;
    }
}
