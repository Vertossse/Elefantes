# Patrones de diseño

**Equipo:** Elefantes · **Versión:** borrador 2

> Estado: están documentadas las aplicaciones del Bloque 4 (PD-01 a PD-05) y del Bloque 2 (PD-06 a PD-10). Las de los bloques 1 y 3 continúan desde PD-11. El resumen y la tabla de evolución se completan al añadirlas. Los diagramas están en `../diagrams/patrones/` y sus fuentes en `../sources/patrones/`.

## 1\. Resumen

| ID | Patrón | Categoría | Problema concreto | Elemento afectado |
| :---- | :---- | :---- | :---- | :---- |
| PD-01 | Singleton | Creacional | Dos relojes lanzarían dos veces los procesos automáticos y duplicarían facturas y recordatorios. | `Reloj` |
| PD-02 | Observer | Comportamiento | El reloj tendría que conocer cada gestor y sus métodos para avisarles del paso del tiempo. | `Reloj`, `GestorTareas`, `GestorFacturas`, `GestorCobros`, `GestorClientes` |
| PD-03 | Factory Method | Creacional | Cada gestor que notifica repetiría un condicional por canal y conocería las tres subclases. | `GestorNotificaciones`, `Notificacion` |
| PD-04 | Factory Method | Creacional | Cada gestor conocería las 14 subclases de movimiento para registrar una operación. | `GestorMovimientos`, `Movimiento` |
| PD-05 | Factory Method | Creacional | Cada tipo de tarea necesita datos distintos y un solo constructor dejaría atributos nulos. | `GestorTareas`, `Tarea` |
| PD-06 | Singleton | Creacional | Copias distintas de parámetros, festivos o serie de facturación producirían umbrales contradictorios y numeración duplicada. | `AjustesSistema` |
| PD-07 | Specification | Comportamiento | Filtrar en memoria o llenar gestores y repositorios de condicionales por criterio acopla las búsquedas a cada atributo. | `Filtro<T>` y sus 7 implementaciones |
| PD-08 | Repository | Estructural / Persistencia | Acoplar los gestores a SQL/ORM duplica el CRUD y dificulta garantizar persistencia append-only en auditoría. | `Repositorio<T>`, `RepositorioSobreescritura<T>` y los 7 repositorios concretos |
| PD-09 | Static Guard | Comportamiento / Seguridad | Repetir comprobaciones de permiso, umbral y formato en cada gestor dispersa la política de seguridad y facilita omisiones. | `AutenticadorValidador` |
| PD-10 | Template Method | Comportamiento | Un único tipo de tarea con enumerado y atributos opcionales generaría nulos y condicionales por subtipo en cada operación. | `Tarea` y sus 5 subclases |
| PD-11 | Factory Method | Creacional | Crear cuentas de empleado. Cada cuenta puede pertenecer a uno de tres roles distintos, sin que el alta dependa de las clases concretas ni obligue a modificarla al añadir un rol. | `GestorEmpleados, Usuario` y sus subclases correspondientes.&nbsp; |
| PD-12 | Facade | Estructural | Las interfaces y el `Reloj` tendrían que orquestar por su cuenta usuarios, asignaciones, delegaciones, validaciones, límites y registro de movimientos. | `GestorAcceso` y su subsistema de acceso. |
| PD-13 | Builder | Creacional | Ensamblar un cliente con datos imprescindibles y opcionales y varios contactos, de la misma forma en el alta manual y en la importación CSV | `GestorClientes, Cliente y Contacto` |
| PD-14 | State | Comportamiento | El comportamiento de una delegación temporal depende de si está activa, caducada o revocada; con un enumerado habría condicionales sobre el estado repartidos por sus operaciones&nbsp; | `DelegacionTemporal y EstadoDelegacion (CU-03, CU-03.5)&nbsp;` |
| PD-15 | Strategy | Comportamiento | Aprobar o rechazar una tarea cambia según sea una solicitud de aprobación o una revisión anual; sin el patrón, el gestor mezclaría las comprobaciones comunes con condicionales por tipo de tarea.&nbsp; | `GestorAprobaciones`, `AprobacionTarea` y sus dos implementaciones&nbsp; |
| PD-16 | Strategy | Comportamiento | Cada tipo de excepción comercial modifica la factura de forma distinta; sin el patrón, `aplicar` acumularía un condicional por tipo que habría que tocar con cada tipo nuevo.&nbsp; | `ExcepcionComercial`, `EfectoExcepcion` y sus tres implementaciones&nbsp; |

2\. Documentación de cada aplicación

### PD-01 — Singleton: Reloj

**Contexto y trazabilidad:** `Reloj` lanza los procesos periódicos: resolución de tareas del sistema, facturación recurrente, exportaciones programadas y revisión de clientes, contactos y empleados que alcanzan el límite de conservación. Requisitos: PRO-01, REC-01.

**Problema de diseño:** Si se pudiera crear más de un `Reloj`, cada instancia lanzaría el mismo proceso. El día 1 se generarían facturas recurrentes duplicadas y se enviarían recordatorios repetidos.

**Intención y justificación:** El Singleton garantiza una única instancia y un punto de acceso global. Se prefiere a una variable global o a pasar el reloj por parámetro porque la unicidad queda impuesta por la propia clase, no por la disciplina de quien la usa.

**Participantes:**

| Rol del patrón | Clase/interfaz concreta | Responsabilidad |
| :---- | :---- | :---- |
| Singleton | `Reloj` | Atributo estático `instancia`, constructor privado, `obtenerInstancia()`. Lanza los procesos periódicos. |
| Cliente | `AjustesSistema`, gestores | Consultan la frecuencia de cada proceso y obtienen el reloj con `obtenerInstancia()`. |

**Estructura:** `Singleton_Reloj` y el diagrama de la capa de patrones (`Diagrama_patrones_enfocado`). `Reloj` tiene `iniciar()`, `tic()`, `resolverTareas()`, `resolverExportaciones()`, `enviarRecurrentes()`, `revisarClientesYContactosLimite()` y `revisarEmpleadosLimite()`.

**Comportamiento:** Al arrancar, el sistema llama a `Reloj.obtenerInstancia().iniciar()`. Cualquier otra clase que necesite el reloj obtiene esa misma instancia. Ver `Secuencia_recurrentes_observer`.

**Consecuencias:** Evita duplicados en los procesos automáticos. Como coste, el reloj queda como dependencia global, lo que dificulta sustituirlo en pruebas. Si en el futuro hubiera varios relojes por entorno (por ejemplo uno de pruebas), habría que cambiar `obtenerInstancia()`.

**Integración:** Ya figuraba como `<<singleton>>` en el diagrama de clases final. En la Entrega 2 `Reloj` tenía `programar(...)`; ahora tiene un método por proceso (cambio de Rubén sobre las clases finales).

### PD-02 — Observer: Reloj y gestores

**Contexto y trazabilidad:** El reloj avisa a los gestores que tienen trabajo periódico. Requisitos: REC-01, PRO-01. Casos de uso: facturación recurrente y revisión de tareas del sistema.

**Problema de diseño:** Sin el patrón, `Reloj` llamaría a cada gestor por su nombre y conocería sus operaciones. Cada proceso periódico nuevo obligaría a modificar el reloj.

**Intención y justificación:** Observer desacopla al sujeto de sus observadores: el reloj solo conoce la interfaz `ObservadorReloj`. Favorece la extensibilidad (principio abierto/cerrado). Es preferible a una lista de llamadas directas porque un gestor nuevo se suscribe sin tocar el reloj.

**Participantes:**

| Rol del patrón | Clase/interfaz concreta | Responsabilidad |
| :---- | :---- | :---- |
| Sujeto | `Reloj` | Mantiene la lista de observadores (`suscribir`) y los avisa en cada `tic()`. |
| Observador | `ObservadorReloj` (nueva) | Interfaz con `alTic(fecha)`. |
| Observador concreto | `GestorTareas` | Resuelve las tareas del sistema que han vencido (`resolverTarea`). |
| Observador concreto | `GestorFacturas` | Genera las facturas recurrentes (`generarRecurrentes`) y envía recordatorios. |
| Observador concreto | `GestorCobros` | Concilia automáticamente los cobros (`conciliarAutomaticamente`). |
| Observador concreto | `GestorClientes` | Borra clientes y contactos que cumplen el límite de conservación (`borrarClientesYContactoLimite`). |

**Estructura:** `Observer_Reloj`. Son los cuatro gestores que el diagrama final conecta con `Reloj`.

**Comportamiento:** En cada `tic()` el reloj recorre sus observadores y llama a `alTic(fecha)`. Cada gestor decide qué le toca ese día. Ver `Secuencia_recurrentes_observer`.

**Consecuencias:** Un gestor nuevo con trabajo periódico implementa `ObservadorReloj` y se suscribe, sin cambiar el reloj. Como coste, el orden en que se avisa a los observadores no está definido y hay que evitar que dependan entre sí.

**Integración:** `ObservadorReloj` es una interfaz nueva respecto a las clases finales. `Reloj` mantiene además los métodos por proceso (`enviarRecurrentes`, etc.) que invocan el trabajo de cada gestor.

### PD-03 — Factory Method: Notificación

**Contexto y trazabilidad:** Una notificación es un correo o un WhatsApp para un cliente, o un aviso interno para la bandeja de un empleado. Requisitos: NOT-01, ENV-01, ENV-02.

**Problema de diseño:** Quien necesita avisar (cobros, aprobaciones, incidencias) solo quiere comunicar un evento. Sin fábrica, cada gestor repetiría un condicional por tipo y quedaría acoplado a `CorreoElectronico`, `WhatsApp` y `NotificacionInterna`.

**Intención y justificación:** Un método de fábrica concentra en un solo punto la decisión de qué subclase crear. Es la variante parametrizada: recibe `Tipo_Notificacion` y devuelve `Notificacion`. La variante clásica, con un creador por producto, no aporta nada porque las tres subclases se crean con los mismos datos básicos.

**Participantes:**

| Rol del patrón | Clase/interfaz concreta | Responsabilidad |
| :---- | :---- | :---- |
| Creador | `GestorNotificaciones` | `registrarNotificacion(tipo, asunto, texto, detalle, archivo)` y el método de fábrica privado `crearNotificacion(tipo, ...)`. |
| Producto | `Notificacion` | Clase abstracta con `asunto`, `texto`, `fecha`, `usuarioResponsable` y `detalle`. |
| Producto concreto | `CorreoElectronico`, `WhatsApp`, `NotificacionInterna` | Cada uno con sus datos propios (correos, teléfonos, receptor y leída). |

