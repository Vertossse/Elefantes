package turbine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import turbine.gestor.ResultadoEmision;
import turbine.modelo.AjustesSistema;
import turbine.modelo.EnvioComunicacion;
import turbine.modelo.EstadoFactura;
import turbine.modelo.EstadoMensaje;
import turbine.modelo.EstadoSolicitud;
import turbine.modelo.Factura;
import turbine.modelo.FacturaPuntual;
import turbine.modelo.Movimiento;
import turbine.modelo.TipoMovimiento;
import turbine.modelo.TipoNotificacion;
import turbine.util.CodigoRegla;
import turbine.util.Fechas;
import turbine.util.ReglaDeNegocioException;

/** Casos de uso CU-12 (crear factura puntual) y CU-13 (emitir una factura). */
class EmisionFacturaTest {
    private Escenario e;

    @BeforeEach
    void preparar() {
        e = new Escenario();
    }

    private Factura borradorConUnConcepto() {
        Factura f = e.gestor.crearBorrador(e.cliente, e.ana);
        e.gestor.anyadirConcepto(f, e.consultoria, 2, e.ana);
        return f;
    }

    private static CodigoRegla codigoDe(Runnable accion) {
        return assertThrows(ReglaDeNegocioException.class, accion::run).getCodigo();
    }

    private long movimientosDe(TipoMovimiento tipo) {
        return e.repoMovimientos.buscarPorFiltrado(List.of()).stream().filter(m -> m.getTipo() == tipo).count();
    }

    // ------------------------------------------------------------ CU-12
    @Test
    void cu12_elBorradorNaceConLosValoresPorDefecto() {
        Factura f = e.gestor.crearBorrador(e.cliente, e.ana);
        assertTrue(f instanceof FacturaPuntual);
        assertEquals(EstadoFactura.BORRADOR, f.getEstado());
        assertEquals("EUR", f.getMoneda());
        assertEquals(Fechas.sumarDias(Escenario.HOY, 30), f.getFechaVencimiento());
        assertNull(f.getNumeroSerieCompleto(), "un borrador no tiene numero definitivo");
        assertTrue(f.getIdFactura() > 0);
    }

    @Test
    void cu12_laLineaRecalculaSubtotalImpuestosYTotal() {
        Factura f = e.gestor.crearBorrador(e.cliente, e.ana);
        e.gestor.anyadirConcepto(f, e.consultoria, 2, 100.0, 10.0, e.ana);
        assertEquals(180.0, f.getSubtotal(), 0.001);
        assertEquals(37.8, f.getImpuestos(), 0.001);
        assertEquals(217.8, f.getTotal(), 0.001);
    }

    @Test
    void cu12_unaFacturaEmitidaYaNoSeEdita() {
        Factura f = borradorConUnConcepto();
        e.gestor.emitir(f, e.ana);
        assertEquals(CodigoRegla.FACTURA_NO_EDITABLE,
                codigoDe(() -> e.gestor.anyadirConcepto(f, e.consultoria, 1, e.ana)));
    }

    // ------------------------------------------------------------ CU-13 flujo principal
    @Test
    void cu13_emitirAsignaNumeroFechaYGuardaElMovimiento() {
        Factura f = borradorConUnConcepto();
        ResultadoEmision r = e.gestor.emitir(f, e.ana);
        assertEquals(ResultadoEmision.EMITIDA, r);
        assertEquals(EstadoFactura.EMITIDA, f.getEstado());
        assertEquals("A-0001", f.getNumeroSerieCompleto());
        assertEquals(Escenario.HOY, f.getFechaEmision());
        assertEquals(1, movimientosDe(TipoMovimiento.GENERACIONFACTURA));
    }

    @Test
    void cu13_seEnviaPorCorreoAlContactoDeFacturacionConElPdfAdjunto() {
        Factura f = borradorConUnConcepto();
        e.gestor.emitir(f, e.ana);
        assertEquals(1, e.pasarela.enviadasDeTipo(TipoNotificacion.CORREO));
        assertEquals(0, e.pasarela.enviadasDeTipo(TipoNotificacion.WHATSAPP));
        assertTrue(f.isEnviada());
        var correo = (turbine.modelo.CorreoElectronico) e.pasarela.getEnviadas().get(0);
        assertEquals("marta@acerosdelsur.example", correo.getCorreoDestino());
        assertTrue(((turbine.modelo.PDF) correo.getAdjunto()).texto().contains("A-0001"));
    }

