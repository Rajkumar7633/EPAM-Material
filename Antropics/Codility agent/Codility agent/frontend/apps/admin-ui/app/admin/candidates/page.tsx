"use client";

import { useEffect, useMemo, useState, type ChangeEvent } from "react";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { Avatar, AvatarFallback } from "@/components/ui/avatar";
import {
  Plus, Search, Mail, Loader2, Send, ExternalLink, Copy,
  Clock, Hash, ChevronDown, ChevronRight, CheckCircle2,
} from "lucide-react";
import { Input } from "@/components/ui/input";
import { apiUrl, CANDIDATE_UI_BASE } from "../../lib/api";

interface Session {
  sessionId: string;
  candidateEmail: string;
  questionId: string;
  submitted: boolean;
  startedAt: string;
  completedAt: string;
  runAttempts: number;
  submitAttempts: number;
  durationSeconds?: number;
}

interface CandidateGroup {
  email: string;
  sessions: Session[];
  lastActive: string | null;
  completedCount: number;
}

function formatWhen(iso: string) {
  if (!iso) return "—";
  try { return new Date(iso).toLocaleString(); } catch { return iso; }
}

export default function CandidatesPage() {
  const [sessions, setSessions] = useState<Session[]>([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState("");
  const [expandedEmail, setExpandedEmail] = useState<string | null>(null);
  const [showInviteForm, setShowInviteForm] = useState(false);
  const [inviteEmail, setInviteEmail] = useState("");
  const [inviteQuestionId, setInviteQuestionId] = useState("1");
  const [inviteDuration, setInviteDuration] = useState(3600);
  const [inviting, setInviting] = useState(false);
  const [inviteResult, setInviteResult] = useState("");
  const [toastText, setToastText] = useState("");

  const fetchSessions = () => {
    setLoading(true);
    fetch(apiUrl("/api/candidate/admin/sessions"))
      .then((r) => r.json())
      .then((data) => setSessions(Array.isArray(data) ? data : []))
      .catch(() => setSessions([]))
      .finally(() => setLoading(false));
  };

  useEffect(() => { fetchSessions(); }, []);

  const toast = (msg: string) => {
    setToastText(msg);
    setTimeout(() => setToastText(""), 2500);
  };

  const copyText = async (label: string, text: string) => {
    try { await navigator.clipboard.writeText(text); toast(`Copied ${label}`); }
    catch { toast(`Copy failed: ${text}`); }
  };

  const handleInvite = async () => {
    if (!inviteEmail) return;
    setInviting(true);
    setInviteResult("");
    try {
      const res = await fetch(apiUrl("/api/candidate/invite"), {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ email: inviteEmail, questionId: inviteQuestionId, durationSeconds: inviteDuration }),
      });
      const data = await res.json();
      const token = (data?.sessionToken ?? data?.sessionId) as string | undefined;
      const testUrl = token ? `${CANDIDATE_UI_BASE}/test/${token}` : "";
      setInviteResult(token ? `Invite sent! Candidate link: ${testUrl}` : "Invite failed — check backend logs.");
      setInviteEmail("");
      fetchSessions();
    } catch (e) {
      setInviteResult("Error: " + String(e));
    } finally {
      setInviting(false);
    }
  };

  const candidateGroups = useMemo((): CandidateGroup[] => {
    const map = new Map<string, Session[]>();
    sessions.forEach((s) => {
      const key = s.candidateEmail || "unknown";
      if (!map.has(key)) map.set(key, []);
      map.get(key)!.push(s);
    });
    return Array.from(map.entries())
      .map(([email, srows]) => ({
        email,
        sessions: srows,
        lastActive: srows.map((s) => s.completedAt || s.startedAt).filter(Boolean).sort().pop() ?? null,
        completedCount: srows.filter((s) => s.submitted).length,
      }))
      .sort((a, b) => (b.lastActive ?? "").localeCompare(a.lastActive ?? ""));
  }, [sessions]);

  const filtered = candidateGroups.filter(
    (g) => g.email.toLowerCase().includes(search.toLowerCase()) ||
      g.sessions.some((s) => s.sessionId.toLowerCase().includes(search.toLowerCase()))
  );

  return (
    <div className="p-6 space-y-6">
      {/* Toast */}
      {toastText && (
        <div className="fixed top-4 right-4 z-50 bg-gray-900 text-white text-sm px-4 py-2 rounded-lg shadow-lg">
          {toastText}
        </div>
      )}

      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-3xl font-bold">Candidates</h1>
          <p className="text-muted-foreground">
            {candidateGroups.length} unique candidate{candidateGroups.length !== 1 ? "s" : ""} · {sessions.length} total session{sessions.length !== 1 ? "s" : ""}
          </p>
        </div>
        <Button onClick={() => setShowInviteForm(!showInviteForm)}>
          <Plus className="w-4 h-4 mr-2" />
          Invite Candidate
        </Button>
      </div>

      {/* Invite form */}
      {showInviteForm && (
        <Card className="border-green-200 bg-green-50">
          <CardHeader>
            <CardTitle className="text-base">Send Assessment Invite</CardTitle>
            <CardDescription>Creates a unique session token and sends to backend for tracking.</CardDescription>
          </CardHeader>
          <CardContent className="space-y-3">
            <div className="flex gap-3 flex-wrap">
              <div>
                <label className="text-xs font-medium">Candidate Email</label>
                <Input
                  type="email"
                  placeholder="candidate@company.com"
                  value={inviteEmail}
                  onChange={(e: ChangeEvent<HTMLInputElement>) => setInviteEmail(e.target.value)}
                  className="w-64"
                />
              </div>
              <div>
                <label className="text-xs font-medium">Question ID</label>
                <Input
                  value={inviteQuestionId}
                  onChange={(e: ChangeEvent<HTMLInputElement>) => setInviteQuestionId(e.target.value)}
                  className="w-40"
                />
              </div>
              <div>
                <label className="text-xs font-medium">Duration (seconds)</label>
                <Input
                  type="number"
                  value={inviteDuration}
                  onChange={(e: ChangeEvent<HTMLInputElement>) => setInviteDuration(Number(e.target.value))}
                  className="w-32"
                />
              </div>
            </div>
            <Button onClick={handleInvite} disabled={inviting || !inviteEmail}>
              {inviting ? <Loader2 className="w-4 h-4 mr-2 animate-spin" /> : <Send className="w-4 h-4 mr-2" />}
              Send Invite
            </Button>
            {inviteResult && (
              <p className="text-sm text-muted-foreground whitespace-pre-wrap">{inviteResult}</p>
            )}
          </CardContent>
        </Card>
      )}

      {/* Search */}
      <div className="relative max-w-sm">
        <Search className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400 w-4 h-4" />
        <Input
          placeholder="Search by email or session ID…"
          className="pl-10"
          value={search}
          onChange={(e: ChangeEvent<HTMLInputElement>) => setSearch(e.target.value)}
        />
      </div>

      {/* Candidates list */}
      {loading ? (
        <div className="flex items-center gap-2 text-muted-foreground">
          <Loader2 className="w-4 h-4 animate-spin" /> Loading…
        </div>
      ) : filtered.length === 0 ? (
        <p className="text-muted-foreground">No candidates yet. Send an invite to get started.</p>
      ) : (
        <div className="space-y-3">
          {filtered.map((group) => (
            <Card key={group.email} className="overflow-hidden">
              {/* Candidate header row — click to expand */}
              <CardHeader
                className="cursor-pointer hover:bg-gray-50/60 transition-colors py-4"
                onClick={() => setExpandedEmail(expandedEmail === group.email ? null : group.email)}
              >
                <div className="flex items-center gap-4">
                  <Avatar className="w-9 h-9">
                    <AvatarFallback className="text-sm">{group.email.slice(0, 2).toUpperCase()}</AvatarFallback>
                  </Avatar>
                  <div className="flex-1 min-w-0">
                    <div className="flex items-center gap-2 flex-wrap">
                      <span className="font-semibold truncate">{group.email}</span>
                      <Badge variant="outline" className="text-xs">{group.sessions.length} session{group.sessions.length !== 1 ? "s" : ""}</Badge>
                      {group.completedCount > 0 && (
                        <Badge className="text-xs bg-green-100 text-green-800 border-green-200">
                          <CheckCircle2 className="w-3 h-3 mr-1" />
                          {group.completedCount} completed
                        </Badge>
                      )}
                    </div>
                    {group.lastActive && (
                      <p className="text-xs text-muted-foreground mt-0.5">
                        Last active: {new Date(group.lastActive).toLocaleString()}
                      </p>
                    )}
                  </div>
                  {expandedEmail === group.email
                    ? <ChevronDown className="w-4 h-4 text-muted-foreground shrink-0" />
                    : <ChevronRight className="w-4 h-4 text-muted-foreground shrink-0" />
                  }
                </div>
              </CardHeader>

              {/* Expanded sessions */}
              {expandedEmail === group.email && (
                <CardContent className="pt-0 pb-4 border-t bg-gray-50/30">
                  <div className="space-y-3 mt-3">
                    {group.sessions.map((session) => {
                      const testUrl = `${CANDIDATE_UI_BASE}/test/${session.sessionId}`;
                      const status = session.submitted ? "submitted" : session.startedAt ? "in_progress" : "invited";
                      const durationMin = session.durationSeconds != null ? Math.round(session.durationSeconds / 60) : "—";
                      return (
                        <div key={session.sessionId} className="rounded-lg border bg-white p-3 space-y-2">
                          <div className="flex items-center gap-2 flex-wrap">
                            <Badge variant={status === "submitted" ? "default" : "secondary"} className="text-xs">
                              {status === "submitted" ? "Submitted" : status === "in_progress" ? "In Progress" : "Invited"}
                            </Badge>
                            <code className="text-xs text-muted-foreground">{session.sessionId.slice(0, 16)}…</code>
                          </div>
                          <div className="grid grid-cols-2 sm:grid-cols-4 gap-2 text-sm">
                            <div className="flex items-center gap-1.5 text-muted-foreground">
                              <Hash className="w-3.5 h-3.5" />
                              <span className="text-xs">Q#{session.questionId ?? "—"}</span>
                            </div>
                            <div className="flex items-center gap-1.5 text-muted-foreground">
                              <Clock className="w-3.5 h-3.5" />
                              <span className="text-xs">{durationMin} min</span>
                            </div>
                            <div className="text-xs text-muted-foreground">
                              Runs: <span className="font-medium text-foreground">{session.runAttempts}</span>
                              {" · "}Submits: <span className="font-medium text-foreground">{session.submitAttempts}</span>
                            </div>
                            <div className="text-xs text-muted-foreground">
                              {session.completedAt ? `Completed ${formatWhen(session.completedAt)}` : session.startedAt ? `Started ${formatWhen(session.startedAt)}` : "Not started"}
                            </div>
                          </div>
                          <div className="flex gap-2 flex-wrap pt-1">
                            <Button variant="outline" size="sm" onClick={() => copyText("link", testUrl)}>
                              <Copy className="w-3 h-3 mr-1" /> Copy link
                            </Button>
                            <Button variant="outline" size="sm" asChild>
                              <a href={testUrl} target="_blank" rel="noopener noreferrer">
                                <ExternalLink className="w-3 h-3 mr-1" /> Open test
                              </a>
                            </Button>
                            <Button variant="default" size="sm" asChild>
                              <a href={`/admin/results/${session.sessionId}`}>
                                <Mail className="w-3 h-3 mr-1" /> Full detail
                              </a>
                            </Button>
                          </div>
                        </div>
                      );
                    })}
                  </div>
                </CardContent>
              )}
            </Card>
          ))}
        </div>
      )}
    </div>
  );
}
