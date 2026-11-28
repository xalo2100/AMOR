-- ╔══════════════════════════════════════════════════════════════╗
-- ║ AMOR — 0006: Storage privado para comprobantes y documentos    ║
-- ║ Convención de ruta: <family_id>/<kind>/<archivo>               ║
-- ║ El primer segmento de la ruta DEBE ser un family_id donde el   ║
-- ║ usuario sea member activo. Bucket privado → signed URLs.       ║
-- ╚══════════════════════════════════════════════════════════════╝

insert into storage.buckets (id, name, public)
values ('documents', 'documents', false)
on conflict (id) do nothing;

-- Lectura: solo members de la familia dueña de la carpeta.
create policy "documents_select"
on storage.objects for select to authenticated
using (
  bucket_id = 'documents'
  and public.is_family_member( ((storage.foldername(name))[1])::uuid )
);

-- Subida: idem (el usuario sube bajo la carpeta de su familia).
create policy "documents_insert"
on storage.objects for insert to authenticated
with check (
  bucket_id = 'documents'
  and public.is_family_member( ((storage.foldername(name))[1])::uuid )
);

create policy "documents_update"
on storage.objects for update to authenticated
using (
  bucket_id = 'documents'
  and public.is_family_member( ((storage.foldername(name))[1])::uuid )
);

create policy "documents_delete"
on storage.objects for delete to authenticated
using (
  bucket_id = 'documents'
  and public.is_family_member( ((storage.foldername(name))[1])::uuid )
);
