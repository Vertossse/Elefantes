package turbine.gestor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import turbine.modelo.Notificacion;
import turbine.modelo.TipoNotificacion;

public class PasarelaSimulada implements PasarelaEnvio {
    private final List<Notificacion> enviadas = Collections.synchronizedList(new ArrayList<>());
    private volatile boolean fallar;

    @Override
    public boolean enviar(Notificacion notificacion) {
        if (fallar) {
            return false;
        }
        enviadas.add(notificacion);
        return true;
    }

    public void setFallar(boolean fallar) {
        this.fallar = fallar;
    }

    public List<Notificacion> getEnviadas() {
        return enviadas;
    }

    public long enviadasDeTipo(TipoNotificacion tipo) {
        synchronized (enviadas) {
            return enviadas.stream().filter(n -> n.getTipo() == tipo).count();
        }
    }
}