**Estructura:** `Factory_Notificacion`.

**Comportamiento:** Un gestor llama a `registrarNotificacion`; esta llama a `crearNotificacion(tipo, ...)`, guarda el resultado con `RepositorioNotificacion.agregar` y, si es externa, la envía con `enviarNotificacion`. El envío queda registrado como movimiento (`EnvioComunicacion`). Ver `Secuencia_emision_factura`.

**Consecuencias:** Un canal nuevo se añade como una subclase y una línea en la fábrica, sin modificar a los gestores que notifican. Como coste, la fábrica conoce todas las subclases.

**Integración:** En la Entrega 2 el creador era `GestorTareas.crearNotificacion`; con las clases finales pasa a `GestorNotificaciones`.

### PD-04 — Factory Method: Movimiento

**Contexto y trazabilidad:** El sistema registra catorce tipos de movimiento (altas y bajas, asignaciones, facturas, cobros, cierres de periodo, auditoría…). Requisitos: AUD-01, PRO-02.

**Problema de diseño:** Si cada gestor creara los movimientos con `new` y completara los datos, todos conocerían las catorce subclases. La auditoría dejaría de tener un único punto de registro.

**Intención y justificación:** La fábrica concentra la creación en `GestorMovimientos`; los demás gestores solo indican el tipo. Refuerza la auditoría no editable (AUD-01): `RepositorioMovimiento` solo ofrece `agregar` y `buscar`, sin actualizar ni eliminar.

**Participantes:**

| Rol del patrón | Clase/interfaz concreta | Responsabilidad |
| :---- | :---- | :---- |
| Creador | `GestorMovimientos` | `registrarMovimiento(tipo, usuario)`, método de fábrica privado `crearMovimiento(tipo, usuario)` y `registrarAuditoria(...)`. |
| Producto | `Movimiento` | Clase abstracta con `idMovimiento`, `fecha`, `encargado` y `detalle`. |
| Producto concreto | Las 14 subclases | `EnvioComunicacion`, `RegistrarAuditoria`, `ImportacionCSV`, `CierrePeriodoAdministrativo`, `AltaBajaCliente`, `AltaBajaEmpleado`, `AsignacionDesasigancionCliente`, `AsignacionDesasignacionContacto`, `GeneracionFactura`, `RectificacionFactura`, `GeneracionInforme`, `AplicarExcepcionComercial`, `RegistroCobro`, `RegistroTarea`. |

**Estructura:** `Factory_Movimiento`.

**Comportamiento:** Una operación relevante termina y el gestor llama a `registrarMovimiento(tipo, usuario)`. La fábrica crea la subclase con la fecha y el encargado, y se guarda con `RepositorioMovimiento.agregar`. Para la auditoría hay `registrarAuditoria(factura, registro, tipoAccion, valorAnterior, valorNuevo)`. Ver `Secuencia_emision_factura`.

**Consecuencias:** Un tipo de movimiento nuevo es una subclase más y una línea en la fábrica. Como coste, con catorce tipos la fábrica es larga.

**Integración:** Al enum `TipoMovimiento` le falta el valor de `AsignacionDesasignacionContacto` (pendiente de que Rubén lo corrija en el diagrama de clases).

### PD-05 — Factory Method: Tarea

**Contexto y trazabilidad:** Cinco tipos de tarea: `DelegacionTemporal`, `RevisionAnual` (ejecutor sistema), `DisputaDeuda`, `IncidenciaFacturacion`, `SolicitudAprobacion` (ejecutor usuario). Requisitos: NOT-02, TAR-02, REC-02.

**Problema de diseño:** Cada tipo necesita datos distintos (la incidencia lleva tipo y comentarios; la disputa, motivo y fecha de revisión). Con un solo constructor habría atributos nulos o un `switch` por tipo en cada gestor.

**Intención y justificación:** La fábrica de `GestorTareas` crea la subclase correcta y deja la lista de pendientes homogénea, porque todas son `Tarea`.

**Participantes:**

| Rol del patrón | Clase/interfaz concreta | Responsabilidad |
| :---- | :---- | :---- |
| Creador | `GestorTareas` | `crearTarea(tipo)`, método de fábrica privado `fabricarTarea(tipo)` y `abrirIncidencia(cliente, factura)`. |
| Producto | `Tarea` | Clase abstracta con `estado`, `fechaCreacion`, `fechaAplazada`, `fechaFin`, `ejecutor`, `resolver(usuario)` y `aplazar(fecha)`. |
| Producto concreto | Las 5 subclases | Cada una con sus datos propios. |

**Estructura:** `Factory_Tarea`.

**Comportamiento:** Un proceso o pantalla pide la tarea con `crearTarea(tipo)`; `fabricarTarea` devuelve la subclase con el ejecutor ya fijado, se guarda con `RepositorioTareas.agregar` y aparece en las tareas pendientes. `resolverTarea` y `aplazar` funcionan igual para todas.

**Consecuencias:** Un tipo de tarea nuevo es una subclase más y una línea en la fábrica. `abrirIncidencia` queda aparte porque la incidencia lleva cliente y factura.

**Integración:** Cambia respecto a la Entrega 2: `atenderTarea` pasa a `resolverTarea`, y `crearTarea` ya no recibe un mapa de datos.

### PD-06 — Singleton: AjustesSistema

**Contexto y trazabilidad:** `AjustesSistema` centraliza los parámetros globales de negocio (IVA, serie de facturación, plazo de vencimiento, días hasta recordatorio, umbrales de aprobación, margen del patrón de importe, antigüedad máxima de reaperturas), los `Festivo` y los `AjusteSistemaPuntual` propuestos o vigentes. Requisitos: CFG-01, APR-01, REC-01, PRO-01. Casos de uso: CU-11, CU-14, CU-18, CU-27.

**Problema de diseño:** Si cada gestor mantuviera su propia copia de los ajustes o pudiera instanciar `AjustesSistema`, un cambio de umbral de aprobación, de IVA o de festivos dejaría a unos módulos operando con valores antiguos y a otros con los nuevos, y `siguienteNumeroSerie()` podría emitir números de factura duplicados.

**Intención y justificación:** Singleton garantiza una única fuente de verdad y un único contador de serie de facturación accesibles desde cualquier gestor o guarda. Se prefiere a pasar un objeto de configuración por todos los constructores porque la configuración es transversal y la unicidad debe imponerla la propia clase.

**Participantes:**

| Rol del patrón | Clase/interfaz concreta | Responsabilidad |
| :---- | :---- | :---- |
| Singleton | `AjustesSistema` | Atributo estático `instancia`, constructor privado, `obtenerInstancia()`. Expone `obtener(clave)`, `proponerCambio(clave, valor, usuario)`, `esLaborable(fecha)` y `siguienteNumeroSerie()`. |
| Entidades contenidas | `AjusteSistemaPuntual`, `Festivo` | Parámetros versionados con fecha de efecto/estado (`VIGENTE`, `PENDIENTE`, `RECHAZADA`) y días festivos. |
| Clientes | `GestorSistema`, `GestorAprobaciones`, `GestorSuscripciones`, `Reloj`, `AutenticadorValidador` | Consultan umbrales, plazos, festivos o proponen cambios sobre la instancia única. |

**Estructura:** `Singleton_AjustesSistema` y el diagrama de la capa de patrones (`Diagrama_patrones_enfocado`).

**Comportamiento:** Cuando `AutenticadorValidador` comprueba si un importe supera el umbral de `Administrador`, o cuando `GestorSistema` propone un cambio de ajuste, todos acceden a `AjustesSistema.obtenerInstancia()` y leen el mismo estado. Ver `Secuencia_solicitud_aprobacion`.

**Consecuencias:** Asegura coherencia de parámetros y unicidad en la serie de facturación. Como coste, introduce estado global compartido: en pruebas unitarias requiere reiniciar los valores o inyectar un perfil de prueba.

**Integración:** Ya figuraba como `<<singleton>>` en el diagrama de clases final. Respecto al borrador del Bloque 2 de la Entrega 2, `obtener(clave)` devuelve ahora `AjusteSistemaPuntual`, se añaden `proponerCambio(...)` y `siguienteNumeroSerie()`, y los festivos se modelan explícitamente como `Festivo` agregados en `AjustesSistema`. La otra clase Singleton del Bloque 2 (`Reloj`) se documenta por separado en PD-01.

### PD-07 — Specification: Filtro\<T\>

**Contexto y trazabilidad:** Las pantallas de trabajo, facturación, cobros y auditoría necesitan consultar listados filtrados por cliente, factura, responsable, rango de fechas, estado, importe o tipo. Requisitos: PAG-02, PAG-03, APR-02, DAS-01, AUD-01. Casos de uso: CU-19, CU-20, CU-21, CU-22, CU-28.

**Problema de diseño:** Si los gestores cargaran tablas completas y filtraran en memoria, o si los repositorios ofrecieran un método distinto por cada combinación de criterios (`buscarPorClienteYEstado`, `buscarPorFechaYTipo`...), el código se llenaría de condicionales y cada criterio nuevo obligaría a modificar tanto al gestor como al repositorio.

**Intención y justificación:** Specification encapsula cada criterio de búsqueda en un objeto que implementa `Filtro<T>` con `aplicarFiltro(T) : boolean`. Los gestores construyen o reciben una lista de especificaciones y se la pasan al repositorio, que las evalúa de forma uniforme. Cumple el principio abierto/cerrado: añadir un nuevo criterio de filtrado no obliga a cambiar la firma de `Repositorio<T>`.

**Participantes:**

| Rol del patrón | Clase/interfaz concreta | Responsabilidad |
| :---- | :---- | :---- |
| Specification | `Filtro<T>` | Interfaz genérica con `aplicarFiltro(entidad : T) : boolean`. |
| ConcreteSpecification | `FiltroClientes`, `FiltroFacturas`, `FiltroMovimientos`, `FiltroTareas`, `FiltroInformes`, `FiltroEmpleados`, `FiltroNotificacion` | Encapsulan los atributos de búsqueda concretos de cada entidad y evalúan si un candidato cumple el criterio. |
| Contexto / Cliente | `GestorMovimientos`, `GestorTareas`, `GestorFacturas`, `GestorClientes`, `GestorInformes`, `GestorEmpleados`, `GestorNotificaciones`, `GestorSistema` | Construyen, gestionan o reciben listas de `Filtro<T>` y las pasan al repositorio correspondiente. |
| Evaluador | `Repositorio<T>` y sus implementaciones | Recibe `List<Filtro<T>>` en `buscarPorFiltrado(...)` / `buscarFiltrado(...)` y devuelve solo las entidades que satisfacen todos los filtros. |

