package turbine.gestor;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.function.Supplier;
import turbine.modelo.AjustesSistema;
import turbine.modelo.Canal;
import turbine.modelo.Cliente;
import turbine.modelo.Concepto;
import turbine.modelo.Contacto;
import turbine.modelo.EstadoMensaje;
import turbine.modelo.Factura;
import turbine.modelo.FacturaPuntual;
import turbine.modelo.LineaFactura;
import turbine.modelo.PDF;
import turbine.modelo.TipoMovimiento;
import turbine.modelo.Usuario;
import turbine.patron.CanalCorreo;
import turbine.patron.CanalWhatsApp;
import turbine.patron.CreadorFactura;
import turbine.patron.DatosFactura;
import turbine.patron.EnvioFactura;
import turbine.patron.EnvioOriginal;
import turbine.patron.ProxyRepositorioFacturas;
import turbine.patron.Reintento;
import turbine.patron.ResultadoEnvio;
import turbine.repositorio.Filtro;
import turbine.util.CodigoRegla;
import turbine.util.Fechas;
import turbine.util.ReglaDeNegocioException;

/**
 * Patron Facade: unica puerta para crear y emitir facturas. Coordina el creador, el repositorio
 * (a traves del proxy), las aprobaciones, las notificaciones y los movimientos.
 * Cada operacion recibe el usuario que la ejecuta (las clases finales dan la sesion por implicita).
 */
public class GestorFacturas {
    private final ProxyRepositorioFacturas repositorio;
    private final CreadorFactura creadorPuntual;
    private final GestorAprobaciones aprobaciones;
    private final GestorNotificaciones notificaciones;
    private final GestorMovimientos movimientos;
    private final Supplier<Date> reloj;

    public GestorFacturas(ProxyRepositorioFacturas repositorio, CreadorFactura creadorPuntual,
                          GestorAprobaciones aprobaciones, GestorNotificaciones notificaciones,
                          GestorMovimientos movimientos, Supplier<Date> reloj) {
        this.repositorio = repositorio;
        this.creadorPuntual = creadorPuntual;
        this.aprobaciones = aprobaciones;
        this.notificaciones = notificaciones;
        this.movimientos = movimientos;
        this.reloj = reloj;
    }

    // ------------------------------------------------------------ CU-12
    /** Crea un borrador de factura puntual con los valores por defecto (CU-12, pasos 1 y 2). */
    public Factura crearBorrador(Cliente cliente, Usuario usuario) {
        repositorio.establecerActor(usuario);
        Date ahora = reloj.get();
        DatosFactura datos = new DatosFactura(cliente, usuario, ahora, AjustesSistema.obtenerInstancia().periodoDe(ahora));
        Factura borrador = creadorPuntual.crear(datos);
        repositorio.agregar(borrador);
        return borrador;
    }

    public void anyadirConcepto(Factura factura, Concepto concepto, double cantidad, Usuario usuario) {
        anyadirConcepto(factura, concepto, cantidad, concepto.getPrecioBase(), 0, usuario);
    }

    /** Anade una linea ajustando precio y descuento (CU-12, paso 3). */
    public void anyadirConcepto(Factura factura, Concepto concepto, double cantidad, double precioUnitario,
                                double porcentajeDescuento, Usuario usuario) {
        autorizar(factura, usuario);
        factura.agregarLinea(new LineaFactura(concepto, cantidad, precioUnitario, porcentajeDescuento,
                concepto.getImpuestoPorDefecto()));
        repositorio.actualizar(factura.getIdFactura(), factura);
    }

    public void modificarVencimiento(Factura factura, Date vencimiento, Usuario usuario) {
        autorizar(factura, usuario);
        if (!factura.esEditable()) {
            throw new ReglaDeNegocioException(CodigoRegla.FACTURA_NO_EDITABLE, "La factura ya no es editable.");
        }
        factura.setFechaVencimiento(vencimiento);
        repositorio.actualizar(factura.getIdFactura(), factura);
    }

