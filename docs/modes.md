# Modos de relación

El modo se guarda **por familia/caso** (`family.relationship_mode`) y es **reversible**
(cada cambio queda en `relationship_mode_history`). En **fase 1 el modo solo vive en
datos**: la UI no cambia todavía. La UI por modo llega en fase 2.

| Modo | Para quién | Comportamiento (fase 2) |
|---|---|---|
| `colaborativo` | Se llevan bien | Tono amable, calendario, tareas, gastos. Menos fricción. |
| `estructurado` | Intentan pero cuesta | Más recordatorios, acuerdos claros y explícitos. |
| `protegido` | No se llevan bien | Todo registrado (`activity_log`), mediación IA, lenguaje neutral reforzado. |
| `individual` | Un solo padre participa | Un progenitor registra y genera evidencia; diseñado para enganchar al que no participa. |

## Arquitectura

- `apps/mobile/src/modes/` contendrá la config declarativa por modo (qué pantallas,
  qué recordatorios, qué tono). En fase 1 solo existe el valor en DB y un default
  (`colaborativo`) al crear la familia.
- Ningún comportamiento de fase 1 depende del modo todavía; así el cambio a UI por
  modo en fase 2 no rompe nada.
