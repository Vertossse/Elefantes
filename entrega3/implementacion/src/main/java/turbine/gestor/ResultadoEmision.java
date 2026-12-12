package turbine.gestor;

public enum ResultadoEmision {
    /** Emitida y enviada al cliente. */
    EMITIDA,
    /** Emitida, pero el envio fallo: se puede reintentar sin generar otro numero (CU-13, excepcion 3). */
    EMITIDA_SIN_ENVIAR,
    /** Queda pendiente de aprobacion (CU-13, alternativo 3). */
    PENDIENTE_APROBACION
}
