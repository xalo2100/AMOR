# Contexto legal — Chile (POR VALIDAR CON ABOGADO)

> ⚠️ Estas notas orientan el diseño del producto. **No son asesoría legal.** Toda
> regla que afecte derechos (montos, plazos, deudores) debe validarse con un
> abogado/a y mantenerse en `country_ruleset.rules`, nunca hardcodeada en la app.

## Normas de referencia

| Tema | Norma | Impacto en el producto |
|---|---|---|
| Pensión de alimentos | **Ley 14.908** | Monto, periodicidad, reajuste. Guardar en `agreement.terms`. |
| Registro Nacional de Deudores | **Ley 21.389** | Fase 2+: evidencia de cumplimiento/incumplimiento. Nunca usar el término "deudor" en la UI de cara al usuario. |
| Relación directa y regular | Régimen de visitas | Modela `visit` + `visit_rule`. |
| Mediación obligatoria | — | Fase 2: informe PDF para mediación/tribunal desde `activity_log`. |
| Corresponsabilidad | **Ley 20.680** | Núcleo del producto: que AMBOS se hagan cargo. |
| Interés superior del niño | Principio rector | Tono, defaults y priorización de la ficha del hijo. |
| Protección de datos | Nueva ley de datos | Datos sensibles de menores: cifrado en tránsito/reposo, mínimos permisos, buckets privados, trazabilidad. |

## Decisiones de diseño derivadas

- **Nunca** "deudor" / tono acusatorio. Estado de pago = `pending` → "pago pendiente".
- Datos de menores: Storage en bucket **privado**, signed URLs de vida corta, columnas sensibles minimizadas.
- `activity_log` inmutable para respaldar mediación (quién hizo qué y cuándo).
- Reglas por país en datos (`country_ruleset`) para habilitar multi-país (fase 3) sin reescribir la app.

## Pendientes para el abogado/a

1. Validez probatoria del registro in-app (check-in, comprobantes) ante tribunal/mediación.
2. Requisitos de la nueva ley de protección de datos para menores (consentimiento, retención, DPO).
3. Reglas de reajuste automático de pensión (IPC / mínimos legales).
4. Qué puede hacer un invitado por magic link sin cuenta (validez de su confirmación de pago).
