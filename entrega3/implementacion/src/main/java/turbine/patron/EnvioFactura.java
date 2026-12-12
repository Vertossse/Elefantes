package turbine.patron;

import turbine.modelo.Contacto;
import turbine.modelo.Factura;
import turbine.modelo.PDF;
import turbine.modelo.Usuario;

/** Patron Bridge: abstraccion (tipo de envio) que delega la transmision en un {@link CanalEnvio}. */
public abstract class EnvioFactura {
    protected final CanalEnvio canal;

    protected EnvioFactura(CanalEnvio canal) {
        this.canal = canal;
    }

    public abstract int numeroIntento();

    public abstract boolean esReintento();

    public ResultadoEnvio enviar(Factura factura, Contacto contacto, PDF pdf, Usuario usuario) {
        return canal.transmitir(factura, contacto, pdf, usuario);
    }
}
