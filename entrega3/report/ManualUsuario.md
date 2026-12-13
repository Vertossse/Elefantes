# Manual de usuario

**Aplicación:** Turbine · **Equipo:** Elefantitos · **Versión:** 1.1

## 1\. Introducción

TurbineH está destinado a la gestión de las actividades administrativas, comerciales y financieras de la empresa. La aplicación será utilizada principalmente por los empleados, cuyas funcionalidades y permisos dependerán del rol que tengan asignado.

Además, la plataforma contempla la interacción con empresas externas mediante consultas a través de la API (CU-31), así como procesos automáticos ejecutados por el propio sistema, como la facturación recurrente, los recordatorios y las conciliaciones.

Este manual describe el diseño y el prototipo de la aplicación, no una versión ya implantada. Las pantallas que aparecen son bocetos del sistema previsto y los pasos indican cómo está pensado que funcione cada operación.

El objetivo principal de los usuarios es disponer de un espacio centralizado desde el que gestionar clientes, empleados, suscripciones, facturas, cobros, incidencias y tareas pendientes, manteniendo un registro de las operaciones realizadas. Estos objetivos se desarrollan en los casos de uso CU-01 a CU-31 y se reflejan en las distintas interfaces definidas para cada rol.

## 2\. Primer acceso

Para acceder a TurbineH, el usuario deberá disponer de una cuenta registrada previamente en la aplicación. Las cuentas de los empleados son creadas o invitadas por un Administrador o Super Administrador, por lo que, si un usuario todavía no dispone de acceso, deberá solicitarlo a uno de ellos.

La aplicación se utiliza a través de un navegador web, por lo que será necesario disponer de un dispositivo con acceso a Internet. TurbineH está previsto para utilizarse tanto desde equipos de sobremesa como desde dispositivos portátiles, como ordenadores portátiles, tabletas y teléfonos móviles, adaptando su interfaz al tamaño de la pantalla.

**Inicio de sesión**

1. Acceder a TurbineH desde el navegador web mediante la dirección de la aplicación proporcionada por la organización.  
2. En la pantalla inicial, introducir el correo electrónico asociado a la cuenta y la contraseña.  
3. Seleccionar la opción de iniciar sesión.  
4. Si los datos son correctos, el sistema permitirá el acceso y mostrará la interfaz principal correspondiente al rol del usuario.

Cada empleado accederá únicamente a las opciones y a la información que correspondan a sus permisos. Por este motivo, la interfaz puede variar entre un Usuario Operativo, un Administrador y un Super Administrador.

**Si los datos de acceso no son correctos**

Si el correo electrónico o la contraseña introducidos no coinciden con los registrados, el sistema mostrará un mensaje indicando que el inicio de sesión ha fallado. El usuario podrá volver a introducir sus datos e intentarlo de nuevo.

**Recuperación de la contraseña**

Si el usuario no recuerda su contraseña, podrá seleccionar la opción de recuperación disponible en la pantalla de inicio de sesión. Deberá indicar el correo electrónico asociado a su cuenta y seguir las instrucciones recibidas por correo para establecer una nueva contraseña. Una vez actualizada, podrá volver a la pantalla de inicio e iniciar sesión con ella.

Si el usuario decide cancelar el proceso de inicio de sesión, podrá volver a la pantalla inicial sin acceder a la aplicación.

**Cierre de sesión**

1. Abrir el menú del avatar, en la esquina superior derecha de la pantalla.
2. Seleccionar la opción de cerrar sesión.
3. Confirmar la operación en el diálogo que aparece. Si se cancela, el usuario vuelve a la pantalla en la que estaba.

Al confirmar, la aplicación regresa a la pantalla de inicio de sesión y la sesión deja de estar activa. Para volver a entrar hay que identificarse otra vez. El cierre queda registrado como un movimiento del sistema (CU-01.5).

## 3\. Visión general de la interfaz

![Pantalla de inicio de sesión (UI-01)](../prototipos/UI-01.png)

La pantalla de inicio de sesión es común a todos los empleados. Después de identificarse, cada uno llega a su espacio principal, que comparte estructura con el de los demás roles y cambia en las opciones disponibles.

La cabecera se mantiene en todas las vistas. A la izquierda aparece el nombre de la aplicación; en el centro, un buscador que localiza clientes, facturas y el resto de elementos; a la derecha, el icono de notificaciones y el avatar del empleado. La campana abre la bandeja de entrada como panel lateral, sin abandonar la pantalla en la que se está trabajando. El avatar abre un menú con la ficha del propio empleado y la opción de cerrar sesión.

Bajo la cabecera, la barra de navegación lleva a las secciones principales: Trabajo diario e Historiales y fichas para todos los empleados, más las secciones de gestión que correspondan al rol. El Super Administrador añade el Dashboard financiero, la tabla de Salud del sistema y los Ajustes. Las secciones que un rol no puede usar no se muestran, así que cada empleado ve únicamente lo que puede hacer.

![Espacio principal del Super Administrador (UI-02)](../prototipos/UI-02.png)

El espacio principal (UI-02) es el punto de partida y resume el trabajo del día: tareas pendientes, avisos de pago o impago de los clientes asignados, cambios de asignación o de rol, revisiones anuales y conciliaciones. Cada aviso abre la ficha o la ventana donde se resuelve, y la lista se actualiza a medida que se completan.

