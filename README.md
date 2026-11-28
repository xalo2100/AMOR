# AMOR 💙

App de **coparentalidad** para Chile, centrada en el **bien superior del niño** y la
**corresponsabilidad**: que _ambos_ progenitores se hagan cargo. Neutral de género,
sin tono acusatorio (nunca "deudor", siempre "pago pendiente").

> Estado: **MVP fase 1** — scaffold + Auth + Familia (invitación por WhatsApp /
> magic link) + Pensión (registro, comprobante, confirmar/cuestionar, historial,
> recordatorios escalonados). Gastos, visitas y ficha del hijo quedan con su
> modelo de datos listo y pantallas "próximamente".

## Stack

- **React Native + Expo (SDK 52, Expo Router)** — un código iOS/Android, deep links.
- **Supabase** (Postgres + Auth + Storage + Edge Functions) — RLS estricta por familia.
- **TanStack Query**, **react-hook-form + zod**, **date-fns-tz**.
- Español de Chile, **CLP**, **America/Santiago**.

## Estructura

```
apps/mobile/            App Expo (Expo Router)
  app/                  Rutas: (auth), (tabs), invitacion/[token]
  src/                  components, features, lib, theme
packages/types/         Tipos de dominio compartidos
packages/legal-engine/  Motor legal por país (CL; reglas en datos, no hardcode)
supabase/
  migrations/           Esquema + RLS + Storage
  functions/            Edge Functions (send-invitation, dispatch-reminders)
  seed.sql              Ruleset de Chile
docs/                   data-model, legal-cl (POR VALIDAR), modes
```

## Puesta en marcha (local)

Requisitos: **Node ≥ 20**, **Docker** (para Supabase local), **Supabase CLI**,
y la app **Expo Go** en tu teléfono (o un simulador).

```bash
# 1) Dependencias
npm install

# 2) Supabase local (levanta Postgres, Auth, Storage, Studio)
npx supabase start
#   Copia la ANON KEY que imprime al final.

# 3) Variables de entorno de la app
cp .env.example apps/mobile/.env
#   Pega EXPO_PUBLIC_SUPABASE_ANON_KEY (y la URL si cambió).

# 4) Migraciones + seed
npx supabase db reset        # aplica migrations/ y seed.sql

# 5) Tipos TS desde la DB (opcional)
npm run db:types

# 6) Levanta la app
npm run mobile               # luego escanea el QR con Expo Go
```

**Emails/OTP en desarrollo:** se capturan en **Inbucket** → http://127.0.0.1:54324
(ahí ves el código de 6 dígitos del login y de las invitaciones).

**Deep link de invitación:** la app genera la URL de pruebas con Expo
(`Linking.createURL`): en Expo Go sale un `exp://…/invitacion/<token>` y en la app
instalada `amor://invitacion/<token>`. Aún **sin dominio real** — cuando se defina
el nombre/dominio se mapea a universal/app links.

## Fases siguientes (modelo de datos ya preparado)

- **Fase 2:** conexión bancaria (Ley Fintec 21.521), chat con filtro de tono por IA,
  informe PDF para mediación/tribunal, **UI por modo** (colaborativo/estructurado/
  protegido/individual).
- **Fase 3:** asistente IA legal, alianzas con mediadores, multi-país
  (`country_ruleset`).

## Legal

Ver [`docs/legal-cl.md`](docs/legal-cl.md). **Todas las reglas legales deben
validarse con un abogado/a.** Datos sensibles de menores: Storage privado, signed
URLs de vida corta, RLS estricta, bitácora (`activity_log`).
