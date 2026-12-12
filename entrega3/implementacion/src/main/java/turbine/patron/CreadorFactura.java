package turbine.patron;

import turbine.modelo.Factura;

/** Patron Factory Method: el creador abstracto delega en un metodo de fabrica la clase concreta. */
public abstract class CreadorFactura {
    public final Factura crear(DatosFactura datos) {
        return instanciar(datos);
    }

    protected abstract Factura instanciar(DatosFactura datos);
}