Los historiales (UI-03) reúnen clientes, facturas, informes, movimientos, tareas y empleados en pestañas, con filtros y ordenación propios de cada tipo. Las fichas sencillas (informes, movimientos, tareas y empleados) se abren en un panel lateral y el historial queda visible detrás. Los clientes y las facturas tienen ficha propia. La del cliente (UI-04) organiza la información en pestañas: datos y contactos, suscripción y excepciones, facturas, e incidencias e informes.

Las facturas siguen un recorrido propio. Se crean desde el formulario o desde la ficha del cliente, se comprueban en la vista previa (UI-33) y se emiten desde la ficha de la factura (UI-14.02). Desde ahí se descarga el PDF, se reenvía un envío fallido, se rectifica (UI-34) o se registra un cobro.

Las operaciones cortas se resuelven en ventanas modales sobre la vista activa: alta o modificación de empleados, clientes y facturas, importación de un CSV, revisión del rango anual, registro de incidencias y conciliaciones. Los datos incorrectos se señalan junto al campo, el resultado correcto se confirma con un aviso flotante y, si falla el sistema, un mensaje conserva lo introducido para no repetir el trabajo.

La interfaz se adapta a ordenador, tableta y teléfono, y mantiene en todos ellos las mismas funciones para cada rol.

## 4\. Operaciones principales

Las 26 operaciones de este apartado salen del catálogo de pantallas y de los casos de uso. La tabla indica quién puede realizarlas, el caso de uso del que proceden y las pantallas que intervienen.

| Apartado | Operación | Perfil | Casos de uso | Pantallas |
| :---- | :---- | :---- | :---- | :---- |
| 4.1 | Consultar el trabajo del día | Todos | CU-22 | UI-02 |
| 4.2 | Buscar clientes, facturas y otros elementos | Todos | CU-26 | UI-03 (buscador de la cabecera) |
| 4.3 | Revisar las notificaciones | Todos | CU-10, CU-11, CU-13, CU-17 a CU-19, CU-23 | COMP-02 |
| 4.4 | Consultar y modificar la ficha de un cliente | Todos | CU-05 | UI-04, MOD-02 |
| 4.5 | Dar de baja a un cliente | Todos | CU-07 | UI-04, MOD-06 |
| 4.6 | Solicitar una excepción comercial | Todos | CU-10 | UI-04 (pestaña Suscripción), MOD-02 |
| 4.7 | Crear una factura puntual | Todos | CU-12 | UI-04, UI-11 |
| 4.8 | Emitir una factura | Todos | CU-13 | UI-14.02, UI-33 |
| 4.9 | Consultar una factura y descargar su PDF | Todos | CU-16 | UI-14.02 |
| 4.10 | Reenviar una factura con envío fallido | Todos | CU-17 | UI-02, COMP-02 |
| 4.11 | Registrar una incidencia o disputa | Todos | CU-19, CU-23 | MOD-05 |
| 4.12 | Generar y exportar un informe | Todos | CU-25 | UI-04 o UI-14.02, MOD-04 |
| 4.13 | Registrar un empleado | AD y SA | CU-02 | UI-02, MOD-01 |
| 4.14 | Desactivar un empleado | AD y SA | CU-02.5 | UI-03 (pestaña Empleados) |
| 4.15 | Asignar, quitar o delegar clientes | AD y SA | CU-03, CU-03.5 | UI-04, UI-03 |
| 4.16 | Registrar un cliente y su suscripción | AD y SA | CU-04, CU-08 | UI-02 o UI-03, MOD-02 |
| 4.17 | Importar clientes desde CSV | AD y SA | CU-06 | MOD-03 |
| 4.18 | Revisar el rango anual de un cliente | AD y SA | CU-09 | UI-02 o UI-04, MOD-04 |
| 4.19 | Aprobar o rechazar solicitudes | AD y SA | CU-11 | UI-02, COMP-02 |
| 4.20 | Rectificar una factura emitida | AD y SA | CU-15 | UI-14.02, UI-34 |
| 4.21 | Conciliar un cobro a mano | AD y UO (sus clientes) | CU-21 | UI-02, MOD-05 |
| 4.22 | Gestionar los datos personales de un contacto | AD y SA | CU-30 | UI-04 |
| 4.23 | Consultar el dashboard financiero | AD | CU-24 | UI-22, UI-22.5 |
| 4.24 | Supervisar el sistema | SA | CU-28 | UI-05 |
| 4.25 | Configurar el sistema | SA | CU-27 | UI-06 (pestañas 1 a 3) |
| 4.26 | Cerrar o reabrir un periodo administrativo | AD y SA | CU-29 | UI-06 (pestaña 4) |

Los permisos de la tabla siguen la especificación de casos de uso: el Administrador y el Super Administrador comparten las operaciones de gestión, y el Usuario Operativo solo llega a las suyas y a las de sus clientes asignados. Cuando el catálogo de pantallas añade un perfil que la especificación no contempla, se mantiene la especificación; el dashboard financiero y la rectificación de facturas son los dos casos donde la interfaz era más amplia. Las pantallas que todavía no tienen boceto se describen por sus campos y por el lugar que ocupan en la navegación.

### 4.1. Consultar el trabajo del día

