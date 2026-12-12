package turbine.modelo;

import turbine.util.Fechas;

/**
 * Linea de una factura. No figura en las clases finales (ahi la factura guarda una lista de Concepto);
 * hace falta para conservar cantidad, precio, descuento e impuesto de cada linea (ver el ER, tabla factura_concepto).
 */
public class LineaFactura {
    private final Concepto concepto;
    private final String descripcion;
    private final double cantidad;
    private final double precioUnitario;
    private final double porcentajeDescuento;
    private final double porcentajeImpuesto;

    public LineaFactura(Concepto concepto, double cantidad, double precioUnitario,
                        double porcentajeDescuento, double porcentajeImpuesto) {
        this.concepto = concepto;
        this.descripcion = concepto.getDescripcionPorDefecto();
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.porcentajeDescuento = porcentajeDescuento;
        this.porcentajeImpuesto = porcentajeImpuesto;
    }

    public double importeBase() {
        return Fechas.redondear(cantidad * precioUnitario * (1 - porcentajeDescuento / 100.0));
    }

    public double importeImpuesto() {
        return Fechas.redondear(importeBase() * porcentajeImpuesto / 100.0);
    }

    public double importeTotal() {
        return Fechas.redondear(importeBase() + importeImpuesto());
    }

    /** Precio distinto del precio base del catalogo: motivo de aprobacion (CU-13, flujo alternativo 3). */
    public boolean tienePrecioModificadoAMano() {
        return Double.compare(precioUnitario, concepto.getPrecioBase()) != 0;
    }

    public Concepto getConcepto() {
        return concepto;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public double getCantidad() {
        return cantidad;
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }

    public double getPorcentajeDescuento() {
        return porcentajeDescuento;
    }

    public double getPorcentajeImpuesto() {
        return porcentajeImpuesto;
    }
}
