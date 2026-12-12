package turbine.modelo;

import java.util.Date;

public class EnvioComunicacion extends Movimiento {
    private final Notificacion notificacion;
    private final Factura factura;
    private final Contacto contacto;
    private final EstadoMensaje estado;
    private final boolean esReintento;
    private final int numeroIntento;

    public EnvioComunicacion(Date fecha, Usuario encargado, Notificacion notificacion, Factura factura,
                             Contacto contacto, EstadoMensaje estado, boolean esReintento, int numeroIntento) {
        super(fecha, encargado, "Envio de la factura " + factura.getNumeroSerieCompleto()
                + " a " + contacto.getNombreCompleto() + " (intento " + numeroIntento + ")");
        this.notificacion = notificacion;
        this.factura = factura;
        this.contacto = contacto;
        this.estado = estado;
        this.esReintento = esReintento;
        this.numeroIntento = numeroIntento;
    }

    public Notificacion getNotificacion() {
        return notificacion;
    }

    public Factura getFactura() {
        return factura;
    }

    public Contacto getContacto() {
        return contacto;
    }

    public EstadoMensaje getEstado() {
        return estado;
    }

    public boolean isEsReintento() {
        return esReintento;
    }

    public int getNumeroIntento() {
        return numeroIntento;
    }

    @Override
    public TipoMovimiento getTipo() {
        return TipoMovimiento.ENVIOCOMUNICACION;
    }
}
