-- ╔══════════════════════════════════════════════════════════════╗
-- ║ AMOR — 0003: tablas preparadas para fase 2 y 3 (no se usan aún)║
-- ║ Se crean ahora para que el modelo quede listo sin migrar luego.║
-- ╚══════════════════════════════════════════════════════════════╝

-- ── Motor legal por país (fase 3). Reglas en jsonb, NO hardcodeadas. ──
create table public.country_ruleset (
  id            uuid primary key default gen_random_uuid(),
  country_code  text not null,
  version       text not null default 'v1',
  rules         jsonb not null default '{}'::jsonb,
  active        boolean not null default true,
  created_at    timestamptz not null default now(),
  unique (country_code, version)
);

-- ── Finanzas abiertas — Ley Fintec 21.521 (fase 2) ──
create table public.bank_connection (
  id            uuid primary key default gen_random_uuid(),
  family_id     uuid not null references public.family(id) on delete cascade,
  member_id     uuid references public.member(id) on delete set null,
  provider      text,
  external_ref  text,
  status        text not null default 'pending',
  created_at    timestamptz not null default now()
);

create table public.bank_transaction (
  id                  uuid primary key default gen_random_uuid(),
  bank_connection_id  uuid not null references public.bank_connection(id) on delete cascade,
  family_id           uuid not null references public.family(id) on delete cascade,
  external_id         text,
  amount              numeric(12,0),
  currency            text default 'CLP',
  description         text,
  occurred_at         timestamptz,
  matched_payment_id  uuid references public.support_payment(id) on delete set null,
  raw                 jsonb,
  created_at          timestamptz not null default now()
);

-- ── Chat con filtro de tono por IA (fase 2) ──
create table public.message (
  id            uuid primary key default gen_random_uuid(),
  family_id     uuid not null references public.family(id) on delete cascade,
  sender_member uuid references public.member(id) on delete set null,
  body          text not null,
  created_at    timestamptz not null default now()
);

create table public.message_tone_check (
  id          uuid primary key default gen_random_uuid(),
  message_id  uuid not null references public.message(id) on delete cascade,
  tone        text,                -- 'neutral' | 'tenso' | 'acusatorio'
  suggestion  text,                -- reformulación propuesta por IA
  applied     boolean not null default false,
  created_at  timestamptz not null default now()
);
