"use client";

import { useEffect, useMemo, useState } from "react";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/components/ui/table";
import { Download, Search, TrendingUp, Users, CheckCircle, Activity, Loader2, RefreshCw, ChevronDown, ChevronRight } from "lucide-react";
import { apiUrl } from "../../lib/api";

type CandidateSummary = {
  email: string;
  sessionCount: number;
  completedCount: number;
  bestScore: number | null;
  latestActivity: string | null;
  sessions: SessionRow[];
};

type SessionRow = {
  sessionId: string;
  candidateEmail: string;
  questionId: string | number;
  runAttempts: number;
  submitAttempts: number;
  submitted: boolean;
  startedAt: string;
  completedAt: string;
  durationSeconds: number;
};

type ResultRow = {
  sessionId: string;
  language: string;
  passed: number;
  total: number;
  score: number;
  submitted: boolean;
};

function ScoreBadge({ score }: { score: number }) {
  const cls =
    score >= 80
      ? "bg-green-100 text-green-800 border-green-200"
      : score >= 50
        ? "bg-yellow-100 text-yellow-800 border-yellow-200"
        : "bg-red-100 text-red-800 border-red-200";
  return (
    <span className={`inline-flex items-center px-2 py-0.5 rounded-full text-xs font-semibold border ${cls}`}>
      {score}%
    </span>
  );
}

