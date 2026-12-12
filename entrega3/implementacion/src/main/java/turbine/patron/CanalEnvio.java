package turbine.patron;

import turbine.modelo.Contacto;
import turbine.modelo.Factura;
import turbine.modelo.PDF;
import turbine.modelo.Usuario;

/** Patron Bridge: la implementacion (el canal) varia con independencia del tipo de envio. */
public interface CanalEnvio {
    ResultadoEnvio transmitir(Factura factura, Contacto contacto, PDF pdf, Usuario usuario);
}