**Quién puede realizarla:** todos los empleados.

**Antes de empezar:** haber iniciado sesión. La lista muestra solo los clientes y las tareas asignados al empleado.

**Pasos:**

1. Al entrar, la aplicación abre el espacio principal con la lista de trabajo del día.  
2. Revisar las fichas: tareas pendientes, avisos de cobro, cambios de asignación, revisiones anuales y conciliaciones.  
3. Seleccionar una ficha para abrir la ventana o la ficha donde se resuelve.  
4. Completar la operación y volver al espacio principal.

![Trabajo diario de un Usuario Operativo (UI-02)](../prototipos/UI-02-UO.png)

**Resultado esperado:** la lista se actualiza y la tarea resuelta deja de aparecer como pendiente.

**Si algo sale mal:** si la lista está vacía, comprobar que el cliente está asignado y que la sesión corresponde al rol adecuado; si una ficha no se puede abrir por permisos, el propio aviso indica qué rol debe resolverla.

### 4.2. Buscar clientes, facturas y otros elementos

**Quién puede realizarla:** todos los empleados, dentro del alcance de su cartera.

**Antes de empezar:** la búsqueda devuelve solo lo que el rol permite ver. Un Usuario Operativo no encuentra clientes de otros compañeros aunque escriba su nombre exacto.

**Pasos:**

1. Escribir en el buscador de la cabecera un nombre comercial, una razón social, un NIF, el nombre de un contacto, un número de factura o un correo electrónico.
2. Si los resultados son de varios tipos, filtrar por tipo de elemento.
3. Seleccionar un resultado para abrir su ficha. Los resultados también se consultan por pestañas en Historiales y fichas (UI-03).
4. Usar las listas de favoritos y recientes para repetir las búsquedas habituales.

![Historiales y fichas, pestaña de clientes (UI-03)](../prototipos/UI-03.png)

**Resultado esperado:** una lista sin duplicados, y cada elemento se abre en su ficha.

**Si algo sale mal:** si no aparece nada, revisar la ortografía y comprobar que el elemento pertenece a la cartera del usuario. El aviso de sin resultados no distingue entre un dato que no existe y uno que queda fuera de permiso.

### 4.3. Revisar las notificaciones

**Quién puede realizarla:** todos los empleados.

**Antes de empezar:** haber iniciado sesión. La bandeja reúne los avisos del rol y de los clientes asignados.

**Pasos:**

1. Pulsar la campana de la cabecera. La bandeja se abre como panel lateral, sin abandonar la pantalla en la que se está trabajando.
2. Elegir la pestaña correspondiente: tareas, aprobaciones, incidencias, avisos de cobro y avisos de entrega.
3. Abrir un aviso para ir al elemento que lo origina.
4. Resolver la tarea o marcar el aviso como leído.

[Insertar boceto de la bandeja de notificaciones (COMP-02)]

**Resultado esperado:** la bandeja muestra solo lo que sigue pendiente.

**Si algo sale mal:** si falta un aviso, comprobar que la tarea esté asignada al usuario o a su rol; el aviso se envía a quien tiene la responsabilidad, no a toda la plantilla.

### 4.4. Consultar y modificar la ficha de un cliente

**Quién puede realizarla:** todos los empleados; el Usuario Operativo solo sobre sus clientes asignados.

**Antes de empezar:** el cliente debe estar registrado y, para un Usuario Operativo, asignado a su cartera.

**Pasos:**

1. Localizar el cliente con el buscador o desde Historiales y fichas.
2. Abrir la ficha del cliente (UI-04).
3. Recorrer las pestañas: datos y contactos, suscripción y excepciones, facturas, incidencias e informes.
4. Para cambiar algo, seleccionar la opción de editar la ficha y modificar los datos de la empresa, añadir o desactivar contactos, o asignar y quitar etiquetas.
5. Confirmar los cambios.

[Insertar boceto de la ficha del cliente (UI-04)]

**Resultado esperado:** la ficha queda actualizada y el cambio aparece en la línea temporal del cliente.

**Si algo sale mal:** si otra persona ha guardado la ficha mientras se editaba, el sistema avisa y evita la sobrescritura; si se intenta borrar un dato fiscal obligatorio de un cliente con facturación activa, la operación se bloquea con un aviso.

### 4.5. Dar de baja a un cliente

**Quién puede realizarla:** AD, SA y el Usuario Operativo responsable del cliente.

**Antes de empezar:** el cliente debe estar activo.

**Pasos:**

1. Abrir la ficha del cliente y seleccionar la opción de dar de baja.
2. Indicar la fecha efectiva y el motivo.
3. Leer el aviso con las consecuencias y confirmar.

**Resultado esperado:** el cliente deja de generar facturas recurrentes desde la fecha indicada y su ficha pasa a estado de baja sin borrarse. Las facturas pendientes anteriores siguen su ciclo de cobro y reclamación.

**Si algo sale mal:** si el cliente ya figura como inactivo, el sistema avisa e impide repetir la operación. Si la baja llega desde un aviso de la API, la tarea pendiente queda resuelta al confirmarla.

### 4.6. Solicitar una excepción comercial

**Quién puede realizarla:** todos los empleados, con aprobación posterior.

**Antes de empezar:** el cliente debe tener una suscripción registrada.

