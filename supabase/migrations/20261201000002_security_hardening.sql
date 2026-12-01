-- ╔══════════════════════════════════════════════════════════════╗
-- ║ AMOR — endurecimiento de seguridad (según advisors de Supabase)║
-- ╚══════════════════════════════════════════════════════════════╝

-- 1) search_path fijo (evita inyección por search_path).
alter function public.set_updated_at() set search_path = public;
alter function public.log_mode_change() set search_path = public;

-- 2) Funciones de trigger: no invocables por la API REST.
revoke execute on function public.set_updated_at() from public, anon, authenticated;
revoke execute on function public.handle_new_family() from public, anon, authenticated;
revoke execute on function public.log_mode_change() from public, anon, authenticated;

-- 3) RPCs sensibles: sin acceso para 'anon' (todas requieren sesión).
revoke execute on function public.accept_invitation(text) from anon;
revoke execute on function public.is_family_member(uuid) from anon;
revoke execute on function public.is_platform_admin() from anon;
revoke execute on function public.admin_overview() from anon;
revoke execute on function public.admin_list_users(int) from anon;
revoke execute on function public.admin_list_admins() from anon;
revoke execute on function public.admin_add_admin(text) from anon;
revoke execute on function public.admin_remove_admin(text) from anon;

-- 4) generate_payment_reminders: cerrar anon + candado de familia (defensa en profundidad).
create or replace function public.generate_payment_reminders(p_payment_id uuid)
returns void language plpgsql security definer set search_path = public as $$
declare
  v_pay public.support_payment%rowtype;
  v_tz text;
  v_due timestamptz;
  v_off int;
  v_offsets int[] := array[-5, 0, 1, 3, 7, 15];
begin
  select * into v_pay from public.support_payment where id = p_payment_id;
  if not found then return; end if;
  if not public.is_family_member(v_pay.family_id) then
    raise exception 'No autorizado';
  end if;
  select timezone into v_tz from public.family where id = v_pay.family_id;
  v_due := (date_trunc('month', v_pay.period)
            + (least(v_pay.due_day, 28) - 1) * interval '1 day'
            + interval '9 hours') at time zone coalesce(v_tz, 'America/Santiago');
  delete from public.reminder where target_type = 'support_payment' and target_id = p_payment_id and status = 'scheduled';
  foreach v_off in array v_offsets loop
    insert into public.reminder (family_id, target_type, target_id, offset_days, scheduled_for)
    values (v_pay.family_id, 'support_payment', p_payment_id, v_off, v_due + (v_off || ' days')::interval);
  end loop;
end;
$$;
revoke execute on function public.generate_payment_reminders(uuid) from public, anon;
grant execute on function public.generate_payment_reminders(uuid) to authenticated;
