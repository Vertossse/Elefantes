# Cambios aplicados a la Entrega 2 tras el informe de revisión

**Proyecto:** TurbineH · Equipo Elefantitos · Análisis y Diseño de Aplicaciones, grupo A (2026–27)<br>
**Revisión del profesor:** 09/12/2026 (nota provisional 8,7/10)<br>
**Cambios documentados:** commits `9f8df76` (09/12, 11:41) y `7c66842` (09/12, 19:46)<br>
**Comprobación de este documento:** 11/12/2026, sobre los archivos citados en cada punto

Este documento recoge solo cambios que están en el repositorio. Cada punto indica el archivo donde está el cambio y qué se puede comprobar en él. La última sección lista lo que sigue abierto, para que no se lea como terminado lo que no lo está.

---

## 1. Índice de PDFs y variantes de secuencia

**Qué se hizo**

- `entrega2/indice.md` (archivo nuevo) es el manifiesto del expediente. Contiene qué PDF son la entrega definitiva, sus páginas, su tamaño, su ubicación, qué hay en cada uno, y una tabla de artefacto canónico → fuente que lo genera → regla si divergen. Cierra con el orden de lectura.
- `diagramas_secuencia.md` abre ahora con un índice de 34 filas, una por diagrama: `CU | escenario | archivo | tipo | bloque`. La columna `tipo` separa el flujo principal de la variante que lo completa. Sustituye a la tabla anterior, que agrupaba por bloques funcionales y no permitía localizar un diagrama concreto.
- La tabla de trazabilidad del final citaba ficheros que no existían: `01-borrador-y-emision.puml`, `02-facturacion-recurrente.puml`, `03-consulta-y-rectificacion.puml`, `04-entrega-y-reintento.puml`, `05-generacion-y-exportacion-de-informes.puml` y `06-cierre-y-reapertura-de-periodo.puml`. Ahora apunta a los nombres reales: `CU-12_CU-13.puml`, `CU-14.puml`, `CU-15_CU-16.puml`, `CU-17.puml`, `CU-25.puml` y `CU-29.puml`, sin filas duplicadas con barra.
- CU-22 tenía diagrama (`CU-22.puml`, una página del PDF de 34) mientras la documentación decía que no lo tenía. La sección «Caso sin diagrama independiente» pasa a describir el escenario, y CU-22 entra en la tabla de trazabilidad con sus participantes.
- La descripción de CU-21 se alinea con las clases: el paso 4 ya no invoca `Factura.puedeConciliarse()` (método que no existe) y comprueba el estado en `GestorCobros` con `discrepanciaImporte`; el paso 5 fija `TipoConciliacion.Manual` y el paso a PAGADA.

**Dónde:** `entrega2/indice.md`, `entrega2/documentacion/diagramas_secuencia.md`.

---

## 2. Composiciones y jerarquías

### Composiciones

El profesor pedía distinguir propiedad fuerte del ciclo de vida de un simple uso. Se rebajaron a asociación las relaciones que no la cumplían, y se mantuvo la composición donde la parte no puede sobrevivir al todo.

| Relación | Antes | Ahora |
|---|---|---|
| `Suscripcion` — `Cliente` | `--*` (composición 1:1) | `-->` (asociación, FK obligatoria y única) |
| `RevisionAnual` — `Cliente` | `--*` | `-->` |
| `Factura` — `Cliente` | `--*` duplicada junto a `-->` | se elimina la composición; queda la asociación |

El criterio está escrito en `diagrama_clases.md` y en `modelo_datos.md`: `Cliente` no compone su suscripción, sus facturas ni sus revisiones anuales porque la baja es lógica, las facturas emitidas se conservan y se anonimizan, y las revisiones históricas sobreviven a la ficha. Las tres son asociaciones con FK obligatoria, única en el caso de la suscripción. Se mantienen como composición `IncidenciaFacturacion` — `ComentarioIncidencia` y `AjustesSistema` — `AjusteSistemaPuntual`. En el ER, el ejemplo de FK 1:1 única deja solo `comentario_incidencia.incidencia_id`.

### Jerarquía de `Movimiento`

El profesor ofrecía comparar la jerarquía frente a un `Movimiento(tipo, datos, fecha, actor)`. La decisión fue mantener la jerarquía y justificarla con un criterio verificable:

- `Movimiento` gana el atributo `-tipo : TipoMovimiento`. Antes el tipo solo existía como dependencia UML y llegaba por parámetro al gestor.
- El enumerado queda cerrado en 14 valores: `ImportacionCSV` pasa a `IMPORTACIONCSV` y se añade `ASIGNACIONDESASIGNACIONCONTACTO`, que faltaba.
- `diagrama_clases.md` incluye una tabla nueva con las 14 subclases y el dato propio que justifica cada tabla hija. La regla escrita: si una subclase futura solo añadiera el tipo, iría como fila de `movimiento` con `tipo` y `detalle`, no como tabla nueva.
- `modelo_datos.md` recoge la misma decisión y el ER conserva sus 14 tablas hijas, ahora con la lista de `informe.md` completa (faltaba `envio_comunicacion`).

