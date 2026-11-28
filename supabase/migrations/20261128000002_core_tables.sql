-- ╔══════════════════════════════════════════════════════════════╗
-- ║ AMOR — 0002: tablas núcleo (fase 1)                            ║
-- ╚══════════════════════════════════════════════════════════════╝

-- ── family: el "caso". Multi-país vía country_code + ruleset. ──
create table public.family (
  id                 uuid primary key default gen_random_uuid(),
  name               text not null,
  country_code       text not null default 'CL',
  currency           text not null default 'CLP',
  timezone           text not null default 'America/Santiago',
  relationship_mode  relationship_mode not null default 'colaborativo',
  created_by         uuid not null references auth.users(id) on delete restrict,
  created_at         timestamptz not null default now(),
  updated_at         timestamptz not null default now()
);
create trigger trg_family_updated before update on public.family
  for each row execute function public.set_updated_at();

-- ── member: pertenencia + rol neutro. user_id nullable = invitado. ──
create table public.member (
  id             uuid primary key default gen_random_uuid(),
  family_id      uuid not null references public.family(id) on delete cascade,
  user_id        uuid references auth.users(id) on delete set null,
  role           member_role not null,
  display_name   text not null,
  phone          text,                       -- E.164, para invitación WhatsApp
  invite_status  invite_status not null default 'pending',
  created_at     timestamptz not null default now(),
  updated_at     timestamptz not null default now(),
  -- un usuario real aparece una sola vez por familia
  unique (family_id, user_id)
);
create index member_family_idx on public.member(family_id);
create index member_user_idx   on public.member(user_id);
create trigger trg_member_updated before update on public.member
  for each row execute function public.set_updated_at();

-- ── invitation: link de WhatsApp / magic link para el otro progenitor ──
create table public.invitation (
  id            uuid primary key default gen_random_uuid(),
  family_id     uuid not null references public.family(id) on delete cascade,
  member_id     uuid references public.member(id) on delete set null,
  token         text not null unique default encode(gen_random_bytes(24), 'hex'),
  invited_role  member_role not null default 'progenitor_b',
  phone         text,
  invited_by    uuid not null references auth.users(id) on delete restrict,
  status        invite_status not null default 'pending',
  expires_at    timestamptz not null default (now() + interval '14 days'),
  accepted_at   timestamptz,
  created_at    timestamptz not null default now()
);
create index invitation_family_idx on public.invitation(family_id);

-- ── child: ficha del hijo. Datos sensibles minimizados en jsonb. ──
create table public.child (
  id           uuid primary key default gen_random_uuid(),
  family_id    uuid not null references public.family(id) on delete cascade,
  first_name   text not null,
  last_name    text,
  birthdate    date,
  health       jsonb not null default '{}'::jsonb,   -- grupo sanguíneo, condiciones
  allergies    jsonb not null default '[]'::jsonb,
  school       jsonb not null default '{}'::jsonb,    -- colegio, curso, contacto
  sizes        jsonb not null default '{}'::jsonb,    -- ropa/zapatos
  contacts     jsonb not null default '[]'::jsonb,    -- médico, emergencia
  notes        text,
  created_at   timestamptz not null default now(),
  updated_at   timestamptz not null default now()
);
create index child_family_idx on public.child(family_id);
create trigger trg_child_updated before update on public.child
  for each row execute function public.set_updated_at();

-- ── authorized_person: terceros autorizados (retiro/contacto) ──
create table public.authorized_person (
  id            uuid primary key default gen_random_uuid(),
  family_id     uuid not null references public.family(id) on delete cascade,
  child_id      uuid not null references public.child(id) on delete cascade,
  full_name     text not null,
  relationship  text,                 -- abuela, tía, transporte escolar...
  phone         text,
  can_pickup    boolean not null default false,
  notes         text,
  created_at    timestamptz not null default now()
);
create index authorized_person_child_idx on public.authorized_person(child_id);

-- ── agreement: acuerdo versionado. Reglas en terms (jsonb). ──
create table public.agreement (
  id             uuid primary key default gen_random_uuid(),
  family_id      uuid not null references public.family(id) on delete cascade,
  status         agreement_status not null default 'draft',
  -- terms: { support: {amount, due_day, payer_member_id, reajuste},
  --          expense_split: {salud: {a: 50, b: 50}, ...},
  --          visits: {...} }
  terms          jsonb not null default '{}'::jsonb,
  effective_from date not null default current_date,
  created_by     uuid not null references auth.users(id) on delete restrict,
  created_at     timestamptz not null default now(),
  updated_at     timestamptz not null default now()
);
create index agreement_family_idx on public.agreement(family_id);
create trigger trg_agreement_updated before update on public.agreement
  for each row execute function public.set_updated_at();

-- ── document: metadata de archivos en Storage (bucket privado) ──
create table public.document (
  id            uuid primary key default gen_random_uuid(),
  family_id     uuid not null references public.family(id) on delete cascade,
  kind          document_kind not null default 'other',
  storage_path  text not null,          -- ruta en bucket privado 'documents'
  mime_type     text,
  child_id      uuid references public.child(id) on delete set null,
  uploaded_by   uuid references auth.users(id) on delete set null,
  created_at    timestamptz not null default now()
);
create index document_family_idx on public.document(family_id);

