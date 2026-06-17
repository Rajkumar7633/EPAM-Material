import { type NextRequest, NextResponse } from "next/server";

const AGENT_URL = process.env.AGENT_URL ?? "http://localhost:8090";

type Ctx = { params: { path: string[] } };

async function proxy(req: NextRequest, pathParts: string[]) {
  const url = `${AGENT_URL}/${pathParts.join("/")}`;
  const headers: Record<string, string> = { "Content-Type": "application/json" };

  let body: BodyInit | undefined;
  if (req.method !== "GET") body = await req.text();

  try {
    const upstream = await fetch(url, { method: req.method, headers, body });
    const data = await upstream.json().catch(() => ({}));
    return NextResponse.json(data, { status: upstream.status });
  } catch (e) {
    return NextResponse.json({ error: "agent_unreachable", detail: String(e) }, { status: 502 });
  }
}

export async function POST(req: NextRequest, ctx: Ctx) { return proxy(req, ctx.params.path); }
export async function GET(req: NextRequest, ctx: Ctx) { return proxy(req, ctx.params.path); }