**Estructura:** `Specification_Filtro` y el diagrama de la capa de patrones (`Diagrama_patrones_enfocado`).

**Comportamiento:** El usuario o un gestor crea uno o varios filtros concretos (por ejemplo, `FiltroMovimientos` con cliente, factura y tipo) e invoca `GestorMovimientos.recuperarMovimientos(listaFiltros)`. El gestor valida permisos y delega en `RepositorioMovimiento.buscarPorFiltrado(listaFiltros)`, que evalúa `aplicarFiltro(...)` sobre los candidatos. Ver `Secuencia_consulta_filtrada`.

**Consecuencias:** Desacopla la definición de criterios de los gestores y repositorios, permite combinar múltiples filtros en una lista y facilita probar cada criterio de forma aislada. Como coste, añade una clase concreta por entidad filtrable y requiere traducir los filtros a consultas de base de datos si se quiere evitar cargar registros innecesarios.

**Integración:** Ya existe en el diagrama de clases final. Respecto al documento inicial del Bloque 2, `Filtro<T>` sustituye `criterios()`/`orden()` por el contrato predicado `aplicarFiltro(T) : boolean`, y se amplía de dos implementaciones (`FiltroMovimientos`, `FiltroTareas`) a las siete del sistema completo.

### PD-08 — Repository: Repositorio\<T\> y RepositorioSobreescritura\<T\>

**Contexto y trazabilidad:** Todos los gestores del sistema necesitan persistir y recuperar entidades de dominio (clientes, facturas, tareas, empleados, movimientos, notificaciones e informes), distinguiendo entre entidades mutables y registros de auditoría no editables. Requisitos: SUB-01, PAG-01, PAG-03, AUD-01, PRO-02. Casos de uso: CU-08, CU-11, CU-14, CU-20, CU-21, CU-28.

**Problema de diseño:** Si cada gestor escribiera consultas SQL o accediera directamente al ORM, la lógica de negocio quedaría acoplada al motor de persistencia, el CRUD se duplicaría y cualquier gestor podría modificar o borrar registros de auditoría por error. Además, las pruebas unitarias de los gestores exigirían una base de datos real.

**Intención y justificación:** Repository aísla la capa de control detrás de contratos uniformes de colección. La separación en dos interfaces —`Repositorio<T>` (solo alta y consulta) y `RepositorioSobreescritura<T>` (que añade actualización y borrado)— aplica segregación de interfaces y refuerza por diseño la inmutabilidad (append-only) exigida por AUD-01 para movimientos, notificaciones e informes.

**Participantes:**

| Rol del patrón | Clase/interfaz concreta | Responsabilidad |
| :---- | :---- | :---- |
| Repository (base append-only) | `Repositorio<T>` | Define `agregar(entidad)`, `buscarPuntual(idEntidad)` y `buscarPorFiltrado(listaFiltros)`. |
| Repository mutable | `RepositorioSobreescritura<T>` | Extiende `Repositorio<T>` añadiendo `actualizar(idEntidad, entidad)`, `eliminarPuntual(idEntidad)` y `eliminarFiltrado(filtros)`. |
| ConcreteRepository (append-only) | `RepositorioMovimiento`, `RepositorioNotificacion`, `RepositorioInforme` | Implementan solo `Repositorio<T>`: permiten añadir y consultar, impidiendo editar o borrar trazas históricas. |
| ConcreteRepository (CRUD) | `RepositorioCliente`, `RepositorioFacturas`, `RepositorioTareas`, `RepositorioEmpleado` | Implementan `RepositorioSobreescritura<T>` para entidades con ciclo de vida mutable. |
| Clientes | `GestorMovimientos`, `GestorTareas`, `GestorFacturas`, `GestorClientes`, `GestorEmpleados`, `GestorNotificaciones`, `GestorInformes` | Dependen de los contratos de repositorio sin conocer la tecnología de almacenamiento. |

**Estructura:** `Repository_Repositorio` y el diagrama de la capa de patrones (`Diagrama_patrones_enfocado`).

**Comportamiento:** Al resolver una solicitud, `GestorAprobaciones` persiste el cambio en `RepositorioTareas.actualizar(...)` (repositorio mutable) y delega en `GestorMovimientos`, que registra la auditoría con `RepositorioMovimiento.agregar(...)` (repositorio append-only). Ver `Secuencia_solicitud_aprobacion` y `Secuencia_consulta_filtrada`.

**Consecuencias:** Permite sustituir el almacenamiento o usar repositorios en memoria en pruebas sin tocar los gestores, y evita escrituras destructivas en auditoría a nivel de interfaz. Como coste, añade una capa de indirección y requiere mantener coherente la nomenclatura entre implementaciones (`buscarPorFiltrado` vs `buscarFiltrado` en algunas clases del diagrama final).

**Integración:** Ya existe en el diagrama de clases final. Respecto al documento inicial del Bloque 2, `Repositorio<T>` se divide en `Repositorio<T>` y `RepositorioSobreescritura<T>`, y los repositorios propuestos inicialmente (`RepositorioSuscripciones`, `RepositorioCobros`) se unifican en los siete repositorios finales (las suscripciones se gestionan asociadas a `Cliente` y los cobros/conciliaciones a través de `Factura` y `Movimiento`).

### PD-09 — Static Guard: AutenticadorValidador

**Contexto y trazabilidad:** Antes de ejecutar operaciones sensibles (iniciar sesión, consultar o modificar datos de un cliente, emitir facturas, aprobar excepciones económicas, importar CSV o atender consultas API) el sistema debe comprobar credenciales, permisos por rol/cartera, umbrales económicos y validez sintáctica de los datos. Requisitos: APR-01, APR-02, SEG-03, USU-04, AUD-01. Casos de uso: CU-01, CU-11, CU-27, CU-28.

**Problema de diseño:** Repetir `if (!usuario.tienePermiso(...))` o validaciones de NIF, correo, contraseña y umbral en cada gestor dispersa las reglas de seguridad, provoca inconsistencias cuando cambia un criterio y aumenta el riesgo de olvidar una comprobación en un nuevo caso de uso. Instanciar un servicio con estado añadiría acoplamiento y problemas de concurrencia innecesarios.

**Intención y justificación:** Static Guard concentra todas las precondiciones transversales de seguridad y validación en una clase sin estado (`<<static>>`). Cada gestor (y el `ProxyRepositorioFacturas`) invoca la guarda antes de modificar el dominio; si la guarda devuelve `false`, la operación se aborta sin producir efectos secundarios.

**Participantes:**

| Rol del patrón | Clase/interfaz concreta | Responsabilidad |
| :---- | :---- | :---- |
| Static Guard | `AutenticadorValidador` (`<<static>>`) | Sin estado mutable. Expone `verificarCredenciales`, `comprobarPermisos`, `validarImporteEnUmbral`, `validarCorreo`, `validarPassword`, `validarNIF`, `validarCSV`, `validarDatosFiscales` y `validarConsultaAPI`. |
| Configuración consultada | `AjustesSistema` | Proporciona los umbrales vigentes (`umbralAprobacion`, `umbralDeFacturaPuntualAlta`) a `validarImporteEnUmbral`. |
| Clientes | `GestorAcceso`, `GestorFacturas`, `GestorAprobaciones`, `GestorSistema`, `GestorMovimientos`, `ProxyRepositorioFacturas` | Invocan la guarda al inicio del caso de uso antes de leer o modificar entidades. |

**Estructura:** `StaticGuard_AutenticadorValidador` y el diagrama de la capa de patrones (`Diagrama_patrones_enfocado`).

**Comportamiento:** Al intentar aprobar una solicitud, `GestorAprobaciones` llama primero a `AutenticadorValidador.comprobarPermisos(usuario, cliente)` y después a `validarImporteEnUmbral(admin, valorSolicitado)`. La guarda consulta `AjustesSistema.obtenerInstancia().obtener("umbralAprobacion")` y devuelve `false` si la operación debe escalarse a `SuperAdministrador`. Ver `Secuencia_solicitud_aprobacion` y `Secuencia_consulta_filtrada`.

**Consecuencias:** Centraliza la política de permisos y validaciones en un único punto seguro para uso concurrente. Como coste, al ser métodos estáticos resulta más difícil sustituir la guarda por un doble en pruebas unitarias salvo que se envuelva tras una interfaz o se use un entorno de pruebas controlado.

**Integración:** Ya figura como `<<static>>` en el diagrama de clases final. Respecto al documento inicial del Bloque 2, `comprobarPermiso(usuario, operacion, cliente)` pasa a `comprobarPermisos(usuario, cliente)`, `validarImporteEnUmbral()` recibe ahora `(Administrador, double)` y se consolidan en la misma guarda las validaciones de credenciales y formato (`validarNIF`, `validarCSV`, `validarDatosFiscales`, `validarConsultaAPI`).

### PD-10 — Template Method: Tarea

**Contexto y trazabilidad:** La bandeja de trabajo gestiona cinco tipos de tareas con ciclo de vida común (`PENDIENTE` → `ATENDIDA`, con posibilidad de aplazamiento) pero reglas de resolución distintas: `SolicitudAprobacion`, `RevisionAnual`, `DisputaDeuda`, `IncidenciaFacturacion` y `DelegacionTemporal`. Requisitos: TAR-02, APR-02, REC-02, NOT-02. Casos de uso: CU-09, CU-11, CU-19, CU-22.

**Problema de diseño:** Modelar todas las tareas en una única clase con un enumerado de tipo obligaría a mantener decenas de atributos opcionales nulos (motivo de disputa, tarifa propuesta, comentarios de incidencia, aprobador...) y a repetir bloques `switch (tipo)` en `GestorTareas` cada vez que se resuelve o aplaza una tarea.

