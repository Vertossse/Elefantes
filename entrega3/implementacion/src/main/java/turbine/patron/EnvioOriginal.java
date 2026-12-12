package turbine.patron;

public class EnvioOriginal extends EnvioFactura {
    public EnvioOriginal(CanalEnvio canal) {
        super(canal);
    }

    @Override
    public int numeroIntento() {
        return 1;
    }

    @Override
    public boolean esReintento() {
        return false;
    }
}
