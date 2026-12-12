package turbine.patron;

import turbine.modelo.Factura;

/** Patron Builder: conoce la receta de cada tipo de factura. */
public class DirectorFactura {
    private final ConstructorFactura constructor;

    public DirectorFactura(ConstructorFactura constructor) {
        this.constructor = constructor;
    }

    public Factura construirBorradorPuntual(DatosFactura datos) {
        constructor.establecerCliente(datos.cliente());
        constructor.aplicarValoresPorDefecto(datos.fechaCreacion(), datos.creador(), datos.periodo());
        constructor.calcularTotales();
        return constructor.obtenerFactura();
    }
}