**Intención y justificación:** La clase abstracta `Tarea` fija el esqueleto común del ciclo de vida (`estado`, `fechaCreacion`, `fechaAplazada`, `fechaFin`, `ejecutor`, y las operaciones `resolver(...)` y `aplazar(fecha)`), mientras cada subclase concreta especializa su resolución y aporta sus pasos y datos propios (`aprobar`/`rechazar`, `mantener`, `cerrar`/`congelarRecordatorios`, `activar`/`revocar`/`caducar`, `cambiarEstado`/`asignar`). Así `GestorTareas` opera polimórficamente sobre `Tarea` sin condicionales por tipo. Este mismo principio de especialización polimórfica se aplica a la jerarquía `Movimiento` (véase PD-04).

**Participantes:**

| Rol del patrón | Clase/interfaz concreta | Responsabilidad |
| :---- | :---- | :---- |
| Clase abstracta | `Tarea` | Define atributos y contrato común del ciclo de vida (`resolver(usuario)`, `aplazar(fecha)`). |
| Clases concretas | `SolicitudAprobacion`, `RevisionAnual`, `DisputaDeuda`, `IncidenciaFacturacion`, `DelegacionTemporal` | Implementan su resolución específica y encapsulan los datos y pasos propios de cada caso de uso. |
| Cliente | `GestorTareas`, `GestorAprobaciones`, `GestorCobros` | Tratan las tareas pendientes de forma homogénea mediante la abstracción `Tarea`. |

**Estructura:** `TemplateMethod_Tarea` y el diagrama de la capa de patrones (`Diagrama_patrones_enfocado`).

**Comportamiento:** Cuando se aprueba una `SolicitudAprobacion` o se atiende una tarea desde `GestorTareas.resolverTarea(tarea)`, se invoca el método polimórfico `resolver(...)` de la subclase concreta, que ejecuta su lógica particular y cierra el estado de la tarea antes de persistirla en `RepositorioTareas`. Ver `Secuencia_solicitud_aprobacion`.

**Consecuencias:** Elimina atributos nulos y sentencias `switch` por tipo, y permite incorporar nuevos tipos de tarea añadiendo una subclase sin tocar `GestorTareas`. Como coste, obliga a mantener consistente la firma de `resolver` entre subclases (en el diagrama final `RevisionAnual` y `DisputaDeuda` declaran `resolver()` sin parámetro mientras `Tarea` y el resto reciben `Usuario`, detalle menor a homogeneizar en implementación).

**Integración:** Ya existe en el diagrama de clases final. Respecto al documento inicial del Bloque 2, `atender(usuario)` pasa a `resolver(usuario)`, `GestorTrabajo` se consolida como `GestorTareas`, y se integran las subclases `IncidenciaFacturacion` y `DelegacionTemporal` junto con `RevisionAnual`, `SolicitudAprobacion` y `DisputaDeuda`.

### PD-11 — Gestor Usuarios: Factory Method en la creación de usuarios

**Contexto y trazabilidad:**

- **Entidades/componentes:** Creación de cuentas en `GestorAcceso.crearUsuario(correo, password, rol)` y al paquete `ClasesEmpleados` (Usuario, Usuario\_Operativo, Administrador, SuperAdministrador).  
- **Casos de uso:** Correspondencia con `CU-02` (crear o invitar empleados, con la rama de reactivación de cuentas desactivadas) y `CU-02.5` (desactivar empleados).  
- **Requisitos:** `USU-01, USU-02, RNC-01, RNC-02, RNC-03, RNC-11.`  
- **Extras:** `RepositorioEmpleado, AltaBajaEmpleado, Movimiento.`

En `CU-02, GestorAcceso` valida con `AutenticadorValidador,` comprueba duplicados, crea el usuario, lo guarda y reguera el movimiento. Este patrón solo afecta al paso de crear.

**Problema de diseño:** TurbineH distingue un total de tres roles con una jerarquía bien definida: `Usuario Operativo, Administrador y Superadministrador.`

Cada uno es una clase distinta, con atributos propios: `cartera de clientes, umbral de aprobación`, etc. Una solución directa sería que `GestorAcceso.crearUsuario` recibiera el rol y decidiera con un *switch* qué clase instanciar, pero esto tiene tres problemas:

* El gestor, que debería ocuparse de las reglas del alta (*dominio, correo único, cuentas desactivadas, registro del movimiento*), quedaría acoplado a todas las clases concretas de usuario.  
* Cada rol nuevo obligaría a modificar un método ya probado y que ya funciona.  
* Las reglas del alta, que son iguales para todos, quedarían mezcladas con la decisión de qué crear, que cambia por rol.

**Intención y justificación:** Para solucionar los problemas ya mencionados y poder aportar una implementación mantenible y escalable, se ha optado por utilizar un `Factory Method.`

De esta forma, se separa lo que es común a todas las altas de lo que cambia según el rol. `CreadorUsuario` define `crearCuenta,` que hace la inicialización común y llama al método fábrica `instanciarUsuario`. Luego, cada creador concreto lo implementa devolviendo el usuario con su rol.

Con ello **se favorece el principio abierto/cerrado**, porque añadir un rol no modifica el proceso de alta, y se reduce el acoplamiento del gestor con las clases concretas. La alternativa sencilla, el *switch*, sería más corta, pero concentra los cambios en un único método crítico.

Para la creación, `GestorAcceso` conoce solo a `CreadorUsuario`. El patrón no elimina la elección del creador según el rol, sino que la desplaza a un único punto, `GestorAcceso`, y la saca de la lógica de creación.&nbsp;

Por otro lado, es importante tener en cuenta que TurbineH, aunque se trate hoy en día de una empresa pequeña, se encuentra en pleno crecimiento, por lo tanto, los roles pueden cambiar, tanto en número como en comportamiento. Entonces, se considera viable asumir algunas clases pequeñas a cambio de que la posible futura ampliación del sistema sea fácil y, sobre todo, que una modificación en una clase no conlleve cambios en otras.

**Participantes:**

| Rol del patrón | Clase / Interfaz concreta | Responsabilidad |
| :---- | :---- | :---- |
| Creator | `CreadorUsuario` (abstracta) | Declara el método fábrica `instanciarUsuario` y define `crearCuenta`, que lo usa y fija locomún a todo rol. |
| ConcreteCreator | `CreadorUsuarioOperativo` | Implementa `instanciarUsuario` devolviendo un `Usuario_Operativo`. |
| ConcreteCreator | `CreadorAdministrador` | Implementa `instanciarUsuario` devolviendo un `Administrador` |
| ConcreteCreator | `CreadorSuperAdministrador` | Implementa `instanciarUsuario`, devolviendo un `SuperAdministrador`; se usa en el alta inicial del sistema y en el cambio de rol, no en `CU-02`. |
| Product | `Usuario` (abstracta) | Define lo común a toda cuenta: autenticación, cambio de contraseña,estado y `puedeAccederA` |
| ConcreteProduct | `Usuario_Operativo` | Cartera de clientes asignados; solo accede a ellos |
| ConcreteProduct | `Administrador` | AccesoGlobal. Aprueba hasta su `umbralAprobacion` |
| ConcreteProduct | `SuperAdministrador` | Gestiona ajustes, series y tarifas y aprueba por encima del umbral. |

Estructura:&nbsp;

`Factory_Usuario` (`../diagrams/patrones/Factory_Usuario.png`; fuente `../sources/patrones/Factory_Usuario.puml`).&nbsp;

* `CreadorUsuario`(abstracta) con `crearCuenta` y el método de fábrica abstracto `instanciarUsuario` y sus tres hijos concretos  
* Las dependencias de cada creador con su producto (instancia), y de `CreadorUsuario` con `Usuario` (crea)`.`  
* `GestorAcceso` como cliente, que usa `CreadorUsuario` y el enum `Rol.`  
* `Usuario` abstracta y sus tres subclases

**Comportamiento:** Tengamos el escenario en el que el administrador da de alta a una nueva empleada, Lucía, con rol de usuario operativo `(CU-02)`:&nbsp;

1. El administrador accede a la pantalla de registro de empleados e introduce el correo corporativo de Lucía y una contraseña inicial. La interfaz envía los datos a `GestorAcceso.crearUsuario`.  
2. `GestorAcceso` pide a `AutenticadorValidador` que compruebe que el administrador tiene permiso para crear usuarios (`comprobarPermiso`). Después valida el formato y el dominio del correo (`validarCorreo`) y el formato de la contraseña (`validarPassword`). Si el correo no existe o su dominio no es el autorizado, la operación se cancela, se muestra el mensaje de error correspondiente y no se crea nada.  
3. `GestorAcceso` busca el correo en el repositorio de empleados. Si ya pertenece a una cuenta registrada y activa, la operación se cancela con el aviso de que el correo ya está registrado.  
4. Si el correo no existe, o pertenece a una cuenta desactivada, el sistema pide al administrador que elija el rol del nuevo empleado (Usuario Operativo o Administrador). El administrador elige *«Usuario Operativo»*.  
5. Si el correo era de una cuenta desactivada, no se llama a ningún creador: se invoca `reactivar()` sobre la cuenta existente, que recupera el historial de movimientos del empleado, y el flujo continúa en el paso 8\. Sus clientes no se reasignan por defecto.  
6. En el caso de una cuenta nueva, `GestorAcceso` convierte el rol elegido en el creador correspondiente y llama a `crearCuenta(correo, password)`. Este es el punto donde interviene el patrón.  
7. `crearCuenta`, definida en `CreadorUsuario`, invoca al método fábrica `instanciarUsuario(correo)`. El `CreadorUsuarioOperativo` lo implementa devolviendo un `Usuario_Operativo` con ese correo y sin clientes asignados. A continuación, `crearCuenta` completa lo que es común a cualquier rol: establece el estado *ACTIVADO*, asigna la fecha de alta actual, guarda el hash de la contraseña (nunca la contraseña en claro) e inicializa el último acceso. Devuelve a `GestorAcceso` un `Usuario` ya listo.  
8. `GestorAcceso` guarda la cuenta en el repositorio de empleados y registra el alta como movimiento (alta de usuario, con el empleado afectado y el administrador que la realizó) y en la auditoría del sistema. Por último, informa a la interfaz, que confirma el alta al administrador.

Si el administrador cancela antes de elegir el rol, no se invoca ningún creador y no se crea ninguna cuenta. Si el nuevo empleado fuese Administrador, el escenario sería idéntico, salvo en los pasos 6 y 7: se elegiría el `CreadorAdministrador,` que devolvería un `Administrador` con su umbral de aprobación inicial. `GestorAcceso, crearCuenta` y la validación no cambian.

Los diagramas de secuencia utilizados: `CU-02, CU-02.5.`

**Consecuencias:**

#### Beneficios

