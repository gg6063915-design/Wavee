const BASE_URL = (process.env.AGNES_BASE_URL || "https://apihub.agnes-ai.com").replace(/\/+$/, "");
const MODEL = process.env.AGNES_VIDEO_MODEL || "agnes-video-2.5-flash";

export default async function handler(req, res) {
  if (req.method !== "GET") {
    res.setHeader("Allow", "GET");
    return res.status(405).json({ error: "Method not allowed" });
  }
  const apiKey = process.env.AGNES_API_KEY;
  if (!apiKey) return res.status(503).json({ error: "Сервер не настроен: отсутствует AGNES_API_KEY." });
  const videoId = req.query.video_id;
  if (!videoId || typeof videoId !== "string" || videoId.length > 300) {
    return res.status(400).json({ error: "Нужен корректный video_id." });
  }
  try {
    const url = `${BASE_URL}/agnesapi?video_id=${encodeURIComponent(videoId)}&model_name=${encodeURIComponent(MODEL)}`;
    const upstream = await fetch(url, { headers: { "Authorization": `Bearer ${apiKey}` } });
    const data = await upstream.json().catch(() => ({}));
    if (!upstream.ok) {
      console.error("Agnes status error:", upstream.status, data);
      return res.status(502).json({ error: data.error?.message || data.message || "Не удалось получить статус задачи." });
    }
    return res.status(200).json({
      status: data.status || "processing",
      url: data.url || data.video_url || data.output?.url || null,
      message: data.message || null,
      error: data.error?.message || data.error || null
    });
  } catch (error) {
    console.error("Wavee status error:", error);
    return res.status(502).json({ error: "Не удалось связаться с сервисом генерации." });
  }
}
