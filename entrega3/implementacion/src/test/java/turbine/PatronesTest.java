package turbine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import turbine.gestor.GestorMovimientos;
import turbine.gestor.GestorNotificaciones;
import turbine.gestor.PasarelaSimulada;
import turbine.modelo.AjustesSistema;
import turbine.modelo.CorreoElectronico;
import turbine.modelo.Factura;
import turbine.modelo.FacturaPuntual;
import turbine.modelo.GeneracionFactura;
import turbine.modelo.Movimiento;
import turbine.modelo.Notificacion;
import turbine.modelo.NotificacionInterna;
import turbine.modelo.TipoMovimiento;
import turbine.modelo.TipoNotificacion;
import turbine.modelo.WhatsApp;
import turbine.patron.ConstructorFacturaConcreto;
import turbine.patron.CreadorFactura;
import turbine.patron.CreadorFacturaPuntual;
import turbine.patron.DatosFactura;
import turbine.patron.DirectorFactura;
import turbine.repositorio.Filtro;
import turbine.repositorio.RepositorioMovimiento;
import turbine.repositorio.RepositorioNotificacion;

/** Cada patron de la capa de patrones se comprueba por separado. */
class PatronesTest {
    private Escenario e;

    @BeforeEach
    void preparar() {
        e = new Escenario();
    }

    private DatosFactura datos() {
        return new DatosFactura(e.cliente, e.ana, Escenario.HOY,
                AjustesSistema.obtenerInstancia().periodoDe(Escenario.HOY));
    }

    @Test
    void singleton_ajustesSistemaEsUnaUnicaInstancia() {
        assertSame(AjustesSistema.obtenerInstancia(), AjustesSistema.obtenerInstancia());
    }

    @Test
    void factoryMethod_elCreadorDevuelveLaSubclaseConcretaComoFactura() {
        CreadorFactura creador = new CreadorFacturaPuntual();
        Factura f = creador.crear(datos());
        assertTrue(f instanceof FacturaPuntual);
        assertSame(e.cliente, f.getClienteAsociado());
    }

    @Test
    void builder_elDirectorMontaElBorradorPasoAPaso() {
        DirectorFactura director = new DirectorFactura(new ConstructorFacturaConcreto());
        Factura f = director.construirBorradorPuntual(datos());
        assertEquals("EUR", f.getMoneda());
        assertSame(e.ana, f.getCreador());
        assertEquals(0.0, f.getTotal(), 0.0);
    }

    @Test
    void builder_cadaConstruccionDevuelveUnaFacturaDistinta() {
        Factura a = new DirectorFactura(new ConstructorFacturaConcreto()).construirBorradorPuntual(datos());
        Factura b = new DirectorFactura(new ConstructorFacturaConcreto()).construirBorradorPuntual(datos());
        assertTrue(a != b);
    }

    @Test
    void factoryMethod_gestorDeNotificacionesCreaLaSubclaseSegunElTipo() {
        GestorNotificaciones g = new GestorNotificaciones(new RepositorioNotificacion(), new PasarelaSimulada(),
                () -> Escenario.HOY);
        Notificacion correo = g.registrarNotificacion(TipoNotificacion.CORREO, "a", "t", null, null, e.ana, "x@y.z");
        Notificacion whatsapp = g.registrarNotificacion(TipoNotificacion.WHATSAPP, "a", "t", null, null, e.ana, "+34600");
        Notificacion interna = g.registrarNotificacion(TipoNotificacion.INTERNA, "a", "t", null, null, e.ana, null);
        assertTrue(correo instanceof CorreoElectronico);
        assertTrue(whatsapp instanceof WhatsApp);
        assertTrue(interna instanceof NotificacionInterna);
    }

    @Test
    void factoryMethod_gestorDeMovimientosCreaLaSubclaseSegunElTipo() {
        RepositorioMovimiento repo = new RepositorioMovimiento();
        GestorMovimientos g = new GestorMovimientos(repo, () -> Escenario.HOY);
        Factura f = new CreadorFacturaPuntual().crear(datos());
        g.registrarMovimiento(TipoMovimiento.GENERACIONFACTURA, e.ana, f);
        List<Movimiento> todos = g.recuperarMovimientos(List.of());
        assertEquals(1, todos.size());
        assertTrue(todos.get(0) instanceof GeneracionFactura);
    }

    @Test
    void specification_losFiltrosSeCombinanConUnY() {
        e.gestor.crearBorrador(e.cliente, e.ana);
        e.gestor.crearBorrador(e.cliente, e.ana);
        Filtro<Factura> soloBorradores = f -> f.esEditable();
        Filtro<Factura> importeCero = f -> f.getTotal() == 0.0;
        Filtro<Factura> importeAlto = f -> f.getTotal() > 1000;
        assertEquals(2, e.gestor.obtenerFacturas(List.of(soloBorradores, importeCero), e.ana).size());
        assertEquals(0, e.gestor.obtenerFacturas(List.of(soloBorradores, importeAlto), e.ana).size());
    }

    @Test
    void repository_losMovimientosSoloSeAgreganYSeBuscan() {
        // El tipo RepositorioMovimiento no implementa RepositorioSobreescritura: no tiene actualizar ni eliminar.
        assertTrue(!turbine.repositorio.RepositorioSobreescritura.class.isAssignableFrom(RepositorioMovimiento.class));
    }
}