* **Inicialización común en un solo sitio:** El estado inicial, la fecha de alta y el hash de la contraseña se establecen en `crearCuenta`, así que ningún rol puede olvidarse de ellos ni tratarlos de forma distinta.  
* **Menor acoplamiento:** `GestorAcceso` solo conoce a `CreadorUsuario` y no necesita saber cómo se construye cada tipo de usuario.  
* **Estado inicial propio por rol:** Cada creador concreto decide lo suyo (cartera vacía en el usuario operativo, umbral inicial en el administrador) sin afectar a los demás.  
* **Extensibilidad:** ver el cambio futuro más abajo.

#### Costes

* **Más clases:** Se añaden cuatro clases, tres de ellas muy pequeñas, frente a un switch de unas pocas líneas que habría resuelto el caso actual.  
* **La elección del creador se desplaza, no desaparece:** `GestorAcceso` sigue decidiendo qué creador usar según el rol, aunque ahora es el único lugar donde ocurre.  
* **SuperAdministrador sin elementos propios:** No tiene atributos ni operaciones. Se mantiene como clase para conservar la jerarquía de roles y su creador, y permitir ampliarlo sin modificar el resto.  
* **CreadorSuperAdministrador fuera del flujo habitual.** El CU-02 ofrece solo los roles Administrador y Usuario Operativo, por lo que este creador se usa únicamente en el alta inicial del sistema y en el cambio de rol.

*Cambio futuro que facilita*: si Turbine incorpora un nuevo rol, por ejemplo un auditor con acceso de solo consulta, bastaría con añadir una subclase de `Usuario` y un `CreadorAuditor` que la instancie. `crearCuenta` y los creadores existentes no se modificarían, y solo habría que añadir la correspondencia del nuevo rol en `GestorAcceso.&nbsp;`

**Integración:**

* *Modelo global:* `Diagrama_final_con_patrones` (paquete `ClasesEmpleados`)&nbsp;  
* *Cambios respecto a la Entrega 2:*  
  * Se añade al diagrama de clases la jerarquía `CreadorUsuario (con CreadorUsuarioOperativo, CreadorAdministrador y CreadorSuperAdministrador)` y la dependencia de `GestorAcceso` hacia `CreadorUsuario`.  
  * En la secuencia del `CU-02,` el mensaje en el que `GestorAcceso` crea directamente el `Usuario` se sustituye por la elección del creador según el rol y la llamada a `crearCuenta`.  
  * `Usuario, Usuario_Operativo, Administrador, SuperAdministrador` y el resto de `GestorAcceso` se mantienen sin cambios.

### PD-12 — Gestor Acceso \- Facade

**Contexto y trazabilidad:** `Facade_GestorAcceso` (`../diagrams/patrones/Facade_GestorAcceso.png`; fuente `../sources/patrones/Facade_GestorAcceso.puml`)&nbsp;

- **Entidades/componentes:** `GestorAcceso` y las clases que coordina: `Usuario, AsignacionCliente, DelegacionTemporal, AutenticadorValidador, GestorMovimientos.`  
- **Casos de uso:** `CU-01` (inicio de sesión), `CU-01.5` (cierre de sesión), `CU-02 y CU-02.5` (crear y desactivar empleados) y `CU-03 y CU-03.5` (asignar y quitar asignaciones de clientes, incluidas la migración masiva y la delegación temporal)  
- **Requisitos:** `USU-01, USU-02, USU-03, RNC-01 y RNC-02.`

**Problema de diseño:** En la práctica, cada operación de acceso involucra a varias clases. Asignar un cliente a un usuario exige buscar al usuario destino, consultar el límite de clientes por usuario, cerrar la asignación vigente, crear la nueva, guardar el cliente y registrar el movimiento y la auditoría.

Entonces, sin una fachada, cada pantalla (`VentanaLoginCierre, FichaCliente`, las interfaces de administrador y superadministrador) y el propio `Reloj` tendrían que conocer a todas esas clases y repetir la secuencia. Es decir, tenemos un laberinto de pantallas y navegación amplio y confuso.

Además, son cuatro los diagramas de secuencia que comparten esas operaciones: `CU-02.5` reutiliza la migración de cartera y `CU-03.5` reutiliza la asignación.

En el caso de que optáramos por una solución directa, las reglas (límites, permisos, registro) se duplicarían y un cambio en cualquiera obligaría a tocar muchas pantallas.&nbsp;

**Intención y justificación:** El patrón Facade ofrece una interfaz única y sencilla a un subsistema formado por varias clases.

`GestorAcceso` expone operaciones de alto nivel (`iniciarSesion, asignarCliente, delegarTemporal`, etc.) y oculta cómo se coordinan por dentro. Entonces, se termina favoreciendo el bajo acoplamiento, dado que las interfaces solo conocerán a la fachada, y la encapsulación del subsistema, ya que las reglas quedarán en un único sitio.

La alternativa sencilla sería que cada pantalla invocara directamente a las clases del subsistema, pero eso duplicaría la orquestación, disminuyendo la funcionalidad y el rendimiento del sistema.

Por otro lado, aunque todos los gestores del sistema coordinan clases, este puede justificarse como Facade porque agrupa un subsistema concreto (sesión, cuentas y carteras de clientes) y lo presenta como un único punto de entrada a los demás componentes.&nbsp;

**Participantes:**

| Rol del patrón | Clase / Interfaz concreta | Responsabilidad |
| :---- | :---- | :---- |
| Facade | `GestorAcceso` | Expone las operaciones de sesión, cuentas, asignaciones y delegaciones, y coordina el subsistema. |
| Subsistema | `Usuario` | Autenticación, estado de la cuenta y acceso a clientes |
| Subsistema | `AsignacionCliente` | Registra qué usuario lleva cada cliente, con fechas y motivo |
| Subsistema | `DelegacionTemporal` | Cesión temporal de un cliente con fecha de caducidad |
| Subsistema | `AutenticadorValidador` | Comprueba permisos y valida correos y contraseñas |
| Subsistema | `GestorMovimientos` | Registro de movimientos y auditoría; límite de clientes por usuario |
| Client | `VentanaLoginCierre, FichaCliente, interfaces de AD/SA` | Piden las operaciones a la fachada |
| Client | `Reloj` | Dispara el cierre por inactividad y la devolución de delegaciones caducadas. |

&nbsp;

**Estructura:** `Facade_GestorAcceso` (`../diagrams/patrones/Facade_GestorAcceso.png`; fuente `../sources/patrones/Facade_GestorAcceso.puml`).&nbsp;&nbsp;

En el diagrama se muestra el Facade `GestorAcceso` con sus operaciones, el subsistema agrupado, y las dependencias de la fachada con cada una de sus clases. Los clientes aparecen en la nota y `Reloj` como clase.

**Comportamiento:**

Un administrador reasigna el cliente «Acme» a la usuaria operativa Lucía (CU-03).

1. En `FichaCliente`, el administrador indica el usuario destino y confirma. La pantalla llama solo a `GestorAcceso.asignarCliente(cliente, usuario)`.  
2. `GestorAcceso` busca a Lucía en el repositorio de usuarios y consulta en los ajustes del sistema el límite de clientes por usuario.  
3. Si el usuario no es válido, o Lucía superaría su límite, `GestorAcceso` responde con el rechazo y la pantalla muestra el aviso. Nada se modifica.  
4. Si es válido, cierra la asignación vigente de «Acme» (fechaFin), crea una nueva `AsignacionCliente` con motivo de reasignación y guarda el cliente. Las responsabilidades de la asignación anterior pasan a la nueva.  
5. `GestorAcceso` registra el movimiento y la auditoría en `GestorMovimientos` y confirma. La ficha muestra a Lucía como responsable.

Reafirmando la justificación ya realizada para la elección del patrón Facade, podemos observar como la pantalla ha hecho una sola llamada, en lugar de meterse por ese laberinto de navegación que mencionábamos. La misma operación se reutiliza desde `quitarAsignacion` (`CU-03.5`), y `migrarCartera` se llama desde `desactivarUsuario` (`CU-02.5`).

Diagramas de secuencia utilizados: `CU-03, CU-03.5, CU-02.5.`

**Consecuencias:**

#### Beneficios

* Las pantallas y el `Reloj` dependen de una sola clase, y no de las nueve que hay detrás.  
* Las reglas (límite de clientes, permisos, registro de movimientos) están en un único sitio y no se repiten por caso de uso.  
* Las operaciones se reutilizan entre casos de uso `(asignarCliente` en `CU-03 y CU-03.5`; `migrarCartera` en `CU-02.5`).

#### Costes

* `GestorAcceso` concentra muchas responsabilidades (sesión, cuentas, asignaciones y delegaciones). Se justifica como «control de acceso a los clientes», pero hay riesgo de baja cohesión.  
* La fachada no impide por sí sola que alguien llame directamente a las clases del subsistema. Es una convención.  
* Hay un nivel más de indirección en cada operación.

*Cambio futuro que facilita*: si Turbine pide que, al delegar una cartera, se avise al delegado, el cambio se hace solo dentro de `delegarTemporal`. `FichaCliente, Reloj` y el resto de operaciones no se modifican.

**Integracion:**

* *Modelos globales:* `Diagrama_final_con_patrones` (paquete `ClasesGestorAcceso`).&nbsp;  
* *Cambios respecto a la Entrega 2:*  
  * En el diagrama de clases, `GestorAcceso` pasa a incluir las operaciones que ya usan las secuencias: `asignarCliente`, `quitarAsignacion, migrarCartera, delegarTemporal, devolverDelegacionesCaducadas y cambiarPassword.`  
  * Se añade la clase `AsignacionCliente`, que las secuencias usan y que el diagrama de clases no tenía.  
  * Se añaden las dependencias de `GestorAcceso` con `AsignacionCliente, DelegacionTemporal y GestorMovimientos.`

### PD-13 — Gestor Clientes \- Builder en la construcción de clientes

**Contexto y trazabilidad:**

- **Entidades / Componentes**: `GestorClientes.registrarCliente y GestorClientes.importarCSV. Cliente y Contacto.`  
- **Casos de uso:** `CU-04` (registrar un cliente), `CU-06` (importar datos desde CSV, en su variante de clientes).  
- **Requisitos:** `CLI-01, CLI-02, CLI-04` (alta de clientes y contactos), `IMP-01` (importación masiva), `USU-04, PRO-02` (permisos y rechazo de peticiones repetidas, que no cambian).

