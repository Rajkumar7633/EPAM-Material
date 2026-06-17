import { type NextRequest, NextResponse } from "next/server";

const GATEWAY = process.env.NEXT_PUBLIC_API_BASE ?? "http://localhost:8080";

type Ctx = { params: { path: string[] } };

export async function GET(req: NextRequest, ctx: Ctx) {
  const url = `${GATEWAY}/${ctx.params.path.join("/")}`;

  let upstream: Response;
  try {
    upstream = await fetch(url, {
      headers: { Accept: "text/event-stream", "Cache-Control": "no-cache" },
    });
  } catch (e) {
    return NextResponse.json({ error: "SSE upstream unreachable", detail: String(e) }, { status: 502 });
  }

  if (!upstream.ok || !upstream.body) {
    return NextResponse.json({ error: "SSE stream unavailable", status: upstream.status }, { status: 502 });
  }

  return new NextResponse(upstream.body, {
    status: 200,
    headers: {
      "Content-Type": "text/event-stream",
      "Cache-Control": "no-cache, no-transform",
      Connection: "keep-alive",
      "X-Accel-Buffering": "no",
    },
  });
}
