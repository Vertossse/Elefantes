# Implementacion de la emision de facturas (CU-12 y CU-13)

Implementacion opcional de la Entrega 3: crear un borrador de factura puntual y emitirlo, siguiendo las clases
finales y la capa de patrones de diseno. Los repositorios estan en memoria y el envio por correo y WhatsApp es simulado.

## Requisitos

- JDK 21 o superior.
- Maven 3.9 o superior (descarga JUnit 5 la primera vez).

## Ejecutar las pruebas

```
mvn test
```

Cada caso de uso tiene sus pruebas: `EmisionFacturaTest` (CU-12 y CU-13) y `PatronesTest` (cada patron).

## Estructura

| Paquete | Contenido |
|---|---|
| `turbine.modelo` | Entidades: `Factura`, `FacturaPuntual`, `Cliente`, `Contacto`, `Concepto`, `Usuario` y subclases, `Movimiento`, `Notificacion` y subclases, `AjustesSistema` (Singleton). |
| `turbine.repositorio` | `Repositorio<T>`, `RepositorioSobreescritura<T>`, `Filtro<T>` (Specification) y repositorios en memoria. |
| `turbine.patron` | Factory Method (`CreadorFactura`), Builder (`DirectorFactura`), Proxy (`ProxyRepositorioFacturas`), Bridge (`EnvioFactura`, `CanalEnvio`). |
| `turbine.gestor` | `GestorFacturas` (Facade), `GestorAprobaciones`, `GestorNotificaciones` y `GestorMovimientos` (Factory Method), `AutenticadorValidador` (Static Guard). |
