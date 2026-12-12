package turbine.patron;

import java.util.Date;
import turbine.modelo.Cliente;
import turbine.modelo.PeriodoAdministrativo;
import turbine.modelo.Usuario;

/** Datos con los que un creador monta una factura nueva. */
public record DatosFactura(Cliente cliente, Usuario creador, Date fechaCreacion, PeriodoAdministrativo periodo) {
}