-- ── support_payment: periodo esperado de pensión + comprobante ──
create table public.support_payment (
  id                  uuid primary key default gen_random_uuid(),
  family_id           uuid not null references public.family(id) on delete cascade,
  agreement_id        uuid references public.agreement(id) on delete set null,
  period              date not null,          -- primer día del mes del periodo
  expected_amount     numeric(12,0) not null, -- CLP sin decimales
  due_day             int not null check (due_day between 1 and 31),
  paid_amount         numeric(12,0),
  status              payment_status not null default 'pending',
  payer_member_id     uuid references public.member(id) on delete set null,
  receipt_document_id uuid references public.document(id) on delete set null,
  reported_by         uuid references public.member(id) on delete set null,
  confirmed_by        uuid references public.member(id) on delete set null,
  dispute_reason      text,
  paid_at             timestamptz,
  created_at          timestamptz not null default now(),
  updated_at          timestamptz not null default now(),
  unique (family_id, period)
);
create index support_payment_family_idx on public.support_payment(family_id);
create index support_payment_status_idx on public.support_payment(status);
create trigger trg_support_payment_updated before update on public.support_payment
  for each row execute function public.set_updated_at();

-- ── expense: gasto extraordinario + split + comprobante ──
create table public.expense (
  id                  uuid primary key default gen_random_uuid(),
  family_id           uuid not null references public.family(id) on delete cascade,
  category            expense_category not null default 'otro',
  description         text not null,
  amount              numeric(12,0) not null,  -- CLP
  incurred_on         date not null default current_date,
  status              expense_status not null default 'proposed',
  created_by_member   uuid references public.member(id) on delete set null,
  receipt_document_id uuid references public.document(id) on delete set null,
  child_id            uuid references public.child(id) on delete set null,
  ocr_data            jsonb,                    -- fase 2 (columna lista)
  created_at          timestamptz not null default now(),
  updated_at          timestamptz not null default now()
);
create index expense_family_idx on public.expense(family_id);
create trigger trg_expense_updated before update on public.expense
  for each row execute function public.set_updated_at();

-- ── expense_share: cuánto le toca a cada member (alimenta el saldo) ──
create table public.expense_share (
  id          uuid primary key default gen_random_uuid(),
  expense_id  uuid not null references public.expense(id) on delete cascade,
  member_id   uuid not null references public.member(id) on delete cascade,
  share_pct   numeric(5,2) not null check (share_pct >= 0 and share_pct <= 100),
  amount      numeric(12,0) not null,
  paid        boolean not null default false,
  unique (expense_id, member_id)
);
create index expense_share_member_idx on public.expense_share(member_id);

-- ── visit_rule: régimen recurrente (patrón jsonb) ligado a acuerdo ──
create table public.visit_rule (
  id           uuid primary key default gen_random_uuid(),
  family_id    uuid not null references public.family(id) on delete cascade,
  agreement_id uuid references public.agreement(id) on delete set null,
  label        text not null,            -- "Fines de semana alternos"
  pattern      jsonb not null,           -- { freq, interval, weekdays, with_role }
  created_at   timestamptz not null default now()
);
create index visit_rule_family_idx on public.visit_rule(family_id);

-- ── visit: evento de visita. check_in jsonb (GPS fase 2). ──
create table public.visit (
  id              uuid primary key default gen_random_uuid(),
  family_id       uuid not null references public.family(id) on delete cascade,
  visit_rule_id   uuid references public.visit_rule(id) on delete set null,
  type            visit_type not null default 'recurring',
  child_id        uuid references public.child(id) on delete set null,
  with_member     uuid references public.member(id) on delete set null,
  starts_at       timestamptz not null,
  ends_at         timestamptz not null,
  status          visit_status not null default 'scheduled',
  requested_by    uuid references public.member(id) on delete set null,
  note            text,
  check_in        jsonb,                   -- fase 2: { lat, lng, at }
  created_at      timestamptz not null default now(),
  updated_at      timestamptz not null default now(),
  check (ends_at > starts_at)
);
create index visit_family_idx on public.visit(family_id);
create index visit_time_idx   on public.visit(starts_at);
create trigger trg_visit_updated before update on public.visit
  for each row execute function public.set_updated_at();

-- ── reminder: recordatorio escalonado por pago/visita/gasto ──
create table public.reminder (
  id            uuid primary key default gen_random_uuid(),
  family_id     uuid not null references public.family(id) on delete cascade,
  target_type   text not null check (target_type in ('support_payment','visit','expense')),
  target_id     uuid not null,
  offset_days   int not null,              -- -5, 0, 1, 3, 7, 15
  channel       reminder_channel not null default 'push',
  scheduled_for timestamptz not null,
  status        reminder_status not null default 'scheduled',
  sent_at       timestamptz,
  created_at    timestamptz not null default now()
);
create index reminder_family_idx    on public.reminder(family_id);
create index reminder_schedule_idx  on public.reminder(scheduled_for) where status = 'scheduled';

-- ── relationship_mode_history: auditoría de cambios de modo ──
create table public.relationship_mode_history (
  id          uuid primary key default gen_random_uuid(),
  family_id   uuid not null references public.family(id) on delete cascade,
  from_mode   relationship_mode,
  to_mode     relationship_mode not null,
  changed_by  uuid references auth.users(id) on delete set null,
  changed_at  timestamptz not null default now()
);
create index rmh_family_idx on public.relationship_mode_history(family_id);

-- ── activity_log: bitácora inmutable (modo protegido + informe fase 2) ──
create table public.activity_log (
  id           uuid primary key default gen_random_uuid(),
  family_id    uuid not null references public.family(id) on delete cascade,
  actor_user   uuid references auth.users(id) on delete set null,
  action       text not null,            -- 'payment.reported', 'expense.approved'...
  entity_type  text,
  entity_id    uuid,
  metadata     jsonb not null default '{}'::jsonb,
  created_at   timestamptz not null default now()
);
create index activity_log_family_idx on public.activity_log(family_id);
