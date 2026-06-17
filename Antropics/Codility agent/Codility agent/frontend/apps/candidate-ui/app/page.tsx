"use client";

import { Suspense, useEffect, useState } from "react";
import { useRouter, useSearchParams } from "next/navigation";
import { CheckCircle2, Clock, Loader2, Play } from "lucide-react";
import { apiUrl } from "@/lib/api";
import { getToken, getEmail } from "@/lib/auth";

type SessionContext = {
  sessionId?: string;
  questionId?: string | number;
  submitted?: boolean;
  startedAt?: string;
  completedAt?: string;
  durationSeconds?: number;
  candidateEmail?: string;
};

type StoredSession = {
  sessionId: string;
  ctx: SessionContext | null;
  loading: boolean;
};

function CandidateHome() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const [sessions, setSessions] = useState<StoredSession[]>([]);
  const [hydrated, setHydrated] = useState(false);

  // Auto-redirect if token in URL
  useEffect(() => {
    const token = searchParams.get("token");
    if (token) {
      router.replace(`/test/${token}`);
    }
  }, [searchParams, router]);

  // Load sessions from localStorage + fetch their context
  useEffect(() => {
    setHydrated(true);
    const stored: string[] = (() => {
      try { return JSON.parse(localStorage.getItem("codeval_my_sessions") ?? "[]") as string[]; }
      catch { return []; }
    })();

    if (stored.length === 0) return;

    // Initialize with loading state
    setSessions(stored.map((id) => ({ sessionId: id, ctx: null, loading: true })));

    // Fetch context for each session
    Promise.all(
      stored.map((id) =>
        fetch(apiUrl(`/api/candidate/sessions/${id}/context`))
          .then((r) => (r.ok ? r.json() : null))
          .catch(() => null)
          .then((ctx) => ({ sessionId: id, ctx: ctx as SessionContext | null, loading: false }))
      )
    ).then(setSessions);
  }, []);

  const token = searchParams.get("token");
  if (token) {
    return (
      <div className="min-h-screen bg-slate-950 flex items-center justify-center">
        <div className="flex items-center gap-3 text-slate-300">
          <Loader2 className="h-5 w-5 animate-spin text-cyan-400" />
          <span>Loading your assessment…</span>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-slate-950 px-4 py-10">
      <div className="mx-auto max-w-2xl">
        {/* Header */}
        <div className="text-center mb-10">
          <div className="w-14 h-14 rounded-2xl bg-gradient-to-br from-cyan-500 to-blue-600 flex items-center justify-center font-bold text-xl text-white mx-auto mb-4">
            CV
          </div>
          <h1 className="text-2xl font-bold text-white">CodEval</h1>
          {hydrated && getEmail() && (
            <p className="text-slate-400 text-sm mt-1">{getEmail()}</p>
          )}
        </div>

        {/* Sessions */}
        {hydrated && sessions.length > 0 ? (
          <div className="space-y-3">
            <h2 className="text-sm font-semibold text-slate-400 uppercase tracking-wide mb-4">Your Assessments</h2>
            {sessions.map(({ sessionId, ctx, loading }) => {
              const status = ctx?.submitted ? "submitted" : ctx?.startedAt ? "in_progress" : "invited";
              return (
                <div
                  key={sessionId}
                  className="rounded-xl border border-[#30363d] bg-[#161b22] p-4 flex items-center justify-between gap-4"
                >
                  <div className="flex-1 min-w-0">
                    <div className="flex items-center gap-2 mb-1">
                      {loading ? (
                        <Loader2 className="w-3.5 h-3.5 animate-spin text-slate-400" />
                      ) : status === "submitted" ? (
                        <CheckCircle2 className="w-3.5 h-3.5 text-emerald-400 shrink-0" />
                      ) : status === "in_progress" ? (
                        <Clock className="w-3.5 h-3.5 text-amber-400 shrink-0" />
                      ) : (
                        <Play className="w-3.5 h-3.5 text-cyan-400 shrink-0" />
                      )}
                      <span className="text-sm font-medium text-white">
                        {loading ? "Loading…" : ctx?.questionId ? `Question #${ctx.questionId}` : "Assessment"}
                      </span>
                      <span className={`text-xs px-2 py-0.5 rounded-full ${
                        status === "submitted" ? "bg-emerald-950/50 text-emerald-400 border border-emerald-500/20"
                        : status === "in_progress" ? "bg-amber-950/50 text-amber-400 border border-amber-500/20"
                        : "bg-cyan-950/50 text-cyan-400 border border-cyan-500/20"
                      }`}>
                        {status === "submitted" ? "Completed" : status === "in_progress" ? "In Progress" : "Not Started"}
                      </span>
                    </div>
                    <p className="text-xs text-slate-500 font-mono">{sessionId.slice(0, 20)}…</p>
                    {ctx?.durationSeconds && (
                      <p className="text-xs text-slate-500 mt-0.5">
                        Duration: {Math.round(ctx.durationSeconds / 60)} min
                      </p>
                    )}
                  </div>
                  <div className="flex gap-2 shrink-0">
                    {status === "submitted" ? (
                      <a
                        href={`/results/${sessionId}`}
                        className="text-sm px-3 py-1.5 rounded-lg border border-[#30363d] text-slate-300 hover:bg-[#21262d] transition"
                      >
                        View Results
                      </a>
                    ) : (
                      <a
                        href={`/test/${sessionId}`}
                        className="text-sm px-3 py-1.5 rounded-lg bg-gradient-to-r from-cyan-500 to-blue-600 text-white font-semibold hover:from-cyan-400 hover:to-blue-500 transition"
                      >
                        {status === "in_progress" ? "Continue" : "Start"}
                      </a>
                    )}
                  </div>
                </div>
              );
            })}
          </div>
        ) : hydrated && sessions.length === 0 ? (
          <div className="text-center rounded-xl border border-dashed border-[#30363d] bg-[#161b22] p-10">
            <Clock className="w-8 h-8 text-slate-600 mx-auto mb-3" />
            <p className="text-slate-300 font-medium mb-2">No assessments yet</p>
            <p className="text-slate-500 text-sm">
              When your employer sends an assessment link, open it here and it will appear in this list.
              You can also paste the link directly in your browser.
            </p>
          </div>
        ) : (
          <div className="flex justify-center py-10">
            <Loader2 className="w-5 h-5 animate-spin text-cyan-400" />
          </div>
        )}

        <p className="text-center text-xs text-slate-600 mt-8">
          Received an invitation link? Open it in your browser and it will appear above automatically.
        </p>
      </div>
    </div>
  );
}

export default function CandidateHomePage() {
  return (
    <Suspense fallback={
      <div className="min-h-screen bg-slate-950 flex items-center justify-center">
        <Loader2 className="h-5 w-5 animate-spin text-cyan-400" />
      </div>
    }>
      <CandidateHome />
    </Suspense>
  );
}
