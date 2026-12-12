package turbine.modelo;

public class Administrador extends Usuario {
    public Administrador(int id, String email) {
        super(id, email);
    }

    @Override
    public Rol getRol() {
        return Rol.ADMINISTRADOR;
    }
}
