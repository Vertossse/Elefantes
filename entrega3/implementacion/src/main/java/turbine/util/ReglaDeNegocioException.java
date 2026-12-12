package turbine.util;

public class ReglaDeNegocioException extends RuntimeException {
    private final CodigoRegla codigo;

    public ReglaDeNegocioException(CodigoRegla codigo, String mensaje) {
        super(mensaje);
        this.codigo = codigo;
    }

    public CodigoRegla getCodigo() {
        return codigo;
    }
}
