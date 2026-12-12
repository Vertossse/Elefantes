package turbine;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import turbine.gestor.GestorAprobaciones;
import turbine.gestor.GestorFacturas;
import turbine.gestor.GestorMovimientos;
import turbine.gestor.GestorNotificaciones;
import turbine.gestor.PasarelaSimulada;
import turbine.modelo.Administrador;
import turbine.modelo.AjustesSistema;
import turbine.modelo.Canal;
import turbine.modelo.Cliente;
import turbine.modelo.Concepto;
import turbine.modelo.Contacto;
import turbine.modelo.RolContacto;
import turbine.modelo.SuperAdministrador;
import turbine.modelo.UsuarioOperativo;
import turbine.patron.CreadorFacturaPuntual;
import turbine.patron.ProxyRepositorioFacturas;
import turbine.repositorio.RepositorioFacturas;
import turbine.repositorio.RepositorioMovimiento;
import turbine.repositorio.RepositorioNotificacion;
import turbine.repositorio.RepositorioSolicitudes;

/** Monta el sistema completo con repositorios en memoria y una pasarela simulada. */
class Escenario {
    static final Date HOY = fecha(2026, 12, 1);

    final PasarelaSimulada pasarela = new PasarelaSimulada();
    final RepositorioFacturas repoFacturas = new RepositorioFacturas();
    final ProxyRepositorioFacturas proxy = new ProxyRepositorioFacturas(repoFacturas);
    final RepositorioMovimiento repoMovimientos = new RepositorioMovimiento();
    final RepositorioNotificacion repoNotificaciones = new RepositorioNotificacion();
    final RepositorioSolicitudes repoSolicitudes = new RepositorioSolicitudes();
    final GestorAprobaciones aprobaciones = new GestorAprobaciones(repoSolicitudes);
    final GestorFacturas gestor;

    final UsuarioOperativo ana = new UsuarioOperativo(1, "ana@turbine.example");
    final UsuarioOperativo luis = new UsuarioOperativo(2, "luis@turbine.example");
    final Administrador admin = new Administrador(3, "admin@turbine.example");
    final SuperAdministrador superAdmin = new SuperAdministrador(4, "super@turbine.example");

    final Cliente cliente = new Cliente(1, "B12345678", "Aceros del Sur S.L.", "Calle Mayor 1, Malaga", "ES");
    final Contacto contactoFacturacion = new Contacto(1, "Marta Ruiz", "marta@acerosdelsur.example",
            "+34600111222", RolContacto.FACTURACION);
    final Concepto consultoria = new Concepto(1, "Consultoria", "Hora de consultoria", 100.0, 21.0);

    Escenario() {
        AjustesSistema.obtenerInstancia().reiniciar();
        cliente.anyadirContacto(contactoFacturacion);
        cliente.asignarResponsable(ana);
        GestorMovimientos movimientos = new GestorMovimientos(repoMovimientos, () -> HOY);
        GestorNotificaciones notificaciones = new GestorNotificaciones(repoNotificaciones, pasarela, () -> HOY);
        gestor = new GestorFacturas(proxy, new CreadorFacturaPuntual(), aprobaciones, notificaciones,
                movimientos, () -> HOY);
    }

    void consentirWhatsApp() {
        contactoFacturacion.consentir(Canal.WHATSAPP, contactoFacturacion.getTelefono());
    }

    static Date fecha(int anyo, int mes, int dia) {
        return Date.from(LocalDate.of(anyo, mes, dia).atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
}
