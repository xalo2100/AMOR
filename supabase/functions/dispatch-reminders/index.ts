// Edge Function: dispatch-reminders
// Recorre los reminders 'scheduled' cuya hora ya llegó y los marca 'sent'.
// Fase 1: deja el registro listo para enviar push (Expo). El envío real de
// push se cablea cuando haya tokens de dispositivo guardados.
//
// Se puede invocar por pg_cron o por un scheduler externo cada 15 min.
import { createClient } from "jsr:@supabase/supabase-js@2";

Deno.serve(async () => {
  const supabase = createClient(
    Deno.env.get("SUPABASE_URL")!,
    Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!, // service role: salta RLS para el job
  );

  const { data: due, error } = await supabase
    .from("reminder")
    .select("id, family_id, target_type, target_id, offset_days")
    .eq("status", "scheduled")
    .lte("scheduled_for", new Date().toISOString())
    .limit(200);

  if (error) return json({ error: error.message }, 500);

  // TODO (fase 1.1): resolver tokens de dispositivo y enviar Expo Push.
  // Mensajería con tono neutral: "Recordatorio: pago pendiente del período…".
  const ids = (due ?? []).map((r) => r.id);
  if (ids.length > 0) {
    await supabase
      .from("reminder")
      .update({ status: "sent", sent_at: new Date().toISOString() })
      .in("id", ids);
  }

  return json({ processed: ids.length });
});

function json(data: unknown, status = 200) {
  return new Response(JSON.stringify(data), {
    status,
    headers: { "Content-Type": "application/json" },
  });
}
