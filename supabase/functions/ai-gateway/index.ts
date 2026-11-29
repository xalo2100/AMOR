// Edge Function: ai-gateway
// Puerta de enlace a LLMs GRATUITOS, con fallback entre proveedores y entre
// modelos del mismo proveedor. Modo privacidad por defecto.
// Las API keys viven como secretos (Deno.env), NUNCA en la app ni el repo.
//
// OpenRouter se fuerza a enrutar solo a proveedores que NO recolectan datos
// (provider.data_collection = "deny").
//
// Diagnóstico: enviar { "list_models": true } devuelve los modelos disponibles
// para cada proveedor configurado (útil porque cada cuenta ve un set distinto).
import 'jsr:@supabase/functions-js/edge-runtime.d.ts';

const CORS = {
  'Access-Control-Allow-Origin': '*',
  'Access-Control-Allow-Headers': 'authorization, x-client-info, apikey, content-type',
  'Access-Control-Allow-Methods': 'POST, OPTIONS',
};

// model puede ser una lista separada por comas: se prueba cada uno en orden.
type Provider = {
  name: string;
  url: string;
  keyEnv: string;
  model: string;
  noTrain: boolean;
  extraBody?: Record<string, unknown>;
};

const PROVIDERS: Provider[] = [
  {
    name: 'groq',
    url: 'https://api.groq.com/openai/v1/chat/completions',
    keyEnv: 'GROQ_API_KEY',
    // Modelos de chat que no entrenan con datos. El set exacto depende de la
    // cuenta (usar { list_models: true } para ver los disponibles).
    model: Deno.env.get('GROQ_MODEL') ?? 'openai/gpt-oss-120b,openai/gpt-oss-20b,qwen/qwen3.8-27b',
    noTrain: true,
  },
  {
    name: 'openrouter',
    url: 'https://openrouter.ai/api/v1/chat/completions',
    keyEnv: 'OPENROUTER_API_KEY',
    model: Deno.env.get('OPENROUTER_MODEL') ?? 'meta-llama/llama-3.3-70b-instruct:free',
    noTrain: Deno.env.get('OPENROUTER_NOTRAIN') !== 'false',
    extraBody: { provider: { data_collection: 'deny' } },
  },
  {
    name: 'nvidia',
    url: 'https://integrate.api.nvidia.com/v1/chat/completions',
    keyEnv: 'NVIDIA_API_KEY',
    model: Deno.env.get('NVIDIA_MODEL') ?? 'meta/llama-3.1-70b-instruct',
    noTrain: Deno.env.get('NVIDIA_NOTRAIN') === 'true',
  },
  {
    name: 'gemini',
    url: 'https://generativelanguage.googleapis.com/v1beta/openai/chat/completions',
    keyEnv: 'GEMINI_API_KEY',
    model: Deno.env.get('GEMINI_MODEL') ?? 'gemini-2.0-flash',
    noTrain: false,
  },
];

type Msg = { role: 'system' | 'user' | 'assistant'; content: string };

const TONE_SYSTEM =
  'Eres un asistente de coparentalidad en Chile. Reescribe el mensaje del usuario ' +
  'para que sea claro, respetuoso y neutral, centrado en el bienestar del niño/a, ' +
  'sin acusaciones, sarcasmo ni lenguaje hostil. Mantén la intención y los datos ' +
  '(fechas, montos). Responde SOLO con el mensaje reescrito, en español de Chile.';

async function callModel(
  p: Provider,
  model: string,
  messages: Msg[],
): Promise<{ ok: true; text: string } | { ok: false; err: string }> {
  try {
    const res = await fetch(p.url, {
      method: 'POST',
      headers: {
        Authorization: `Bearer ${Deno.env.get(p.keyEnv)}`,
        'Content-Type': 'application/json',
        'HTTP-Referer': 'https://amor-nine-eta.vercel.app',
        'X-Title': 'AMOR',
      },
      body: JSON.stringify({ model, messages, temperature: 0.4, max_tokens: 800, ...(p.extraBody ?? {}) }),
    });
    if (!res.ok) return { ok: false, err: `HTTP ${res.status} ${(await res.text()).slice(0, 120)}` };
    const data = await res.json();
    const text: string | undefined = data?.choices?.[0]?.message?.content;
    if (!text) return { ok: false, err: 'respuesta vacia' };
    return { ok: true, text };
  } catch (e) {
    return { ok: false, err: (e as Error).message };
  }
}

Deno.serve(async (req) => {
  if (req.method === 'OPTIONS') return new Response('ok', { headers: CORS });
  if (req.method !== 'POST') return json({ error: 'Método no permitido' }, 405);

  let body: {
    task?: 'tone' | 'chat';
    text?: string;
    messages?: Msg[];
    system?: string;
    privacy?: boolean;
    list_models?: boolean;
  };
  try {
    body = await req.json();
  } catch {
    return json({ error: 'JSON inválido' }, 400);
  }

  // Diagnóstico: modelos disponibles por proveedor configurado.
  if (body.list_models) {
    const out: Record<string, unknown> = {};
    for (const p of PROVIDERS) {
      if (!Deno.env.get(p.keyEnv)) continue;
      try {
        const r = await fetch(p.url.replace('/chat/completions', '/models'), {
          headers: { Authorization: `Bearer ${Deno.env.get(p.keyEnv)}` },
        });
        const d = await r.json();
        out[p.name] = (d?.data ?? []).map((m: { id: string }) => m.id);
      } catch (e) {
        out[p.name] = `error: ${(e as Error).message}`;
      }
    }
    return json({ models: out });
  }

  const privacy = body.privacy !== false; // modo privacidad ON por defecto

  let messages: Msg[];
  if (body.messages?.length) {
    messages = body.messages;
  } else if (body.task === 'tone') {
    if (!body.text?.trim()) return json({ error: 'Falta el texto a reescribir' }, 400);
    messages = [
      { role: 'system', content: TONE_SYSTEM },
      { role: 'user', content: body.text },
    ];
  } else {
    if (!body.text?.trim()) return json({ error: 'Falta el texto' }, 400);
    messages = [
      { role: 'system', content: body.system ?? 'Eres un asistente útil y conciso en español.' },
      { role: 'user', content: body.text },
    ];
  }

  let configured = PROVIDERS.filter((p) => !!Deno.env.get(p.keyEnv));
  if (privacy) configured = configured.filter((p) => p.noTrain);

  if (configured.length === 0) {
    return json(
      {
        error: privacy
          ? 'Modo privacidad: no hay proveedor que garantice no-entrenamiento. Configura ' +
            'GROQ_API_KEY, o OPENROUTER_API_KEY (ya enruta con data_collection=deny).'
          : 'No hay proveedores de IA configurados. Agrega una API key gratuita en los secretos.',
      },
      503,
    );
  }

  const errors: string[] = [];
  for (const p of configured) {
    for (const model of p.model.split(',').map((m) => m.trim()).filter(Boolean)) {
      const r = await callModel(p, model, messages);
      if (r.ok) return json({ provider: p.name, model, privacy, text: r.text });
      errors.push(`${p.name}/${model}: ${r.err}`);
    }
  }
  return json({ error: 'Todos los proveedores fallaron', detail: errors }, 502);
});

function json(data: unknown, status = 200) {
  return new Response(JSON.stringify(data), {
    status,
    headers: { ...CORS, 'Content-Type': 'application/json' },
  });
}
