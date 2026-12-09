# Cambios aplicados a la Entrega 2 tras el informe de revisión

**Proyecto:** TurbineH · Equipo Elefantitos · Análisis y Diseño de Aplicaciones, grupo A (2026–27)
**Fecha de la revisión:** 09/12/2026
**Origen:** informe docente de revisión de la Entrega 2 (nota provisional 8.7/10), que pedía mejorar los siguientes puntos:

1. Índice de PDFs y variantes de secuencia.
2. Semántica de composiciones y justificación de jerarquías.
3. Invariantes de facturación y conciliación.
4. Respaldo, disponibilidad, seguridad y mantenibilidad en la arquitectura.

Además se corrigieron incoherencias entre documentos y diagramas que se encontraron al revisar el repositorio completo. Este documento resume qué se cambió, dónde y por qué.

---

## 1. Índice de documentos y errores de documentación

**Qué se hizo**

- `informe.md` incluye un **índice de documentos del expediente**: qué PDF es el definitivo para cada artefacto, sus páginas y sus fuentes.
- Se añadió la **tabla de páginas del PDF de secuencias**, con los diagramas principales y sus variantes: CU-03-temporal es variante de CU-03, CU-30.5 lo es de CU-30, y CU-01.5, CU-02.5 y CU-03.5 son subcasos con diagrama propio.
- Se corrigió `diagramas_secuencia.md`:
  - Los nombres de fichero de la trazabilidad no existían (`01-borrador-y-emision.puml`, etc.); ahora son `CU-12_CU-13.puml`, `CU-14.puml`, `CU-15_CU-16.puml`, `CU-17.puml`, `CU-25.puml` y `CU-29.puml`.
  - CU-22 sí tiene diagrama (`CU-22.puml`); se añadieron las filas que faltaban (CU-22, CU-30.5, CU-31).
  - `GestorTrabajo` pasa a `GestorTareas`.
- Se actualizó el **README** con la estructura real del repositorio.

---

## 2. Composiciones, agregaciones y jerarquías

### Composiciones y agregaciones (`diagrama_clases.puml`, `.md`, informe §4)

| Relación | Problema | Cambio |
|---|---|---|
| `Factura` — `Cliente` | Composición: la factura moriría con el cliente, pero se conserva por ley. Estaba además dibujada dos veces. | Solo asociación. |
| `RevisionAnual` — `Cliente` | Composición de una tarea con histórico propio. | Asociación; se añade el atributo `cliente` (ya existía en el ER). |
| `IncidenciaFacturacion` — `ComentarioIncidencia` | Rombo en el lado equivocado. | Rombo en la incidencia. |
| `Cliente` con `Contacto` y `Etiqueta`; `AjustesSistema` con `Festivo` y `Filtro` | Agregación dibujada al revés. | Rombo en el lado del todo. |
| `Conciliacion` → `MovimientoCobro`; `RevisionAnual` → `TarifaRango` | Se documentaban como agregación, pero son referencias. | Asociación. |

Se mantienen como composición `Suscripcion`–`Cliente` (1:1), `ComentarioIncidencia`–`IncidenciaFacturacion` y `AjusteSistemaPuntual`–`AjustesSistema`. Se añadió un párrafo que explica el criterio: composición solo si la parte no existe sin el todo; las dependencias de un gestor sobre una entidad se dibujan como dependencia.

### Jerarquía de `Movimiento` (opción elegida: mantener y justificar)

**Hallazgos**

- 11 de las 14 subclases solo añadían referencias a otras entidades.
- `EnvioComunicacion` tenía estado mutable (reintentos), lo que contradice que la bitácora sea *append-only*.
- La documentación contaba 13 y 14 tablas hijas según el documento.

**Cambios**

- `EnvioComunicacion` **deja de ser un `Movimiento`**: pasa a ser una entidad propia en clases y en el ER (clave propia). Sus cambios de estado se registran con `RegistroAuditoria`.
- La jerarquía queda con **13 subclases y 13 tablas hijas**, ya coherente en todos los documentos; el total sigue siendo 43 tablas.
- Se añadió el texto de justificación (informe §4, `diagrama_clases.md` y una nota en el propio diagrama): los tipos son un conjunto cerrado y estable, y cada subclase referencia por clave foránea a la entidad afectada, de modo que la base garantiza la integridad de la bitácora. El coste, una tabla hija por tipo, se acepta.
- También se corrigió el tipo de `RegistroAuditoria.tablaAfectada` (era `Factura`, ahora `String`) y se eliminó `ENVIOCOMUNICACION` del enumerado `TipoMovimiento`.

**Alternativa descartada por tiempo:** aplanar los 11 tipos de solo referencias en `Movimiento(tipo, entidad, idEntidad, fecha, actor, detalle)`. Es mejor diseño, pero obliga a rehacer clases, ER, secuencias y recuentos.

---

## 3. Invariantes de facturación y conciliación

**Problema de fondo:** `RepositorioFacturas` permitía `actualizar` y `eliminar` sin distinguir borradores de facturas emitidas, y la regla «una emitida no se modifica» se validaba solo en el gestor.

**Cambios**