    public Factura obtenerFacturaPuntual(int idFactura, Usuario usuario) {
        repositorio.establecerActor(usuario);
        return repositorio.buscarPuntual(idFactura);
    }

    public List<Factura> obtenerFacturas(List<Filtro<Factura>> listaFiltros, Usuario usuario) {
        repositorio.establecerActor(usuario);
        return repositorio.buscarPorFiltrado(listaFiltros);
    }

    // ------------------------------------------------------------ CU-13
    /**
     * Comprueba lo que bloquea la emision (CU-13, flujos de excepcion): factura ya emitida, sin conceptos,
     * datos fiscales incompletos, sin contacto de facturacion y periodo cerrado.
     */
    public void validarEmision(Factura factura) {
        if (!factura.esEditable()) {
            throw new ReglaDeNegocioException(CodigoRegla.YA_EMITIDA, "La factura ya esta emitida.");
        }
        if (factura.getLineas().isEmpty()) {
            throw new ReglaDeNegocioException(CodigoRegla.SIN_CONCEPTOS, "La factura no tiene ningun concepto.");
        }
        Cliente cliente = factura.getClienteAsociado();
        if (!cliente.tieneDatosFiscalesCompletos() || !AutenticadorValidador.validarNIF(cliente.getNifCif())) {
            throw new ReglaDeNegocioException(CodigoRegla.DATOS_FISCALES_INCOMPLETOS,
                    "Faltan datos fiscales del cliente: no se puede emitir.");
        }
        if (!cliente.tieneContactoFacturacion()) {
            throw new ReglaDeNegocioException(CodigoRegla.SIN_CONTACTO_FACTURACION,
                    "El cliente no tiene un contacto de facturacion.");
        }
        if (!factura.getPeriodo().permiteEmitir(reloj.get())) {
            throw new ReglaDeNegocioException(CodigoRegla.PERIODO_CERRADO,
                    "El periodo administrativo esta cerrado.");
        }
    }

    /** Motivo por el que la emision necesita aprobacion, o null si no la necesita. */
    public String motivoDeAprobacion(Factura factura) {
        AjustesSistema ajustes = AjustesSistema.obtenerInstancia();
        if (factura.tieneImporteModificadoAMano()) {
            return "Importe modificado a mano respecto al catalogo.";
        }
        Date limite = Fechas.sumarDias(reloj.get(), ajustes.getPlazoMaximoSinAprobacionDias());
        if (factura.getFechaVencimiento() != null && factura.getFechaVencimiento().after(limite)) {
            return "Vencimiento fuera de lo habitual.";
        }
        if (factura instanceof FacturaPuntual && factura.getTotal() > ajustes.getUmbralImportePuntual()) {
            return "Factura puntual de importe muy alto.";
        }
        return null;
    }

    /**
     * Emite la factura: valida, pide aprobacion si hace falta, asigna el numero, genera el PDF, registra el
     * movimiento y la envia al contacto de facturacion. Es atomica por factura: una emision simultanea
     * recibe YA_EMITIDA y no duplica ni la factura ni el numero.
     */
    public ResultadoEmision emitir(Factura factura, Usuario usuario) {
        autorizar(factura, usuario);
        synchronized (factura) {
            validarEmision(factura);
            String motivo = motivoDeAprobacion(factura);
            if (motivo != null && !aprobaciones.estaAprobada(factura)) {
                aprobaciones.solicitar(factura.getClienteAsociado(), factura, motivo);
                return ResultadoEmision.PENDIENTE_APROBACION;
            }
            AjustesSistema ajustes = AjustesSistema.obtenerInstancia();
            String serie = ajustes.getSerieFacturacion();
            int numero = ajustes.siguienteNumero(serie);
            factura.asignarNumero(serie, numero, String.format("%s-%04d", serie, numero));
            factura.emitir(reloj.get());
            repositorio.actualizar(factura.getIdFactura(), factura);
            movimientos.registrarMovimiento(TipoMovimiento.GENERACIONFACTURA, usuario, factura);
            boolean enviada = enviar(factura, usuario, false);
            return enviada ? ResultadoEmision.EMITIDA : ResultadoEmision.EMITIDA_SIN_ENVIAR;
        }
    }

