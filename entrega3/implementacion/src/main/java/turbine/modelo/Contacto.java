package turbine.modelo;

import java.util.EnumMap;
import java.util.Map;

public class Contacto {
    private final int idContacto;
    private final String nombreCompleto;
    private final String email;
    private final String telefono;
    private final RolContacto rolContacto;
    private final Map<Canal, String> canalesConsentidos = new EnumMap<>(Canal.class);
    private boolean activo = true;

    public Contacto(int idContacto, String nombreCompleto, String email, String telefono, RolContacto rol) {
        this.idContacto = idContacto;
        this.nombreCompleto = nombreCompleto;
        this.email = email;
        this.telefono = telefono;
        this.rolContacto = rol;
        this.canalesConsentidos.put(Canal.CORREO, email);
    }

    public void consentir(Canal canal, String direccion) {
        canalesConsentidos.put(canal, direccion);
    }

    public boolean admiteCanal(Canal canal) {
        return activo && canalesConsentidos.containsKey(canal);
    }

    public void activar() {
        activo = true;
    }

    public void desactivar() {
        activo = false;
    }

    public int getIdContacto() {
        return idContacto;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getEmail() {
        return email;
    }

    public String getTelefono() {
        return telefono;
    }

    public RolContacto getRolContacto() {
        return rolContacto;
    }

    public boolean isActivo() {
        return activo;
    }
}