    @Test
    void cu13_losNumerosSonCorrelativosSinHuecos() {
        Factura f1 = borradorConUnConcepto();
        Factura f2 = borradorConUnConcepto();
        e.gestor.emitir(f1, e.ana);
        e.gestor.emitir(f2, e.ana);
        assertEquals("A-0001", f1.getNumeroSerieCompleto());
        assertEquals("A-0002", f2.getNumeroSerieCompleto());
    }

    @Test
    void cu13_conConsentimientoSeEnviaTambienPorWhatsApp() {
        e.consentirWhatsApp();
        Factura f = borradorConUnConcepto();
        e.gestor.emitir(f, e.ana);
        assertEquals(1, e.pasarela.enviadasDeTipo(TipoNotificacion.CORREO));
        assertEquals(1, e.pasarela.enviadasDeTipo(TipoNotificacion.WHATSAPP));
    }

    // ------------------------------------------------------------ CU-13 excepciones
    @Test
    void cu13_faltaUnDatoFiscalBloqueaLaEmision() {
        e.cliente.setDomicilioFiscal("");
        Factura f = borradorConUnConcepto();
        assertEquals(CodigoRegla.DATOS_FISCALES_INCOMPLETOS, codigoDe(() -> e.gestor.emitir(f, e.ana)));
        assertEquals(EstadoFactura.BORRADOR, f.getEstado());
        assertNull(f.getNumeroSerieCompleto());
    }

    @Test
    void cu13_unNifInvalidoTambienBloquea() {
        e.cliente.setNifCif("123");
        Factura f = borradorConUnConcepto();
        assertEquals(CodigoRegla.DATOS_FISCALES_INCOMPLETOS, codigoDe(() -> e.gestor.emitir(f, e.ana)));
    }

    @Test
    void cu13_sinContactoDeFacturacionNoSePuedeEmitir() {
        e.contactoFacturacion.desactivar();
        Factura f = borradorConUnConcepto();
        assertEquals(CodigoRegla.SIN_CONTACTO_FACTURACION, codigoDe(() -> e.gestor.emitir(f, e.ana)));
    }

    @Test
    void cu13_unaFacturaSinConceptosNoSePuedeEmitir() {
        Factura f = e.gestor.crearBorrador(e.cliente, e.ana);
        assertEquals(CodigoRegla.SIN_CONCEPTOS, codigoDe(() -> e.gestor.emitir(f, e.ana)));
    }

    @Test
    void cu13_conElPeriodoCerradoNoSePuedeEmitir() {
        Factura f = borradorConUnConcepto();
        AjustesSistema.obtenerInstancia().periodoDe(Escenario.HOY).cerrar(e.admin);
        assertEquals(CodigoRegla.PERIODO_CERRADO, codigoDe(() -> e.gestor.emitir(f, e.ana)));
        assertEquals(EstadoFactura.BORRADOR, f.getEstado());
    }

    @Test
    void cu13_unPeriodoReabiertoDeFormaExcepcionalPermiteEmitir() {
        Factura f = borradorConUnConcepto();
        var periodo = AjustesSistema.obtenerInstancia().periodoDe(Escenario.HOY);
        periodo.cerrar(e.admin);
        periodo.reabrir(e.superAdmin, "Correccion autorizada");
        assertEquals(ResultadoEmision.EMITIDA, e.gestor.emitir(f, e.ana));
    }

    // ------------------------------------------------------------ CU-13 aprobacion
    @Test
    void cu13_unaFacturaPuntualDeImporteMuyAltoQuedaPendienteDeAprobacion() {
        Factura f = e.gestor.crearBorrador(e.cliente, e.ana);
        e.gestor.anyadirConcepto(f, e.consultoria, 100, e.ana);
        assertEquals(ResultadoEmision.PENDIENTE_APROBACION, e.gestor.emitir(f, e.ana));
        assertEquals(EstadoFactura.BORRADOR, f.getEstado());
        assertNull(f.getNumeroSerieCompleto());
        assertEquals(1, e.aprobaciones.listarPendiente().size());
        assertEquals(0, e.pasarela.getEnviadas().size());
    }

