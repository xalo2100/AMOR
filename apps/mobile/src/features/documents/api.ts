// Subida de comprobantes/documentos al bucket privado 'documents'.
// Ruta: <family_id>/<kind>/<timestamp>.<ext>  (RLS valida el family_id).
import { supabase } from '@/lib/supabase';

export async function uploadReceipt(input: {
  familyId: string;
  uri: string;
  kind?: 'receipt' | 'school' | 'health' | 'legal' | 'other';
  childId?: string;
}): Promise<string> {
  const kind = input.kind ?? 'receipt';
  const ext = input.uri.split('.').pop()?.split('?')[0] ?? 'jpg';
  const path = `${input.familyId}/${kind}/${Date.now()}.${ext}`;

  // En RN, convertimos el archivo local a ArrayBuffer para subirlo.
  const res = await fetch(input.uri);
  const arrayBuffer = await res.arrayBuffer();
  const contentType = res.headers.get('content-type') ?? `image/${ext}`;

  const { error: upErr } = await supabase.storage
    .from('documents')
    .upload(path, arrayBuffer, { contentType, upsert: false });
  if (upErr) throw upErr;

  const { data: userData } = await supabase.auth.getUser();
  const { data, error } = await supabase
    .from('document')
    .insert({
      family_id: input.familyId,
      kind,
      storage_path: path,
      mime_type: contentType,
      child_id: input.childId ?? null,
      uploaded_by: userData.user?.id ?? null,
    })
    .select('id')
    .single();
  if (error) throw error;
  return data.id as string;
}

/** Signed URL de vida corta para visualizar un comprobante. */
export async function getReceiptUrl(storagePath: string): Promise<string | null> {
  const { data, error } = await supabase.storage
    .from('documents')
    .createSignedUrl(storagePath, 60 * 10); // 10 min
  if (error) return null;
  return data.signedUrl;
}
