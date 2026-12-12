package turbine.modelo;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Cliente {
    private final int idCliente;
    private String nifCif;
    private String razonSocial;
    private String domicilioFiscal;
    private String pais;
    private String moneda = "EUR";
    private EstadoCliente estado = EstadoCliente.ACTIVO;
    private final List<Contacto> contactos = new ArrayList<>();
    private UsuarioOperativo responsable;

    public Cliente(int idCliente, String nifCif, String razonSocial, String domicilioFiscal, String pais) {
        this.idCliente = idCliente;
        this.nifCif = nifCif;
        this.razonSocial = razonSocial;
        this.domicilioFiscal = domicilioFiscal;
        this.pais = pais;
    }

    private static boolean hayTexto(String s) {
        return s != null && !s.isBlank();
    }

    public boolean tieneDatosFiscalesCompletos() {
        return hayTexto(nifCif) && hayTexto(razonSocial) && hayTexto(domicilioFiscal) && hayTexto(pais);
    }

    public Optional<Contacto> contactoDeFacturacion() {
        return contactos.stream()
                .filter(c -> c.isActivo() && c.getRolContacto() == RolContacto.FACTURACION)
                .findFirst();
    }

    public boolean tieneContactoFacturacion() {
        return contactoDeFacturacion().isPresent();
    }

    public void anyadirContacto(Contacto contacto) {
        contactos.add(contacto);
    }

    public void asignarResponsable(UsuarioOperativo usuario) {
        this.responsable = usuario;
    }

    public UsuarioOperativo getResponsable() {
        return responsable;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public String getNifCif() {
        return nifCif;
    }

    public void setNifCif(String nifCif) {
        this.nifCif = nifCif;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public String getDomicilioFiscal() {
        return domicilioFiscal;
    }

    public void setDomicilioFiscal(String domicilioFiscal) {
        this.domicilioFiscal = domicilioFiscal;
    }

    public String getPais() {
        return pais;
    }

    public String getMoneda() {
        return moneda;
    }

    public EstadoCliente getEstado() {
        return estado;
    }

    public List<Contacto> getContactos() {
        return contactos;
    }
}