**Dos correcciones encontradas al cerrar este punto:** `marcarInconbrable` pasa a `marcarIncobrable` en la clase `Factura`, y se añade `Factura.anular()`, que la tabla de estados necesita.

### Cambios estructurales en el ER

- `envio_comunicacion` deja de ser tabla hija de `movimiento`: gana clave propia `id` y desaparece la relación `movimiento ||--o| envio_comunicacion`. La nota del ER lo dice: «envio_comunicacion no es un movimiento (su estado cambia)». Un envío con reintentos no encaja en un registro de solo inserción.
- `factura_rectificativa.factura_original_id` pasa a `UNIQUE`: una factura se rectifica una sola vez.
- `conciliacion_cobro.movimiento_cobro_id` pierde el `UNIQUE` global y pasa a índice único parcial `WHERE estado = 'CONCILIADO'`. Con la restricción anterior, un cobro no podía volver a conciliarse después de revertir, lo que vaciaba de sentido CU-21.

**Dónde:** `entrega2/diagramas/diagrama_clases.puml`, `entrega2/diagramas/modelo_datos.puml`, `entrega2/documentacion/diagrama_clases.md`, `entrega2/documentacion/modelo_datos.md`, `entrega2/informe.md`.

**Aviso:** el diagrama de clases todavía no ha recibido el cambio de `EnvioComunicacion`. Se detalla en §6.

---

## 3. Invariantes de facturación y conciliación

**Qué se hizo**

`modelo_datos.md` incluye una sección nueva, «Ciclo de vida del estado de la factura», con la tabla `desde | hasta | operación que lo permite | condición`. Son nueve transiciones, incluidos el borrado físico del borrador, la anulación y el paso a incobrable. A partir de ahí:

- Las guardas están nombradas: `GestorFacturas.anyadirConcepto` y `eliminarConcepto` solo se aceptan en BORRADOR, y `Factura.esEditable()` es exactamente esa comprobación. Son la única vía por la que se podría alterar el importe de una factura emitida.
- `factura_original_id` (`idFacturaOriginal` en la clase) es el enlace explícito entre la rectificativa y la original.
- ANULADA, RECTIFICADA e INCOBRABLE son finales. El único estado que se deshace es PAGADA, y solo por reversión de la conciliación.
- `marcarPagada()` y `marcarIncobrable()` no son alternativas: PAGADA cierra la factura, INCOBRABLE la deja emitida con número y deuda.
- La anulación no tiene caso de uso propio. `Factura.anular()` queda documentada solo en esta tabla; el equipo descarta abrir un CU-32.

En el ER se añadieron los mecanismos que faltaban:

- Trigger `BEFORE UPDATE/DELETE` sobre `factura` y `factura_concepto`; fuera de BORRADOR solo pueden cambiar `estado`, `recibir_notificaciones` y `version`.
- Numeración sin huecos: contador de serie bloqueado con `FOR UPDATE` dentro de la transacción de emisión.
- Rectificación por sustitución: `importe_ajustado = total rectificativa − total original`, con `UNIQUE (factura_original_id)`.
- Índice único parcial de conciliación, descrito en §2.

En el modelo de clases, `GestorCobros.conciliarManual` y `revertirConciliacion` reciben ahora el actor y el motivo, y la reversión registra quién la hace. También se corrigió `ifdFacturaOriginal`, que pasa a `idFacturaOriginal` en el diagrama y en los dos documentos.

**Dónde:** `entrega2/documentacion/modelo_datos.md`, `entrega2/diagramas/modelo_datos.puml`, `entrega2/diagramas/diagrama_clases.puml`, `entrega2/documentacion/diagrama_clases.md`, `entrega2/documentacion/diagramas_secuencia.md`.

---

## 4. Arquitectura: respaldo y propiedades de calidad

**Respaldo.** El servidor de respaldo ya no se describe como «réplica o copia». `arquitectura.md` dice que es una copia de seguridad y que **no es alta disponibilidad**: no hay conmutación automática ni un segundo nodo activo. La conexión con la base de datos se describe como copia periódica, cuya función es restaurar datos ante pérdida o corrupción, y se aclara que no sustituye al servidor principal ni evita la caída del servicio. El diagrama concreta la frecuencia: copia diaria más archivado continuo de WAL.

**Microservicios.** La decisión deja de ser una frase y pasa a tener motivo: tres nodos, un equipo de cuatro personas y un monolito modular en capas que mantiene las reglas de dependencia sin añadir descubrimiento de servicios, trazas distribuidas ni transacciones entre servicios.

