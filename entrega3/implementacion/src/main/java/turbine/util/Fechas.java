package turbine.util;

import java.util.Calendar;
import java.util.Date;

public final class Fechas {
    private Fechas() {
    }

    public static Date sumarDias(Date fecha, int dias) {
        Calendar c = Calendar.getInstance();
        c.setTime(fecha);
        c.add(Calendar.DAY_OF_YEAR, dias);
        return c.getTime();
    }

    public static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}
