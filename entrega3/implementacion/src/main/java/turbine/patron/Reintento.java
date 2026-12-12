package turbine.patron;

/** Reenvia la misma factura, con el mismo numero, y suma un intento. */
public class Reintento extends EnvioFactura {
    private final int intentosPrevios;

    public Reintento(CanalEnvio canal, int intentosPrevios) {
        super(canal);
        this.intentosPrevios = intentosPrevios;
    }

    @Override
    public int numeroIntento() {
        return intentosPrevios + 1;
    }

    @Override
    public boolean esReintento() {
        return true;
    }
}
