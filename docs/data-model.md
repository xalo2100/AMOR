# Modelo de datos — AMOR

Principios:

- **Neutral de género**: roles `progenitor_a` / `progenitor_b` (nunca mamá/papá). Nunca "deudor" en la UI; el estado es `pending` ("pago pendiente").
- **Multi-caso**: la unidad es `family` (el "caso"). Un usuario puede pertenecer a varias familias.
- **Motor legal por país**: las reglas (pensión, deudores, régimen) NO se hardcodean en columnas. Viven en `country_ruleset.rules` (jsonb) y en `agreement.terms` (jsonb). Fase 1 usa CL; fase 3 agrega países sin migrar esquema.
- **Aislamiento estricto por RLS**: cada fila se filtra por pertenencia a la familia (`member`).
- **Reversibilidad**: el modo de relación se guarda en `family.relationship_mode` y cada cambio en `relationship_mode_history`.

## Enums

| Enum | Valores |
|---|---|
| `member_role` | `progenitor_a`, `progenitor_b`, `tercero_autorizado` |
| `invite_status` | `pending`, `active`, `guest` |
| `relationship_mode` | `colaborativo`, `estructurado`, `protegido`, `individual` |
| `agreement_status` | `draft`, `active`, `superseded` |
| `payment_status` | `pending`, `reported`, `confirmed`, `disputed` |
| `expense_category` | `salud`, `colegio`, `actividades`, `otro` |
| `expense_status` | `proposed`, `approved`, `disputed`, `settled` |
| `visit_type` | `recurring`, `vacation`, `special`, `change_request` |
| `visit_status` | `scheduled`, `confirmed`, `requested`, `rejected`, `completed` |
| `document_kind` | `receipt`, `school`, `health`, `legal`, `other` |
| `reminder_channel` | `push` |
| `reminder_status` | `scheduled`, `sent`, `cancelled` |

## Tablas (fase 1)

- **family** — caso. `country_code`, `currency`, `timezone`, `relationship_mode`.
- **relationship_mode_history** — auditoría de cambios de modo.
- **member** — pertenencia + rol neutro. `user_id` nullable (invitado por magic link).
- **invitation** — token de invitación (link WhatsApp / magic link), expiración, estado.
- **child** — ficha del hijo (salud, alergias, colegio, tallas, contactos en jsonb).
- **authorized_person** — terceros autorizados (retiro/contacto) por hijo.
- **agreement** — acuerdo versionado. `terms` jsonb (monto pensión, día pago, % gastos por categoría, régimen visitas).
- **support_payment** — periodo esperado de pensión + comprobante + confirmación.
- **expense** — gasto extraordinario + split + comprobante.
- **expense_share** — cuánto le toca a cada member de un gasto (alimenta el saldo).
- **visit** — evento de visita (recurrente/vacaciones/especial/solicitud de cambio) + check-in (jsonb, GPS fase 2).
- **visit_rule** — régimen recurrente (patrón jsonb) ligado a `agreement`.
- **document** — metadata de archivos en Storage (bucket privado).
- **reminder** — recordatorio escalonado (offset_days) por pago/visita/gasto.
- **activity_log** — bitácora inmutable (modo protegido + informe PDF fase 2).

## Tablas preparadas (fase 2/3, mínimas / vacías)

- **country_ruleset** — motor legal por país (jsonb de reglas).
- **bank_connection**, **bank_transaction** — finanzas abiertas (Ley Fintec 21.521).
- **message**, **message_tone_check** — chat con filtro de tono por IA.

## Saldo automático

`balance_ledger` se expone como **vista** que suma:
`+ expense_share` que le corresponde a cada member `−` lo que ya pagó/aportó.
El botón "ponerme al día" lee el neto por member de esa vista.
