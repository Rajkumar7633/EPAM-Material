"use client";

import { useEffect, useState, useCallback } from "react";
import Link from "next/link";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import {
  FileText,
  Users,
  TestTube,
  CheckCircle,
  AlertTriangle,
  TrendingUp,
  Plus,
  Brain,
  ArrowRight,
  Clock,
  StopCircle,
  Activity,
  RefreshCw,
} from "lucide-react";
import { apiUrl } from "../lib/api";

type Session = {
  sessionId: string;
  candidateEmail: string;
  questionId: string;
  runAttempts: number;
  submitAttempts: number;
  submitted: boolean;
  startedAt: string;
  completedAt: string;
  durationSeconds: number;
};

function formatCountdown(secondsLeft: number) {
  if (secondsLeft <= 0) return "Expired";
  const m = Math.floor(secondsLeft / 60);
  const s = secondsLeft % 60;
  return `${m}m ${s.toString().padStart(2, "0")}s`;
}

function ActiveSessionCard({ session, onForceEnd }: { session: Session; onForceEnd: (id: string) => void }) {
  const [ending, setEnding] = useState(false);
  const [secondsLeft, setSecondsLeft] = useState(() => {
    if (!session.startedAt) return session.durationSeconds;
    const elapsed = Math.floor((Date.now() - new Date(session.startedAt).getTime()) / 1000);
    return Math.max(0, session.durationSeconds - elapsed);
  });

  useEffect(() => {
    const id = setInterval(() => setSecondsLeft((s) => Math.max(0, s - 1)), 1000);
    return () => clearInterval(id);
  }, []);

  const handleForceEnd = async () => {
    setEnding(true);
    try {
      await fetch(apiUrl(`/api/candidate/admin/sessions/${session.sessionId}/force-end`), { method: "POST" });
      onForceEnd(session.sessionId);
    } catch { /* ignore */ } finally {
      setEnding(false);
    }
  };

  const urgent = secondsLeft < 300;

  return (
    <div className="border border-gray-200 rounded-lg p-4 bg-white space-y-3">
      <div className="flex items-start justify-between gap-2">
        <div className="min-w-0">
          <p className="font-medium text-sm truncate">{session.candidateEmail}</p>
          <p className="text-xs text-muted-foreground font-mono truncate">Q: {session.questionId}</p>
        </div>
        <Badge className="bg-green-100 text-green-800 text-xs shrink-0 flex items-center gap-1">
          <span className="w-1.5 h-1.5 rounded-full bg-green-500 animate-pulse inline-block" />
          Active
        </Badge>
      </div>
      <div className="grid grid-cols-3 gap-2 text-xs">
        <div className="text-center bg-gray-50 rounded px-2 py-1.5">
          <p className={`font-bold text-sm ${urgent ? "text-red-600" : "text-gray-900"}`}>{formatCountdown(secondsLeft)}</p>
          <p className="text-muted-foreground">Remaining</p>
        </div>
        <div className="text-center bg-gray-50 rounded px-2 py-1.5">
          <p className="font-bold text-sm text-gray-900">{session.runAttempts}</p>
          <p className="text-muted-foreground">Runs</p>
        </div>
        <div className="text-center bg-gray-50 rounded px-2 py-1.5">
          <p className="font-bold text-sm text-gray-900">{session.submitAttempts}</p>
          <p className="text-muted-foreground">Submits</p>
        </div>
      </div>
      <Button
        variant="destructive"
        size="sm"
        className="w-full"
        onClick={handleForceEnd}
        disabled={ending}
      >
        <StopCircle className="w-3.5 h-3.5 mr-1.5" />
        {ending ? "Ending…" : "Force End Test"}
      </Button>
    </div>
  );
}