**Escalabilidad.** Se resuelve en la capa de aplicación, que no guarda estado de sesión y accede a PostgreSQL por un pool de conexiones. Balanceadores, cachés y réplicas adicionales quedan fuera del alcance y **no se declaran como disponibles**, en lugar de insinuarlos.

**Propiedades de calidad.** `arquitectura.md` gana una sección §7 con seis propiedades (seguridad, control de acceso por rol, escalabilidad, modificabilidad, disponibilidad y auditabilidad). Cada fila tiene la misma forma: decisión de diseño, mecanismo que la implementa, y cómo se comprueba en los artefactos. Lo que no se puede comprobar en el modelo no se declara.

**Diagrama de arquitectura.** Se corrigieron las cifras y los componentes que no coincidían con el modelo: el esquema pasa de 30 a 43 tablas; desaparece `GestorExcepciones` (las excepciones las aplica `GestorAprobaciones`) y las etiquetas dobles `GestorTrabajo / GestorTareas` y `GestorSistema / GestorPeriodos` se reducen a `GestorTareas` y `GestorSistema`. Se añaden los nodos que el informe ya mencionaba y el diagrama no tenía: pasarela de pago (Stripe) o banco, y sistema externo de la empresa para las consultas por API (CU-31), con sus conexiones.

**Sobre RTO y RPO:** no se declaran cifras. El modelo fija una frecuencia (copia diaria y WAL continuo) y evita prometer un tiempo de recuperación que no puede respaldar con lo diseñado. Si el equipo quiere objetivos numéricos, hay que añadirlos y validarlos antes de presentarlos como garantía.

**Dónde:** `entrega2/documentacion/arquitectura.md`, `entrega2/diagramas/arquitectura.puml`.

---

## 5. Estado de los PDF

Los cuatro PDF de evidencias se regeneraron el 09/12 a las 19:48 (commit `3ecbf7b`) desde las fuentes corregidas: ER, arquitectura, clases y secuencias. Los cuatro incluyen los cambios de §1 a §4.

`informe-final.pdf` es del 30/11 y no recoge las correcciones textuales de `informe.md` (la fila de `envio_comunicacion` y la lista de tablas hijas). Hay que regenerarlo antes de entregar.

La tabla de páginas y tamaños de `indice.md` se escribió antes de esa regeneración y ya no coincide con los PDF actuales. Medición del 11/12:

| PDF | Páginas | Tamaño | En `indice.md` |
|---|---:|---:|---|
| `informe-final.pdf` | 12 | 410 KB | 12 pp, 410 KB |
| `diagrama ER.pdf` | 1 | 192 KB | 3 pp, 218 KB |
| `diagrama clases.pdf` | 3 | 564 KB | 6 pp, 429 KB |
| `diagrama arquitectura.pdf` | 1 | 85 KB | 4 pp, 242 KB |
| `diagrama secuencias.pdf` | 34 | 1,7 MB | 34 pp, 2,3 MB |
| `informe_scrum.pdf` | 12 | 1,7 MB | 12 pp, 1,7 MB |
| **Total** | **63** | **4,6 MB** | **71 pp, 5,2 MB** |

`indice.md` tampoco está enlazado desde `informe.md`.

---

## 6. Puntos abiertos

Estos puntos no están cerrados y no deben presentarse como resueltos:

1. **`EnvioComunicacion`.** El ER ya lo trata como entidad propia, pero `diagrama_clases.puml` conserva `EnvioComunicacion --|> Movimento` y `ENVIOCOMUNICACION` dentro de `TipoMovimiento`, e `informe.md` lo sigue listando entre las tablas hijas de `movimiento`. Tres artefactos, tres respuestas.
2. **`GestorTrabajo` frente a `GestorTareas`.** El diagrama de arquitectura ya usa `GestorTareas`, y el de clases solo define `GestorTareas`. Siguen diciendo `GestorTrabajo`: `arquitectura.md` (tabla de componentes), `diagramas_secuencia.md` (cuatro menciones) y los diagramas `CU-07.puml`, `CU-17.puml` y `CU-22.puml`. En esos tres diagramas se referencia una clase que no existe.
3. **Transición PAGADA → EMITIDA.** La tabla de estados la marca como «pendiente de nombrar en el diagrama». No hay operación en `Factura` que la ejecute; la reversión vive en `GestorCobros`.
4. **Nombres en `CU-14.puml`.** El diagrama usa `FacturaRecurrente`, `buscarRecurrente` y `guardar`; el modelo tiene `Factura_Recurrente`, `buscarPuntual` y `agregar`.
5. **Jerarquía de `Movimiento` en el diagrama.** `diagrama_clases.puml` dibuja tres subclases y una nota que oculta el resto. La justificación de las 14 está en los documentos, no en el diagrama.
6. **`indice.md`.** La tabla de páginas y tamaños está desactualizada y el archivo no se referencia desde `informe.md`.
7. **`informe-final.pdf`.** Pendiente de regenerar con las correcciones de `informe.md`.
