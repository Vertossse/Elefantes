package turbine.modelo;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Calendar;

/** Patron Singleton. Preconfiguraciones del sistema que usa la emision de facturas. */
public final class AjustesSistema {
    private static final AjustesSistema INSTANCIA = new AjustesSistema();

    private String serieFacturacion;
    private int plazoVencimientoDias;
    private int plazoMaximoSinAprobacionDias;
    private double umbralImportePuntual;
    private double umbralAdministrador;
    private double impuestoPorDefecto;
    private String monedaPorDefecto;
    private final Map<String, Integer> contadores = new HashMap<>();
    private final List<PeriodoAdministrativo> periodos = new ArrayList<>();

    private AjustesSistema() {
        valoresPorDefecto();
    }

    public static AjustesSistema obtenerInstancia() {
        return INSTANCIA;
    }

    private void valoresPorDefecto() {
        serieFacturacion = "A";
        plazoVencimientoDias = 30;
        plazoMaximoSinAprobacionDias = 60;
        umbralImportePuntual = 5000;
        umbralAdministrador = 10000;
        impuestoPorDefecto = 21;
        monedaPorDefecto = "EUR";
    }

    /** Numeracion correlativa y sin huecos dentro de la serie (FAC-04). */
    public synchronized int siguienteNumero(String serie) {
        return contadores.merge(serie, 1, Integer::sum);
    }

    public synchronized PeriodoAdministrativo periodoDe(Date fecha) {
        for (PeriodoAdministrativo p : periodos) {
            if (p.contieneFecha(fecha)) {
                return p;
            }
        }
        Calendar c = Calendar.getInstance();
        c.setTime(fecha);
        PeriodoAdministrativo nuevo = new PeriodoAdministrativo(c.get(Calendar.YEAR), c.get(Calendar.MONTH) / 3 + 1);
        periodos.add(nuevo);
        return nuevo;
    }

    /** Solo para las pruebas: devuelve los ajustes al estado inicial. */
    public synchronized void reiniciar() {
        valoresPorDefecto();
        contadores.clear();
        periodos.clear();
    }

    public String getSerieFacturacion() {
        return serieFacturacion;
    }

    public int getPlazoVencimientoDias() {
        return plazoVencimientoDias;
    }

    public int getPlazoMaximoSinAprobacionDias() {
        return plazoMaximoSinAprobacionDias;
    }

    public double getUmbralImportePuntual() {
        return umbralImportePuntual;
    }

    public double getUmbralAdministrador() {
        return umbralAdministrador;
    }

    public double getImpuestoPorDefecto() {
        return impuestoPorDefecto;
    }

    public String getMonedaPorDefecto() {
        return monedaPorDefecto;
    }
}