**Problema de diseño:** El problema principal se concentra en que dar de alta un cliente no consiste, como tal, en crear un objeto con unos pocos datos. Vemos en `CU-04` cómo se distingue entre datos imprescindibles y opcionales, exigiendo uno o varios contactos además de permitir guardar una ficha incompleta a la que, además, se la marca como tal, dejándola en estado pendiente de activación.

Por otra parte, este mismo ensamblado se necesita en dos sitios diferentes, el formulario en `CU-04` y cada fila válida de `CU-06`.

Contemplando una solución directa, `GestorClientes` crearía el `Cliente` y sus `Contacto` en cada una de las dos operaciones, repitiendo el ensamblado. Entonces, cualquier dato nuevo de la ficha obligaría a modificar los dos sitios, corriendo el riesgo de que se acabaran construyendo clientes de forma distinta.

**Intención y justificación:** Para poder solucionar este problema, se ha optado por implementar el patrón Builder, puesto que este nos permitirá separar la construcción de un objeto complejo de su uso pudiendo, así, reutilizar el mismo proceso.

La clase `ConstructorCliente` ofrece los pasos a seguir y un método `construir()` que devuelve el `Cliente` ya ensamblado y listo para su existencia en el sistema.

Por su parte, `GestorClientes`, como director, decide el orden de los pasos según el caso. De esta forma, el alta manual y la importación comparten una sola forma de montar un cliente, y la lógica de ensamblado queda fuera del gestor.

Por otra parte, la alternativa sencilla, que sería crear el cliente directamente en cada operación, repetiría ese código y facilitaría que las dos altas se desviaran.

Finalmente, este patrón se justifica dado que tendrá dos usos reales y una construcción con reglas propias.

**Participantes:**

| Rol del patrón | Clase / Interfaz concreta | Responsabilidad |
| :---- | :---- | :---- |
| Director | `GestorClientes` | Decide el orden de los pasos en `registrarCliente` e `importarCSV`. Llama a `construir()`. |
| Builder / ConcreteBuilder | `ConstructorCliente` | Ofrece los pasos de construcción y ensambla al cliente con sus contactos. La interfaz del Builder queda omitida puesto que, al menos, por ahora, solo se requiere un constructor concreto. |
| Product | `Cliente` | Ficha del cliente. |
| Parte del producto | `Contacto` | Persona de contacto con su función, se añade al cliente durante la construcción. |

&nbsp;

**Estructura:** `Builder_Cliente` (`../diagrams/patrones/Builder_Cliente.png`; fuente `../sources/patrones/Builder_Cliente.puml`).&nbsp;

Se muestra el `GestorClientes` como Director con `registrarCliente` e `importarCSV`, `ConstructorCliente` con sus pasos y el método `construir()`.`Cliente y Contacto` aparecen como producto y arte de este.

Las dependencias mostradas indican que el gestor usa el constructor y que este, entonces, construye `Cliente` y le añade `Contacto`.&nbsp;

**Comportamiento:** Tengamos el hipotético caso en el que un empleado registra un nuevo cliente con dos contactos.

1. Primero, el empleado completa el formulario con los datos de la empresa y de sus contactos, con su función, revisa el resumen y confirma. La pantalla, entonces, llama a `GestorClientes.registrarCliente`.  
2. Luego, la clase `GestorClientes` comprueba el permiso, valida el NIF y los datos fiscales, y busca el NIF en el repositorio de clientes. Si es de un cliente activo, rechaza el alta como duplicado. Si es de un cliente de baja o anonimizado, ofrece reactivar la ficha y no crea nada.  
3. Si el cliente es nuevo, `GestorClientes` actúa como Director: pasa al `ConstructorCliente` los datos fiscales y los datos comerciales, y añade cada uno de los contactos.  
4. `GestorClientes` llama a `construir().` El constructor devuelve el `Cliente` con sus contactos, en el estado inicial del alta (pendiente de activación).  
5. Si faltan datos fiscales imprescindibles, el cliente se guarda igualmente y queda marcado como incompleto.  
6. Por último, `GestorClientes` guarda el cliente, registra el movimiento y la auditoría, y confirma.

Para el caso de la importación CSV (`CU-06`) el proceso es el mismo para cada fila válida. Tras validar el NIF y los datos fiscales, `GestorClientes` pasa a `ConstructorCliente` los datos mapeados de la fila, llama a `construir()` y guarda el cliente. El constructor es el mismo que en el alta manual.&nbsp;

Diagramas de secuencia utilizados para este subapartado: `CU-04`

**Consecuencias:&nbsp;**

#### Beneficios

* El ensamblado de un cliente está en un único sitio, así que el alta manual y la importación no pueden construir clientes de forma distinta.  
* `GestorClientes` se simplifica: decide qué pasos dar, pero no cómo se monta el cliente.  
* Las validaciones y la marca de ficha incompleta siguen donde estaban, sin cambios.

#### Costes

* Se añade una clase nueva, con una pequeña indirección en cada alta.  
* Hay un único constructor concreto, así que es un Builder ligero. Si no hubiera dos usos, no se justificaría.

*Cambio futuro que facilita:* En el caso de que Turbine decidiera recoger un dato nuevo en la ficha del cliente (por ejemplo, un segundo domicilio), se añadiría un paso a `ConstructorCliente` y lo aprovecharían a la vez el alta manual y la importación CSV, sin duplicar el cambio en dos operaciones.

Por otra parte, en un futuro puede darse que existieran tipos de cliente distintos (el requisito `AA-03` ya habla de adaptar la validación al tipo de cliente). En ese caso,  `ConstructorCliente` pasaría a ser una interfaz con un constructor por tipo, y la elección del constructor adecuado podría resolverse con un Factory Method. Sin embargo, hoy solo existe un tipo de cliente, por lo que no se aplica en el diseño actual.

**Integracion:**

* *Modelos globales:* `Diagrama_final_con_patrones` (paquete `ClasesGestorClientes`)&nbsp;  
* *Cambios respecto a la Entrega 2:*  
  * Se añade al diagrama de clases `ConstructorCliente` y las dependencias de `GestorClientes` con él y de él con `Cliente y Contacto`.  
  * En la secuencia del `CU-04`, el mensaje *«crea Cliente y sus Contacto»* se sustituye por los pasos del constructor y `construir()`.  
  * En la secuencia del `CU-06`, la creación del cliente por fila pasa a usar el mismo constructor.  
  * `Cliente, Contacto`, los repositorios y las validaciones no cambian.

### PD-14 — State para el ciclo de vida de las delegaciones temporales

**Contexto y trazabilidad:**

- **Entidades / Componentes:** `DelegacionTemporal (`subclase de `Tarea, EstadoDelegacion, GestorAcceso y Reloj.`  
- **&nbsp;Casos de uso:** `CU-03 (`asignar clientes, migración temporal y devolución)`, CU-03.5` (desasignar, devolución tras caducidad).  
- **Requisitos:** `SEG-08.`

**Problema de diseño:** Por ahora, teníamos `DelegacionTemporal`, que guardaba su estado en un enumerado `EstadoDelegacion` y que además tenía operaciones que cambiaban dicho estado además de otra que dependía de él.

Cada operación sólo tiene sentido en algún estado, es decir, solo una delegación activa se puede caducar o revocar, y solo una activa puede estar vigente. Por tanto, con una solución directa la lógica se resolvería con condicionales sobre el enumerado dentro de cada operación y habría que revisarlos todos cada vez que se añadiera un estado o transición.&nbsp;

**Intención y justificación:** El patrón State permite que un objeto cambie su comportamiento cuando cambia su estado interno, representando cada estado como una clase. Por lo tanto, aquí se justifica con el ciclo de vida de una delegación temporal.

Este estado favorece la extensibilidad y el principio abierto/cerrado: un estado nuevo es una clase nueva y no obliga a reescribir las operaciones existentes. Por otra parte, también concentra las reglas de cada estado en un solo sitio.

Frente a la alternativa sencilla, que sería el enumerado con condicionales, es preferible porque estas reglas crecerían con cada estado o transición.

Finalmente, cabe mencionar que se descartó su aplicación sobre `EstadoCliente,` principalmente por la ausencia de operaciones cuyo comportamiento cambie según el estado.&nbsp;

**Participantes:**

| Rol del patrón | Clase / Interfaz concreta | Responsabilidad |
| :---- | :---- | :---- |
| Context | `DelegacionTemporal` | Guarda el estado actual y delega `revocar, caducar, estaVigente. activar` se queda en `Activa` |
| State | `EstadoDelegacion` (interfaz) | Declara las operaciones que dependen del estado |
| ConcreteState | `DelegacionActiva` | Permite revocar y caducar, pasando a `Revocada o Caducada`. `estaVigente` comprueba la fecha frente a `fechaFin.` |
| ConcreteState | `DelegacionCaducada` | Estado final. Revocar y caducar no cambian nada. `estaVigente` pasa a falso. |
| ConcreteState | `DelegacionRevocada` | Estado final, con el mismo comportamiento que `DelegacionCaducada.` |
| Cliente del contexto | `GestorAcceso` | Crea la delegación y llama a `activar, caducar y estaVigente`. |

&nbsp;

**Estructura:** `State_DelegacionTemporal` (`../diagrams/patrones/State_DelegacionTemporal.png`; fuente `../sources/patrones/State_DelegacionTemporal.puml`).&nbsp;

Puede verse como `DelegacionTemporal` sigue siendo subclase de Tarea y mantiene una referencia `EstadoDelegacion`. Por otra parte, esta interfaz tiene tres implementaciones, de forma que `DelegacionActiva` crea `DelegacionCaducada` o `DelegacionRenovada` cuando se produce la transición.

**Comportamiento:** Tengamos el escenario hipotético en el que un administrador delega un cliente de forma temporal.

1. Primero, `GestorAcceso` crea la `DelegacionTemporal` y llama a `activar()`, que la deja en `DelegacionActiva`.  
2. Mientras dura la delegación, `estaVigente(fecha)` se delega en `DelegacionActiva,` que comprueba la fecha frente a `fechaFin`.  
3. Al llegar la fecha de caducidad, el Reloj dispara `devolverDelegacionesCaducadas()`. `GestorAcceso` consulta `estaVigente(fecha)` y, si no está vigente y el usuario original está activo, llama a `caducar().`  
4. `DelegacionActiva` cambia el estado a `DelegacionCaducada.` `GestorAcceso` devuelve las asignaciones y registra el movimiento.  
5. En el caso de que la delegación se revocara antes de tiempo, `revocar()` haría la misma transición hacia `DelegacionRevocada.`  
6. En un estado final, repetir `caducar() o revocar()` no cambia nada.