**Pasos:**

1. Abrir la pestaña de suscripción de la ficha del cliente y seleccionar la opción de solicitar una excepción.
2. Elegir el tipo: descuento temporal, primer mes gratuito o precio pactado.
3. Indicar el valor, el periodo en que se aplica y el motivo.
4. Revisar el resumen con el efecto sobre las próximas facturas.
5. Confirmar la solicitud.

[Insertar boceto de la pestaña de suscripción y excepciones de la ficha del cliente (UI-04)]

**Resultado esperado:** la solicitud queda pendiente de aprobación, se notifica a quien debe aprobarla y la tarifa no cambia hasta ese momento.

**Si algo sale mal:** si falta el motivo o el valor, el campo se marca y no se puede confirmar, pero el resto de lo introducido se conserva. Si quien solicita es administrador y la regla exige separación de funciones, la aprobación se asigna a otra persona.

### 4.7. Crear una factura puntual

**Quién puede realizarla:** todos los empleados, sobre sus clientes asignados.

**Antes de empezar:** el cliente debe estar activo y tener los datos fiscales completos.

**Pasos:**

1. Seleccionar el cliente y la opción de crear una factura puntual.
2. Comprobar los datos que el sistema carga por defecto: moneda, impuesto y vencimiento.
3. Añadir una o varias líneas con concepto, descripción, cantidad, precio, descuento e impuesto.
4. Revisar los subtotales, los impuestos y el total.
5. Guardar el borrador.

[Insertar boceto de la pantalla de factura puntual (UI-11)]

**Resultado esperado:** queda una factura en borrador, sin número definitivo.

**Si algo sale mal:** si se cierra la pantalla sin guardar, el sistema conserva un borrador automático que puede recuperarse. Un cambio posterior en el catálogo de conceptos no altera las facturas ya creadas.

### 4.8. Emitir una factura

**Quién puede realizarla:** todos los empleados, sobre sus clientes asignados.

**Antes de empezar:** debe existir un borrador, creado a mano o generado por la facturación recurrente.

**Pasos:**

1. Abrir el borrador desde la ficha del cliente o desde Historiales y fichas.
2. Revisar la vista previa (UI-33), que muestra el documento tal como lo recibirá el cliente.
3. Seleccionar la opción de emitir y confirmar.

[Insertar boceto de la vista previa de la factura (UI-33)]

**Resultado esperado:** el sistema asigna el número de la serie, genera el PDF y lo envía al contacto de facturación. La factura deja de ser editable.

**Si algo sale mal:** si el importe se ha modificado a mano, el vencimiento queda fuera de lo habitual o la factura es de importe alto, queda pendiente de aprobación y se emite cuando se aprueba (apartado 4.19). Si falla el envío, la factura sigue emitida y el envío se reintenta desde el apartado 4.10, sin generar otro número.

### 4.9. Consultar una factura y descargar su PDF

**Quién puede realizarla:** todos los empleados, sobre sus clientes asignados.

**Antes de empezar:** la factura debe estar emitida para obtener el PDF definitivo.

**Pasos:**

1. Abrir Historiales y fichas y entrar en la pestaña de facturas.
2. Filtrar por cliente, estado, tipo o fecha.
3. Seleccionar la factura. La ficha (UI-14.02) muestra los datos, el estado y el historial de envíos, cobros y rectificaciones.
4. Seleccionar la opción de descargar el PDF.

[Insertar boceto de la ficha de la factura (UI-14.02)]

**Resultado esperado:** se descarga el PDF original de la emisión y la factura no se modifica.

**Si algo sale mal:** si la factura sigue en borrador, la ficha ofrece la vista previa en lugar del PDF definitivo. Si se abre un enlace de un cliente no asignado, el sistema rechaza el acceso.

### 4.10. Reenviar una factura con envío fallido

**Quién puede realizarla:** todos los empleados, el responsable del cliente.

**Antes de empezar:** el envío debe haber fallado o el correo haber rebotado, y el sistema haber abierto la incidencia de entrega.

**Pasos:**

1. Abrir el aviso en el trabajo diario o en la bandeja de notificaciones.
2. Revisar la incidencia: factura afectada, dirección de destino y motivo del fallo.
3. Corregir la dirección del contacto de facturación si el error viene de ahí.
4. Seleccionar la opción de reenviar y esperar la confirmación de entrega.

**Resultado esperado:** la factura llega al cliente con el mismo número y la incidencia queda cerrada.

**Si algo sale mal:** si el correo vuelve a rebotar, revisar la dirección con el cliente antes de reintentar; los reintentos no crean facturas nuevas ni consumen numeración.

### 4.11. Registrar una incidencia o disputa

**Quién puede realizarla:** todos los empleados, sobre sus clientes asignados.

**Antes de empezar:** tener localizada la factura o el cliente al que se refiere la incidencia.

**Pasos:**

1. Pulsar «Nueva incidencia / disputa» en el trabajo diario, o abrir la factura o la ficha del cliente y seleccionar la opción de registrar una incidencia.
2. Elegir el tipo: incidencia de facturación o disputa de un pago.
3. Rellenar el responsable, la prioridad, el motivo y, en las disputas, la fecha de revisión.
4. Añadir los adjuntos con su tipo y descripción, y los comentarios internos si hacen falta.
5. Indicar si se pausan los recordatorios mientras se resuelve.
6. Enviar.

