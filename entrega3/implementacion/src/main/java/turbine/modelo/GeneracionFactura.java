package turbine.modelo;

import java.util.Date;

public class GeneracionFactura extends Movimiento {
    private final Factura facturaGenerada;

    public GeneracionFactura(Date fecha, Usuario encargado, Factura facturaGenerada) {
        super(fecha, encargado, "Emision de la factura " + facturaGenerada.getNumeroSerieCompleto());
        this.facturaGenerada = facturaGenerada;
    }

    public Factura getFacturaGenerada() {
        return facturaGenerada;
    }

    @Override
    public TipoMovimiento getTipo() {
        return TipoMovimiento.GENERACIONFACTURA;
    }
}
