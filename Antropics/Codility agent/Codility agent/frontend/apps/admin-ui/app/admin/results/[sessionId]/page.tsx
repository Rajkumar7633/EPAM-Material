"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { useParams } from "next/navigation";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { ArrowLeft, ExternalLink, Brain, FileText, Loader2, ChevronDown, ChevronUp } from "lucide-react";
import { apiUrl, CANDIDATE_UI_BASE, AGENT_API_BASE } from "../../../lib/api";

type SessionRow = {
  sessionId: string;
  candidateEmail: string;
  questionId: string | number;
  runAttempts: number;
  submitAttempts: number;
  submitted: boolean;
  startedAt: string;
  completedAt: string;
  durationSeconds?: number;
};

type SessionContext = {
  sessionId?: string;
  candidateEmail?: string;
  questionId?: string | number;
  runAttempts?: number;
  submitAttempts?: number;
  submitted?: boolean;
  startedAt?: string;
  durationSeconds?: number;
  completedAt?: string;
};

type ScoreResult = {
  score?: number;
  passed?: number;
  total?: number;
  language?: string;
};

type ProctoringEvent = {
  id?: string;
  sessionId?: string;
  eventType?: string;
  riskScore?: number;
  details?: string;
  createdAt?: string;
};

type AISummary = {
  summary?: string;
  strengths?: string[];
  areas_for_improvement?: string[];
  recommendation?: string;
  provider?: string;
};

type AIReport = {
  report?: string;
  hiring_signal?: string;
  strengths?: string[];
  concerns?: string[];
  next_steps?: string;
  provider?: string;
};

function fmt(iso: string | undefined) {
  if (!iso) return "—";
  try { return new Date(iso).toLocaleString(); } catch { return iso; }
}

