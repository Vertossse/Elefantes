package turbine.modelo;

public class SolicitudAprobacion {
    private int idSolicitud;
    private final Cliente cliente;
    private final Factura factura;
    private final String texto;
    private EstadoSolicitud estado = EstadoSolicitud.PENDIENTE;

    public SolicitudAprobacion(Cliente cliente, Factura factura, String texto) {
        this.cliente = cliente;
        this.factura = factura;
        this.texto = texto;
    }

    public int getIdSolicitud() {
        return idSolicitud;
    }

    public void setIdSolicitud(int idSolicitud) {
        this.idSolicitud = idSolicitud;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Factura getFactura() {
        return factura;
    }

    public String getTexto() {
        return texto;
    }

    public EstadoSolicitud getEstado() {
        return estado;
    }

    public void setEstado(EstadoSolicitud estado) {
        this.estado = estado;
    }
}
