-- ╔══════════════════════════════════════════════════════════════╗
-- ║ AMOR — 0005: Row Level Security — aislamiento estricto por     ║
-- ║ familia. Un usuario solo ve filas de familias donde es member  ║
-- ║ activo. Datos sensibles de menores → acceso mínimo.            ║
-- ╚══════════════════════════════════════════════════════════════╝

alter table public.family                    enable row level security;
alter table public.member                    enable row level security;
alter table public.invitation                enable row level security;
alter table public.child                     enable row level security;
alter table public.authorized_person         enable row level security;
alter table public.agreement                 enable row level security;
alter table public.document                  enable row level security;
alter table public.support_payment           enable row level security;
alter table public.expense                   enable row level security;
alter table public.expense_share             enable row level security;
alter table public.visit_rule                enable row level security;
alter table public.visit                     enable row level security;
alter table public.reminder                  enable row level security;
alter table public.relationship_mode_history enable row level security;
alter table public.activity_log              enable row level security;
alter table public.country_ruleset           enable row level security;
alter table public.bank_connection           enable row level security;
alter table public.bank_transaction          enable row level security;
alter table public.message                   enable row level security;
alter table public.message_tone_check        enable row level security;

-- ── family ──
create policy family_select on public.family for select to authenticated
  using (public.is_family_member(id));
create policy family_insert on public.family for insert to authenticated
  with check (created_by = auth.uid());
create policy family_update on public.family for update to authenticated
  using (public.is_family_member(id)) with check (public.is_family_member(id));

-- ── member ──
-- Select: filas de mis familias, O mi propia fila (evita recursión al activarme).
create policy member_select on public.member for select to authenticated
  using (user_id = auth.uid() or public.is_family_member(family_id));
-- Insert: solo en familias donde ya soy member activo (invitación usa SECURITY DEFINER).
create policy member_insert on public.member for insert to authenticated
  with check (public.is_family_member(family_id));
create policy member_update on public.member for update to authenticated
  using (public.is_family_member(family_id)) with check (public.is_family_member(family_id));

-- ── invitation: visible/gestionable por members de la familia ──
create policy invitation_all on public.invitation for all to authenticated
  using (public.is_family_member(family_id)) with check (public.is_family_member(family_id));

-- ── Helper macro: políticas CRUD estándar "por familia" ──
-- (se escriben explícitas por claridad y auditoría)

-- ── child (datos sensibles de menores) ──
create policy child_all on public.child for all to authenticated
  using (public.is_family_member(family_id)) with check (public.is_family_member(family_id));

create policy authorized_person_all on public.authorized_person for all to authenticated
  using (public.is_family_member(family_id)) with check (public.is_family_member(family_id));

create policy agreement_all on public.agreement for all to authenticated
  using (public.is_family_member(family_id)) with check (public.is_family_member(family_id));

create policy document_all on public.document for all to authenticated
  using (public.is_family_member(family_id)) with check (public.is_family_member(family_id));

create policy support_payment_all on public.support_payment for all to authenticated
  using (public.is_family_member(family_id)) with check (public.is_family_member(family_id));

create policy expense_all on public.expense for all to authenticated
  using (public.is_family_member(family_id)) with check (public.is_family_member(family_id));

-- expense_share: ligado vía expense → chequear familia del gasto
create policy expense_share_all on public.expense_share for all to authenticated
  using (exists (select 1 from public.expense e where e.id = expense_id and public.is_family_member(e.family_id)))
  with check (exists (select 1 from public.expense e where e.id = expense_id and public.is_family_member(e.family_id)));

create policy visit_rule_all on public.visit_rule for all to authenticated
  using (public.is_family_member(family_id)) with check (public.is_family_member(family_id));

create policy visit_all on public.visit for all to authenticated
  using (public.is_family_member(family_id)) with check (public.is_family_member(family_id));

create policy reminder_all on public.reminder for all to authenticated
  using (public.is_family_member(family_id)) with check (public.is_family_member(family_id));

-- relationship_mode_history / activity_log: lectura por familia, escritura por sistema/triggers
create policy rmh_select on public.relationship_mode_history for select to authenticated
  using (public.is_family_member(family_id));
create policy activity_log_select on public.activity_log for select to authenticated
  using (public.is_family_member(family_id));
create policy activity_log_insert on public.activity_log for insert to authenticated
  with check (public.is_family_member(family_id));

-- ── Fase 2/3 ──
create policy bank_connection_all on public.bank_connection for all to authenticated
  using (public.is_family_member(family_id)) with check (public.is_family_member(family_id));
create policy bank_transaction_all on public.bank_transaction for all to authenticated
  using (public.is_family_member(family_id)) with check (public.is_family_member(family_id));
create policy message_all on public.message for all to authenticated
  using (public.is_family_member(family_id)) with check (public.is_family_member(family_id));
create policy message_tone_all on public.message_tone_check for all to authenticated
  using (exists (select 1 from public.message m where m.id = message_id and public.is_family_member(m.family_id)))
  with check (exists (select 1 from public.message m where m.id = message_id and public.is_family_member(m.family_id)));

-- country_ruleset: lectura pública para usuarios autenticados (reglas no sensibles)
create policy country_ruleset_select on public.country_ruleset for select to authenticated
  using (true);
