# Implementación opcional con IA
**Equipo:** Elefantes · **Versión:** borrador 1

## 1. Alcance
**Implementado:** CU-12 (crear una factura puntual) y CU-13 (emitir una factura), con los patrones de la capa de patrones: Singleton, Factory Method, Builder, Proxy, Bridge, Facade, Repository, Specification y Static Guard.

Requisitos que cubre: FAC-01, FAC-03 (borrador, líneas y totales), FAC-04 (numeración correlativa), FAC-05, PDF-01 (generación del PDF), ENV-01, ENV-02 (envío por correo y WhatsApp), APR-02 (aprobación), USU-04 (permisos por perfil) y, en parte, PRO-02 (control de la emisión simultánea).

**Flujos del CU-13 cubiertos:** flujo principal; importe que requiere aprobación (alternativo 3); envío por WhatsApp (alternativo 4); falta de dato fiscal, emisión simultánea y fallo en el envío (excepciones 1, 2 y 3).

**Excluido:**
- CU-14 a CU-17 (recurrentes, consulta, rectificación y reintento por rebote) y el resto de casos de uso. El Observer del Reloj y el Builder de la factura recurrente no se implementan.
- La interfaz gráfica: la vista previa y la confirmación del CU-13 (pasos 3 y 4), los avisos de pantalla y el borrador automático al cerrar la pantalla.
- El flujo alternativo 2 del CU-13 (advertencia de importe fuera del patrón del cliente), porque no hay historial de importes.
- La eliminación de borradores (CU-12, alternativo 4), la cancelación y la edición de borradores existentes.
- Persistencia real: los repositorios están en memoria y el PDF y los envíos son simulados.

## 2. Código e instrucciones de ejecución
El código está en `implementacion/` (proyecto Maven, Java 21). Requiere JDK 21 y Maven 3.9.

```
cd implementacion
mvn test
```

Estructura de paquetes:

| Paquete | Contenido |
|---|---|
| `turbine.modelo` | Entidades de las clases finales (`Factura`, `FacturaPuntual`, `Cliente`, `Contacto`, `Concepto`, `Usuario` y subclases, `Movimiento`, `Notificacion` y subclases) y `AjustesSistema` (Singleton). |
| `turbine.repositorio` | `Repositorio<T>`, `RepositorioSobreescritura<T>`, `Filtro<T>` y repositorios en memoria. |
| `turbine.patron` | `CreadorFactura` (Factory Method), `DirectorFactura` y `ConstructorFactura` (Builder), `ProxyRepositorioFacturas` (Proxy), `EnvioFactura`, `CanalEnvio` y sus subclases (Bridge). |
| `turbine.gestor` | `GestorFacturas` (Facade), `GestorAprobaciones`, `GestorNotificaciones` y `GestorMovimientos` (con Factory Method privado), `AutenticadorValidador` (Static Guard). |

No hay secretos ni configuración externa.

## 3. Uso de herramientas de IA
- **Herramienta:** Claude Code, un asistente de programación basado en un modelo de lenguaje, usado desde el entorno de desarrollo.
- **Tareas delegadas:** generar el proyecto Maven, el código de las clases y las pruebas a partir del diseño (diagrama de clases final, capa de patrones y especificación de CU-12 y CU-13); ejecutar las pruebas.
- **Decisiones humanas:** el alcance (CU-12 y CU-13), el lenguaje y el uso de repositorios en memoria, y la decisión de qué flujos quedan fuera.
- **Revisión humana:** se revisó el código de todas las clases y de las pruebas, y se comprobó que las clases y los flujos siguen el diseño y la especificación de CU-12 y CU-13. Las pruebas se ejecutaron de forma independiente en el equipo de Lucas Fanelli (`mvn test`, 34 pruebas, sin fallos).

## 4. Coherencia y validación
Las pruebas se ejecutan con `mvn test`. Resultado: **34 pruebas, 0 fallos** (26 de comportamiento de CU-12 y CU-13 y 8 de patrones).

