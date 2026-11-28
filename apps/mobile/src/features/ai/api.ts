// Cliente del asistente de IA. Llama a la Edge Function `ai-gateway`.
// SIEMPRE en modo privacidad (solo proveedores que no entrenan con datos) y
// enviando ÚNICAMENTE el texto que el usuario eligió — nunca datos de la DB.
import { useMutation } from '@tanstack/react-query';
import { supabase } from '@/lib/supabase';

type AiResult = { text: string; provider: string; model: string };

async function callGateway(body: Record<string, unknown>): Promise<AiResult> {
  const { data, error } = await supabase.functions.invoke('ai-gateway', {
    body: { privacy: true, ...body },
  });
  if (error) {
    // Intenta extraer el mensaje de error del cuerpo de la función.
    const msg = (data as any)?.error ?? error.message;
    throw new Error(msg || 'No se pudo contactar al asistente.');
  }
  if ((data as any)?.error) throw new Error((data as any).error);
  return data as AiResult;
}

/** Reescribe un mensaje en tono neutral y respetuoso (opt-in). */
export function useRewriteTone() {
  return useMutation({
    mutationFn: (text: string) => callGateway({ task: 'tone', text }),
  });
}
