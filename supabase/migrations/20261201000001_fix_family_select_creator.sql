-- ╔══════════════════════════════════════════════════════════════╗
-- ║ AMOR — fix: el creador puede ver su familia                    ║
-- ║ Al crear la familia, is_family_member aún no "ve" la membresía ║
-- ║ creada por el trigger en la misma sentencia (visibilidad MVCC) ║
-- ║ y la devolución de la fila fallaba. Permitir created_by.       ║
-- ║ No debilita el aislamiento: created_by es el usuario auth.      ║
-- ╚══════════════════════════════════════════════════════════════╝

drop policy if exists family_select on public.family;
create policy family_select on public.family for select to authenticated
  using (created_by = auth.uid() or public.is_family_member(id));