**Resultado esperado:** la incidencia queda registrada en el historial y, si se ha pedido, los recordatorios y avisos de impago se detienen.

**Si algo sale mal:** sin factura, sin cliente o sin responsable no se puede enviar; el sistema pide esos campos. Cancelar la deuda o declararla incobrable exige motivo y aprobación (apartado 4.19).

### 4.12. Generar y exportar un informe

**Quién puede realizarla:** todos los empleados; el Usuario Operativo, solo sobre sus clientes.

**Antes de empezar:** haber iniciado sesión. El informe incluye solo los clientes que el rol permite ver.

**Pasos:**

1. Abrir la ficha del cliente o de la factura sobre la que se quiere el informe y seleccionar la opción de generar un informe.
2. Elegir el tipo de informe y aplicar los filtros: periodo, cliente, responsable, país, sector, estado, tipo y moneda.
3. Generar el informe y revisarlo en pantalla.
4. Exportarlo a CSV o PDF, o programarlo si se repite en el tiempo.

**Resultado esperado:** el informe aparece en el sistema y la exportación queda registrada con la fecha, los filtros y el usuario que la hizo.

**Si algo sale mal:** si falta un dato necesario, el sistema avisa y devuelve a la pantalla indicando qué completar. Si la exportación se interrumpe, se aborta entera y puede repetirse. Las exportaciones masivas quedan auditadas.

### 4.13. Registrar un empleado

**Quién puede realizarla:** AD y SA.

**Antes de empezar:** disponer de un correo del dominio de la empresa. La cuenta se crea desde la aplicación, no desde el registro público.

**Pasos:**

1. En el trabajo diario, pulsar «Registrar empleado».
2. Introducir los datos personales y el correo de la empresa.
3. Asignar el rol. El rol de Super Administrador no se elige en este formulario.
4. Asignar los clientes que vaya a llevar, si ya se conocen.
5. Confirmar. El sistema crea la cuenta y envía la invitación.

**Resultado esperado:** el empleado puede iniciar sesión con su correo desde ese momento.

**Si algo sale mal:** si el correo no existe, no es del dominio o ya estaba registrado, la operación se cancela con un mensaje que indica cuál de los tres casos es.

### 4.14. Desactivar un empleado

**Quién puede realizarla:** AD y SA.

**Antes de empezar:** debe quedar al menos otro empleado activo que pueda asumir los clientes.

**Pasos:**

1. Abrir Historiales y fichas y entrar en la pestaña de empleados.
2. Seleccionar la fila del empleado y la opción de desactivar la cuenta.
3. Leer el aviso con los efectos de la operación y confirmar.

**Resultado esperado:** la cuenta queda desactivada, sus clientes se reasignan a otros empleados y sus movimientos se conservan. Si el mismo correo se registra de nuevo, recupera su historial.

**Si algo sale mal:** si la plantilla es tan reducida o la cartera tan grande que no hay a quién reasignar, el sistema cancela la operación y lo explica.

### 4.15. Asignar, quitar o delegar clientes

**Quién puede realizarla:** AD y SA.

**Antes de empezar:** el cliente debe estar registrado y el empleado de destino, activo.

**Pasos:**

1. Abrir la ficha del cliente y seleccionar la opción de asignar o reasignar.
2. Elegir el empleado de destino.
3. Si la cesión es temporal, marcar la delegación e indicar su duración.
4. Confirmar.

**Resultado esperado:** la responsabilidad del cliente pasa al nuevo empleado, con sus tareas y avisos. En la delegación temporal, la asignación vuelve al titular al terminar el plazo.

**Si algo sale mal:** si el empleado de destino ya tiene ese cliente, el sistema avisa y no duplica la asignación. Los clientes retirados a un empleado dejan de aparecer en su cartera desde ese momento.

### 4.16. Registrar un cliente y su suscripción

**Quién puede realizarla:** AD y SA.

**Antes de empezar:** disponer de los datos fiscales de la empresa y, si la suscripción se contrata en el alta, de los documentos firmados.

**Pasos:**

1. Pulsar «Nuevo cliente» en el trabajo diario o en Historiales y fichas.
2. Introducir los datos de la empresa y los datos fiscales.
3. Añadir al menos un contacto de facturación.
4. Configurar la suscripción si se contrata en ese momento: fecha de inicio, plan, tarifa, condiciones de pago y documentos firmados.
5. Revisar el prorrateo del primer mes cuando la fecha de inicio no es el día 1.
6. Confirmar.

**Resultado esperado:** el cliente queda registrado, con su suscripción activa o pendiente de activar.

**Si algo sale mal:** si faltan datos fiscales, la ficha se guarda marcada como incompleta y la emisión de facturas y la activación de recurrencias quedan bloqueadas hasta completarlos. Si el identificador fiscal ya existía por un cliente dado de baja, el sistema ofrece reactivar la ficha anterior en lugar de crear otra.

### 4.17. Importar clientes desde CSV

**Quién puede realizarla:** AD y SA.

**Antes de empezar:** disponer del archivo CSV y saber si la carga es de clientes o de histórico de facturas.

**Pasos:**

