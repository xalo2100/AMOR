-- ╔══════════════════════════════════════════════════════════════╗
-- ║ AMOR — 0002b: helper RLS is_family_member (tras crear `member`) ║
-- ║ SECURITY DEFINER para evitar recursión de RLS al consultar     ║
-- ║ `member`. Debe ir después de 0002 (tablas núcleo).             ║
-- ╚══════════════════════════════════════════════════════════════╝

create or replace function public.is_family_member(p_family_id uuid)
returns boolean
language sql
security definer
set search_path = public
stable
as $$
  select exists (
    select 1
    from public.member m
    where m.family_id = p_family_id
      and m.user_id = auth.uid()
      and m.invite_status = 'active'
  );
$$;

revoke all on function public.is_family_member(uuid) from public;
grant execute on function public.is_family_member(uuid) to authenticated;
