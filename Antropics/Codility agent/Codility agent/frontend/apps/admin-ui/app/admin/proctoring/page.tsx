"use client";

import { useEffect, useState } from "react";
import { Badge } from "@/components/ui/badge";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { Shield, Search, Wifi, WifiOff, AlertTriangle, Eye } from "lucide-react";
import { apiUrl } from "../../lib/api";

type ProctoringEvent = {
  id: number | string;
  sessionId: string;
  eventType: string;
  riskScore: number;
  details: string;
  createdAt: string;
};

function RiskBadge({ score }: { score: number }) {
  const cls =
    score >= 7
      ? "bg-red-100 text-red-800 border-red-300"
      : score >= 4
        ? "bg-yellow-100 text-yellow-800 border-yellow-300"
        : "bg-green-100 text-green-800 border-green-300";
  return (
    <span className={`inline-flex items-center px-2 py-0.5 rounded-full text-xs font-bold border ${cls}`}>
      Risk {score}
    </span>
  );
}

function EventIcon({ type }: { type: string }) {
  if (type?.toLowerCase().includes("tab") || type?.toLowerCase().includes("focus"))
    return <Eye className="w-4 h-4 text-amber-500" />;
  if (type?.toLowerCase().includes("copy") || type?.toLowerCase().includes("paste"))
    return <AlertTriangle className="w-4 h-4 text-red-500" />;
  return <Shield className="w-4 h-4 text-blue-500" />;
}

export default function ProctoringPage() {
  const [events, setEvents] = useState<ProctoringEvent[]>([]);
  const [search, setSearch] = useState("");
  const [connected, setConnected] = useState(false);
  const [sessionEmailMap, setSessionEmailMap] = useState<Map<string, string>>(new Map());

  useEffect(() => {
    // Build sessionId → email map for showing candidate names
    fetch(apiUrl("/api/candidate/admin/sessions"))
      .then((r) => r.json())
      .then((data: unknown) => {
        if (Array.isArray(data)) {
          const map = new Map<string, string>();
          (data as Array<{ sessionId: string; candidateEmail: string }>).forEach((s) => {
            if (s.sessionId && s.candidateEmail) map.set(s.sessionId, s.candidateEmail);
          });
          setSessionEmailMap(map);
        }
      })
      .catch(() => {});

    fetch(apiUrl("/api/candidate/admin/proctoring-events"))
      .then((r) => r.json())
      .then((data) => setEvents(Array.isArray(data) ? data : []))
      .catch(() => setEvents([]));

    const source = new EventSource("/api/stream/api/candidate/admin/proctoring-stream");
    source.onopen = () => setConnected(true);
    source.addEventListener("proctoring-event", (event) => {
      try {
        const data = JSON.parse((event as MessageEvent).data) as ProctoringEvent;
        setEvents((prev) => [data, ...prev].slice(0, 200));
      } catch {
        /* ignore */
      }
    });
    source.onerror = () => {
      setConnected(false);
      source.close();
    };
    return () => source.close();
  }, []);

  const filtered = events.filter(
    (e) =>
      e.sessionId?.toLowerCase().includes(search.toLowerCase()) ||
      e.eventType?.toLowerCase().includes(search.toLowerCase()) ||
      e.details?.toLowerCase().includes(search.toLowerCase())
  );

  const highRiskCount = events.filter((e) => e.riskScore >= 7).length;
  const mediumRiskCount = events.filter((e) => e.riskScore >= 4 && e.riskScore < 7).length;

  return (
    <div className="p-6 space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold">Proctoring Monitor</h1>
          <p className="text-sm text-muted-foreground">Real-time session integrity tracking</p>
        </div>
        <Badge
          variant="outline"
          className={`flex items-center gap-1.5 ${connected ? "text-green-700 border-green-300 bg-green-50" : "text-gray-500 border-gray-300"}`}
        >
          {connected ? <Wifi className="w-3.5 h-3.5" /> : <WifiOff className="w-3.5 h-3.5" />}
          {connected ? "Live stream" : "Disconnected"}
        </Badge>
      </div>

      {/* Stats */}
      <div className="grid grid-cols-3 gap-4">
        <Card className="border-0 shadow-sm">
          <CardContent className="p-4">
            <div className="text-2xl font-bold">{events.length}</div>
            <div className="text-xs text-muted-foreground">Total events</div>
          </CardContent>
        </Card>
        <Card className="border-0 shadow-sm border-red-100">
          <CardContent className="p-4">
            <div className="text-2xl font-bold text-red-600">{highRiskCount}</div>
            <div className="text-xs text-muted-foreground">High risk (≥7)</div>
          </CardContent>
        </Card>
        <Card className="border-0 shadow-sm border-yellow-100">
          <CardContent className="p-4">
            <div className="text-2xl font-bold text-yellow-600">{mediumRiskCount}</div>
            <div className="text-xs text-muted-foreground">Medium risk (4-6)</div>
          </CardContent>
        </Card>
      </div>

      {/* Search */}
      <div className="relative max-w-sm">
        <Search className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-muted-foreground" />
        <Input
          placeholder="Filter by session, event type…"
          className="pl-9"
          value={search}
          onChange={(e) => setSearch(e.target.value)}
        />
      </div>

      {/* Events */}
      <Card className="border-0 shadow-sm">
        <CardHeader className="pb-2">
          <CardTitle className="text-base flex items-center gap-2">
            <Shield className="w-4 h-4" />
            Events
          </CardTitle>
          <CardDescription>
            {events.length === 0
              ? "No proctoring events yet — waiting for candidates to start tests."
              : `${filtered.length} of ${events.length} events shown`}
          </CardDescription>
        </CardHeader>
        <CardContent className="space-y-2 max-h-[60vh] overflow-y-auto">
          {filtered.length === 0 ? (
            <div className="text-center py-12 text-muted-foreground">
              <Shield className="w-10 h-10 mx-auto mb-3 opacity-30" />
              <p className="text-sm">No events match your filter.</p>
            </div>
          ) : (
            filtered.map((event, idx) => (
              <div
                key={event.id ?? idx}
                className={`flex items-start gap-3 p-3 rounded-lg border text-sm ${
                  event.riskScore >= 7
                    ? "bg-red-50 border-red-200"
                    : event.riskScore >= 4
                      ? "bg-yellow-50 border-yellow-200"
                      : "bg-white border-gray-100"
                }`}
              >
                <div className="mt-0.5 shrink-0">
                  <EventIcon type={event.eventType} />
                </div>
                <div className="flex-1 min-w-0">
                  <div className="flex flex-wrap items-center gap-2">
                    <span className="font-semibold">{event.eventType ?? "event"}</span>
                    <RiskBadge score={event.riskScore ?? 0} />
                    <span className="text-xs font-medium text-gray-700">
                      {sessionEmailMap.get(event.sessionId) ?? <code className="text-muted-foreground">{String(event.sessionId).slice(0, 12)}…</code>}
                    </span>
                    <span className="text-xs text-muted-foreground ml-auto whitespace-nowrap">
                      {event.createdAt ? new Date(event.createdAt).toLocaleTimeString() : "—"}
                    </span>
                  </div>
                  {event.details && (
                    <p className="mt-1 text-muted-foreground text-xs truncate">{event.details}</p>
                  )}
                </div>
              </div>
            ))
          )}
        </CardContent>
      </Card>
    </div>
  );
}
