-- ╔══════════════════════════════════════════════════════════════╗
-- ║ AMOR — seed de desarrollo (es-CL).                             ║
-- ║ Carga el ruleset de Chile. Los datos de familia se crean desde ║
-- ║ la app (requieren usuarios de auth reales).                    ║
-- ╚══════════════════════════════════════════════════════════════╝

insert into public.country_ruleset (country_code, version, rules, active)
values (
  'CL', 'v1',
  jsonb_build_object(
    'currency', 'CLP',
    'timezone', 'America/Santiago',
    'support', jsonb_build_object(
      'law', 'Ley 14.908',
      'reajuste', 'IPC',          -- POR VALIDAR con abogado/a
      'reminder_offsets_days', jsonb_build_array(-5, 0, 1, 3, 7, 15)
    ),
    'debtor_registry', jsonb_build_object('law', 'Ley 21.389', 'phase', 2),
    'coparenting_law', 'Ley 20.680',
    'ui_tone', jsonb_build_object(
      'forbidden_terms', jsonb_build_array('deudor', 'moroso'),
      'pending_label', 'pago pendiente'
    )
  ),
  true
)
on conflict (country_code, version) do nothing;