**Consecuencias:**

#### Beneficios

* El comportamiento de cada estado queda en su clase y las transiciones válidas se leen en un solo sitio.  
* `GestorAcceso` y las secuencias no cambian, porque las operaciones que llama siguen siendo las mismas.  
* Un estado nuevo no obliga a modificar los existentes.

#### Costes

* Se añaden tres clases y una interfaz para tres estados con poca lógica, lo que supone más estructura que un enumerado.  
* `activar, revocar y caducar` pasan a ser públicas, porque `GestorAcceso` las llama desde fuera.

**Cambio futuro concreto:** En el caso de que Turbine quisiera que una delegación se pudiera suspender y reanudar, por ejemplo durante una baja temporal del delegado, bastaría una clase `DelegacionSuspendida` y una transición nueva en `DelegacionActiva`. No habría que tocar `DelegacionCaducada, DelegacionRevocada` ni `GestorAcceso.`

**Integración:**

* *Modelos globales:* `Diagrama_final_con_patrones` (paquete `ClasesDelegacionTemporal`)&nbsp;  
* *Cambios respecto a la entrega 2:*  
  * El enumerado `EstadoDelegacion` se sustituye por una interfaz y tres clases de estado  
  * `DelegacionTemporal` pasa a delegar `revocar, caducar y estaVigente` en su estado  
  * activar, revocar y caducar pasan a ser públicas

### PD-15 — Gestor de Aprobaciones — Strategy para la aprobación de tareas

**Contexto y trazabilidad:**

- **Entidades / Componentes:** `GestorAprobaciones`, `AprobacionTarea`, `AprobacionSolicitud`, `AprobacionRevisionAnual`, `SolicitudAprobacion`, `RevisionAnual` y `AutenticadorValidador`&nbsp;  
- **Casos de uso:** CU-11, CU-09, CU-10  
- **Requisitos:** APR-01, APR-02, RNC-06

**Problema de diseño:**

Existen dos tipos de tarea que, desde la bandeja, el administrador puede aprobar o rechazar: `SolicitudAprobacion` y `RevisionAnual`.

Las comprobaciones previas son iguales para las dos: permiso, separación de funciones y umbral. Es lo que viene después lo que es distinto:

* *Solicitud*: Se aprueba, se aplica la operación aprobada y se audita el cambio de pendiente a aprobada.  
* *Revisión:* Se aprueba con la tarifa calculada y se audita con el precio anterior y el nuevo.

Una solución directa resolvería esto con un condicional por tipo de tarea dentro de `aprobar` y otro dentro de `rechazar`. Esto provocaría que las reglas comunes y las de cada tipo queden mezcladas, y, además, cada tipo nuevo de tarea aprobable obligaría a modificar el gestor.

**Intención y justificación:**

Se elige el patrón Strategy para solucionar el problema mencionado. Esto, ya que encapsula cada forma de aprobar en una clase que implementa la misma interfaz, `AprobacionTarea`. Así, `GestorAprobaciones` hace una sola vez las comprobaciones comunes y delega lo específico en la estrategia del tipo de tarea.

Por otra parte, favorece a la “responsabilidad única” (que cada clase se encargue de hacer UNA sola cosa), de forma que el gestor coordina y cada estrategia sabe aprobar un tipo. También favorece el principio abierto/cerrado, ya que un tipo nuevo es una estrategia nueva.

Por lo tanto, se prefiere a los condicionales porque sacan del gestor la lógica de cada tipo y la dejan aislada y fácil de cambiar, sin modificar `SolicitudAprobacion` ni `RevisionAnual`, que siguen como subclases de `Tarea` (PD-10).&nbsp;

**Participantes:**

| Rol del patrón | Clase / Interfaz concreta | Responsabilidad |
| :---- | :---- | :---- |
| Contexto | &nbsp;GestorAprobaciones | Comprueba permiso, separación de funciones y umbral con `AutenticadorValidador`, elige la estrategia según el tipo de tarea y notifica al solicitante&nbsp; |
| Estrategia | `AprobacionTarea` (interfaz)&nbsp; | Declara `aprobar(tarea, aprobador, comentario)` y `rechazar(tarea, aprobador, motivo)`.&nbsp; |
| Estrategia concreta | AprobacionSolicitud&nbsp; | Aprueba o rechaza la `SolicitudAprobacion`, aplica la operación aprobada, actualiza la tarea y registra la auditoría&nbsp; |
| Estrategia concreta | AprobacionRevisionAnual | Aprueba la `RevisionAnual` con la tarifa calculada o la rechaza, la actualiza y registra la auditoría con el precio anterior y el nuevo.&nbsp; |
| Datos | `SolicitudAprobacion`, `RevisionAnual`&nbsp; | Tareas sobre las que actúan las estrategias, mediante sus propios `aprobar` y `rechazar`.&nbsp; |

&nbsp;

**Estructura:** `Strategy_Aprobacion` (`../diagrams/patrones/Strategy_Aprobacion.png`; fuente `../sources/patrones/Strategy_Aprobacion.puml`).&nbsp;

`GestorAprobaciones` depende solo de la interfaz `AprobacionTarea`, que tiene dos implementaciones. Cada estrategia concreta trabaja sobre su tipo de tarea, y las dos tareas siguen siendo subclases de `Tarea`.&nbsp;

**Comportamiento:** Tengamos el siguiente escenario: un administrador aprueba una solicitud de excepción comercial.

1. Primero, el administrador abre la bandeja, selecciona la solicitud, ve su detalle y pulsa aprobar, con un comentario opcional.  
2. `GestorAprobaciones` comprueba con `AutenticadorValidador` que tiene permiso, que no aprueba una solicitud propia cuando se exige separación de funciones y que el importe está dentro de su umbral. Si lo supera, la tarea se deriva al superadministrador.  
3. Luego, como la tarea es una `SolicitudAprobacion`, el gestor elige `AprobacionSolicitud` y le llama a `aprobar`.  
4. La estrategia aprueba la solicitud, aplica la operación aprobada, actualiza la tarea y registra la auditoría (de pendiente a aprobada).  
5. Por último, el gestor notifica al solicitante y confirma la aprobación al administrador.

En el caso de que la tarea sea una revisión anual, los pasos 1 y 2 son los mismos, pero en el paso 3 se elige `AprobacionRevisionAnual`, que aprueba la revisión con la tarifa calculada y audita el precio anterior y el nuevo. El rechazo sigue el mismo camino: primero las comprobaciones comunes y después `rechazar` en la estrategia del tipo de tarea.

**Consecuencias:**

#### Beneficios

- Las comprobaciones comunes se escriben una sola vez en el gestor.  
- La lógica de cada tipo de tarea queda aislada en su estrategia, de modo que se puede cambiar una sin tocar la otra.&nbsp;  
- `SolicitudAprobacion` y `RevisionAnual` no cambian.

#### Costes

- Se añaden una interfaz y dos clases para solo dos tipos de tarea.&nbsp;  
- La elección de la estrategia según el tipo de tarea sigue existiendo, aunque concentrada en un único punto del gestor.&nbsp;  
- Las firmas de `aprobar` y `rechazar` del gestor pasan a aceptar una `Tarea` genérica.

*Cambio futuro concreto:* En el caso de que Turbine quisiera pasar por la bandeja otro tipo de tarea con el mismo circuito de permiso, umbral y separación de funciones (por ejemplo, la cancelación de una deuda de CU-19), bastaría con añadir una nueva estrategia. No habría que tocar `GestorAprobaciones` ni las dos estrategias existentes.

**Integracion:**

- *Modelo global:* `Diagrama_final_con_patrones` (paquete `ClasesGestorAprobaciones`)&nbsp;  
- *Cambios respecto a la Entrega 2:*  
  - Se añaden la interfaz `AprobacionTarea` y sus implementaciones `AprobacionSolicitud` y `AprobacionRevisionAnual`.  
  - `GestorAprobaciones.aprobar` y `rechazar` pasan a recibir `(Tarea tarea, Usuario aprobador, String comentario/motivo)`, como ya hacía la secuencia CU-11.  
  - En la secuencia CU-11, las dos ramas por tipo de tarea pasan a ser la elección de la estrategia y su llamada.  
  - `SolicitudAprobacion`, `RevisionAnual` y `Tarea` no cambian, así que PD-10 sigue igual.

### PD-16 — Excepciones comerciales

**Contexto y trazabilidad:**

- **Entidades / Componentes:** `ExcepcionComercial`, `ExcepcionesPosibles`, `EfectoExcepcion`, `Suscripcion`, `Factura`, `GestorFacturas` y `GestorAprobaciones`&nbsp;  
- **Casos de uso:** CU-10 (se solicita la excepción), CU-11 (se aprueba y se activa), CU-14 (se aplica en la factura recurrente mientras está vigente).  
- **Requisitos:** APR-01, GEN-01, RNC-06

**Problema de diseño:** Se nos presenta el caso en el que Turbine ofrece tres excepciones que cambian el importe de la factura: descuento temporal, primer mes gratis y precio pactado.

Las tres se guardan en la misma entidad `ExcepcionComercial`, con un tipo, un valor y un periodo de vigencia. En un principio, comparten la regla de vigencia, pero cada una actúa sobre la factura a su manera, siendo:

* *Descuento temporal:* resta un descuento de la mensualidad.  
* *Primer mes gratis:* deja la mensualidad a cero.  
* *Precio pactado:* sustituye la tarifa.

Una solución directa resolvería `aplicar(factura)` con un condicional según el tipo, pero sería un método que mezclaría la regla común con las tres variantes, y un tipo nuevo de excepción obligaría a modificarlo.

**Intención y justificación:** Se escoge el patrón Strategy dado que encapsula cada forma de modificar la factura en una clase que implementa `EfectoExcepcion`.

Por su parte, `ExcepcionComercial` mantiene sus datos y la comprobación de vigencia y delega el cálculo en su efecto. Entonces, la estrategia se elige una sola vez, al crear o recuperar la excepción, a partir de su tipo.

Favorece el principio abierto/cerrado, puesto que un tipo nuevo es una clase nueva, y la “responsabilidad única” (cada clase o componente se “especializa”), porque la entidad gestiona vigencia y datos y cada efecto sabe calcular su variante.

