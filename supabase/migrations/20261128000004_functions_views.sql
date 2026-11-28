-- ╔══════════════════════════════════════════════════════════════╗
-- ║ AMOR — 0004: funciones de negocio, triggers y vistas           ║
-- ╚══════════════════════════════════════════════════════════════╝

-- ── Al crear una familia, el creador queda como progenitor_a activo ──
create or replace function public.handle_new_family()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
begin
  insert into public.member (family_id, user_id, role, display_name, invite_status)
  values (
    new.id,
    new.created_by,
    'progenitor_a',
    coalesce(
      (select raw_user_meta_data->>'display_name' from auth.users where id = new.created_by),
      'Progenitor/a A'
    ),
    'active'
  );

  insert into public.relationship_mode_history (family_id, from_mode, to_mode, changed_by)
  values (new.id, null, new.relationship_mode, new.created_by);

  return new;
end;
$$;

create trigger trg_handle_new_family
  after insert on public.family
  for each row execute function public.handle_new_family();

-- ── Registrar cambios de modo (reversible + auditable) ──
create or replace function public.log_mode_change()
returns trigger
language plpgsql
as $$
begin
  if new.relationship_mode is distinct from old.relationship_mode then
    insert into public.relationship_mode_history (family_id, from_mode, to_mode, changed_by)
    values (new.id, old.relationship_mode, new.relationship_mode, auth.uid());
  end if;
  return new;
end;
$$;

create trigger trg_log_mode_change
  after update on public.family
  for each row execute function public.log_mode_change();

-- ── Aceptar invitación (ejecutada tras login del invitado) ──
-- Vincula el user_id autenticado al member invitado y activa la membresía.
create or replace function public.accept_invitation(p_token text)
returns uuid
language plpgsql
security definer
set search_path = public
as $$
declare
  v_inv   public.invitation%rowtype;
  v_member_id uuid;
begin
  select * into v_inv
  from public.invitation
  where token = p_token
    and status = 'pending'
    and expires_at > now()
  for update;

  if not found then
    raise exception 'Invitación inválida o expirada';
  end if;

  if v_inv.member_id is not null then
    update public.member
      set user_id = auth.uid(), invite_status = 'active', updated_at = now()
      where id = v_inv.member_id
      returning id into v_member_id;
  else
    insert into public.member (family_id, user_id, role, display_name, invite_status)
    values (v_inv.family_id, auth.uid(), v_inv.invited_role, 'Progenitor/a B', 'active')
    returning id into v_member_id;
  end if;

  update public.invitation
    set status = 'active', accepted_at = now(), member_id = v_member_id
    where id = v_inv.id;

  return v_inv.family_id;
end;
$$;

revoke all on function public.accept_invitation(text) from public;
grant execute on function public.accept_invitation(text) to authenticated;

-- ── Generar recordatorios escalonados de un pago (-5, 0, +1, +3, +7, +15) ──
create or replace function public.generate_payment_reminders(p_payment_id uuid)
returns void
language plpgsql
security definer
set search_path = public
as $$
declare
  v_pay   public.support_payment%rowtype;
  v_tz    text;
  v_due   timestamptz;
  v_off   int;
  v_offsets int[] := array[-5, 0, 1, 3, 7, 15];
begin
  select * into v_pay from public.support_payment where id = p_payment_id;
  if not found then return; end if;

  select timezone into v_tz from public.family where id = v_pay.family_id;
  -- fecha de vencimiento = due_day del mes del periodo, 09:00 hora local
  v_due := (date_trunc('month', v_pay.period)
            + (least(v_pay.due_day, 28) - 1) * interval '1 day'
            + interval '9 hours')
            at time zone coalesce(v_tz, 'America/Santiago');

  delete from public.reminder
    where target_type = 'support_payment' and target_id = p_payment_id and status = 'scheduled';

  foreach v_off in array v_offsets loop
    insert into public.reminder (family_id, target_type, target_id, offset_days, scheduled_for)
    values (v_pay.family_id, 'support_payment', p_payment_id, v_off, v_due + (v_off || ' days')::interval);
  end loop;
end;
$$;

-- ── Vista de saldo por member ("ponerme al día") ──
-- Suma lo que le corresponde a cada member en gastos no pagados.
create or replace view public.balance_ledger
with (security_invoker = true)
as
select
  es.member_id,
  e.family_id,
  sum(es.amount) filter (where not es.paid) as pending_amount,
  count(*) filter (where not es.paid)        as pending_items
from public.expense_share es
join public.expense e on e.id = es.expense_id
where e.status in ('approved', 'disputed')
group by es.member_id, e.family_id;
