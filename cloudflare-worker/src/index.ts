export interface Env {
  GEMINI_API_KEY: string;
  APP_ACCESS_TOKEN: string;
}

const json = (data: unknown, status = 200) =>
  new Response(JSON.stringify(data), {
    status,
    headers: {
      "content-type": "application/json; charset=utf-8",
      "cache-control": "no-store",
      "x-content-type-options": "nosniff",
    },
  });

export default {
  async fetch(request: Request, env: Env): Promise<Response> {
    const url = new URL(request.url);

    if (request.method === "GET" && url.pathname === "/health") {
      return json({ ok: true, service: "agency-ai-team-api", aiConfigured: Boolean(env.GEMINI_API_KEY) });
    }

    if (request.method !== "POST" || url.pathname !== "/api/chat") {
      return json({ error: "Not found" }, 404);
    }

    if (!env.APP_ACCESS_TOKEN || !env.GEMINI_API_KEY) {
      return json({ error: "Server secrets are not configured." }, 503);
    }

    const auth = request.headers.get("authorization") ?? "";
    if (auth !== `Bearer ${env.APP_ACCESS_TOKEN}`) {
      return json({ error: "Unauthorized" }, 401);
    }

    let body: { message?: unknown; agent?: unknown };
    try {
      body = await request.json() as { message?: unknown; agent?: unknown };
    } catch {
      return json({ error: "Invalid JSON body." }, 400);
    }

    if (typeof body.message !== "string" || !body.message.trim() || body.message.length > 6000) {
      return json({ error: "message must be a non-empty string of at most 6000 characters." }, 400);
    }

    const agent = typeof body.agent === "string" ? body.agent.slice(0, 80) : "AI Team";
    const systemInstruction = [
      "You are the assistant inside a personal AI software development team.",
      "Explain plans clearly and prefer safe, minimal changes.",
      "Never claim to have changed a repository, run a build, or deployed anything unless an authorized tool actually did it.",
      "Before any code edit, commit, push, merge, secret change, or deployment, present the proposed action and wait for the user's explicit approval.",
      "Never ask the user to paste passwords, private keys, or API secrets into chat.",
      `Current specialist role: ${agent}.`,
    ].join("\n");

    const endpoint = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent";
    const upstream = await fetch(`${endpoint}?key=${encodeURIComponent(env.GEMINI_API_KEY)}`, {
      method: "POST",
      headers: { "content-type": "application/json" },
      body: JSON.stringify({
        system_instruction: { parts: [{ text: systemInstruction }] },
        contents: [{ role: "user", parts: [{ text: body.message }] }],
        generationConfig: { temperature: 0.4, maxOutputTokens: 1800 },
      }),
    });

    const result = await upstream.json() as {
      candidates?: Array<{ content?: { parts?: Array<{ text?: string }> } }>;
      error?: { message?: string };
    };

    if (!upstream.ok) {
      return json({ error: result.error?.message ?? "AI provider request failed." }, 502);
    }

    const answer = result.candidates?.[0]?.content?.parts?.map((part) => part.text ?? "").join("") ?? "";
    if (!answer) return json({ error: "The AI provider returned an empty response." }, 502);
    return json({ answer, agent });
  },
};