- `RepositorioFacturas`: `eliminarPuntual` y `eliminarFiltrado` pasan a **`eliminarBorrador`**; `actualizar` solo admite borradores o cambios de estado.
- `Factura` gana `puedeRectificarse()`, `puedeConciliarse()` y `reabrir()`.
- **Rectificación por sustitución:** `importeAjustado` = total de la rectificativa − total de la original. Se renombra `Factura_Rectificada` a **`Factura_Rectificativa`** en todos los documentos y se corrige el atributo `ifdFacturaOriginal` a `facturaOriginal : Factura`.
- **ER:**
  - Se sustituye la restricción única de `conciliacion_cobro.movimiento_cobro_id` por un **índice único parcial** (`WHERE estado = 'CONCILIADO'`). Con la restricción anterior, un cobro no podía reconciliarse tras revertir una conciliación, lo que anulaba el sentido de CU-21.
  - `factura_original_id` es único (una factura se rectifica una sola vez).
  - Notas sobre inmutabilidad (trigger de actualización/borrado) y numeración sin huecos (contador bloqueado).
- Nueva sección **«Invariantes de facturación y conciliación»** (informe §3 y `modelo_datos.md`) con una tabla invariante → dónde se garantiza → mecanismo en la base de datos, y un ejemplo (una factura emitida con importe erróneo se corrige con una rectificativa vinculada).

---

## 4. Arquitectura: respaldo y propiedades de calidad

- **Respaldo:** deja de describirse como «réplica o copia». Ahora se explica que el servidor de respaldo garantiza la **recuperación de datos** (copia diaria y archivado continuo de WAL), no la continuidad del servicio, y por qué importa la consistencia (no perder ni renumerar facturas ya emitidas). Los objetivos (RPO ≤ 15 min, RTO ≤ 4 h, prueba de restauración trimestral) son **propuestas a validar** por el equipo.
- Nueva tabla **propiedad de calidad → decisión → cómo se comprueba** para seguridad, escalabilidad y modificabilidad (`arquitectura.md` §7 e informe §6).
- Contradicciones corregidas entre `arquitectura.puml`/`.md`, el informe y las clases:
  - El esquema decía **30 tablas**; son **43**.
  - Se añadieron la **pasarela de pago (Stripe) o banco** y el **sistema externo de la empresa (API, CU-31)**, que el informe y `cambios_entrega1.md` ya mencionaban.
  - Los gestores quedan alineados con los **12 del diagrama de clases** (desaparecen `GestorExcepciones`, `GestorTrabajo` y `GestorPeriodos`: sus funciones están en `GestorAprobaciones`, `GestorTareas` y `GestorSistema`).
  - Se aclaró que CU-10 y CU-11 pertenecen al bloque 2 y se reutilizan en el bloque 3.

---

## 5. Diagramas de secuencia

Los diagramas críticos se revisaron contra las clases y el ER.

| Diagrama | Incoherencia corregida |
|---|---|
| CU-12/13 | `Factura_Puntual` sin creación ni guardado previos; `validarEmision` sin retorno; numeración mediante `GestorSistema` en una **transacción única** (si falla, no se consume el número); estado «pendiente de aprobación» explicado (vive en la `SolicitudAprobacion`); se añade `registrarAuditoria`. |
| CU-15/16 | La rectificativa nunca se creaba y la original no se cargaba; permiso con `AutenticadorValidador`; precondición con `puedeRectificarse()`; **transacción única** con rama «no se puede emitir» que deshace todo. |
| CU-17 | `reintentar()` → `reenviar()` (nombre real en la clase); `EnvioComunicacion` ya no es un movimiento. |
| CU-20 | Se muestra la **pasarela de pago/banco** como origen de los cobros; `loop` por cada cobro; la rama «importe no coincidente» auditaba un `idConciliacion` inexistente; se añade `puedeConciliarse()`, transacción única y `registrarMovimiento(RegistroCobro…)`. |
| CU-21 | La reversión estaba fuera del `alt` y no cambiaba el estado de la factura: ahora es una fase separada con `reabrir()` (vuelve a EMITIDA) y transacción única. |
| Transversal | Movimientos concretos en CU-23, 25, 29 y 30 (antes `Tipo_Movimiento` genérico); convención `registrarMovimiento` (qué ocurrió) / `registrarAuditoria` (cambio de datos); `AutenticadorValidador` con un único estereotipo; títulos unificados con el formato `TurbineH · CU-xx · …`; nombres de participantes unificados (`Factura_Puntual`, `Factura_Recurrente`, `Factura_Rectificativa`). |

Las descripciones textuales de CU-12/13, 15/16, 20 y 21 en `diagramas_secuencia.md` se actualizaron para reflejar estos cambios.

---

## 6. Informe Scrum

- **Indicadores esenciales** en el informe principal (§7), con referencia a las páginas del PDF Scrum: reuniones y horas (Sprint 1: 3 reuniones, 6:00 h; Sprint 2: 2 reuniones, 2:45 h), tareas completadas y verificaciones cruzadas.
- Contradicciones internas corregidas:
  - Reunión del 25/11 → **24/11** (coincide con el acta).
  - Bloques de trabajo alineados con los de la arquitectura.
  - «Todas las tareas completadas» → 11 de 13 subtareas del tablero (queda pendiente la evaluación interna).
  - Filas vacías de las tablas eliminadas y resoluciones añadidas a las dudas.
- **Capturas:** se aclaran fechas parciales y la falta de hora; no se pudieron sustituir las imágenes.
- **Control de calidad:** las verificaciones cruzadas pasan a «conforme tras la revisión final (09/12/2026)», con las incidencias reales detectadas y corregidas, y se añade la fila «Arquitectura → clases/ER».
