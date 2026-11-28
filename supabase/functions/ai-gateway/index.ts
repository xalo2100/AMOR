// Edge Function: ai-gateway
// Puerta de enlace a LLMs GRATUITOS, con fallback entre proveedores.
// Las API keys viven como secretos de la función (Deno.env), NUNCA en la app.
//
// Todos los proveedores usan API compatible con OpenAI (chat/completions),
// así que es un solo camino de código cambiando baseURL / modelo / key.
//
// Proveedores free soportados (se usa el primero que tenga key configurada,
// y si falla por cuota/caída, pasa al siguiente):
//   - OpenRouter (modelos :free)   OPENROUTER_API_KEY
//   - NVIDIA NIM                   NVIDIA_API_KEY
//   - Groq                         GROQ_API_KEY
//   - Google Gemini (endpoint OpenAI-compat)  GEMINI_API_KEY
import 'jsr:@supabase/functions-js/edge-runtime.d.ts';

const CORS = {
  'Access-Control-Allow-Origin': '*',
  'Access-Control-Allow-Headers': 'authorization, x-client-info, apikey, content-type',
  'Access-Control-Allow-Methods': 'POST, OPTIONS',
};

// noTrain = el proveedor NO usa los datos de la API para entrenar.
// Para contenido de usuarios se usan SOLO proveedores noTrain (modo privacidad).
// extraBody = campos extra que se agregan al cuerpo de la petición.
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
    model: Deno.env.get('GROQ_MODEL') ?? 'llama-3.3-70b-versatile',
    noTrain: true, // Groq declara que no entrena con datos de la API.
  },
  {
    name: 'openrouter',
    url: 'https://openrouter.ai/api/v1/chat/completions',
    keyEnv: 'OPENROUTER_API_KEY',
    model: Deno.env.get('OPENROUTER_MODEL') ?? 'meta-llama/llama-3.3-70b-instruct:free',
    // Forzamos enrutado SOLO a proveedores que no recolectan/entrenan con datos.
    // Por eso lo tratamos como noTrain (salvo que explícitamente se apague).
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
    noTrain: false, // El tier gratuito de Gemini SÍ usa datos; nunca para contenido personal.
  },
];

type Msg = { role: 'system' | 'user' | 'assistant'; content: string };

const TONE_SYSTEM =
  'Eres un asistente de coparentalidad en Chile. Reescribe el mensaje del usuario ' +
  'para que sea claro, respetuoso y neutral, centrado en el bienestar del niño/a, ' +
  'sin acusaciones, sarcasmo ni lenguaje hostil. Mantén la intención y los datos ' +
  '(fechas, montos). Responde SOLO con el mensaje reescrito, en español de Chile.';

Deno.serve(async (req) => {
  if (req.method === 'OPTIONS') return new Response('ok', { headers: CORS });
  if (req.method !== 'POST') return json({ error: 'Método no permitido' }, 405);

  let body: {
    task?: 'tone' | 'chat';
    text?: string;
    messages?: Msg[];
    system?: string;
    privacy?: boolean; // true (def.): solo proveedores que no entrenan con datos.
  };
  try {
    body = await req.json();
  } catch {
    return json({ error: 'JSON inválido' }, 400);
  }
  // Por defecto, modo privacidad ON (protege datos de usuarios).
  const privacy = body.privacy !== false;

  // Construcción de mensajes según la tarea.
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
          ? 'Modo privacidad: no hay proveedor que garantice no-entrenamiento con los datos. ' +
            'Configura GROQ_API_KEY (no entrena), o marca OPENROUTER_NOTRAIN/NVIDIA_NOTRAIN=true ' +
            'si en esa cuenta desactivaste el logging.'
          : 'No hay proveedores de IA configurados. Agrega al menos una API key gratuita ' +
            '(OPENROUTER_API_KEY, NVIDIA_API_KEY, GROQ_API_KEY o GEMINI_API_KEY) en los secretos.',
      },
      503,
    );
  }

  const errors: string[] = [];
  for (const p of configured) {
    try {
      const res = await fetch(p.url, {
        method: 'POST',
        headers: {
          Authorization: `Bearer ${Deno.env.get(p.keyEnv)}`,
          'Content-Type': 'application/json',
          // OpenRouter recomienda estos headers (opcionales).
          'HTTP-Referer': 'https://amor-nine-eta.vercel.app',
          'X-Title': 'AMOR',
        },
        body: JSON.stringify({
          model: p.model,
          messages,
          temperature: 0.4,
          max_tokens: 800,
          ...(p.extraBody ?? {}),
        }),
      });
      if (!res.ok) {
        errors.push(`${p.name}: HTTP ${res.status} ${(await res.text()).slice(0, 120)}`);
        continue;
      }
      const data = await res.json();
      const text: string | undefined = data?.choices?.[0]?.message?.content;
      if (!text) {
        errors.push(`${p.name}: respuesta vacía`);
        continue;
      }
      return json({ provider: p.name, model: p.model, text });
    } catch (e) {
      errors.push(`${p.name}: ${(e as Error).message}`);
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