| Caso de uso | Evidencia de ejecución o prueba | Resultado | Limitaciones |
|---|---|---|---|
| CU-12 flujo principal | `cu12_elBorradorNaceConLosValoresPorDefecto`, `cu12_laLineaRecalculaSubtotalImpuestosYTotal` | Borrador sin número, con moneda, vencimiento a 30 días y totales calculados (2 × 100, 10 % de descuento, 21 % de IVA = 217,80). | Totales en `double` redondeado a 2 decimales, como indican las clases. |
| CU-12 y CU-13 factura emitida | `cu12_unaFacturaEmitidaYaNoSeEdita` | Una factura emitida lanza `FACTURA_NO_EDITABLE`. | La corrección con rectificativa (CU-15) no está implementada. |
| CU-13 flujo principal | `cu13_emitirAsignaNumeroFechaYGuardaElMovimiento`, `cu13_seEnviaPorCorreoAlContactoDeFacturacionConElPdfAdjunto`, `cu13_losNumerosSonCorrelativosSinHuecos` | Número `A-0001`, fecha de emisión, movimiento de generación y correo con PDF al contacto de facturación. | El PDF es texto; el envío es simulado. |
| CU-13 alternativo 3 (aprobación) | `cu13_unaFacturaPuntualDeImporteMuyAltoQuedaPendienteDeAprobacion`, `cu13_unAdministradorNoApruebaPorEncimaDeSuUmbral…`, `cu13_unPrecioModificadoAMano…`, `cu13_unVencimientoFueraDeLoHabitual…`, `cu13_unaAprobacionRechazadaNoPermiteEmitir` | Queda pendiente, sin número ni envío. Un administrador no aprueba por encima de su umbral; el superadministrador sí, y entonces se emite. | Los umbrales (5.000 y 10.000 €, 60 días) son valores de ajustes elegidos para la prueba. |
| CU-13 alternativo 4 (WhatsApp) | `cu13_conConsentimientoSeEnviaTambienPorWhatsApp` | Se envía por los dos canales. | Simulado. |
| CU-13 excepción 1 (dato fiscal) | `cu13_faltaUnDatoFiscalBloqueaLaEmision`, `cu13_unNifInvalidoTambienBloquea`, `cu13_sinContactoDeFacturacion…`, `cu13_unaFacturaSinConceptos…`, `cu13_conElPeriodoCerrado…`, `cu13_unPeriodoReabierto…` | La factura sigue en borrador y la excepción indica el motivo. | La validación del NIF es solo de formato. |
| CU-13 excepción 2 (emisión simultánea) | `cu13_unaSegundaEmisionNoDuplicaLaFacturaNiElNumero`, `cu13_ochoEmisionesSimultaneas…` | Con 8 hilos, 1 emisión correcta y 7 rechazadas con `YA_EMITIDA`; un solo número y un solo movimiento. | Solo controla la emisión dentro de un proceso; no hay columna de versión (PRO-02 completo). |
| CU-13 excepción 3 (fallo de envío) | `cu13_siElEnvioFallaLaFacturaQuedaEmitidaSinEnviar…`, `cu13_noSePuedeReenviarUnBorrador` | Queda emitida sin enviar y el reintento mantiene el número, sube a intento 2 y registra el movimiento de reintento. | El reintento por rebote de correo (CU-17) no está implementado. |
| USU-04 (permisos) | `usu04_unUsuarioOperativoSoloTrabajaConSusClientesAsignados`, `usu04_alProxyNoLeBastaConQueLaFacturaExista`, `usu04_administradoresYSuperadministradoresVenTodosLosClientes`, `usu04_laBusquedaSoloDevuelveLasFacturasPermitidas` | Un operativo solo ve y emite facturas de sus clientes; administradores y superadministradores, de todos. | No hay autenticación (inicio de sesión, CU-01). |
| Patrones | `PatronesTest` (8 pruebas) | Singleton, Factory Method (facturas, notificaciones, movimientos), Builder, Specification y Repository (movimientos sin actualizar ni eliminar). | Proxy y Bridge se comprueban a través de las pruebas de USU-04 y CU-13. |

## 5. Desviaciones del diseño y limitaciones
Diferencias respecto a las clases finales, hechas para que el código funcione:

- **`LineaFactura` (clase nueva).** Las clases finales dan a `Factura` una lista de `Concepto`, pero cada línea necesita cantidad, precio, descuento e impuesto propios. Es la tabla `factura_concepto` del ER.
- **Firmas ampliadas.** `registrarNotificacion` recibe también el responsable y el destino y devuelve la notificación; `registrarMovimiento` recibe los datos del movimiento; `GestorAprobaciones.solicitar` recibe la factura en vez del importe; las operaciones de `GestorFacturas` reciben el usuario que las ejecuta (en las clases finales la sesión es implícita).
- **Atributos nuevos en `Factura`:** `enviada` e `intentosEnvio`, para saber el estado del envío.
- **Clases nuevas de apoyo:** `PasarelaEnvio` y `PasarelaSimulada` (salida simulada hacia correo y WhatsApp), y `ResultadoEmision`.
- **`AjustesSistema`** guarda la serie, los plazos y los umbrales, y crea el periodo administrativo del trimestre al consultarlo. Tiene un método `reiniciar()` que solo se usa en las pruebas.
- **El patrón Observer, los patrones de recurrentes y la rectificación** quedan sin implementar.

Limitaciones: no hay base de datos, ni interfaz, ni autenticación; el importe usa `double`, como dice el diagrama (para dinero real convendría `BigDecimal`); y la concurrencia solo se controla dentro de un proceso.