    @Test
    void cu13_unAdministradorNoAprueba_porEncimaDeSuUmbral_peroElSuperadministradorSi() {
        Factura f = e.gestor.crearBorrador(e.cliente, e.ana);
        e.gestor.anyadirConcepto(f, e.consultoria, 100, e.ana);
        e.gestor.emitir(f, e.ana);
        var solicitud = e.aprobaciones.listarPendiente().get(0);

        assertEquals(CodigoRegla.APROBACION_PENDIENTE_DE_SUPERADMINISTRADOR,
                codigoDe(() -> e.aprobaciones.aprobar(solicitud, e.admin)));
        assertEquals(EstadoSolicitud.PENDIENTE, solicitud.getEstado());

        e.aprobaciones.aprobar(solicitud, e.superAdmin);
        assertEquals(ResultadoEmision.EMITIDA, e.gestor.emitir(f, e.ana));
        assertEquals("A-0001", f.getNumeroSerieCompleto());
    }

    @Test
    void cu13_unPrecioModificadoAMano_necesitaAprobacion() {
        Factura f = e.gestor.crearBorrador(e.cliente, e.ana);
        e.gestor.anyadirConcepto(f, e.consultoria, 1, 80.0, 0, e.ana);
        assertEquals(ResultadoEmision.PENDIENTE_APROBACION, e.gestor.emitir(f, e.ana));
    }

    @Test
    void cu13_unVencimientoFueraDeLoHabitual_necesitaAprobacion() {
        Factura f = borradorConUnConcepto();
        e.gestor.modificarVencimiento(f, Fechas.sumarDias(Escenario.HOY, 120), e.ana);
        assertEquals(ResultadoEmision.PENDIENTE_APROBACION, e.gestor.emitir(f, e.ana));
    }

    @Test
    void cu13_unaAprobacionRechazadaNoPermiteEmitir() {
        Factura f = e.gestor.crearBorrador(e.cliente, e.ana);
        e.gestor.anyadirConcepto(f, e.consultoria, 1, 80.0, 0, e.ana);
        e.gestor.emitir(f, e.ana);
        e.aprobaciones.rechazar(e.aprobaciones.listarPendiente().get(0), e.admin);
        assertEquals(ResultadoEmision.PENDIENTE_APROBACION, e.gestor.emitir(f, e.ana));
        assertEquals(EstadoFactura.BORRADOR, f.getEstado());
    }

    // ------------------------------------------------------------ CU-13 doble emision
    @Test
    void cu13_unaSegundaEmisionNoDuplicaLaFacturaNiElNumero() {
        Factura f = borradorConUnConcepto();
        e.gestor.emitir(f, e.ana);
        assertEquals(CodigoRegla.YA_EMITIDA, codigoDe(() -> e.gestor.emitir(f, e.ana)));
        assertEquals("A-0001", f.getNumeroSerieCompleto());
        assertEquals(1, movimientosDe(TipoMovimiento.GENERACIONFACTURA));
        assertEquals(2, AjustesSistema.obtenerInstancia().siguienteNumero("A"), "el contador solo avanzo una vez");
    }

