package turbine.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import turbine.util.CodigoRegla;
import turbine.util.Fechas;
import turbine.util.ReglaDeNegocioException;

/** Clase abstracta Factura del diagrama de clases final. */
public abstract class Factura {
    private int idFactura;
    private String numeroSerieCompleto;
    private String serie;
    private int numeroSecuencia;
    private EstadoFactura estado = EstadoFactura.BORRADOR;
    private Date fechaEmision;
    private Date fechaVencimiento;
    private String moneda;
    private double subtotal;
    private double impuestos;
    private double total;
    private boolean esMigradaHistorica;
    private boolean recibirNotificaciones = true;
    private Usuario creador;
    private final List<LineaFactura> lineas = new ArrayList<>();
    private PeriodoAdministrativo periodo;
    private Cliente clienteAsociado;
    // Atributos de implementacion (no estan en las clases finales): estado del envio.
    private boolean enviada;
    private int intentosEnvio;

    public double recalcularTotales() {
        double base = 0;
        double imp = 0;
        for (LineaFactura l : lineas) {
            base += l.importeBase();
            imp += l.importeImpuesto();
        }
        subtotal = Fechas.redondear(base);
        impuestos = Fechas.redondear(imp);
        total = Fechas.redondear(subtotal + impuestos);
        return total;
    }

    public boolean esEditable() {
        return estado == EstadoFactura.BORRADOR;
    }

    public void agregarLinea(LineaFactura linea) {
        if (!esEditable()) {
            throw new ReglaDeNegocioException(CodigoRegla.FACTURA_NO_EDITABLE,
                    "Una factura emitida no se puede editar: solo se corrige con una rectificativa.");
        }
        lineas.add(linea);
        recalcularTotales();
    }

    public void asignarNumero(String serie, int numeroSecuencia, String numeroSerieCompleto) {
        this.serie = serie;
        this.numeroSecuencia = numeroSecuencia;
        this.numeroSerieCompleto = numeroSerieCompleto;
    }

    public void emitir(Date fechaEmision) {
        if (!esEditable()) {
            throw new ReglaDeNegocioException(CodigoRegla.YA_EMITIDA, "La factura ya esta emitida.");
        }
        this.fechaEmision = fechaEmision;
        this.estado = EstadoFactura.EMITIDA;
    }

    public void desactivarNotificaciones() {
        recibirNotificaciones = false;
    }

    public void reactivarNotificaciones() {
        recibirNotificaciones = true;
    }

    public boolean tieneImporteModificadoAMano() {
        return lineas.stream().anyMatch(LineaFactura::tienePrecioModificadoAMano);
    }

    public void registrarEnvio(boolean correcto) {
        intentosEnvio++;
        if (correcto) {
            enviada = true;
        }
    }

    public int getIdFactura() {
        return idFactura;
    }

    public void setIdFactura(int idFactura) {
        this.idFactura = idFactura;
    }

    public String getNumeroSerieCompleto() {
        return numeroSerieCompleto;
    }

    public String getSerie() {
        return serie;
    }

    public int getNumeroSecuencia() {
        return numeroSecuencia;
    }

    public EstadoFactura getEstado() {
        return estado;
    }

    public Date getFechaEmision() {
        return fechaEmision;
    }

    public Date getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(Date fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }

    public String getMoneda() {
        return moneda;
    }

    public void setMoneda(String moneda) {
        this.moneda = moneda;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getImpuestos() {
        return impuestos;
    }

    public double getTotal() {
        return total;
    }

    public boolean isEsMigradaHistorica() {
        return esMigradaHistorica;
    }

    public boolean isRecibirNotificaciones() {
        return recibirNotificaciones;
    }

    public Usuario getCreador() {
        return creador;
    }

    public void setCreador(Usuario creador) {
        this.creador = creador;
    }

    public List<LineaFactura> getLineas() {
        return Collections.unmodifiableList(lineas);
    }

    public PeriodoAdministrativo getPeriodo() {
        return periodo;
    }

    public void setPeriodo(PeriodoAdministrativo periodo) {
        this.periodo = periodo;
    }

    public Cliente getClienteAsociado() {
        return clienteAsociado;
    }

    public void setClienteAsociado(Cliente clienteAsociado) {
        this.clienteAsociado = clienteAsociado;
    }

    public boolean isEnviada() {
        return enviada;
    }

    public int getIntentosEnvio() {
        return intentosEnvio;
    }
}
