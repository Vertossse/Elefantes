package turbine.gestor;

import turbine.modelo.AjustesSistema;
import turbine.modelo.Administrador;
import turbine.modelo.Cliente;
import turbine.modelo.Rol;
import turbine.modelo.SuperAdministrador;
import turbine.modelo.Usuario;

/** Patron Static Guard: comprobaciones sin estado, reutilizables por todos los gestores. */
public final class AutenticadorValidador {
    private AutenticadorValidador() {
    }

    /** Un usuario operativo solo accede a sus clientes asignados; administradores y superadministradores, a todos. */
    public static boolean comprobarPermisos(Usuario usuario, Cliente cliente) {
        if (usuario == null || cliente == null) {
            return false;
        }
        if (usuario.getRol() == Rol.USUARIOOPERATIVO) {
            return cliente.getResponsable() != null
                    && cliente.getResponsable().getIdUsuario() == usuario.getIdUsuario();
        }
        return true;
    }

    public static boolean validarNIF(String nif) {
        return nif != null && nif.matches("[A-Za-z0-9]{8,10}");
    }

    /** Un administrador aprueba hasta su umbral; por encima, solo el superadministrador. */
    public static boolean validarImporteEnUmbral(Administrador aprobador, double importe) {
        if (aprobador instanceof SuperAdministrador) {
            return true;
        }
        return importe <= AjustesSistema.obtenerInstancia().getUmbralAdministrador();
    }
}
