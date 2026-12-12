package turbine.modelo;

/** Clase abstracta Usuario del diagrama de clases final. */
public abstract class Usuario {
    private final int idUsuario;
    private final String emailCorporativo;

    protected Usuario(int idUsuario, String emailCorporativo) {
        this.idUsuario = idUsuario;
        this.emailCorporativo = emailCorporativo;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public String getEmailCorporativo() {
        return emailCorporativo;
    }

    public abstract Rol getRol();
}