    /** Reintenta el envio de una factura ya emitida, con el mismo numero (CU-13, excepcion 3). */
    public boolean reenviar(Factura factura, Usuario usuario) {
        autorizar(factura, usuario);
        synchronized (factura) {
            if (factura.esEditable()) {
                throw new ReglaDeNegocioException(CodigoRegla.FACTURA_NO_EDITABLE,
                        "La factura todavia es un borrador: no se puede reenviar.");
            }
            return enviar(factura, usuario, true);
        }
    }

    public PDF generarPDF(Factura factura) {
        StringBuilder sb = new StringBuilder();
        Cliente c = factura.getClienteAsociado();
        sb.append("FACTURA ").append(factura.getNumeroSerieCompleto()).append('\n');
        sb.append("Fecha de emision: ").append(factura.getFechaEmision()).append('\n');
        sb.append("Vencimiento: ").append(factura.getFechaVencimiento()).append('\n');
        sb.append("Cliente: ").append(c.getRazonSocial()).append(" (").append(c.getNifCif()).append(")\n");
        sb.append("Domicilio fiscal: ").append(c.getDomicilioFiscal()).append('\n');
        for (LineaFactura l : factura.getLineas()) {
            sb.append(String.format("- %s x%.2f a %.2f (dto %.0f%%, IVA %.0f%%) = %.2f%n", l.getDescripcion(),
                    l.getCantidad(), l.getPrecioUnitario(), l.getPorcentajeDescuento(), l.getPorcentajeImpuesto(),
                    l.importeTotal()));
        }
        sb.append(String.format("Subtotal %.2f | Impuestos %.2f | TOTAL %.2f %s%n", factura.getSubtotal(),
                factura.getImpuestos(), factura.getTotal(), factura.getMoneda()));
        return new PDF(factura.getNumeroSerieCompleto() + ".pdf", sb.toString());
    }

    // ------------------------------------------------------------ interno
    private void autorizar(Factura factura, Usuario usuario) {
        repositorio.establecerActor(usuario);
        if (repositorio.buscarPuntual(factura.getIdFactura()) == null) {
            throw new ReglaDeNegocioException(CodigoRegla.SIN_PERMISO, "La factura no existe en el repositorio.");
        }
    }

    /** Envia por correo y, si el contacto lo consintio, tambien por WhatsApp (simulado). */
    private boolean enviar(Factura factura, Usuario usuario, boolean reintento) {
        Contacto contacto = factura.getClienteAsociado().contactoDeFacturacion().orElseThrow(() ->
                new ReglaDeNegocioException(CodigoRegla.SIN_CONTACTO_FACTURACION, "Sin contacto de facturacion."));
        PDF pdf = generarPDF(factura);
        EnvioFactura porCorreo = reintento
                ? new Reintento(new CanalCorreo(notificaciones), factura.getIntentosEnvio())
                : new EnvioOriginal(new CanalCorreo(notificaciones));
        ResultadoEnvio resultado = porCorreo.enviar(factura, contacto, pdf, usuario);
        registrarEnvio(porCorreo, resultado, factura, contacto, usuario);
        factura.registrarEnvio(resultado.correcto());

        if (!reintento && contacto.admiteCanal(Canal.WHATSAPP)) {
            EnvioFactura porWhatsApp = new EnvioOriginal(new CanalWhatsApp(notificaciones));
            registrarEnvio(porWhatsApp, porWhatsApp.enviar(factura, contacto, pdf, usuario), factura, contacto, usuario);
        }
        return resultado.correcto();
    }

    private void registrarEnvio(EnvioFactura envio, ResultadoEnvio resultado, Factura factura, Contacto contacto,
                                Usuario usuario) {
        EstadoMensaje estado = resultado.estado();
        movimientos.registrarMovimiento(TipoMovimiento.ENVIOCOMUNICACION, usuario,
                new GestorMovimientos.DatosEnvio(resultado.notificacion(), factura, contacto, estado,
                        envio.esReintento(), envio.numeroIntento()));
    }
}