1. Pulsar «Importar CSV» en el trabajo diario o en Historiales y fichas y seleccionar el archivo.
2. Indicar el tipo de carga.
3. Revisar el mapeo de columnas y la vista previa, y ajustar el mapeo si alguna columna no se ha reconocido.
4. Leer los avisos de duplicados o de filas con errores.
5. Confirmar la importación.

**Resultado esperado:** los registros válidos se cargan. Las facturas históricas entran con estado migradas, sin enviarse al cliente y sin consumir numeración de las series actuales. El resumen final indica cuántos registros se han cargado y cuántos se han omitido.

**Si algo sale mal:** si el archivo no es un CSV válido, está vacío o no permite mapear las columnas obligatorias, el proceso se cancela con el detalle del fallo y no se modifica nada. Si hay filas conflictivas, se puede continuar solo con las correctas.

### 4.18. Revisar el rango anual de un cliente

**Quién puede realizarla:** AD y SA.

**Antes de empezar:** el cliente debe tener una suscripción activa y una revisión anual pendiente.

**Pasos:**

1. Localizar la revisión pendiente en la lista de tareas del trabajo diario y pulsar «Calcular rango», o abrirla desde la ficha del cliente.
2. Introducir la facturación anual verificada del cliente.
3. Revisar el rango y el precio que el sistema propone según la tabla de tarifas vigente.
4. Enviar la propuesta a aprobación.
5. Aprobada la propuesta, el sistema aplica la tarifa desde la siguiente facturación.

**Resultado esperado:** la revisión deja de figurar como pendiente y queda registrado quién aprobó, cuándo, el precio anterior y el nuevo.

**Si algo sale mal:** si la cifra introducida no es un número válido, el sistema no continúa. Si la revisión mantiene el mismo tramo, se confirma la comprobación sin cambiar el precio. Si la regla exige separación de funciones, quien introduce la cifra no puede aprobarla.

### 4.19. Aprobar o rechazar solicitudes

**Quién puede realizarla:** AD y SA, según el umbral de cada uno.

**Antes de empezar:** debe haber al menos una solicitud pendiente asignada al usuario.

**Pasos:**

1. Abrir la lista de tareas y aprobaciones pendientes del trabajo diario, o la bandeja de notificaciones.
2. Revisar la lista: tipo de solicitud, cliente, importe, quién la pidió y por qué necesita aprobación.
3. Abrir una solicitud para ver su detalle y su efecto, por ejemplo el precio anterior y el nuevo.
4. Pulsar «Aprobar», añadiendo un comentario si conviene, o «Rechazar» indicando el motivo.

**Resultado esperado:** la solicitud queda aprobada o rechazada, la operación se aplica o se descarta, y el solicitante recibe la decisión.

**Si algo sale mal:** si se intenta aprobar una solicitud propia cuando la regla exige separación de funciones, el sistema lo bloquea. Si el importe supera el umbral del administrador, la solicitud se deriva al Super Administrador. Si el aprobador asignado no está disponible, otro administrador puede reasignarla y la reasignación queda registrada.

### 4.20. Rectificar una factura emitida

**Quién puede realizarla:** AD y SA.

**Antes de empezar:** la factura debe estar emitida. Una factura en borrador se corrige directamente; una emitida no se modifica nunca.

**Pasos:**

1. Abrir la factura emitida y seleccionar la opción de rectificar.
2. Indicar las líneas o importes que se corrigen y el motivo.
3. Revisar en la pantalla de rectificación (UI-34) los importes corregidos y cómo queda el saldo del cliente.
4. Confirmar.

[Insertar boceto de la pantalla de rectificación (UI-34)]

**Resultado esperado:** se emite una factura rectificativa vinculada a la original, con su número, su PDF y su envío. La original no cambia, queda marcada como rectificada y el saldo del cliente se recalcula.

**Si algo sale mal:** sin motivo no se puede continuar. Si el importe rectificado supera el umbral, la rectificativa espera la aprobación del apartado 4.19. Una factura solo se puede rectificar una vez, y una factura ya rectificada no admite más cambios.

### 4.21. Conciliar un cobro a mano

**Quién puede realizarla:** el Administrador y el Usuario Operativo; este último, solo sobre sus clientes asignados.

**Antes de empezar:** el sistema debe haber dejado el cobro sin conciliar por falta de coincidencia o por ambigüedad.

**Pasos:**

1. Abrir el aviso de cobro pendiente desde el trabajo diario, o pulsar «Conciliar cobro».
2. Comparar el movimiento recibido con las facturas pendientes del cliente: importe, fecha, moneda, concepto y referencia.
3. Seleccionar la factura que corresponde y confirmar la conciliación.

**Resultado esperado:** la factura pasa a pagada, el movimiento queda emparejado y la operación se registra en la auditoría.

**Si algo sale mal:** si el pago no se puede emparejar, la conciliación se cancela dejando constancia del motivo, y la factura sigue impagada. No se puede conciliar sobre una factura anulada ni sobre una que ya tiene su cobro. Si una conciliación se revierte, la factura vuelve a estar pendiente de pago y el cobro puede conciliarse de nuevo.

### 4.22. Gestionar los datos personales de un contacto

**Quién puede realizarla:** AD y SA.

**Antes de empezar:** el cliente debe estar dado de baja o haber solicitado la supresión de sus datos.

