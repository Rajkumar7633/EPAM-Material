"use client";

import { useEffect, useState } from "react";
import { useParams } from "next/navigation";
import {
  Award,
  BarChart2,
  Brain,
  CheckCircle2,
  Clock,
  Code2,
  Loader2,
  TrendingUp,
  XCircle,
} from "lucide-react";
import { apiUrl } from "@/lib/api";

type ResultData = {
  sessionId: string;
  questionId?: string;
  language?: string;
  passed?: number;
  total?: number;
  score: number;
  submitted: boolean;
  updatedAt?: string;
};

type SessionContext = {
  candidateEmail?: string;
  runAttempts: number;
  submitAttempts: number;
  startedAt: string;
  completedAt: string;
  durationSeconds: number;
};

type TimelineEvent = {
  timestamp: string;
  submitted: boolean;
  passed: number;
  total: number;
  language: string;
  status: string;
};

type AiFeedback = {
  summary: string;
  recommendation: string;
};

function ScoreRing({ score }: { score: number }) {
  const r = 54;
  const circ = 2 * Math.PI * r;
  const fill = (score / 100) * circ;
  const color =
    score >= 80 ? "#22c55e" : score >= 50 ? "#f59e0b" : "#ef4444";
  return (
    <svg width="140" height="140" className="rotate-[-90deg]">
      <circle cx="70" cy="70" r={r} stroke="#21262d" strokeWidth="10" fill="none" />
      <circle
        cx="70"
        cy="70"
        r={r}
        stroke={color}
        strokeWidth="10"
        fill="none"
        strokeDasharray={circ}
        strokeDashoffset={circ - fill}
        strokeLinecap="round"
        style={{ transition: "stroke-dashoffset 1s ease" }}
      />
    </svg>
  );
}

function formatSeconds(s: number) {
  const m = Math.floor(s / 60);
  const sec = s % 60;
  return `${m}m ${sec}s`;
}