export default function AdminResultsPage() {
  const [sessions, setSessions] = useState<SessionRow[]>([]);
  const [results, setResults] = useState<ResultRow[]>([]);
  const [loadingSessions, setLoadingSessions] = useState(true);
  const [loadingResults, setLoadingResults] = useState(true);
  const [search, setSearch] = useState("");
  const [submittedFilter, setSubmittedFilter] = useState<"all" | "submitted" | "pending">("all");
  const [sortBy, setSortBy] = useState<"score" | "completedAt" | "runAttempts">("score");
  const [lastRefresh, setLastRefresh] = useState<Date | null>(null);
  const [refreshing, setRefreshing] = useState(false);
  const [expandedCandidate, setExpandedCandidate] = useState<string | null>(null);
  const [activeView, setActiveView] = useState<"candidates" | "sessions">("candidates");

  const fetchAll = async (silent = false) => {
    if (!silent) { setLoadingSessions(true); setLoadingResults(true); }
    setRefreshing(true);
    await Promise.all([
      fetch(apiUrl("/api/candidate/admin/sessions"))
        .then((r) => r.json()).then((data) => setSessions(Array.isArray(data) ? data : [])).catch(() => {}),
      fetch(apiUrl("/api/scoring/results"))
        .then((r) => r.json()).then((data) => setResults(Array.isArray(data) ? data : [])).catch(() => {}),
    ]);
    setLoadingSessions(false);
    setLoadingResults(false);
    setRefreshing(false);
    setLastRefresh(new Date());
  };

  useEffect(() => {
    void fetchAll();
    const interval = setInterval(() => void fetchAll(true), 15000);
    return () => clearInterval(interval);
  }, []);

  const resultBySession = useMemo(
    () => new Map(results.map((r) => [r.sessionId, r])),
    [results]
  );

  const activeRightNow = useMemo(
    () => sessions.filter((s) => s.startedAt && !s.submitted).length,
    [sessions]
  );
  const completedCount = useMemo(() => sessions.filter((s) => s.submitted).length, [sessions]);
  const averageScore = useMemo(() => {
    if (results.length === 0) return 0;
    return Math.round(results.reduce((acc, r) => acc + (r.score ?? 0), 0) / results.length);
  }, [results]);

  const candidateSummaries = useMemo((): CandidateSummary[] => {
    const groups = new Map<string, SessionRow[]>();
    sessions.forEach((s) => {
      const key = s.candidateEmail || "unknown";
      if (!groups.has(key)) groups.set(key, []);
      groups.get(key)!.push(s);
    });
    return Array.from(groups.entries())
      .map(([email, sRows]) => {
        const scores = sRows.map((s) => resultBySession.get(s.sessionId)?.score).filter((x): x is number => x != null);
        const bestScore = scores.length > 0 ? Math.max(...scores) : null;
        const completedCount = sRows.filter((s) => s.submitted).length;
        const latestActivity = sRows
          .map((s) => s.completedAt || s.startedAt)
          .filter(Boolean)
          .sort()
          .pop() ?? null;
        return { email, sessionCount: sRows.length, completedCount, bestScore, latestActivity, sessions: sRows };
      })
      .sort((a, b) => (b.bestScore ?? -1) - (a.bestScore ?? -1));
  }, [sessions, resultBySession]);

  const filteredSessions = useMemo(() => {
    const bySearch = sessions.filter((s) =>
      `${s.candidateEmail} ${s.sessionId}`.toLowerCase().includes(search.toLowerCase())
    );
    const bySubmitted = bySearch.filter((s) => {
      if (submittedFilter === "all") return true;
      return submittedFilter === "submitted" ? s.submitted : !s.submitted;
    });
    return [...bySubmitted].sort((a, b) => {
      if (sortBy === "runAttempts") return b.runAttempts - a.runAttempts;
      if (sortBy === "completedAt") return (b.completedAt || "").localeCompare(a.completedAt || "");
      const as = resultBySession.get(a.sessionId)?.score ?? 0;
      const bs = resultBySession.get(b.sessionId)?.score ?? 0;
      return bs - as;
    });
  }, [sessions, search, submittedFilter, sortBy, resultBySession]);

  const downloadCsv = () => {
    const headers = ["candidateEmail","sessionId","submitted","runAttempts","submitAttempts","startedAt","completedAt","durationSeconds","score","passed","total","language"];
    const lines = filteredSessions.map((s) => {
      const r = resultBySession.get(s.sessionId);
      return [s.candidateEmail||"",s.sessionId,String(s.submitted),String(s.runAttempts),String(s.submitAttempts),s.startedAt||"",s.completedAt||"",String(s.durationSeconds),String(r?.score??0),String(r?.passed??0),String(r?.total??0),String(r?.language??"")].map((v) => `"${v.replaceAll('"','""')}"`).join(",");
    });
    const blob = new Blob([[headers.join(","), ...lines].join("\n")], { type: "text/csv;charset=utf-8;" });
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url; a.download = "admin-results.csv"; a.click();
    URL.revokeObjectURL(url);
  };

  const loading = loadingSessions || loadingResults;

  return (
    <div className="p-6 space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold">Results</h1>
          <p className="text-sm text-muted-foreground">All candidate sessions and scores</p>
        </div>
        <div className="flex items-center gap-2">
          {lastRefresh && (
            <span className="text-xs text-muted-foreground hidden sm:block">
              Updated {lastRefresh.toLocaleTimeString()}
            </span>
          )}
          <Button variant="outline" size="sm" onClick={() => void fetchAll()} disabled={refreshing}>
            <RefreshCw className={`w-4 h-4 mr-1 ${refreshing ? "animate-spin" : ""}`} />
            Refresh
          </Button>
          <Button variant="outline" onClick={downloadCsv}>
            <Download className="w-4 h-4 mr-2" />
            Export CSV
          </Button>
        </div>
      </div>

      {/* Stats */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        {[
          { label: "Total Sessions", value: sessions.length, icon: Users, color: "text-blue-600", bg: "bg-blue-50" },
          { label: "Active Now", value: activeRightNow, icon: Activity, color: "text-amber-600", bg: "bg-amber-50" },
          { label: "Completed", value: completedCount, icon: CheckCircle, color: "text-green-600", bg: "bg-green-50" },
          { label: "Average Score", value: `${averageScore}%`, icon: TrendingUp, color: "text-purple-600", bg: "bg-purple-50" },
        ].map((s) => (
          <Card key={s.label} className="border-0 shadow-sm">
            <CardContent className="p-4">
              <div className={`inline-flex p-2 rounded-lg ${s.bg} mb-2`}>
                <s.icon className={`w-4 h-4 ${s.color}`} />
              </div>
              <div className="text-2xl font-bold">{s.value}</div>
              <div className="text-xs text-muted-foreground">{s.label}</div>
            </CardContent>
          </Card>
        ))}
      </div>

      {/* View toggle */}
      <div className="flex gap-1 rounded-lg bg-gray-100 p-1 w-fit">
        {(["candidates", "sessions"] as const).map((v) => (
          <button
            key={v}
            onClick={() => setActiveView(v)}
            className={`px-4 py-1.5 rounded-md text-sm font-medium transition capitalize ${activeView === v ? "bg-white shadow text-gray-900" : "text-gray-500 hover:text-gray-700"}`}
          >
            {v === "candidates" ? `Candidates (${candidateSummaries.length})` : `All Sessions (${sessions.length})`}
          </button>
        ))}
      </div>

      {/* Candidates view */}
      {activeView === "candidates" && (
        <Card className="border-0 shadow-sm">
          <CardHeader className="pb-0">
            <CardTitle className="text-base">{candidateSummaries.length} unique candidate{candidateSummaries.length !== 1 ? "s" : ""}</CardTitle>
          </CardHeader>
          <CardContent className="p-0 overflow-x-auto">
            {loading ? (
              <div className="flex items-center gap-2 p-6 text-muted-foreground"><Loader2 className="w-4 h-4 animate-spin" /> Loading…</div>
            ) : candidateSummaries.length === 0 ? (
              <p className="p-6 text-sm text-muted-foreground">No candidates yet.</p>
            ) : (
              <Table>
                <TableHeader>
                  <TableRow className="bg-gray-50/50">
                    <TableHead>Candidate</TableHead>
                    <TableHead className="text-center">Tests</TableHead>
                    <TableHead className="text-center">Completed</TableHead>
                    <TableHead className="text-center">Best Score</TableHead>
                    <TableHead>Last Active</TableHead>
                    <TableHead />
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {candidateSummaries.map((c) => (
                    <>
                      <TableRow
                        key={c.email}
                        className="hover:bg-gray-50/50 cursor-pointer"
                        onClick={() => setExpandedCandidate(expandedCandidate === c.email ? null : c.email)}
                      >
                        <TableCell className="font-medium">{c.email}</TableCell>
                        <TableCell className="text-center">{c.sessionCount}</TableCell>
                        <TableCell className="text-center">{c.completedCount}</TableCell>
                        <TableCell className="text-center">
                          {c.bestScore != null ? <ScoreBadge score={c.bestScore} /> : <span className="text-muted-foreground text-xs">—</span>}
                        </TableCell>
                        <TableCell className="text-xs text-muted-foreground">
                          {c.latestActivity ? new Date(c.latestActivity).toLocaleString() : "—"}
                        </TableCell>
                        <TableCell>
                          {expandedCandidate === c.email
                            ? <ChevronDown className="w-4 h-4 text-muted-foreground" />
                            : <ChevronRight className="w-4 h-4 text-muted-foreground" />}
                        </TableCell>
                      </TableRow>
                      {expandedCandidate === c.email && c.sessions.map((s) => {
                        const r = resultBySession.get(s.sessionId);
                        return (
                          <TableRow key={s.sessionId} className="bg-blue-50/40 text-sm">
                            <TableCell className="pl-8 text-muted-foreground text-xs">
                              <code>{s.sessionId.slice(0, 14)}…</code>
                              <span className="ml-2">Q#{s.questionId}</span>
                            </TableCell>
                            <TableCell className="text-center">
                              <Badge variant={s.submitted ? "default" : "secondary"} className="text-xs">
                                {s.submitted ? "Submitted" : s.startedAt ? "In Progress" : "Invited"}
                              </Badge>
                            </TableCell>
                            <TableCell className="text-center text-xs">
                              Runs: {s.runAttempts} / Submits: {s.submitAttempts}
                            </TableCell>
                            <TableCell className="text-center">
                              {r ? <ScoreBadge score={r.score} /> : <span className="text-xs text-muted-foreground">—</span>}
                            </TableCell>
                            <TableCell className="text-xs text-muted-foreground">
                              {s.completedAt ? new Date(s.completedAt).toLocaleString() : "—"}
                            </TableCell>
                            <TableCell>
                              <Button variant="ghost" size="sm" asChild>
                                <a href={`/admin/results/${s.sessionId}`}>Detail</a>
                              </Button>
                            </TableCell>
                          </TableRow>
                        );
                      })}
                    </>
                  ))}
                </TableBody>
              </Table>
            )}
          </CardContent>
        </Card>
      )}

      {/* Sessions view (existing table, shown when activeView === "sessions") */}
      {activeView === "sessions" && <>

      {/* Filters */}
      <Card className="border-0 shadow-sm">
        <CardContent className="p-4">
          <div className="flex flex-wrap gap-3 items-center">
            <div className="relative flex-1 min-w-[200px]">
              <Search className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-muted-foreground" />
              <Input
                placeholder="Search by candidate or session ID…"
                className="pl-9"
                value={search}
                onChange={(e) => setSearch(e.target.value)}
              />
            </div>
            <Select value={submittedFilter} onValueChange={(v) => setSubmittedFilter(v as "all" | "submitted" | "pending")}>
              <SelectTrigger className="w-36">
                <SelectValue />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="all">All statuses</SelectItem>
                <SelectItem value="submitted">Submitted</SelectItem>
                <SelectItem value="pending">Pending</SelectItem>
              </SelectContent>
            </Select>
            <Select value={sortBy} onValueChange={(v) => setSortBy(v as "score" | "completedAt" | "runAttempts")}>
              <SelectTrigger className="w-44">
                <SelectValue />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="score">Sort: Score</SelectItem>
                <SelectItem value="completedAt">Sort: Completion</SelectItem>
                <SelectItem value="runAttempts">Sort: Run attempts</SelectItem>
              </SelectContent>
            </Select>
          </div>
        </CardContent>
      </Card>

      {/* Table */}
      <Card className="border-0 shadow-sm">
        <CardHeader className="pb-0">
          <CardTitle className="text-base">
            {filteredSessions.length} session{filteredSessions.length !== 1 ? "s" : ""}
          </CardTitle>
        </CardHeader>
        <CardContent className="p-0 overflow-x-auto">
          {loading ? (
            <div className="flex items-center gap-2 p-6 text-muted-foreground">
              <Loader2 className="w-4 h-4 animate-spin" /> Loading…
            </div>
          ) : filteredSessions.length === 0 ? (
            <p className="p-6 text-muted-foreground text-sm">No sessions found.</p>
          ) : (
            <Table>
              <TableHeader>
                <TableRow className="bg-gray-50/50">
                  <TableHead>Candidate</TableHead>
                  <TableHead>Session ID</TableHead>
                  <TableHead>Status</TableHead>
                  <TableHead className="text-center">Runs</TableHead>
                  <TableHead className="text-center">Submits</TableHead>
                  <TableHead>Completed</TableHead>
                  <TableHead className="text-center">Score</TableHead>
                  <TableHead>Lang</TableHead>
                  <TableHead />
                </TableRow>
              </TableHeader>
              <TableBody>
                {filteredSessions.map((s) => {
                  const r = resultBySession.get(s.sessionId);
                  return (
                    <TableRow key={s.sessionId} className="hover:bg-gray-50/50">
                      <TableCell className="font-medium max-w-[160px] truncate">{s.candidateEmail || "unknown"}</TableCell>
                      <TableCell>
                        <code className="text-xs text-muted-foreground">{s.sessionId.slice(0, 12)}…</code>
                      </TableCell>
                      <TableCell>
                        <Badge variant={s.submitted ? "default" : "secondary"} className="text-xs">
                          {s.submitted ? "Submitted" : s.startedAt ? "In Progress" : "Invited"}
                        </Badge>
                      </TableCell>
                      <TableCell className="text-center">{s.runAttempts}</TableCell>
                      <TableCell className="text-center">{s.submitAttempts}</TableCell>
                      <TableCell className="text-xs text-muted-foreground whitespace-nowrap">
                        {s.completedAt ? new Date(s.completedAt).toLocaleString() : "—"}
                      </TableCell>
                      <TableCell className="text-center">
                        {r ? <ScoreBadge score={r.score} /> : <span className="text-muted-foreground text-xs">—</span>}
                      </TableCell>
                      <TableCell>
                        <code className="text-xs">{r?.language ?? "—"}</code>
                      </TableCell>
                      <TableCell>
                        <Button variant="ghost" size="sm" asChild>
                          <a href={`/admin/results/${s.sessionId}`}>Detail</a>
                        </Button>
                      </TableCell>
                    </TableRow>
                  );
                })}
              </TableBody>
            </Table>
          )}
        </CardContent>
      </Card>

      </> /* end sessions view */}
    </div>
  );
}
