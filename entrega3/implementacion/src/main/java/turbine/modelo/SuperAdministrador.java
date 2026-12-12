package turbine.modelo;

public class SuperAdministrador extends Administrador {
    public SuperAdministrador(int id, String email) {
        super(id, email);
    }

    @Override
    public Rol getRol() {
        return Rol.SUPERADMINISTRADOR;
    }
}
