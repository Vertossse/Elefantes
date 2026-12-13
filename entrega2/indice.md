# Índice del expediente - Entrega 2

La Entrega 2 se compone de seis PDF. La memoria principal tiene 11 páginas y resume las decisiones; los cinco anexos de `entrega2/evidencias/` contienen los artefactos completos. Este índice dice qué PDF forman el expediente definitivo, cuántas páginas tiene cada uno y qué se evalúa en él.

## 1. Documentos de la entrega

| Documento | Páginas | Tamaño | Ubicación | Contenido |
| --- | --- | --- | --- | --- |
| `informe-final.pdf` | 11 | 395 KB | raíz del repositorio | Memoria: cambios respecto a la Entrega 1, modelo físico (43 tablas), arquitectura de clases y componentes, patrones, roles, indicadores del proceso y síntesis de decisiones |
| `diagrama ER.pdf` | 1 | 192 KB | `entrega2/evidencias/` | Modelo entidad-relación: 43 entidades, claves y relaciones, en una sola hoja |
| `diagrama clases.pdf` | 3 | 132 KB | `entrega2/evidencias/` | Diagrama de clases: responsabilidades, jerarquías, relaciones y reglas de negocio |
| `diagrama arquitectura.pdf` | 1 | 85 KB | `entrega2/evidencias/` | Arquitectura por capas: nodos y conexiones, componentes por bloque y reglas transversales, en una sola hoja |
| `diagrama secuencias.pdf` | 34 | 1,7 MB | `entrega2/evidencias/` | 34 diagramas de secuencia, uno por página, de CU-01 a CU-31, con sus variantes |
| `informe_scrum.pdf` | 11 | 393 KB | `entrega2/evidencias/` | Informes de sprint, tablero y capturas de seguimiento |
| **Total** | **61** | **2,9 MB** |  |  |

Medidas tomadas sobre los PDF regenerados el 13/12/2026. El ER y la arquitectura ocupan una sola hoja; el diagrama de clases se reparte en tres páginas horizontales. Los seis PDF se han vuelto a generar desde sus fuentes: `informe-final.pdf` e `informe_scrum.pdf` desde los `.md`, los tres de diagramas desde PlantUML.

## 2. PDF canónicos y fuentes

| Artefacto canónico | Fuente que lo genera | Regla |
| --- | --- | --- |
| `informe-final.pdf` | `entrega2/informe.md` y `entrega2/cambios_entrega1.md` | si divergen, se regenera el PDF |
| `diagrama ER.pdf` | `entrega2/diagramas/modelo_datos.puml` y `documentacion/modelo_datos.md` | si divergen, se regenera el PDF |
| `diagrama clases.pdf` | `entrega2/diagramas/diagrama_clases.puml` y `documentacion/diagrama_clases.md` | si divergen, se regenera el PDF |
| `diagrama arquitectura.pdf` | `entrega2/diagramas/arquitectura.puml` y `documentacion/arquitectura.md` | si divergen, se regenera el PDF |
| `diagrama secuencias.pdf` | los 34 `.puml` de `entrega2/diagramas/secuencias/` y `documentacion/diagramas_secuencia.md` | si divergen, se regenera el PDF |
| `informe_scrum.pdf` | `entrega2/informe_scrum.md` | si divergen, se regenera el PDF |

Los PDF son lo que se entrega; las fuentes mandan. Ningún artefacto se corrige dos veces ni se duplica entre la memoria y los anexos.

## 3. Cómo se consulta

La memoria principal resume y remite: no repite los anexos. Para un artefacto concreto se abre su PDF en la tabla 1. El orden de lectura es memoria, modelo de datos, clases, arquitectura, secuencias y, aparte, Scrum.
