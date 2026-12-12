package turbine.patron;

import turbine.modelo.Factura;

public class CreadorFacturaPuntual extends CreadorFactura {
    @Override
    protected Factura instanciar(DatosFactura datos) {
        DirectorFactura director = new DirectorFactura(new ConstructorFacturaConcreto());
        return director.construirBorradorPuntual(datos);
    }
}
