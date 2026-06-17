import { type NextRequest, NextResponse } from "next/server";

const GATEWAY = process.env.BACKEND_URL ?? "http://localhost:8080";

type Ctx = { params: { path: string[] } };

async function proxy(req: NextRequest, pathParts: string[]) {
  const upstreamPath = "/" + pathParts.join("/");
  const search = req.nextUrl.search ?? "";
  const url = `${GATEWAY}${upstreamPath}${search}`;

  const headers: Record<string, string> = {};
  req.headers.forEach((value, key) => {
    const k = key.toLowerCase();
    if (k !== "host" && k !== "connection") headers[key] = value;
  });

  let body: BodyInit | undefined;
  const method = req.method.toUpperCase();
  if (method !== "GET" && method !== "HEAD") {
    body = await req.arrayBuffer();
  }

  let upstream: Response;
  try {
    upstream = await fetch(url, { method, headers, body });
  } catch (e) {
    return NextResponse.json(
      { error: "upstream_unreachable", detail: String(e), url },
      { status: 502 }
    );
  }

  const respHeaders = new Headers();
  upstream.headers.forEach((value, key) => {
    const k = key.toLowerCase();
    if (!k.startsWith("access-control-") && k !== "vary") {
      respHeaders.set(key, value);
    }
  });

  const respBody = await upstream.arrayBuffer();
  return new NextResponse(respBody, {
    status: upstream.status,
    headers: respHeaders,
  });
}

export async function GET(req: NextRequest, ctx: Ctx) { return proxy(req, ctx.params.path); }
export async function POST(req: NextRequest, ctx: Ctx) { return proxy(req, ctx.params.path); }
export async function PUT(req: NextRequest, ctx: Ctx) { return proxy(req, ctx.params.path); }
export async function DELETE(req: NextRequest, ctx: Ctx) { return proxy(req, ctx.params.path); }
export async function PATCH(req: NextRequest, ctx: Ctx) { return proxy(req, ctx.params.path); }
