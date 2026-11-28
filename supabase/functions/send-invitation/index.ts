// Edge Function: send-invitation
// Genera (o reutiliza) una invitación para el otro progenitor y devuelve
// el link de WhatsApp listo para compartir + el magic link de aceptación.
//
// Fase 1: devuelve los links; el envío lo hace el usuario compartiendo por
// WhatsApp (wa.me). El magic link permite al invitado entrar sin cuenta
// completa y confirmar pagos.
//
// Ejecutar local: supabase functions serve send-invitation
import { createClient } from "jsr:@supabase/supabase-js@2";

type Payload = {
  family_id: string;
  phone?: string;        // E.164, ej: +56912345678
  invited_role?: "progenitor_a" | "progenitor_b" | "tercero_autorizado";
};

// Scheme de la app para el deep link (sin dominio real todavía).
const APP_SCHEME = Deno.env.get("APP_SCHEME") ?? "amor";

Deno.serve(async (req) => {
  if (req.method !== "POST") {
    return json({ error: "Método no permitido" }, 405);
  }

  const authHeader = req.headers.get("Authorization") ?? "";
  const supabase = createClient(
    Deno.env.get("SUPABASE_URL")!,
    Deno.env.get("SUPABASE_ANON_KEY")!,
    { global: { headers: { Authorization: authHeader } } },
  );

  const { data: userData, error: userErr } = await supabase.auth.getUser();
  if (userErr || !userData.user) return json({ error: "No autenticado" }, 401);

  let body: Payload;
  try {
    body = await req.json();
  } catch {
    return json({ error: "JSON inválido" }, 400);
  }
  if (!body.family_id) return json({ error: "family_id requerido" }, 400);

  // RLS garantiza que solo un member de la familia puede crear la invitación.
  const { data: inv, error } = await supabase
    .from("invitation")
    .insert({
      family_id: body.family_id,
      phone: body.phone ?? null,
      invited_role: body.invited_role ?? "progenitor_b",
      invited_by: userData.user.id,
    })
    .select("token")
    .single();

  if (error) return json({ error: error.message }, 400);

  const magicLink = `${APP_SCHEME}://invitacion/${inv.token}`;
  const text = encodeURIComponent(
    `Te invito a AMOR para organizar juntos lo de nuestros hijos 💙. ` +
      `Entra aquí: ${magicLink}`,
  );
  const waBase = body.phone
    ? `https://wa.me/${body.phone.replace(/[^0-9]/g, "")}`
    : `https://wa.me/`;
  const whatsappLink = `${waBase}?text=${text}`;

  return json({ token: inv.token, magic_link: magicLink, whatsapp_link: whatsappLink });
});

function json(data: unknown, status = 200) {
  return new Response(JSON.stringify(data), {
    status,
    headers: { "Content-Type": "application/json" },
  });
}
