const BASE_URL = (process.env.AGNES_BASE_URL || "https://apihub.agnes-ai.com").replace(/\/+$/, "");
const MODEL = process.env.AGNES_VIDEO_MODEL || "agnes-video-2.5-flash";

export default async function handler(req, res) {
  if (req.method !== "POST") {
    res.setHeader("Allow", "POST");
    return res.status(405).json({ error: "Method not allowed" });
  }
  const apiKey = process.env.AGNES_API_KEY;
  if (!apiKey) return res.status(503).json({ error: "Сервер не настроен: добавь AGNES_API_KEY в переменные окружения Vercel." });

  const { prompt, aspect_ratio = "16:9", seconds = "5", style = "Кинематографичный" } = req.body || {};
  if (typeof prompt !== "string" || !prompt.trim()) return res.status(400).json({ error: "Добавь описание видео." });
  if (prompt.length > 1200) return res.status(400).json({ error: "Описание слишком длинное (максимум 1200 символов)." });

  const allowedRatios = new Set(["16:9", "9:16", "1:1"]);
  const allowedSeconds = new Set(["5", "8", "10", "12"]);
  const ratio = allowedRatios.has(aspect_ratio) ? aspect_ratio : "16:9";
  const duration = allowedSeconds.has(String(seconds)) ? String(seconds) : "5";

  // Keep the API key on the server. Never send it to the browser.
  const finalPrompt = `${prompt.trim()}. Visual style: ${String(style).slice(0, 40)}.`;
  try {
    const upstream = await fetch(`${BASE_URL}/v1/videos`, {
      method: "POST",
      headers: {
        "Authorization": `Bearer ${apiKey}`,
        "Content-Type": "application/json"
      },
      body: JSON.stringify({
        model: MODEL,
        prompt: finalPrompt,
        mode: "text",
        seconds: duration,
        size: "720P",
        aspect_ratio: ratio
      })
    });
    const data = await upstream.json().catch(() => ({}));
    if (!upstream.ok) {
      console.error("Agnes create error:", upstream.status, data);
      return res.status(upstream.status >= 400 && upstream.status < 600 ? upstream.status : 502)
        .json({ error: data.error?.message || data.message || `Провайдер вернул ошибку ${upstream.status}. Проверь ключ, лимит и доступность модели.` });
    }
    const videoId = data.video_id || data.id || data.task_id;
    if (!videoId) {
      console.error("Agnes response without task id:", data);
      return res.status(502).json({ error: "Провайдер не вернул идентификатор задачи." });
    }
    return res.status(202).json({ video_id: videoId, model: MODEL, status: data.status || "queued" });
  } catch (error) {
    console.error("Wavee generate error:", error);
    return res.status(502).json({ error: "Не удалось связаться с сервисом генерации." });
  }
}
