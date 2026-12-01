# Presentacion — TurbineH · Entrega 2

Paquete autonomo de la presentacion (24 diapositivas) basado en
`Temp\ADA\Presentacion_oscuro.html`.

Abrir `index.html` con doble clic: no hace falta servidor, todo funciona desde
archivo local.

## Estructura

```text
Presentacion/
├── index.html
├── css/
│   └── deck.css
├── javascript/
│   └── deck.js
└── img/
    ├── light/     51 diagramas para el tema claro
    └── dark/      51 diagramas para el tema oscuro
```

Cada diagrama existe en dos versiones con el mismo nombre de archivo:
`img/light/` y `img/dark/`. `index.html` no contiene imagenes incrustadas: cada
`<img>` lleva `data-light` y `data-dark`, y `javascript/deck.js` cambia la fuente
cuando cambia el tema (boton `Tema`, atajo `T`).

Los diagramas estan en blanco y negro. La mayoria son SVG: se amplian sin
perder nitidez a cualquier tamano. Los que solo existen como mapa de bits se
guardaron al doble de su resolucion original.

## Temas

- Oscuro: tema por defecto (`<body class="dark">`), superficie `#0e0e12`.
- Claro: se obtiene quitando la clase `dark`; la eleccion se recuerda en
  `localStorage` (`turbineh-theme`).

## Como se produjeron las dos versiones

1. Los diagramas con fuente `.puml` en el proyecto se volvieron a renderizar con
   PlantUML (estilo por defecto, salida vectorial).
2. Los diagramas que ya estaban en SVG se conservaron y se redujeron a su
   luminancia.
3. Los diagramas que solo existen como captura o recorte de PDF se convirtieron a
   escala de grises y se escalaron al doble, para que una pantalla de alta
   densidad no tenga que inventar pixeles.
4. La copia oscura de cada archivo se obtiene por inversion de la luminancia: el
   papel blanco pasa a la superficie `#0e0e12` y la tinta oscura a `#f4f4fb`.
   Para los SVG la sustitucion es exacta sobre los codigos de color.

Las fuentes `.puml` reales del proyecto siguen en el repositorio `Elefantes`
(`entrega2/diagramas/`) y en la carpeta de Drive `2. Entrega 2 - Diseno`.

## Notas

- No se ha modificado nada en el repositorio del proyecto.
- La presentacion subida a GitHub por otro miembro del grupo no se ha tocado.