**Pasos:**

1. Abrir la ficha del cliente y entrar en la pestaña de datos y contactos.
2. Comprobar el periodo de conservación que corresponde a la ficha.
3. Seleccionar la opción de anonimizar o de eliminar los datos personales.
4. Leer el aviso con lo que se conserva y lo que se pierde, y confirmar.

**Resultado esperado:** los datos personales se sustituyen o se eliminan, mientras las facturas y los movimientos contables se conservan por obligación legal.

**Si algo sale mal:** si el plazo de conservación no ha terminado, el sistema solo permite anonimizar. La eliminación definitiva exige la aprobación correspondiente y queda registrada.

### 4.23. Consultar el dashboard financiero

**Quién puede realizarla:** el Administrador.

**Antes de empezar:** haber iniciado sesión como Administrador.

**Pasos:**

1. Abrir el Dashboard financiero (UI-22) desde la barra de navegación.
2. Elegir la vista: semanal, mensual o anual.
3. Revisar las cifras: facturado, cobrado, pendiente, vencido o en disputa, recurrente mensual, mayores importes pendientes, tiempo medio de cobro y previsión.
4. Seleccionar una cifra para abrir su detalle (UI-22.5). Desde el dashboard también se pueden exportar los datos.

![Dashboard financiero (UI-22)](../prototipos/UI-22.png)

**Resultado esperado:** el detalle muestra las facturas o los clientes que componen la cifra seleccionada.

**Si algo sale mal:** si una cifra aparece a cero o no cuadra, comprobar primero el periodo elegido y el estado de las facturas; una factura anulada o rectificada no suma en facturado.

### 4.24. Supervisar el sistema

**Quién puede realizarla:** SA.

**Antes de empezar:** haber iniciado sesión como Super Administrador.

**Pasos:**

1. Abrir Salud y supervisión (UI-05) desde la barra de navegación.
2. Revisar el resumen superior: último tic del reloj, errores sin resolver y registros de auditoría.
3. Recorrer las pestañas: errores del sistema (por ejemplo, correos rebotados o fallos de la pasarela de pago), movimientos globales y auditoría no editable.
4. Si un elemento lo requiere, pulsar «Copia de seguridad», seleccionar una copia anterior y restaurarla.

![Salud y supervisión del sistema (UI-05)](../prototipos/UI-05.png)

**Resultado esperado:** la incidencia queda localizada y, si se restaura, el sistema recupera el estado de la copia elegida.

**Si algo sale mal:** la restauración sobrescribe el estado actual, así que conviene anotar antes qué se va a recuperar. Un error que se repite después de restaurar apunta a la causa, no al dato.

### 4.25. Configurar el sistema

**Quién puede realizarla:** SA.

**Antes de empezar:** haber iniciado sesión como Super Administrador y conocer los valores aprobados por la empresa.

**Pasos:**

1. Abrir Ajustes y periodos (UI-06) y elegir la pestaña: parámetros generales (IVA, plazos, recordatorios, umbrales de aprobación, límite de clientes por Usuario Operativo, entre otros), ajustes puntuales, o festivos y filtros.
2. Pulsar «Editar valores» y modificar los necesarios, o crear, modificar o eliminar un ajuste puntual.
3. Guardar los cambios y enviarlos a validación.
4. Una vez validados, el sistema aplica la configuración a las facturas y registros nuevos.

![Ajustes del sistema, pestaña de parámetros generales (UI-06)](../prototipos/UI-06.png)

**Resultado esperado:** la configuración queda guardada y se aplica desde ese momento, sin alterar lo ya emitido.

**Si algo sale mal:** si la validación no llega, los cambios quedan sin aplicar y la configuración anterior sigue vigente. Un cambio de umbral no recalcula las solicitudes ya aprobadas.

### 4.26. Cerrar o reabrir un periodo administrativo

**Quién puede realizarla:** el Administrador y el Super Administrador, con el permiso correspondiente.

**Antes de empezar:** contar con el permiso de los responsables de la empresa para el periodo que se quiere cerrar o reabrir.

**Pasos:**

1. Abrir Ajustes y periodos y entrar en la pestaña de periodos administrativos.
2. Desplegar el periodo y pulsar «Cerrar», si está vigente, o «Reabrir», si está cerrado.
3. Confirmar la operación.

[Insertar boceto de la pestaña de periodos administrativos (UI-06)]

**Resultado esperado:** al cerrar, el sistema emite el informe del periodo, archiva sus movimientos y bloquea cualquier cambio en las facturas del periodo. Al reabrir, el periodo vuelve a admitir cambios y el sistema guarda una copia del estado anterior. Aun así, una factura emitida solo se corrige mediante una rectificativa (apartado 4.20).

**Si algo sale mal:** sin el permiso de los responsables de la empresa la operación no se aplica. No se pueden reabrir periodos cerrados hace más tiempo que la antigüedad máxima de reapertura configurada en los parámetros generales.

## 5\. Problemas frecuentes y ayuda