export default function AdminDashboard() {
  const [sessions, setSessions] = useState<Session[]>([]);
  const [resultCount, setResultCount] = useState<number | null>(null);
  const [testCount, setTestCount] = useState<number | null>(null);
  const [agentOk, setAgentOk] = useState<boolean | null>(null);
  const [lastRefresh, setLastRefresh] = useState(Date.now());

  const loadSessions = useCallback(() => {
    fetch(apiUrl("/api/candidate/admin/sessions"))
      .then((r) => r.json())
      .then((d) => {
        if (Array.isArray(d)) setSessions(d as Session[]);
      })
      .catch(() => {});
  }, []);

  useEffect(() => {
    loadSessions();
    fetch(apiUrl("/api/scoring/results"))
      .then((r) => r.json())
      .then((d) => setResultCount(Array.isArray(d) ? d.length : 0))
      .catch(() => setResultCount(0));
    fetch(apiUrl("/api/test-management/tests"))
      .then((r) => r.json())
      .then((d) => setTestCount(Array.isArray(d) ? d.length : 0))
      .catch(() => setTestCount(0));
    fetch("/api/agent/health")
      .then((r) => { setAgentOk(r.ok); })
      .catch(() => setAgentOk(false));
  }, [loadSessions, lastRefresh]);

  // Poll active sessions every 10s
  useEffect(() => {
    const id = setInterval(loadSessions, 10000);
    return () => clearInterval(id);
  }, [loadSessions]);

  const activeSessions = sessions.filter((s) => s.startedAt && !s.submitted);
  const conductedCount = sessions.filter((s) => s.startedAt).length;
  const sessionCount = sessions.length;

  const stats = [
    {
      title: "Total Tests",
      value: testCount !== null ? String(testCount) : "—",
      icon: FileText,
      color: "text-blue-600",
      bg: "bg-blue-50",
    },
    {
      title: "Candidate Sessions",
      value: String(sessionCount),
      icon: Users,
      color: "text-green-600",
      bg: "bg-green-50",
    },
    {
      title: "Tests Conducted",
      value: String(conductedCount),
      icon: TestTube,
      color: "text-orange-600",
      bg: "bg-orange-50",
    },
    {
      title: "Scored Results",
      value: resultCount !== null ? String(resultCount) : "—",
      icon: TrendingUp,
      color: "text-purple-600",
      bg: "bg-purple-50",
    },
    {
      title: "Active Now",
      value: String(activeSessions.length),
      icon: Activity,
      color: activeSessions.length > 0 ? "text-emerald-600" : "text-gray-400",
      bg: activeSessions.length > 0 ? "bg-emerald-50" : "bg-gray-50",
    },
    {
      title: "AI Agents",
      value: agentOk === null ? "—" : agentOk ? "Online" : "Offline",
      icon: agentOk ? CheckCircle : AlertTriangle,
      color: agentOk ? "text-green-600" : "text-red-500",
      bg: agentOk ? "bg-green-50" : "bg-red-50",
    },
  ];

  return (
    <div className="p-6 space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Dashboard</h1>
          <p className="text-sm text-muted-foreground mt-0.5">
            Platform overview — data is live from your backend services
          </p>
        </div>
        <div className="flex items-center gap-2">
          <Button variant="outline" size="sm" onClick={() => setLastRefresh(Date.now())}>
            <RefreshCw className="w-3.5 h-3.5 mr-1.5" />
            Refresh
          </Button>
          <Button asChild>
            <Link href="/admin/assessments">
              <Plus className="w-4 h-4 mr-2" />
              New Assessment
            </Link>
          </Button>
        </div>
      </div>

      {/* Stats */}
      <div className="grid grid-cols-2 lg:grid-cols-6 gap-4">
        {stats.map((stat) => {
          const Icon = stat.icon;
          return (
            <Card key={stat.title} className="border-0 shadow-sm">
              <CardContent className="p-4">
                <div className={`inline-flex p-2 rounded-lg ${stat.bg} mb-3`}>
                  <Icon className={`w-5 h-5 ${stat.color}`} />
                </div>
                <div className="text-2xl font-bold text-gray-900">{stat.value}</div>
                <div className="text-xs text-muted-foreground mt-0.5">{stat.title}</div>
              </CardContent>
            </Card>
          );
        })}
      </div>

      {/* Active Tests Monitor */}
      <Card className="border-0 shadow-sm">
        <CardHeader className="pb-3">
          <div className="flex items-center justify-between">
            <div>
              <CardTitle className="text-base flex items-center gap-2">
                <Activity className="w-4 h-4 text-emerald-600" />
                Active Tests
                {activeSessions.length > 0 && (
                  <Badge className="bg-emerald-100 text-emerald-800 text-xs ml-1">
                    {activeSessions.length} live
                  </Badge>
                )}
              </CardTitle>
              <CardDescription className="text-xs mt-0.5">
                Currently in-progress tests. Use Force End to submit on behalf of a candidate.
              </CardDescription>
            </div>
            <Link href="/admin/proctoring">
              <Button variant="outline" size="sm">
                <Activity className="w-3.5 h-3.5 mr-1.5" />
                Proctoring
              </Button>
            </Link>
          </div>
        </CardHeader>
        <CardContent>
          {activeSessions.length === 0 ? (
            <div className="flex items-center gap-3 py-6 text-center justify-center text-muted-foreground text-sm">
              <Clock className="w-5 h-5" />
              No active tests right now. Sessions appear here when candidates open their test link.
            </div>
          ) : (
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-3">
              {activeSessions.map((s) => (
                <ActiveSessionCard
                  key={s.sessionId}
                  session={s}
                  onForceEnd={(id) => setSessions((prev) => prev.map((x) => x.sessionId === id ? { ...x, submitted: true } : x))}
                />
              ))}
            </div>
          )}
        </CardContent>
      </Card>

      {/* Quick Actions */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        <Card className="border-0 shadow-sm hover:shadow-md transition-shadow">
          <CardHeader className="pb-2">
            <div className="flex items-center gap-2">
              <div className="p-2 bg-blue-50 rounded-lg">
                <FileText className="w-5 h-5 text-blue-600" />
              </div>
              <CardTitle className="text-base">Assessments</CardTitle>
            </div>
          </CardHeader>
          <CardContent className="pt-0">
            <CardDescription>Create and manage coding tests</CardDescription>
            <Button variant="outline" size="sm" className="mt-3 w-full" asChild>
              <Link href="/admin/assessments">
                Manage <ArrowRight className="w-3 h-3 ml-1" />
              </Link>
            </Button>
          </CardContent>
        </Card>

        <Card className="border-0 shadow-sm hover:shadow-md transition-shadow">
          <CardHeader className="pb-2">
            <div className="flex items-center gap-2">
              <div className="p-2 bg-purple-50 rounded-lg">
                <Brain className="w-5 h-5 text-purple-600" />
              </div>
              <CardTitle className="text-base">AI Questions</CardTitle>
            </div>
          </CardHeader>
          <CardContent className="pt-0">
            <CardDescription>Generate questions using Gemini AI</CardDescription>
            <Button variant="outline" size="sm" className="mt-3 w-full" asChild>
              <Link href="/admin/questions">
                Generate <ArrowRight className="w-3 h-3 ml-1" />
              </Link>
            </Button>
          </CardContent>
        </Card>

        <Card className="border-0 shadow-sm hover:shadow-md transition-shadow">
          <CardHeader className="pb-2">
            <div className="flex items-center gap-2">
              <div className="p-2 bg-green-50 rounded-lg">
                <Users className="w-5 h-5 text-green-600" />
              </div>
              <CardTitle className="text-base">Candidates</CardTitle>
            </div>
          </CardHeader>
          <CardContent className="pt-0">
            <CardDescription>Invite candidates and track sessions</CardDescription>
            <Button variant="outline" size="sm" className="mt-3 w-full" asChild>
              <Link href="/admin/candidates">
                Invite <ArrowRight className="w-3 h-3 ml-1" />
              </Link>
            </Button>
          </CardContent>
        </Card>
      </div>

      {/* Service health */}
      <Card className="border-0 shadow-sm">
        <CardHeader>
          <CardTitle className="text-base">Service Health</CardTitle>
          <CardDescription>Live check against your running backend</CardDescription>
        </CardHeader>
        <CardContent>
          <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-5 gap-3">
            <ServiceHealthRow />
          </div>
        </CardContent>
      </Card>

      {/* Tips */}
      <Card className="border-0 shadow-sm bg-amber-50 border-amber-200">
        <CardContent className="p-4">
          <div className="flex gap-3 items-start">
            <AlertTriangle className="w-5 h-5 text-amber-600 shrink-0 mt-0.5" />
            <div className="text-sm text-amber-900">
              <p className="font-semibold mb-1">Redis & Kafka not auto-started</p>
              <p>
                Run <code className="bg-amber-100 px-1 rounded text-xs">docker compose up -d redis kafka</code> in the project root to
                start them, or use the infra compose at{" "}
                <code className="bg-amber-100 px-1 rounded text-xs">infra/docker/docker-compose.platform.yml</code>.
              </p>
            </div>
          </div>
        </CardContent>
      </Card>
    </div>
  );
}

const SERVICE_LABELS: { key: string; name: string; port: number }[] = [
  { key: "gateway",   name: "Gateway",   port: 8080 },
  { key: "auth",      name: "Auth",       port: 8081 },
  { key: "testMgmt",  name: "Test Mgmt",  port: 8082 },
  { key: "candidate", name: "Candidate",  port: 8083 },
  { key: "agent",     name: "AI Agent",   port: 8090 },
];

function ServiceHealthRow() {
  const [health, setHealth] = useState<Record<string, boolean>>({});
  const [checking, setChecking] = useState(true);

  useEffect(() => {
    fetch("/api/health")
      .then((r) => r.json())
      .then((data) => setHealth(data as Record<string, boolean>))
      .catch(() => setHealth({}))
      .finally(() => setChecking(false));
  }, []);

  return (
    <>
      {SERVICE_LABELS.map((svc) => {
        const up = health[svc.key];
        const status = checking ? "checking" : up ? "up" : "down";
        return (
          <div
            key={svc.key}
            className={`flex items-center gap-2 px-3 py-2 rounded-lg text-sm border ${
              status === "up"
                ? "bg-green-50 border-green-200 text-green-800"
                : status === "down"
                  ? "bg-red-50 border-red-200 text-red-700"
                  : "bg-gray-50 border-gray-200 text-gray-500"
            }`}
          >
            <span className={`w-2 h-2 rounded-full shrink-0 ${
              status === "up" ? "bg-green-500" : status === "down" ? "bg-red-500" : "bg-gray-400 animate-pulse"
            }`} />
            <span className="font-medium truncate">{svc.name}</span>
            <Badge variant="outline" className="text-xs ml-auto shrink-0">:{svc.port}</Badge>
          </div>
        );
      })}
    </>
  );
}
