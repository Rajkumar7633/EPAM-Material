import { NextResponse } from "next/server";

const SERVICES = [
  { key: "gateway",   url: "http://localhost:8080/actuator/health" },
  { key: "auth",      url: "http://localhost:8081/api/auth/health" },
  { key: "testMgmt",  url: "http://localhost:8082/actuator/health" },
  { key: "candidate", url: "http://localhost:8083/actuator/health" },
  { key: "agent",     url: "http://localhost:8090/health" },
];

export async function GET() {
  const checks = await Promise.all(
    SERVICES.map(async (svc) => {
      try {
        const r = await fetch(svc.url, { signal: AbortSignal.timeout(3000) });
        return [svc.key, r.ok] as const;
      } catch {
        return [svc.key, false] as const;
      }
    })
  );
  return NextResponse.json(Object.fromEntries(checks));
}
