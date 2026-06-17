import { type NextRequest, NextResponse } from "next/server";

const GATEWAY = process.env.NEXT_PUBLIC_API_BASE ?? "http://localhost:8080";

async function proxy(req: NextRequest, path: string[]) {
  const url = `${GATEWAY}/${path.join("/")}`;

  const body = req.method !== "GET" && req.method !== "HEAD" ? await req.text() : undefined;

  // Forward most headers but strip host / next-internal ones
  const forwardHeaders: Record<string, string> = {};
  req.headers.forEach((value, key) => {
    if (!["host", "connection", "transfer-encoding"].includes(key.toLowerCase())) {
      forwardHeaders[key] = value;
    }
  });

  try {
    const upstream = await fetch(url, {
      method: req.method,
      headers: forwardHeaders,
      body,
    });

    const data = await upstream.arrayBuffer();

    // Strip duplicate CORS headers — Next.js handles CORS for same-origin
    const headers = new Headers();
    upstream.headers.forEach((value, key) => {
      const k = key.toLowerCase();
      if (!k.startsWith("access-control-") && k !== "vary") {
        headers.set(key, value);
      }
    });

    return new NextResponse(data, {
      status: upstream.status,
      headers,
    });
  } catch (err) {
    const msg = err instanceof Error ? err.message : String(err);
    return NextResponse.json(
      { error: `Backend unreachable at ${url}: ${msg}` },
      { status: 502 }
    );
  }
}

type Ctx = { params: { path: string[] } };

export async function GET(req: NextRequest, ctx: Ctx) { return proxy(req, ctx.params.path); }
export async function POST(req: NextRequest, ctx: Ctx) { return proxy(req, ctx.params.path); }
export async function PUT(req: NextRequest, ctx: Ctx) { return proxy(req, ctx.params.path); }
export async function DELETE(req: NextRequest, ctx: Ctx) { return proxy(req, ctx.params.path); }
export async function PATCH(req: NextRequest, ctx: Ctx) { return proxy(req, ctx.params.path); }