export default function AdminCandidateDrillDownPage() {
  const { sessionId } = useParams<{ sessionId: string }>();
  const [session, setSession] = useState<SessionRow | null>(null);
  const [context, setContext] = useState<SessionContext | null>(null);
  const [result, setResult] = useState<ScoreResult | null>(null);
  const [events, setEvents] = useState<ProctoringEvent[]>([]);

  // AI agent state
  const [summaryLoading, setSummaryLoading] = useState(false);
  const [summaryResult, setSummaryResult] = useState<AISummary | null>(null);
  const [summaryError, setSummaryError] = useState("");
  const [showSummary, setShowSummary] = useState(false);

  const [reportLoading, setReportLoading] = useState(false);
  const [reportResult, setReportResult] = useState<AIReport | null>(null);
  const [reportError, setReportError] = useState("");
  const [showReport, setShowReport] = useState(false);

  const [riskLoading, setRiskLoading] = useState(false);
  const [riskResult, setRiskResult] = useState<Record<string, unknown> | null>(null);
  const [showRisk, setShowRisk] = useState(false);

  useEffect(() => {
    fetch(apiUrl("/api/candidate/admin/sessions"))
      .then((r) => { if (!r.ok) throw new Error(String(r.status)); return r.json(); })
      .then((rows) => {
        const row = Array.isArray(rows) ? rows.find((x: SessionRow) => x.sessionId === sessionId) : null;
        setSession(row ?? null);
      }).catch(() => setSession(null));

    fetch(apiUrl(`/api/candidate/sessions/${encodeURIComponent(sessionId)}/context`))
      .then((r) => (r.ok ? r.json() : null)).then((data) => setContext(data)).catch(() => setContext(null));

    fetch(apiUrl(`/api/scoring/results/${encodeURIComponent(sessionId)}`))
      .then((r) => (r.ok ? r.json() : null)).then((data) => setResult(data)).catch(() => setResult(null));

    fetch(apiUrl(`/api/candidate/admin/proctoring-events/${encodeURIComponent(sessionId)}`))
      .then((r) => { if (!r.ok) throw new Error(String(r.status)); return r.json(); })
      .then((data) => setEvents(Array.isArray(data) ? data : [])).catch(() => setEvents([]));
  }, [sessionId]);

  const qId = context?.questionId ?? session?.questionId ?? "—";
  const durationMin = context?.durationSeconds != null
    ? Math.round(context.durationSeconds / 60)
    : session?.durationSeconds != null ? Math.round(session.durationSeconds / 60) : "—";
  const candidateUrl = `${CANDIDATE_UI_BASE}/test/${sessionId}`;
  const email = session?.candidateEmail || context?.candidateEmail || sessionId;
  const score = result?.score ?? 0;

  const generateSummary = async () => {
    setSummaryLoading(true); setSummaryError(""); setSummaryResult(null);
    try {
      const res = await fetch(`${AGENT_API_BASE}/generate-candidate-summary`, {
        method: "POST", headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          candidate_id: email,
          score,
          attempts: session?.runAttempts ?? context?.runAttempts ?? 0,
          passed_cases: result?.passed ?? 0,
          total_cases: result?.total ?? 0,
        }),
      });
      if (!res.ok) throw new Error(await res.text());
      setSummaryResult(await res.json() as AISummary);
      setShowSummary(true);
    } catch (e) { setSummaryError(String(e)); }
    finally { setSummaryLoading(false); }
  };

  const generateReport = async () => {
    if (!summaryResult) { setSummaryError("Generate Summary first."); return; }
    setReportLoading(true); setReportError(""); setReportResult(null);
    try {
      const riskScore = events.length > 0
        ? Math.min(100, events.reduce((acc, e) => acc + (e.riskScore ?? 0), 0) / events.length)
        : 0;
      const res = await fetch(`${AGENT_API_BASE}/generate-candidate-report`, {
        method: "POST", headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          candidate_id: email,
          score,
          risk_score: riskScore,
          summary: summaryResult.summary ?? "",
        }),
      });
      if (!res.ok) throw new Error(await res.text());
      setReportResult(await res.json() as AIReport);
      setShowReport(true);
    } catch (e) { setReportError(String(e)); }
    finally { setReportLoading(false); }
  };

  const evaluateRisk = async () => {
    setRiskLoading(true); setRiskResult(null);
    try {
      const eventNames = events.map((e) => e.eventType ?? "UNKNOWN");
      const res = await fetch(`${AGENT_API_BASE}/evaluate-proctoring-risk`, {
        method: "POST", headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ session_id: sessionId, events: eventNames }),
      });
      if (!res.ok) throw new Error(await res.text());
      setRiskResult(await res.json() as Record<string, unknown>);
      setShowRisk(true);
    } catch { /* silent */ }
    finally { setRiskLoading(false); }
  };

  const hiringColor = (signal?: string) => {
    if (!signal) return "";
    if (signal.toLowerCase().includes("strong hire")) return "bg-green-100 text-green-800 border-green-300";
    if (signal.toLowerCase().includes("hire")) return "bg-blue-100 text-blue-800 border-blue-300";
    return "bg-red-100 text-red-800 border-red-300";
  };

  return (
    <div className="p-6 space-y-6 max-w-5xl">
      {/* Header */}
      <div className="flex flex-wrap items-center gap-3">
        <Button variant="outline" size="sm" asChild>
          <Link href="/admin/results"><ArrowLeft className="w-4 h-4 mr-2" />All results</Link>
        </Button>
        <Button variant="outline" size="sm" asChild>
          <a href={candidateUrl} target="_blank" rel="noopener noreferrer">
            <ExternalLink className="w-4 h-4 mr-2" />Open candidate test URL
          </a>
        </Button>
      </div>

      <div>
        <h1 className="text-2xl font-bold">Session Detail</h1>
        <p className="text-muted-foreground font-mono text-sm break-all">{sessionId}</p>
      </div>

      {/* Core info cards */}
      <div className="grid gap-4 md:grid-cols-2">
        <Card className="border-0 shadow-sm">
          <CardHeader><CardTitle>Candidate &amp; Schedule</CardTitle><CardDescription>From candidate-service</CardDescription></CardHeader>
          <CardContent className="space-y-2 text-sm">
            {[
              ["Email", session?.candidateEmail || context?.candidateEmail || "—"],
              ["Question ID", String(qId)],
              ["Duration (min)", durationMin],
              ["Started", fmt(context?.startedAt || session?.startedAt)],
              ["Completed", fmt(context?.completedAt || session?.completedAt)],
              ["Runs / Submits", `${context?.runAttempts ?? session?.runAttempts ?? 0} / ${context?.submitAttempts ?? session?.submitAttempts ?? 0}`],
            ].map(([label, val]) => (
              <div key={label} className="flex justify-between gap-4">
                <span className="text-muted-foreground">{label}</span>
                <span className="text-right font-medium text-xs sm:text-sm break-all">{val}</span>
              </div>
            ))}
            <div className="flex justify-between gap-4 items-center">
              <span className="text-muted-foreground">Status</span>
              <Badge variant={(context?.submitted ?? session?.submitted) ? "default" : "secondary"}>
                {(context?.submitted ?? session?.submitted) ? "Submitted" : "Not submitted"}
              </Badge>
            </div>
          </CardContent>
        </Card>

        <Card className="border-0 shadow-sm">
          <CardHeader><CardTitle>Score Snapshot</CardTitle><CardDescription>From scoring-service</CardDescription></CardHeader>
          <CardContent className="space-y-2 text-sm">
            {!result ? (
              <p className="text-muted-foreground text-sm">No scoring row yet.</p>
            ) : (
              <>
                <div className="flex justify-between gap-4">
                  <span className="text-muted-foreground">Score</span>
                  <span className="font-bold text-lg">{result.score ?? 0}%</span>
                </div>
                <div className="flex justify-between gap-4">
                  <span className="text-muted-foreground">Passed cases</span>
                  <span>{result.passed ?? 0}/{result.total ?? 0}</span>
                </div>
                <div className="flex justify-between gap-4">
                  <span className="text-muted-foreground">Language</span>
                  <code className="font-mono text-xs">{result.language ?? "—"}</code>
                </div>
              </>
            )}
          </CardContent>
        </Card>
      </div>

      {/* AI Agent buttons */}
      <Card className="border-0 shadow-sm bg-blue-50 border-blue-100">
        <CardHeader className="pb-3">
          <CardTitle className="flex items-center gap-2 text-base">
            <Brain className="w-5 h-5 text-blue-600" />
            AI Analysis
          </CardTitle>
          <CardDescription>Powered by Groq (llama-3.3-70b) + Gemini fallback</CardDescription>
        </CardHeader>
        <CardContent className="space-y-3">
          <div className="flex flex-wrap gap-2">
            <Button size="sm" onClick={generateSummary} disabled={summaryLoading}>
              {summaryLoading ? <Loader2 className="w-4 h-4 mr-2 animate-spin" /> : <Brain className="w-4 h-4 mr-2" />}
              {summaryLoading ? "Generating…" : "Generate Candidate Summary"}
            </Button>
            <Button size="sm" variant="outline" onClick={generateReport} disabled={reportLoading || !summaryResult}>
              {reportLoading ? <Loader2 className="w-4 h-4 mr-2 animate-spin" /> : <FileText className="w-4 h-4 mr-2" />}
              {reportLoading ? "Generating…" : "Generate Hiring Report"}
            </Button>
            {events.length > 0 && (
              <Button size="sm" variant="outline" onClick={evaluateRisk} disabled={riskLoading}>
                {riskLoading ? <Loader2 className="w-4 h-4 mr-2 animate-spin" /> : null}
                {riskLoading ? "Evaluating…" : "Evaluate Proctoring Risk"}
              </Button>
            )}
          </div>
          {(summaryError || reportError) && (
            <p className="text-red-600 text-sm">{summaryError || reportError}</p>
          )}

          {/* Summary result */}
          {summaryResult && (
            <div className="rounded-lg bg-white border border-blue-200 overflow-hidden">
              <button
                className="w-full flex items-center justify-between px-4 py-2.5 text-sm font-semibold text-blue-800 hover:bg-blue-50"
                onClick={() => setShowSummary(!showSummary)}
              >
                <span>Candidate Summary · {summaryResult.recommendation}</span>
                {showSummary ? <ChevronUp className="w-4 h-4" /> : <ChevronDown className="w-4 h-4" />}
              </button>
              {showSummary && (
                <div className="px-4 pb-4 space-y-3 text-sm">
                  <p className="leading-relaxed">{summaryResult.summary}</p>
                  {summaryResult.strengths && summaryResult.strengths.length > 0 && (
                    <div>
                      <p className="font-semibold text-green-700 text-xs uppercase mb-1">Strengths</p>
                      <ul className="list-disc list-inside space-y-0.5 text-gray-700">
                        {summaryResult.strengths.map((s, i) => <li key={i}>{s}</li>)}
                      </ul>
                    </div>
                  )}
                  {summaryResult.areas_for_improvement && summaryResult.areas_for_improvement.length > 0 && (
                    <div>
                      <p className="font-semibold text-amber-700 text-xs uppercase mb-1">Areas for Improvement</p>
                      <ul className="list-disc list-inside space-y-0.5 text-gray-700">
                        {summaryResult.areas_for_improvement.map((s, i) => <li key={i}>{s}</li>)}
                      </ul>
                    </div>
                  )}
                  <p className="text-xs text-muted-foreground">Provider: {summaryResult.provider}</p>
                </div>
              )}
            </div>
          )}

          {/* Report result */}
          {reportResult && (
            <div className="rounded-lg bg-white border border-blue-200 overflow-hidden">
              <button
                className="w-full flex items-center justify-between px-4 py-2.5 text-sm font-semibold text-blue-800 hover:bg-blue-50"
                onClick={() => setShowReport(!showReport)}
              >
                <span className="flex items-center gap-2">
                  Hiring Report
                  {reportResult.hiring_signal && (
                    <span className={`inline-flex px-2 py-0.5 rounded-full text-xs font-bold border ${hiringColor(reportResult.hiring_signal)}`}>
                      {reportResult.hiring_signal}
                    </span>
                  )}
                </span>
                {showReport ? <ChevronUp className="w-4 h-4" /> : <ChevronDown className="w-4 h-4" />}
              </button>
              {showReport && (
                <div className="px-4 pb-4 space-y-3 text-sm">
                  <p className="leading-relaxed whitespace-pre-line">{reportResult.report}</p>
                  {reportResult.next_steps && (
                    <div className="rounded bg-slate-50 px-3 py-2 text-xs">
                      <span className="font-semibold">Next steps: </span>{reportResult.next_steps}
                    </div>
                  )}
                  <p className="text-xs text-muted-foreground">Provider: {reportResult.provider}</p>
                </div>
              )}
            </div>
          )}

          {/* Risk result */}
          {riskResult && (
            <div className="rounded-lg bg-white border border-blue-200 overflow-hidden">
              <button
                className="w-full flex items-center justify-between px-4 py-2.5 text-sm font-semibold text-blue-800 hover:bg-blue-50"
                onClick={() => setShowRisk(!showRisk)}
              >
                <span>Proctoring Risk · {String(riskResult.risk_level)} ({String(riskResult.risk_score)})</span>
                {showRisk ? <ChevronUp className="w-4 h-4" /> : <ChevronDown className="w-4 h-4" />}
              </button>
              {showRisk && (
                <div className="px-4 pb-4 text-sm">
                  <p>{String(riskResult.recommendation ?? "")}</p>
                  {Array.isArray(riskResult.suspicious_events) && riskResult.suspicious_events.length > 0 && (
                    <ul className="list-disc list-inside mt-2 space-y-0.5 text-gray-700">
                      {(riskResult.suspicious_events as string[]).map((e, i) => <li key={i}>{e}</li>)}
                    </ul>
                  )}
                </div>
              )}
            </div>
          )}
        </CardContent>
      </Card>

      {/* Proctoring timeline */}
      <Card className="border-0 shadow-sm">
        <CardHeader>
          <CardTitle>Proctoring Timeline</CardTitle>
          <CardDescription>Events recorded from the candidate workspace</CardDescription>
        </CardHeader>
        <CardContent>
          {events.length === 0 ? (
            <p className="text-sm text-muted-foreground">No proctoring events for this session.</p>
          ) : (
            <ul className="space-y-2">
              {events.map((e, idx) => (
                <li
                  key={e.id ?? idx}
                  className={`rounded-lg border px-4 py-3 text-sm flex flex-wrap gap-x-4 gap-y-1 justify-between ${
                    (e.riskScore ?? 0) >= 7 ? "bg-red-50 border-red-200" :
                    (e.riskScore ?? 0) >= 4 ? "bg-yellow-50 border-yellow-200" : "bg-white border-gray-100"
                  }`}
                >
                  <span className="font-medium">[{e.riskScore ?? 0}] {e.eventType ?? "event"}</span>
                  <span className="text-muted-foreground text-xs">{fmt(e.createdAt)}</span>
                  <p className="w-full text-muted-foreground text-xs">{e.details ?? ""}</p>
                </li>
              ))}
            </ul>
          )}
        </CardContent>
      </Card>
    </div>
  );
}
