import { type NextRequest, NextResponse } from "next/server";

const AGENT_SERVICE = process.env.AGENT_SERVICE_URL ?? "http://localhost:8090";

async function proxy(req: NextRequest, path: string[]) {
  const endpoint = "/" + path.join("/");
  const url = `${AGENT_SERVICE}${endpoint}`;

  const body = req.method !== "GET" ? await req.text() : undefined;

  try {
    const upstream = await fetch(url, {
      method: req.method,
      headers: { "Content-Type": "application/json" },
      body,
    });

    const data = await upstream.text();

    return new NextResponse(data, {
      status: upstream.status,
      headers: {
        "Content-Type": upstream.headers.get("Content-Type") ?? "application/json",
      },
    });
  } catch (err) {
    const msg = err instanceof Error ? err.message : String(err);
    return NextResponse.json(
      {
        detail: `Agent service unreachable (${url}): ${msg}. Is the agent service running? Check logs/agent-service.log`,
      },
      { status: 502 }
    );
  }
}

// Next.js 14 App Router — params is synchronous (not a Promise)
type Context = { params: { path: string[] } };

export async function GET(req: NextRequest, ctx: Context) {
  return proxy(req, ctx.params.path);
}

export async function POST(req: NextRequest, ctx: Context) {
  return proxy(req, ctx.params.path);
}
