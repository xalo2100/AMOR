-- ╔══════════════════════════════════════════════════════════════╗
-- ║ AMOR — 0001: extensiones, enums y funciones auxiliares        ║
-- ╚══════════════════════════════════════════════════════════════╝

create extension if not exists "pgcrypto";   -- gen_random_uuid()
create extension if not exists "pg_cron" schema extensions;  -- recordatorios (fase 1/2)

-- ── Enums (roles neutros de género, estados sin tono acusatorio) ──
create type member_role        as enum ('progenitor_a', 'progenitor_b', 'tercero_autorizado');
create type invite_status      as enum ('pending', 'active', 'guest');
create type relationship_mode  as enum ('colaborativo', 'estructurado', 'protegido', 'individual');
create type agreement_status   as enum ('draft', 'active', 'superseded');
-- 'pending' = "pago pendiente" (NUNCA "deudor")
create type payment_status     as enum ('pending', 'reported', 'confirmed', 'disputed');
create type expense_category   as enum ('salud', 'colegio', 'actividades', 'otro');
create type expense_status     as enum ('proposed', 'approved', 'disputed', 'settled');
create type visit_type         as enum ('recurring', 'vacation', 'special', 'change_request');
create type visit_status       as enum ('scheduled', 'confirmed', 'requested', 'rejected', 'completed');
create type document_kind      as enum ('receipt', 'school', 'health', 'legal', 'other');
create type reminder_channel   as enum ('push');
create type reminder_status    as enum ('scheduled', 'sent', 'cancelled');

-- ── updated_at automático ──
create or replace function public.set_updated_at()
returns trigger
language plpgsql
as $$
begin
  new.updated_at := now();
  return new;
end;
$$;

-- NOTA: el helper public.is_family_member() se crea en 0002b, DESPUÉS de la
-- tabla `member`, porque Postgres valida el cuerpo de una función SQL contra
-- las tablas que referencia al momento de crearla.
