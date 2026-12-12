package turbine.util;

/** Reglas de negocio que pueden bloquear una operacion (flujos de excepcion de CU-12 y CU-13). */
public enum CodigoRegla {
    DATOS_FISCALES_INCOMPLETOS,
    SIN_CONTACTO_FACTURACION,
    SIN_CONCEPTOS,
    PERIODO_CERRADO,
    FACTURA_NO_EDITABLE,
    YA_EMITIDA,
    SIN_PERMISO,
    APROBACION_PENDIENTE_DE_SUPERADMINISTRADOR
}
