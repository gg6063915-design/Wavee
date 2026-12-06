# Wavee 0.2 — AI Video Studio

Dark underwater-themed AI video generation web app.

## Stack
- Frontend: HTML, CSS, vanilla JavaScript
- Backend: Vercel Node.js serverless functions
- Provider: Agnes AI Video 2.5 Flash (720P)

## Local development
1. Install Node.js 20+.
2. Run `npm install`.
3. Copy `.env.example` to `.env.local`.
4. Put your private Agnes API key in `.env.local` as `AGNES_API_KEY`.
5. Run `npm run dev`.

## Deploy on Vercel
1. Import this GitHub repository into Vercel.
2. In Vercel → Project Settings → Environment Variables, add `AGNES_API_KEY`.
3. Optionally add `AGNES_BASE_URL` and `AGNES_VIDEO_MODEL`.
4. Deploy.

## API routes
- `POST /api/generate` creates an asynchronous video job.
- `GET /api/status?video_id=...` checks the job and returns its video URL.

## Important
The Flash model is limited to 720P. Its free pricing is promotional and can change or end; confirm current pricing, account access, and quotas with Agnes AI before relying on it. Do not expose the API key in browser code or commit it to GitHub.

This is an alpha scaffold. Before a public launch, add user authentication, request rate limiting, per-user quotas, abuse prevention, and appropriate storage for generated videos.
