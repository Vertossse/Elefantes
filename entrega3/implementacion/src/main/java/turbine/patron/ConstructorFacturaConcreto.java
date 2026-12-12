package turbine.patron;

import java.util.Date;
import turbine.modelo.AjustesSistema;
import turbine.modelo.Cliente;
import turbine.modelo.Concepto;
import turbine.modelo.Factura;
import turbine.modelo.FacturaPuntual;
import turbine.modelo.LineaFactura;
import turbine.modelo.PeriodoAdministrativo;
import turbine.modelo.Usuario;
import turbine.util.Fechas;

public class ConstructorFacturaConcreto implements ConstructorFactura {
    private final FacturaPuntual factura = new FacturaPuntual();

    @Override
    public void establecerCliente(Cliente cliente) {
        factura.setClienteAsociado(cliente);
    }

    @Override
    public void aplicarValoresPorDefecto(Date fechaCreacion, Usuario creador, PeriodoAdministrativo periodo) {
        AjustesSistema ajustes = AjustesSistema.obtenerInstancia();
        Cliente cliente = factura.getClienteAsociado();
        factura.setMoneda(cliente != null && cliente.getMoneda() != null
                ? cliente.getMoneda() : ajustes.getMonedaPorDefecto());
        factura.setFechaVencimiento(Fechas.sumarDias(fechaCreacion, ajustes.getPlazoVencimientoDias()));
        factura.setCreador(creador);
        factura.setPeriodo(periodo);
    }

    @Override
    public void agregarConcepto(Concepto concepto, double cantidad) {
        factura.agregarLinea(new LineaFactura(concepto, cantidad, concepto.getPrecioBase(), 0,
                concepto.getImpuestoPorDefecto()));
    }

    @Override
    public void calcularTotales() {
        factura.recalcularTotales();
    }

    @Override
    public Factura obtenerFactura() {
        return factura;
    }
}