También se concibió la idea de implementar un Decorator, pero se terminó descartando debido a que este solo aportaría cuando se pueden apilar varias excepciones sobre la misma suscripción, y aquí cada suscripción tiene como máximo una excepción vigente. Por otro lado, el Strategy encaja con esa relación y no cambia la persistencia, porque el tipo se sigue guardando y la estrategia se deriva de él.

**Participantes:**

| Rol del patrón | Clase / Interfaz concreta | Responsabilidad |
| :---- | :---- | :---- |
| Contexto | ExcepcionComercial | Guarda tipo, valor y vigencia. Elige su efecto con `seleccionarEfecto(tipo)`. En `aplicar(factura)` comprueba `estaVigente` y delega en el efecto.&nbsp; |
| Estrategia | `EfectoExcepcion` (interfaz)&nbsp; | Declara `aplicar(factura, valor)`&nbsp; |
| Estrategia concreta | EfectoDescuentoTemporal&nbsp; | Aplica el descuento sobre la mensualidad y recalcula los totales.&nbsp; |
| Estrategia concreta | EfectoPrimerMesGratis&nbsp; | Deja la mensualidad del primer mes a cero y recalcula los totales.&nbsp; |
| Estrategia concreta | EfectoPrecioPactado&nbsp; | Sustituye la tarifa por el precio pactado y recalcula los totales.&nbsp; |
| Cliente | GestorFacturas&nbsp; | Al generar la factura recurrente, llama a `aplicar(factura)` sobre la excepción de la suscripción&nbsp; |
| Cliente | GestorAprobaciones&nbsp; | Activa la excepción cuando se aprueba la solicitud (`aplicarExcepcion`).&nbsp; |

&nbsp;

**Estructura:** `Strategy_ExcepcionComercial` (`../diagrams/patrones/Strategy_ExcepcionComercial.png`; fuente `../sources/patrones/Strategy_ExcepcionComercial.puml`).

Vemos que `Suscripcion` mantiene como máximo una `ExcepcionComercial`. Esta tiene una referencia a `EfectoExcepcion`, con tres implementaciones que modifican la `Factura`. `SINPRORRATEO` sigue siendo un valor del enumerado, pero no tiene estrategia, porque no actúa sobre la factura: se resuelve en el prorrateo de la suscripción (`excepcionSinProrrateo`).&nbsp;

**Comportamiento:** Tengamos el siguiente escenario: facturación recurrente de un cliente con un descuento temporal aprobado.

1. En CU-10, `GestorSuscripciones` crea la `ExcepcionComercial` con `crear(tipo, valor, desde, hasta)`. Al crearla, `seleccionarEfecto(DESCUENTOTEMPORAL)` le asigna `EfectoDescuentoTemporal`. La solicitud queda pendiente.  
2. En CU-11 se aprueba la solicitud, y `GestorAprobaciones.aplicarExcepcion` la deja asociada a la suscripción.  
3. El día 1, el `Reloj` lanza `GestorFacturas.generarRecurrentes(mes)`. Para la suscripción, el gestor genera el borrador y llama a `aplicar(factura)` sobre su excepción.  
4. `ExcepcionComercial` comprueba `estaVigente(fecha)`. Si está vigente, delega en `EfectoDescuentoTemporal.aplicar(factura, descuento)`, que aplica el descuento y llama a `factura.recalcularTotales()`.  
5. Si la excepción ya no está vigente, no se aplica nada y se avisa al responsable del cliente (GEN-01).

En el caso de que se trate de “un primer mes gratis” o “un precio pactado” el recorrido es el mismo. Solo cambia la estrategia del paso 4\.

**Consecuencias:**

#### Beneficios

- La regla de vigencia se escribe una vez en la entidad, y cada efecto queda aislado en su clase.  
- `GestorFacturas` llama siempre a la misma operación sin conocer los tipos.  
- `Suscripcion` y la persistencia no cambian.

#### Costes

- Se añaden una interfaz y tres clases para tres efectos sencillos.  
- La correspondencia entre tipo y estrategia se mantiene en `seleccionarEfecto`, que hay que actualizar al añadir un tipo.  
- Si en el futuro se quisieran combinar varias excepciones en una misma suscripción, este diseño no lo cubre.

*Cambio futuro concreto:* si Turbine quisiera ofrecer un descuento escalonado (por ejemplo, un 20 % el primer trimestre y un 10 % el segundo), bastaría con una clase `EfectoDescuentoEscalonado`, un valor nuevo en `ExcepcionesPosibles` y una línea en `seleccionarEfecto`. No habría que tocar `GestorFacturas`, `Suscripcion` ni los efectos existentes.

**Integracion:**

- *Modelo global:* `Diagrama_final_con_patrones` (paquete `ClasesExcepcion`)&nbsp;  
- *Cambios respecto a la Entrega 2:*  
  - Se añaden la interfaz `EfectoExcepcion` y sus tres implementaciones.  
  - `ExcepcionComercial` gana el atributo `efecto` y la operación privada `seleccionarEfecto`, y conserva `tipoExcepcion`, `estaVigente` y `aplicar` con la misma firma.  
  - La relación `Suscripcion` 0..1 `ExcepcionComercial`, el modelo de datos y las secuencias CU-10, CU-11 y CU-14 no cambian.  
  - El Decorator propuesto inicialmente para las excepciones se descarta.

## 3\. Evolución del diseño

| Artefacto anterior | Cambio | Motivo / patrón | Versión o enlace actualizado |
| :---- | :---- | :---- | :---- |
| Diagramas de clases finales (Entrega 2\) | Se añade la interfaz `ObservadorReloj` | PD-02 | `../diagrams/patrones/Diagrama_patrones_enfocado.png` |
| Diagramas de clases finales (Entrega 2\) | Métodos de fábrica privados en `GestorNotificaciones`, `GestorMovimientos` y `GestorTareas` | PD-03, PD-04, PD-05 | `Diagrama_final_con_patrones` |
| Patrones del Bloque 4 (Entrega 2\) | Creador de notificaciones pasa de `GestorTareas` a `GestorNotificaciones`; `Reloj` pierde `programar` | Alineación con las clases finales | Esta página |
| Patrones del Bloque 2 (Entrega 2\) | Se descartan `FabricaInterfaces` (Factory de vistas) y el modelado de capas BCE con `Ventana*`/`Ficha*`/`Historial*`/`GestorElementosVisuales` | En el diagrama de clases final no se modelan clases de ventana ni interfaz gráfica | `Revisión de patrones contra las clases finales.md` |
| Patrones del Bloque 2 (Entrega 2\) | `GestorTrabajo` pasa a `GestorTareas`; `Tarea.atender` pasa a `resolver`; `consultarMovimientos` pasa a `recuperarMovimientos` | Alineación con las clases finales (PD-07, PD-10) | `../diagrams/patrones/TemplateMethod_Tarea.png` |
| Patrones del Bloque 2 (Entrega 2\) | `Repositorio<T>` se divide en `Repositorio<T>` (append-only) y `RepositorioSobreescritura<T>` (CRUD); desaparecen `RepositorioSuscripciones` y `RepositorioCobros` | Segregación de interfaces y garantía de auditoría no editable AUD-01 (PD-08) | `../diagrams/patrones/Repository_Repositorio.png` |
| Patrones del Bloque 2 (Entrega 2\) | `Filtro<T>` cambia de `criterios()`/`orden()` a `aplicarFiltro(T) : boolean` y cubre las 7 entidades filtrables | Alineación con las clases finales (PD-07) | `../diagrams/patrones/Specification_Filtro.png` |
| Patrones del Bloque 2 (Entrega 2\) | `AjustesSistema` incorpora `AjusteSistemaPuntual`, `Festivo`, `proponerCambio` y `siguienteNumeroSerie`; `AutenticadorValidador` consolida validaciones de credenciales y formato | Alineación con las clases finales (PD-06, PD-09) | `../diagrams/patrones/Singleton_AjustesSistema.png`, `../diagrams/patrones/StaticGuard_AutenticadorValidador.png` |
| Diagramas de clases finales (Entrega 2\) | Se añaden `CreadorUsuario` y tres creadores; `GestorAcceso` los usa para crear cuentas&nbsp; | PD-11 | `../diagrams/patrones/Factory_Usuario.png` |
| Secuencia CU-02 | El mensaje «crea Usuario» pasa a llamar al creador del ro&nbsp; | PD-11 | PENDIENTE |
| Diagramas de clases finales (Entrega 2\) | `GestorAcceso` incorpora seis operaciones que las secuencias ya usaban&nbsp; | PD-12 | `../diagrams/patrones/Facade_GestorAcceso.png` |
| Diagramas de clases finales (Entrega 2\) | Se añade `ConstructorCliente`; `GestorClientes` actúa como director&nbsp; | PD-13 | `../diagrams/patrones/Builder_Cliente.png&nbsp;` |
| Secuencias CU-04 y CU-06 | «Crea Cliente y sus Contacto» pasa a construirse con `ConstructorCliente`&nbsp; | PD-13 | PENDIENTE |
| Diagramas de clases finales (Entrega 2\) | `EstadoDelegacion` pasa de enumerado a interfaz con tres clases; `activar`, `revocar` y `caducar` pasan a públicas&nbsp; | PD-14 | `../diagrams/patrones/State_DelegacionTemporal.png` |
| Diagramas de clases finales (Entrega 2\)&nbsp; | e añaden `AprobacionTarea` y dos estrategias; `aprobar` y `rechazar` de `GestorAprobaciones` reciben `Tarea`&nbsp; | PD-15 | `../diagrams/patrones/Strategy_Aprobacion.png` |
| Secuencia CU-11 | Las ramas por tipo de tarea pasan a delegar en la estrategia&nbsp; | PD-15&nbsp; | PENDIENTE |
| Diagramas de clases finales (Entrega 2\) | Se añaden `EfectoExcepcion` y tres efectos; `ExcepcionComercial` delega `aplicar` en su efecto&nbsp; | PD- 16 | `../diagrams/patrones/Strategy_ExcepcionComercial.png` |
| Borrador de patrones (Decorator de suscripciones) | Se descarta el Decorator `ExcepcionComercialDecorator` sobre `ISuscripcion`&nbsp; | Cada suscripción tiene como máximo una excepción y el Decorator exigía cambiar esa relación y la persistencia (PD-16)&nbsp; | Esta página |

&nbsp;