export default function CandidateResultsPage() {
  const { sessionId } = useParams<{ sessionId: string }>();
  const [result, setResult] = useState<ResultData | null>(null);
  const [session, setSession] = useState<SessionContext | null>(null);
  const [timeline, setTimeline] = useState<TimelineEvent[]>([]);
  const [aiFeedback, setAiFeedback] = useState<AiFeedback | null>(null);
  const [loadingAi, setLoadingAi] = useState(false);
  const [loading, setLoading] = useState(true);
  const [submittedCode, setSubmittedCode] = useState<string | null>(null);
  const [showCode, setShowCode] = useState(false);

  useEffect(() => {
    let cancelled = false;
    let pollCount = 0;
    const MAX_POLLS = 12;

    const fetchOnce = async () => {
      const [res, ses, tl, code] = await Promise.all([
        fetch(apiUrl(`/api/scoring/results/${sessionId}`)).then((r) => (r.ok ? r.json() : null)).catch(() => null),
        fetch(apiUrl(`/api/candidate/sessions/${sessionId}/context`)).then((r) => (r.ok ? r.json() : null)).catch(() => null),
        fetch(apiUrl(`/api/execution/sessions/${sessionId}/timeline`)).then((r) => (r.ok ? r.json() : null)).catch(() => null),
        fetch(apiUrl(`/api/candidate/sessions/${sessionId}/code`)).then((r) => (r.ok ? r.json() : null)).catch(() => null),
      ]);
      if (cancelled) return true;

      setSession(ses as SessionContext | null);
      setTimeline(Array.isArray(tl) ? tl as TimelineEvent[] : []);
      if ((code as { sourceCode?: string } | null)?.sourceCode) setSubmittedCode((code as { sourceCode: string }).sourceCode);

      const scored = (res as ResultData | null)?.score != null;
      if (scored || pollCount >= MAX_POLLS) {
        setResult(res as ResultData | null);
        setLoading(false);
        if (scored && res) {
          setLoadingAi(true);
          fetch("/api/agent/generate-candidate-summary", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
              candidate_id: (ses as SessionContext | null)?.candidateEmail ?? sessionId,
              score: (res as ResultData).score,
              attempts: (ses as SessionContext | null)?.runAttempts ?? 0,
              passed_cases: (res as ResultData).passed ?? 0,
              total_cases: (res as ResultData).total ?? 0,
            }),
          })
            .then((r) => (r.ok ? r.json() : null))
            .then((data) => { if ((data as AiFeedback | null)?.summary) setAiFeedback(data as AiFeedback); })
            .catch(() => null)
            .finally(() => setLoadingAi(false));
        }
        return true;
      }
      return false;
    };

    const run = async () => {
      const done = await fetchOnce();
      if (!done) {
        // Score not available yet — poll every 3s until it appears
        const timer = setInterval(async () => {
          pollCount++;
          const finished = await fetchOnce();
          if (finished) clearInterval(timer);
        }, 3000);
      }
    };

    void run();
    return () => { cancelled = true; };
  }, [sessionId]);

  const completionSeconds =
    session?.startedAt && session?.completedAt
      ? Math.max(
          0,
          Math.floor(
            (new Date(session.completedAt).getTime() - new Date(session.startedAt).getTime()) / 1000
          )
        )
      : 0;

  const scoreLabel =
    !result ? "—"
    : result.score >= 80 ? "Excellent"
    : result.score >= 50 ? "Good"
    : "Needs improvement";

  const scoreLabelColor =
    !result ? "text-slate-400"
    : result.score >= 80 ? "text-emerald-400"
    : result.score >= 50 ? "text-amber-400"
    : "text-red-400";

  if (loading) {
    return (
      <div className="min-h-screen bg-slate-950 flex items-center justify-center">
        <div className="flex items-center gap-3 text-slate-300">
          <Loader2 className="w-5 h-5 animate-spin text-cyan-400" />
          Loading results…
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-slate-950 px-4 py-10">
      <div className="mx-auto max-w-4xl space-y-6">
        {/* Header */}
        <div className="text-center">
          <div className="inline-flex items-center gap-2 rounded-full border border-cyan-500/20 bg-cyan-500/5 px-3 py-1 text-xs text-cyan-300/90 mb-4">
            <Award className="w-3.5 h-3.5" />
            Assessment Complete
          </div>
          <h1 className="text-3xl font-bold text-white">Your Results</h1>
          <p className="mt-1 text-sm text-slate-500 font-mono">{String(sessionId).slice(0, 20)}…</p>
        </div>

        {/* Score card */}
        {result ? (
          <div className="rounded-2xl border border-[#30363d] bg-[#161b22] p-6">
            <div className="flex flex-col sm:flex-row items-center gap-6">
              <div className="relative">
                <ScoreRing score={result.score} />
                <div className="absolute inset-0 flex flex-col items-center justify-center">
                  <span className="text-3xl font-bold text-white">{result.score}%</span>
                  <span className={`text-xs font-semibold ${scoreLabelColor}`}>{scoreLabel}</span>
                </div>
              </div>
              <div className="flex-1 space-y-3 text-center sm:text-left">
                <div className="grid grid-cols-2 sm:grid-cols-3 gap-3">
                  <Stat icon={CheckCircle2} iconClass="text-emerald-400" label="Passed" value={result.passed != null && result.total != null ? `${result.passed}/${result.total}` : "—"} />
                  <Stat icon={Code2} iconClass="text-cyan-400" label="Language" value={result.language || "—"} />
                  <Stat icon={TrendingUp} iconClass="text-purple-400" label="Status" value={result.submitted ? "Submitted" : "Pending"} />
                </div>
                <p className="text-xs text-slate-500">
                  {result.passed != null && result.total != null
                    ? result.passed === result.total
                      ? "All test cases passed!"
                      : `${result.total - result.passed} test case${result.total - result.passed !== 1 ? "s" : ""} failed`
                    : "Test case results pending."}
                </p>
              </div>
            </div>
          </div>
        ) : (
          <div className="rounded-2xl border border-[#30363d] bg-[#161b22] p-8 text-center text-slate-400">
            <Loader2 className="w-6 h-6 animate-spin text-cyan-400 mx-auto mb-3" />
            <p className="font-medium text-white mb-1">Scoring in progress…</p>
            <p className="text-sm">Your code is being evaluated. This page will update automatically.</p>
          </div>
        )}

        <div className="grid sm:grid-cols-2 gap-4">
          {/* Session activity */}
          <div className="rounded-2xl border border-[#30363d] bg-[#161b22] p-5">
            <div className="flex items-center gap-2 mb-4">
              <Clock className="w-4 h-4 text-amber-400" />
              <h2 className="text-sm font-semibold text-white uppercase tracking-wide">Session Activity</h2>
            </div>
            {session ? (
              <ul className="space-y-2 text-sm text-slate-300">
                <li className="flex justify-between">
                  <span className="text-slate-500">Run attempts</span>
                  <span>{session.runAttempts}</span>
                </li>
                <li className="flex justify-between">
                  <span className="text-slate-500">Submit attempts</span>
                  <span>{session.submitAttempts}</span>
                </li>
                <li className="flex justify-between">
                  <span className="text-slate-500">Time used</span>
                  <span>{completionSeconds > 0 ? formatSeconds(completionSeconds) : "—"}</span>
                </li>
                <li className="flex justify-between">
                  <span className="text-slate-500">Allotted time</span>
                  <span>{formatSeconds(session.durationSeconds)}</span>
                </li>
              </ul>
            ) : (
              <p className="text-sm text-slate-500">No session metadata available.</p>
            )}
          </div>

          {/* AI Feedback */}
          <div className="rounded-2xl border border-[#30363d] bg-[#161b22] p-5">
            <div className="flex items-center gap-2 mb-4">
              <Brain className="w-4 h-4 text-purple-400" />
              <h2 className="text-sm font-semibold text-white uppercase tracking-wide">AI Feedback</h2>
            </div>
            {loadingAi ? (
              <div className="flex items-center gap-2 text-slate-400 text-sm">
                <Loader2 className="w-4 h-4 animate-spin text-purple-400" />
                Generating AI feedback…
              </div>
            ) : aiFeedback ? (
              <div className="space-y-3 text-sm">
                <p className="text-slate-300 leading-relaxed">{aiFeedback.summary}</p>
                {aiFeedback.recommendation && (
                  <div className="rounded-lg bg-purple-950/30 border border-purple-500/20 px-3 py-2">
                    <p className="text-xs font-semibold text-purple-300 mb-1">Recommendation</p>
                    <p className="text-slate-300 text-xs leading-relaxed">{aiFeedback.recommendation}</p>
                  </div>
                )}
              </div>
            ) : (
              <p className="text-sm text-slate-500">
                {result ? "AI feedback unavailable." : "Submit your solution to get AI feedback."}
              </p>
            )}
          </div>
        </div>

        {/* Submitted code */}
        {submittedCode && (
          <div className="rounded-2xl border border-[#30363d] bg-[#161b22] overflow-hidden">
            <button
              onClick={() => setShowCode((v) => !v)}
              className="w-full flex items-center justify-between px-5 py-4 text-sm font-semibold text-white hover:bg-[#21262d] transition"
            >
              <div className="flex items-center gap-2">
                <Code2 className="w-4 h-4 text-cyan-400" />
                Submitted Code
              </div>
              <span className="text-xs text-slate-500">{showCode ? "Hide" : "Show"}</span>
            </button>
            {showCode && (
              <pre className="px-5 pb-5 font-mono text-xs text-slate-300 overflow-x-auto max-h-80 bg-[#0d1117] select-text">
                {submittedCode}
              </pre>
            )}
          </div>
        )}

        {/* Execution timeline */}
        {timeline.length > 0 && (
          <div className="rounded-2xl border border-[#30363d] bg-[#161b22] p-5">
            <div className="flex items-center gap-2 mb-4">
              <BarChart2 className="w-4 h-4 text-slate-500" />
              <h2 className="text-sm font-semibold text-white uppercase tracking-wide">Execution Timeline</h2>
            </div>
            <div className="overflow-x-auto">
              <table className="w-full min-w-[560px] text-left text-sm border-collapse">
                <thead>
                  <tr className="border-b border-[#30363d] text-xs uppercase text-slate-500">
                    <th className="py-2 pr-4 font-medium">Time</th>
                    <th className="py-2 pr-4 font-medium">Mode</th>
                    <th className="py-2 pr-4 font-medium">Language</th>
                    <th className="py-2 pr-4 font-medium">Passed</th>
                    <th className="py-2 font-medium">Status</th>
                  </tr>
                </thead>
                <tbody>
                  {timeline.map((e, idx) => (
                    <tr key={idx} className="border-b border-[#30363d]/60 text-slate-300">
                      <td className="py-2 pr-4 font-mono text-xs text-slate-400">
                        {new Date(e.timestamp).toLocaleTimeString()}
                      </td>
                      <td className="py-2 pr-4 text-xs">
                        {e.submitted ? (
                          <span className="text-amber-300">Submit</span>
                        ) : (
                          <span className="text-cyan-400">Run</span>
                        )}
                      </td>
                      <td className="py-2 pr-4 text-xs">{e.language}</td>
                      <td className="py-2 pr-4 text-xs">
                        <span className={e.passed === e.total ? "text-emerald-400" : "text-red-400"}>
                          {e.passed}/{e.total}
                        </span>
                      </td>
                      <td className="py-2 text-xs">{e.status}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}

        <p className="text-center text-xs text-slate-600 pb-4">
          Thank you for completing this assessment. Your submission has been recorded.
        </p>
      </div>
    </div>
  );
}

function Stat({
  icon: Icon,
  iconClass,
  label,
  value,
}: {
  icon: React.ElementType;
  iconClass: string;
  label: string;
  value: string | number;
}) {
  return (
    <div className="rounded-xl bg-[#0d1117] border border-[#30363d] px-3 py-2.5 text-center">
      <Icon className={`w-4 h-4 mx-auto mb-1 ${iconClass}`} />
      <div className="text-sm font-bold text-white">{value}</div>
      <div className="text-xs text-slate-500">{label}</div>
    </div>
  );
}
