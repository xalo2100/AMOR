-- ╔══════════════════════════════════════════════════════════════╗
-- ║ AMOR — 0007: superadmins de plataforma + panel de admin        ║
-- ║ Roles de sistema (distinto de los roles neutros por familia).  ║
-- ║ El panel expone datos operativos/agregados, NO datos sensibles ║
-- ║ de menores ni secretos (service_role nunca va al cliente).     ║
-- ╚══════════════════════════════════════════════════════════════╝

create table public.platform_admin (
  id uuid primary key default gen_random_uuid(),
  email text not null unique,
  user_id uuid references auth.users(id) on delete set null,
  role text not null default 'superadmin',
  created_at timestamptz not null default now()
);

-- ¿El usuario autenticado es superadmin? (match por email).
create or replace function public.is_platform_admin()
returns boolean language sql security definer set search_path = public, auth stable as $$
  select exists (
    select 1
    from public.platform_admin pa
    join auth.users u on lower(u.email) = lower(pa.email)
    where u.id = auth.uid()
  );
$$;
revoke all on function public.is_platform_admin() from public;
grant execute on function public.is_platform_admin() to authenticated;

alter table public.platform_admin enable row level security;
create policy platform_admin_all on public.platform_admin for all to authenticated
  using (public.is_platform_admin()) with check (public.is_platform_admin());

-- country_ruleset: superadmins pueden editar la config del motor legal.
create policy country_ruleset_admin_write on public.country_ruleset for all to authenticated
  using (public.is_platform_admin()) with check (public.is_platform_admin());

-- ── Resumen del sistema (conteos agregados; sin datos sensibles) ──
create or replace function public.admin_overview()
returns jsonb language plpgsql security definer set search_path = public, auth as $$
begin
  if not public.is_platform_admin() then raise exception 'No autorizado'; end if;
  return jsonb_build_object(
    'users', (select count(*) from auth.users),
    'families', (select count(*) from public.family),
    'members', (select count(*) from public.member),
    'children', (select count(*) from public.child),
    'payments_total', (select count(*) from public.support_payment),
    'payments_confirmed', (select count(*) filter (where status = 'confirmed') from public.support_payment),
    'payments_pending', (select count(*) filter (where status = 'pending') from public.support_payment),
    'expenses', (select count(*) from public.expense),
    'visits', (select count(*) from public.visit),
    'reminders_scheduled', (select count(*) filter (where status = 'scheduled') from public.reminder),
    'admins', (select count(*) from public.platform_admin)
  );
end;
$$;
revoke all on function public.admin_overview() from public;
grant execute on function public.admin_overview() to authenticated;

-- ── Lista de usuarios (datos de cuenta, no de menores) ──
create or replace function public.admin_list_users(p_limit int default 200)
returns table (
  id uuid, email text, created_at timestamptz, last_sign_in_at timestamptz,
  memberships bigint, is_admin boolean
) language plpgsql security definer set search_path = public, auth as $$
begin
  if not public.is_platform_admin() then raise exception 'No autorizado'; end if;
  return query
    select u.id, u.email::text, u.created_at, u.last_sign_in_at,
      (select count(*) from public.member m where m.user_id = u.id) as memberships,
      exists(select 1 from public.platform_admin pa where lower(pa.email) = lower(u.email)) as is_admin
    from auth.users u
    order by u.created_at desc
    limit greatest(1, least(p_limit, 500));
end;
$$;
revoke all on function public.admin_list_users(int) from public;
grant execute on function public.admin_list_users(int) to authenticated;

-- ── Gestión de permisos: agregar / quitar superadmins ──
create or replace function public.admin_add_admin(p_email text)
returns void language plpgsql security definer set search_path = public, auth as $$
begin
  if not public.is_platform_admin() then raise exception 'No autorizado'; end if;
  insert into public.platform_admin (email) values (lower(trim(p_email)))
  on conflict (email) do nothing;
end;
$$;
revoke all on function public.admin_add_admin(text) from public;
grant execute on function public.admin_add_admin(text) to authenticated;

create or replace function public.admin_remove_admin(p_email text)
returns void language plpgsql security definer set search_path = public, auth as $$
declare v_remaining int;
begin
  if not public.is_platform_admin() then raise exception 'No autorizado'; end if;
  select count(*) into v_remaining from public.platform_admin;
  if v_remaining <= 1 then raise exception 'Debe quedar al menos un superadmin'; end if;
  delete from public.platform_admin where lower(email) = lower(trim(p_email));
end;
$$;
revoke all on function public.admin_remove_admin(text) from public;
grant execute on function public.admin_remove_admin(text) to authenticated;

create or replace function public.admin_list_admins()
returns table (email text, role text, registered boolean, created_at timestamptz)
language plpgsql security definer set search_path = public, auth as $$
begin
  if not public.is_platform_admin() then raise exception 'No autorizado'; end if;
  return query
    select pa.email, pa.role,
      exists(select 1 from auth.users u where lower(u.email) = lower(pa.email)) as registered,
      pa.created_at
    from public.platform_admin pa order by pa.created_at;
end;
$$;
revoke all on function public.admin_list_admins() from public;
grant execute on function public.admin_list_admins() to authenticated;

-- Seed de los superadmins iniciales.
insert into public.platform_admin (email, role) values
  ('constanza.cuentasrrss@gmail.com', 'superadmin'),
  ('gonzalosanchezmarambio@gmail.com', 'superadmin')
on conflict (email) do nothing;
