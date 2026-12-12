package turbine.modelo;

public class UsuarioOperativo extends Usuario {
    public UsuarioOperativo(int id, String email) {
        super(id, email);
    }

    @Override
    public Rol getRol() {
        return Rol.USUARIOOPERATIVO;
    }
}
