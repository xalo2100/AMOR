---
name: "mejoras-desde-comentarios"
description: "Recopila comentarios y reseñas de internet (app stores, Reddit, X/Twitter, foros, reseñas de competidores) sobre una app o su categoría, detecta patrones y los convierte en una lista priorizada de mejoras de producto con evidencia y enlaces. Úsalo cuando el usuario quiera mejorar la app con feedback de internet, analizar reseñas, hacer voice-of-customer, investigar quejas/pedidos de usuarios, o estudiar a la competencia (p. ej. Kinnai)."
---

# Mejoras desde comentarios (Voice of Customer → backlog)

Convierte comentarios reales de internet en mejoras accionables para AMOR
(app de coparentalidad). La meta no es resumir reseñas, sino **producir cambios
priorizados** con evidencia que los respalde.

## Cuándo usar este skill
- "Mejora la app con lo que dice la gente en internet."
- "Analiza las reseñas de Kinnai / apps de coparentalidad."
- "¿Qué se quejan los usuarios de estas apps?"
- "Arma un backlog con el feedback de los usuarios."

## Principios
- **Evidencia, no opinión propia**: cada hallazgo se respalda con una cita real y
  su enlace. Nunca inventes reseñas, cifras ni citas. Si no hay dato, dilo.
- **Patrones, no anécdotas**: prioriza lo que se repite en varias fuentes; marca lo
  que es un caso aislado.
- **Alineado a AMOR**: filtra y prioriza según la visión del producto —
  corresponsabilidad (ambos padres), tono neutral y no acusatorio, interés
  superior del niño, privacidad de datos de menores.
- **Respeto y privacidad**: no copies datos personales de quien comenta; usa el
  contenido como señal, no como dato identificable.

## Flujo de trabajo

### 1. Definir objetivo y fuentes
Aclara con el usuario (o asume y dilo):
- ¿Sobre **AMOR**, sobre un **competidor** (Kinnai, OurFamilyWizard, 2houses,
  Cozi, AppClose…) o sobre la **categoría** (coparentalidad, pensión, visitas)?
- Mercado/idioma (por defecto: Chile, español).

### 2. Recopilar comentarios (usar WebSearch / web-fetch)
Busca en varias fuentes y guarda **cita + URL + fuente + fecha** de cada señal:
- **App stores**: Google Play y App Store (reseñas de la app o del competidor).
- **Reddit** y foros (r/divorce, r/coparenting, grupos locales).
- **X/Twitter**, Facebook, grupos y comentarios públicos.
- **Blogs, prensa y comparativas** de apps de coparentalidad.
- **Sitios de reviews** (Trustpilot, Product Hunt, Capterra, G2).

Consejos de búsqueda:
- Consultas como: `"Kinnai" opiniones`, `coparentalidad app reseñas`,
  `app pensión alimentos chile problemas`, `OurFamilyWizard complaints`.
- Para páginas concretas, lee el contenido (no inventes lo que dice).
- Si una fuente bloquea el acceso, descártala y usa otra.

### 3. Extraer y categorizar
Clasifica cada señal en:
- **Bugs / fallas** (crashes, pagos que no registran, notificaciones).
- **Pedidos de función** (lo que falta y piden).
- **Fricción de UX** (confuso, difícil de invitar al otro padre, etc.).
- **Confianza / seguridad / privacidad** (dudas con datos de menores, evidencia legal).
- **Precio / modelo de negocio**.
- **Tono / conflicto** (quejas de apps que empeoran la pelea → oportunidad para AMOR).
- **Elogios** (qué valoran — para no romperlo).

### 4. Priorizar
Para cada tema, estima: **frecuencia** (en cuántas fuentes aparece),
**impacto** (en retención/confianza), **esfuerzo** (bajo/medio/alto) y
**encaje con AMOR** (¿refuerza corresponsabilidad/neutralidad/privacidad?).
Ordena por valor/esfuerzo.

### 5. Entregar un backlog accionable
Produce una tabla priorizada. Para cada ítem:
- **Mejora propuesta** (qué construir/ajustar en AMOR, concreto).
- **Evidencia**: 1–3 citas reales con enlace.
- **Categoría**, **prioridad** (Alta/Media/Baja) y **esfuerzo** estimado.
- **Dónde toca** en el código/modelo (pantalla, tabla, función) cuando se pueda.

Cierra con: 3 "quick wins" (alto impacto, bajo esfuerzo) y 2 apuestas grandes.

### 6. (Opcional) Convertir en trabajo
Si el usuario quiere, crea issues en GitHub o propone tareas con el backlog,
una por mejora, con su evidencia.

## Mapa rápido de AMOR (para ubicar mejoras)
- Pantallas: `apps/mobile/app` (login, invitación, tabs: inicio/pensión/gastos/
  visitas/hijos, asistente, admin).
- Datos/RLS y funciones: `supabase/migrations`, `supabase/functions`.
- Features por dominio: `apps/mobile/src/features/*`.
- Docs de producto/legal: `docs/`.

## Qué NO hacer
- No inventar reseñas, estrellas, métricas ni tendencias.
- No tratar una queja aislada como patrón.
- No copiar nombres/datos personales de quienes comentan.
- No proponer cambios que rompan la neutralidad de tono o la privacidad de menores.
