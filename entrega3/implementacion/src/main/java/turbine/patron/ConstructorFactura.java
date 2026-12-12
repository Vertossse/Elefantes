package turbine.patron;

import java.util.Date;
import turbine.modelo.Cliente;
import turbine.modelo.Concepto;
import turbine.modelo.Factura;
import turbine.modelo.PeriodoAdministrativo;
import turbine.modelo.Usuario;

/** Patron Builder: interfaz del constructor que monta una factura paso a paso. */
public interface ConstructorFactura {
    void establecerCliente(Cliente cliente);

    void aplicarValoresPorDefecto(Date fechaCreacion, Usuario creador, PeriodoAdministrativo periodo);

    void agregarConcepto(Concepto concepto, double cantidad);

    void calcularTotales();

    Factura obtenerFactura();
}