    @Test
    void cu13_ochoEmisionesSimultaneasProducenUnaSolaFactura() throws Exception {
        Factura f = borradorConUnConcepto();
        ExecutorService pool = Executors.newFixedThreadPool(8);
        List<Future<ResultadoEmision>> resultados = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            Callable<ResultadoEmision> tarea = () -> e.gestor.emitir(f, e.ana);
            resultados.add(pool.submit(tarea));
        }
        int correctas = 0;
        int rechazadas = 0;
        for (Future<ResultadoEmision> r : resultados) {
            try {
                r.get();
                correctas++;
            } catch (java.util.concurrent.ExecutionException ex) {
                assertEquals(CodigoRegla.YA_EMITIDA, ((ReglaDeNegocioException) ex.getCause()).getCodigo());
                rechazadas++;
            }
        }
        pool.shutdown();
        assertEquals(1, correctas);
        assertEquals(7, rechazadas);
        assertEquals(1, movimientosDe(TipoMovimiento.GENERACIONFACTURA));
        assertEquals(2, AjustesSistema.obtenerInstancia().siguienteNumero("A"));
    }

    // ------------------------------------------------------------ CU-13 fallo de envio
    @Test
    void cu13_siElEnvioFallaLaFacturaQuedaEmitidaSinEnviar_yElReintentoNoCambiaElNumero() {
        e.pasarela.setFallar(true);
        Factura f = borradorConUnConcepto();
        assertEquals(ResultadoEmision.EMITIDA_SIN_ENVIAR, e.gestor.emitir(f, e.ana));
        assertEquals(EstadoFactura.EMITIDA, f.getEstado());
        assertEquals("A-0001", f.getNumeroSerieCompleto());
        assertFalse(f.isEnviada());

        e.pasarela.setFallar(false);
        assertTrue(e.gestor.reenviar(f, e.ana));
        assertTrue(f.isEnviada());
        assertEquals("A-0001", f.getNumeroSerieCompleto());
        assertEquals(2, f.getIntentosEnvio());

        List<EnvioComunicacion> envios = new ArrayList<>();
        for (Movimiento m : e.repoMovimientos.buscarPorFiltrado(List.of())) {
            if (m instanceof EnvioComunicacion ec) {
                envios.add(ec);
            }
        }
        assertEquals(2, envios.size());
        assertEquals(EstadoMensaje.FALLIDOREBOTADO, envios.get(0).getEstado());
        assertFalse(envios.get(0).isEsReintento());
        assertEquals(EstadoMensaje.ENVIADO, envios.get(1).getEstado());
        assertTrue(envios.get(1).isEsReintento());
        assertEquals(2, envios.get(1).getNumeroIntento());
    }

    @Test
    void cu13_noSePuedeReenviarUnBorrador() {
        Factura f = borradorConUnConcepto();
        assertEquals(CodigoRegla.FACTURA_NO_EDITABLE, codigoDe(() -> e.gestor.reenviar(f, e.ana)));
    }

    // ------------------------------------------------------------ USU-04 permisos
    @Test
    void usu04_unUsuarioOperativoSoloTrabajaConSusClientesAsignados() {
        assertEquals(CodigoRegla.SIN_PERMISO, codigoDe(() -> e.gestor.crearBorrador(e.cliente, e.luis)));
    }

    @Test
    void usu04_alProxyNoLeBastaConQueLaFacturaExista() {
        Factura f = borradorConUnConcepto();
        assertEquals(CodigoRegla.SIN_PERMISO, codigoDe(() -> e.gestor.emitir(f, e.luis)));
        assertEquals(CodigoRegla.SIN_PERMISO,
                codigoDe(() -> e.gestor.anyadirConcepto(f, e.consultoria, 1, e.luis)));
        assertEquals(EstadoFactura.BORRADOR, f.getEstado());
    }

    @Test
    void usu04_administradoresYSuperadministradoresVenTodosLosClientes() {
        Factura f = e.gestor.crearBorrador(e.cliente, e.admin);
        e.gestor.anyadirConcepto(f, e.consultoria, 1, e.superAdmin);
        assertEquals(ResultadoEmision.EMITIDA, e.gestor.emitir(f, e.superAdmin));
    }

    @Test
    void usu04_laBusquedaSoloDevuelveLasFacturasPermitidas() {
        Factura f = borradorConUnConcepto();
        assertEquals(1, e.gestor.obtenerFacturas(List.of(), e.ana).size());
        assertEquals(0, e.gestor.obtenerFacturas(List.of(), e.luis).size());
        assertEquals(1, e.gestor.obtenerFacturas(List.of(), e.admin).size());
        assertEquals(f, e.gestor.obtenerFacturaPuntual(f.getIdFactura(), e.ana));
        assertEquals(CodigoRegla.SIN_PERMISO,
                codigoDe(() -> e.gestor.obtenerFacturaPuntual(f.getIdFactura(), e.luis)));
    }
}