| Problema | Qué puede hacer el usuario |
| :---- | :---- |
| El inicio de sesión falla con los datos correctos | Comprobar mayúsculas y el correo completo; si persiste, usar la recuperación de contraseña. La cuenta puede estar desactivada. |
| No llega el correo de recuperación | Revisar la carpeta de correo no deseado y confirmar que la dirección es la de la cuenta. |
| Un cliente no aparece en la búsqueda | Comprobar que está asignado a la cartera del usuario. Un Usuario Operativo solo ve sus clientes. |
| Falta una opción que otros compañeros sí tienen | La opción depende del rol. Pedir al Administrador el cambio de rol si corresponde. |
| Un campo aparece marcado al guardar | El aviso junto al campo indica el formato esperado. Los datos ya introducidos se conservan. |
| El sistema avisa de que la ficha se ha modificado | Otra persona ha guardado antes. Recargar la ficha y volver a aplicar los cambios. |
| No se puede modificar una factura emitida | Es el comportamiento previsto. La corrección se hace con una rectificativa (apartado 4.20). |
| La factura se emitió pero el cliente no la ha recibido | Abrir la incidencia de entrega desde el trabajo diario y reenviar (apartado 4.10). |
| La factura queda pendiente de aprobación | El importe o el vencimiento requieren validación. Se emite al aprobarse (apartado 4.19). |
| Un cobro no aparece como pagado | Puede estar esperando conciliación manual. Revisarlo en el apartado 4.21. |
| Los recordatorios de una factura han desaparecido | La factura está en disputa o tiene los avisos pausados por una incidencia (apartado 4.11). |
| No se puede cerrar el periodo | Falta el permiso de los responsables o hay facturas en un estado que lo impide. |
| Se cerró la pestaña sin guardar | En formularios largos el sistema conserva un borrador automático; recuperarlo al volver a abrir. |
| La pantalla se ve incompleta en el teléfono | Girar el dispositivo o ampliar la ventana. La interfaz se adapta al tamaño de la pantalla y mantiene las mismas opciones. |

Si el problema no aparece en la tabla, el primer contacto es el Administrador. Las incidencias que afectan a varias personas o al funcionamiento del sistema las revisa el Super Administrador desde la tabla de salud.

## 6\. Cobertura (anexo técnico breve)

| Apartado | Operación | Caso de uso | Pantallas |
| :---- | :---- | :---- | :---- |
| 2 | Iniciar y cerrar sesión | CU-01, CU-01.5 | UI-01, COMP-01 |
| 4.1 | Consultar el trabajo del día | CU-22 | UI-02 |
| 4.2 | Buscar elementos | CU-26 | UI-03 (buscador de la cabecera) |
| 4.3 | Revisar notificaciones | CU-10, CU-11, CU-13, CU-17 a CU-19, CU-23 | COMP-02 |
| 4.4 | Consultar y modificar la ficha | CU-05 | UI-04, MOD-02 |
| 4.5 | Dar de baja a un cliente | CU-07 | UI-04, MOD-06 |
| 4.6 | Solicitar una excepción comercial | CU-10 | UI-04, MOD-02 |
| 4.7 | Crear una factura puntual | CU-12 | UI-04, UI-11 |
| 4.8 | Emitir una factura | CU-13 | UI-14.02, UI-33 |
| 4.9 | Consultar una factura y su PDF | CU-16 | UI-14.02 |
| 4.10 | Reenviar un envío fallido | CU-17 | UI-02, COMP-02 |
| 4.11 | Registrar una incidencia o disputa | CU-19, CU-23 | MOD-05 |
| 4.12 | Generar y exportar informes | CU-25 | UI-04 o UI-14.02, MOD-04 |
| 4.13 | Registrar un empleado | CU-02 | UI-02, MOD-01 |
| 4.14 | Desactivar un empleado | CU-02.5 | UI-03 |
| 4.15 | Asignar, quitar o delegar clientes | CU-03, CU-03.5 | UI-04, UI-03 |
| 4.16 | Registrar un cliente y su suscripción | CU-04, CU-08 | UI-02 o UI-03, MOD-02 |
| 4.17 | Importar clientes desde CSV | CU-06 | MOD-03 |
| 4.18 | Revisar el rango anual | CU-09 | UI-02 o UI-04, MOD-04 |
| 4.19 | Aprobar o rechazar solicitudes | CU-11 | UI-02, COMP-02 |
| 4.20 | Rectificar una factura emitida | CU-15 | UI-14.02, UI-34 |
| 4.21 | Conciliar un cobro a mano | CU-21 | UI-02, MOD-05 |
| 4.22 | Gestionar datos personales | CU-30 | UI-04 |
| 4.23 | Consultar el dashboard financiero | CU-24 | UI-22, UI-22.5 |
| 4.24 | Supervisar el sistema | CU-28 | UI-05 |
| 4.25 | Configurar el sistema | CU-27 | UI-06 (pestañas 1 a 3) |
| 4.26 | Cerrar o reabrir un periodo | CU-29 | UI-06 (pestaña 4) |

Quedan fuera del manual los casos de uso sin intervención del usuario: facturación recurrente (CU-14), recordatorios y avisos de impago (CU-18), conciliación automática (CU-20) y la consulta de la API (CU-31). El apartado 4.21 explica qué ocurre cuando la conciliación automática no puede resolver un cobro.

Los apartados 2 y 4 cubren los casos de uso con pantalla propia: CU-01, CU-01.5, CU-02 a CU-13, CU-15 a CU-17, CU-19, CU-21 a CU-30.

&nbsp;