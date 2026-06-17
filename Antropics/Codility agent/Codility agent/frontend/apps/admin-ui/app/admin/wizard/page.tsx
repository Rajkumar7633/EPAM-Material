"use client";

import { useState, useCallback, useEffect } from "react";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle, CardDescription } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import {
  Loader2, CheckCircle, AlertCircle, ChevronRight, Copy, ExternalLink,
  Zap, ShieldCheck, Users, Send, BarChart2, RefreshCw, Brain,
  Activity, StopCircle, Clock, Eye,
} from "lucide-react";
import { apiUrl, AGENT_API_BASE, CANDIDATE_UI_BASE } from "../../lib/api";

// ── Monitor Types ─────────────────────────────────────────────────────────────

type LiveSession = {
  sessionId: string;
  candidateEmail: string;
  questionId: string;
  submitted: boolean;
  startedAt: string;
  durationSeconds: number;
  runAttempts: number;
  submitAttempts: number;
};

function formatCountdown(secondsLeft: number) {
  if (secondsLeft <= 0) return "Expired";
  const m = Math.floor(secondsLeft / 60);
  const s = secondsLeft % 60;
  return `${m}m ${s.toString().padStart(2, "0")}s`;
}

function LiveSessionRow({ session, onForceEnd }: { session: LiveSession; onForceEnd: (id: string) => void }) {
  const [ending, setEnding] = useState(false);
  const [secondsLeft, setSecondsLeft] = useState(() => {
    if (!session.startedAt) return session.durationSeconds;
    const elapsed = Math.floor((Date.now() - new Date(session.startedAt).getTime()) / 1000);
    return Math.max(0, session.durationSeconds - elapsed);
  });

  useEffect(() => {
    if (session.submitted) return;
    const id = setInterval(() => setSecondsLeft((s) => Math.max(0, s - 1)), 1000);
    return () => clearInterval(id);
  }, [session.submitted]);

  const handleEnd = async () => {
    setEnding(true);
    try {
      await fetch(apiUrl(`/api/candidate/admin/sessions/${session.sessionId}/force-end`), { method: "POST" });
      onForceEnd(session.sessionId);
    } catch { /* ignore */ } finally { setEnding(false); }
  };

  const status = session.submitted ? "submitted" : session.startedAt ? "active" : "invited";

  return (
    <div className="flex items-center gap-3 border border-gray-100 rounded-lg px-3 py-2.5 bg-white">
      <div className="flex-1 min-w-0">
        <div className="flex items-center gap-2 flex-wrap">
          <span className="text-sm font-medium">{session.candidateEmail}</span>
          {status === "active" && (
            <Badge className="bg-green-100 text-green-800 text-xs flex items-center gap-1">
              <span className="w-1.5 h-1.5 rounded-full bg-green-500 animate-pulse inline-block" />
              Active
            </Badge>
          )}
          {status === "submitted" && <Badge className="bg-blue-100 text-blue-800 text-xs">Submitted</Badge>}
          {status === "invited" && <Badge className="bg-gray-100 text-gray-600 text-xs">Invited</Badge>}
        </div>
        <div className="flex items-center gap-3 mt-0.5 text-xs text-muted-foreground">
          {status === "active" && (
            <span className={secondsLeft < 300 ? "text-red-600 font-semibold" : ""}>
              <Clock className="w-3 h-3 inline mr-0.5" />{formatCountdown(secondsLeft)}
            </span>
          )}
          <span><Eye className="w-3 h-3 inline mr-0.5" />{session.runAttempts} runs</span>
          <span>{session.submitAttempts} submits</span>
        </div>
      </div>
      {status === "active" && (
        <Button variant="destructive" size="sm" onClick={handleEnd} disabled={ending} className="shrink-0">
          <StopCircle className="w-3.5 h-3.5 mr-1" />
          {ending ? "Ending…" : "End"}
        </Button>
      )}
    </div>
  );
}

// ── Types ──────────────────────────────────────────────────────────────────────

interface TestCase {
  input: string;
  expected_output: string;
  hidden: boolean;
}

interface GeneratedQuestion {
  title: string;
  statement: string;
  problem_statement?: string;
  test_cases: TestCase[];
  difficulty: string;
  topic: string;
  savedId?: string;
  validation?: { valid: boolean; coverage_score: number; issues: string[]; suggestions: string[] };
  validationError?: string;
}

interface AssignedSession {
  email: string;
  token: string;
  link: string;
  questionTitle: string;
}

type Step = "configure" | "generating" | "validating" | "assign" | "launching" | "done";

// ── Helpers ────────────────────────────────────────────────────────────────────

function authHeaders(): Record<string, string> {
  const token = typeof window !== "undefined" ? (localStorage.getItem("codeval_token") ?? "") : "";
  return token ? { Authorization: `Bearer ${token}` } : {};
}

function StepDot({ n, current, done }: { n: number; current: number; done: boolean }) {
  const active = n === current;
  const completed = done || n < current;
  return (
    <div className={`w-8 h-8 rounded-full flex items-center justify-center text-sm font-bold border-2 transition-all ${
      completed ? "bg-green-500 border-green-500 text-white"
      : active ? "bg-blue-600 border-blue-600 text-white"
      : "bg-white border-gray-300 text-gray-400"
    }`}>
      {completed ? <CheckCircle className="w-4 h-4" /> : n}
    </div>
  );
}

const STEP_NUMS: Record<Step, number> = {
  configure: 1, generating: 2, validating: 3, assign: 4, launching: 5, done: 5,
};
const STEP_LABELS = ["Configure", "Generate", "Validate", "Assign", "Launch"];

// ── Main Component ─────────────────────────────────────────────────────────────

export default function WizardPage() {
  const [step, setStep] = useState<Step>("configure");
  const [error, setError] = useState("");

  // Step 1
  const [topic, setTopic] = useState("Arrays");
  const [difficulty, setDifficulty] = useState("Medium");
  const [count, setCount] = useState(2);

  // Step 2+3
  const [questions, setQuestions] = useState<GeneratedQuestion[]>([]);
  const [genLog, setGenLog] = useState<string[]>([]);

  // Step 4
  const [existingEmails, setExistingEmails] = useState<string[]>([]);
  const [selectedEmails, setSelectedEmails] = useState<Set<string>>(new Set());
  const [newEmailsRaw, setNewEmailsRaw] = useState("");
  const [duration, setDuration] = useState(3600);
  const [selectedQuestionIds, setSelectedQuestionIds] = useState<Set<string>>(new Set());

  // Step 5
  const [sessions, setSessions] = useState<AssignedSession[]>([]);
  const [copied, setCopied] = useState<string | null>(null);
  const [liveSessions, setLiveSessions] = useState<LiveSession[]>([]);

  const log = useCallback((msg: string) => setGenLog((p) => [...p, msg]), []);

  // Poll live session statuses when on done step
  useEffect(() => {
    if (step !== "done" || sessions.length === 0) return;
    const tokens = sessions.map((s) => s.token).filter(Boolean);
    if (tokens.length === 0) return;
    const poll = async () => {
      try {
        const res = await fetch(apiUrl("/api/candidate/admin/sessions"));
        if (!res.ok) return;
        const all = await res.json() as LiveSession[];
        const relevant = all.filter((s) => tokens.includes(s.sessionId));
        setLiveSessions(relevant);
      } catch { /* ignore */ }
    };
    void poll();
    const id = setInterval(poll, 8000);
    return () => clearInterval(id);
  }, [step, sessions]);

  // ── Step 1→2→3: Generate + Validate ──────────────────────────────────────────
  const runGenerateAndValidate = async () => {
    setError("");
    setGenLog([]);
    setStep("generating");

    try {
      log(`Calling AI agent: ${count} ${difficulty} questions on "${topic}"…`);

      const genRes = await fetch(`${AGENT_API_BASE}/generate-questions`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ topic, difficulty, count, include_test_cases: true }),
      });

      if (!genRes.ok) {
        const err = await genRes.json().catch(() => ({})) as { detail?: string };
        throw new Error(err.detail ?? `Agent error ${genRes.status}`);
      }

      const genData = await genRes.json() as { questions: GeneratedQuestion[]; provider: string };
      const generated: GeneratedQuestion[] = genData.questions ?? [];

      if (generated.length === 0) throw new Error("AI returned 0 questions. Try again or change the topic.");

      log(`Got ${generated.length} question(s) from ${genData.provider}. Saving to database…`);

      // Save each question
      const saved: GeneratedQuestion[] = [];
      for (const q of generated) {
        const testCases = (q.test_cases ?? []).map((tc) => ({
          inputData: tc.input ?? "",
          expectedOutput: tc.expected_output ?? "",
          hiddenCase: tc.hidden ?? false,
        }));
        try {
          const saveRes = await fetch(apiUrl("/api/test-management/questions"), {
            method: "POST",
            headers: { "Content-Type": "application/json", ...authHeaders() },
            body: JSON.stringify({
              title: q.title,
              statement: q.statement ?? q.problem_statement ?? "",
              languages: ["java", "python", "javascript"],
              testCases,
            }),
          });
          const savedData = saveRes.ok ? await saveRes.json() as { id?: string } : {};
          saved.push({ ...q, savedId: savedData.id });
          log(`  ✓ Saved: "${q.title}" (ID: ${savedData.id ?? "unknown"})`);
        } catch {
          saved.push(q);
          log(`  ⚠ Could not save "${q.title}" — continuing`);
        }
      }

      setQuestions(saved);
      setSelectedQuestionIds(new Set(saved.filter((q) => q.savedId).map((q) => q.savedId!)));
      setStep("validating");
      log("Validating test cases with AI…");

      // Validate each
      const validated = [...saved];
      for (let i = 0; i < validated.length; i++) {
        const q = validated[i];
        const stmt = q.statement ?? q.problem_statement ?? q.title;
        const testCases = (q.test_cases ?? []).map((tc) => ({
          input: tc.input ?? "",
          expected_output: tc.expected_output ?? "",
          hidden: tc.hidden ?? false,
        }));
        try {
          const valRes = await fetch(`${AGENT_API_BASE}/validate-test-cases`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ problem_statement: stmt, test_cases: testCases }),
          });
          if (valRes.ok) {
            validated[i] = { ...q, validation: await valRes.json() as GeneratedQuestion["validation"] };
            log(`  ✓ Validated: "${q.title}" — Coverage ${validated[i].validation?.coverage_score ?? "?"}%`);
          } else {
            validated[i] = { ...q, validationError: `status ${valRes.status}` };
          }
        } catch (e) {
          validated[i] = { ...q, validationError: String(e) };
        }
      }

      setQuestions(validated);
      log("Loading existing candidates…");

      // Load existing candidate emails
      try {
        const sessRes = await fetch(apiUrl("/api/candidate/admin/sessions"), { headers: authHeaders() });
        if (sessRes.ok) {
          const sessList = await sessRes.json() as { candidateEmail?: string }[];
          const emails = [...new Set(sessList.map((s) => s.candidateEmail).filter(Boolean) as string[])];
          setExistingEmails(emails);
          setSelectedEmails(new Set(emails));
          log(`Found ${emails.length} existing candidate(s).`);
        }
      } catch { /* optional */ }

      log("Ready to assign!");
      setStep("assign");
    } catch (e) {
      setError(String(e));
      setStep("configure");
    }
  };

  // ── Step 4→5: Assign & Launch ─────────────────────────────────────────────────
  const runAssign = async () => {
    setError("");
    setStep("launching");

    const allEmails = [
      ...Array.from(selectedEmails),
      ...newEmailsRaw.split(",").map((e) => e.trim()).filter(Boolean),
    ];
    const uniqueEmails = [...new Set(allEmails)];

    const qIds = Array.from(selectedQuestionIds);
    if (qIds.length === 0) { setError("Select at least one question to assign."); setStep("assign"); return; }
    if (uniqueEmails.length === 0) { setError("Add at least one candidate email."); setStep("assign"); return; }

    const result: AssignedSession[] = [];
    log("Creating sessions…");

    for (const email of uniqueEmails) {
      for (const questionId of qIds) {
        const q = questions.find((q) => q.savedId === questionId);
        try {
          const res = await fetch(apiUrl("/api/candidate/invite"), {
            method: "POST",
            headers: { "Content-Type": "application/json", ...authHeaders() },
            body: JSON.stringify({ email, questionId, durationSeconds: duration }),
          });
          const data = res.ok ? await res.json() as { sessionToken?: string; message?: string } : {};
          const token = data.sessionToken ?? "";
          result.push({
            email,
            token,
            link: `${CANDIDATE_UI_BASE}?token=${token}`,
            questionTitle: q?.title ?? questionId,
          });
          log(`  ✓ ${email} → "${q?.title ?? questionId}"`);
        } catch (e) {
          result.push({ email, token: "", link: "", questionTitle: q?.title ?? questionId });
          log(`  ✗ ${email}: ${String(e)}`);
        }
      }
    }

    setSessions(result);
    setStep("done");
  };

  const copyText = async (text: string, key: string) => {
    await navigator.clipboard.writeText(text).catch(() => {});
    setCopied(key);
    setTimeout(() => setCopied(null), 1800);
  };

  const currentStepNum = STEP_NUMS[step];
  const isAuto = step === "generating" || step === "validating" || step === "launching";

  // ── Render ─────────────────────────────────────────────────────────────────────
  return (
    <div className="p-6 max-w-3xl mx-auto space-y-6">
      {/* Header */}
      <div>
        <h1 className="text-2xl font-bold flex items-center gap-2">
          <span className="text-2xl">🚀</span> Assessment Launch Wizard
        </h1>
        <p className="text-sm text-muted-foreground mt-1">
          Generate questions with AI → validate → assign to candidates → one click
        </p>
      </div>

      {/* Step indicator */}
      <div className="flex items-center gap-2">
        {STEP_LABELS.map((label, i) => (
          <div key={label} className="flex items-center gap-2">
            <div className="flex flex-col items-center gap-1">
              <StepDot n={i + 1} current={currentStepNum} done={step === "done"} />
              <span className={`text-xs whitespace-nowrap ${currentStepNum === i + 1 ? "text-blue-600 font-semibold" : "text-gray-400"}`}>{label}</span>
            </div>
            {i < STEP_LABELS.length - 1 && (
              <div className={`h-0.5 w-8 mb-4 ${i + 1 < currentStepNum ? "bg-green-400" : "bg-gray-200"}`} />
            )}
          </div>
        ))}
      </div>

      {/* Error banner */}
      {error && (
        <div className="flex items-start gap-2 px-4 py-3 bg-red-50 border border-red-200 rounded-lg text-sm text-red-700">
          <AlertCircle className="w-4 h-4 mt-0.5 shrink-0" />
          <span>{error}</span>
        </div>
      )}

      {/* ── STEP 1: Configure ───────────────────────────────────────────────────── */}
      {step === "configure" && (
        <Card className="border-2 border-blue-100 shadow-sm">
          <CardHeader>
            <CardTitle className="flex items-center gap-2 text-lg">
              <Brain className="w-5 h-5 text-blue-600" /> Step 1 — Configure Assessment
            </CardTitle>
            <CardDescription>Set the topic and level. AI will generate questions, validate them, then you pick candidates.</CardDescription>
          </CardHeader>
          <CardContent className="space-y-5">
            <div className="grid grid-cols-3 gap-4">
              <div className="col-span-1 space-y-1.5">
                <Label className="text-xs font-medium">Topic *</Label>
                <Input
                  value={topic}
                  onChange={(e) => setTopic(e.target.value)}
                  placeholder="Arrays, Trees, DP…"
                  autoFocus
                />
              </div>
              <div className="space-y-1.5">
                <Label className="text-xs font-medium">Difficulty</Label>
                <select
                  value={difficulty}
                  onChange={(e) => setDifficulty(e.target.value)}
                  className="flex h-10 w-full rounded-md border border-input bg-background px-3 py-2 text-sm"
                >
                  <option>Easy</option>
                  <option>Medium</option>
                  <option>Hard</option>
                </select>
              </div>
              <div className="space-y-1.5">
                <Label className="text-xs font-medium">Questions (1–5)</Label>
                <Input
                  type="number"
                  min={1}
                  max={5}
                  value={count}
                  onChange={(e) => setCount(Math.min(5, Math.max(1, Number(e.target.value))))}
                />
              </div>
            </div>

            <div className="bg-blue-50 border border-blue-100 rounded-lg p-3 text-xs text-blue-700 space-y-1">
              <p className="font-semibold">What happens next (automatic):</p>
              <ol className="list-decimal list-inside space-y-0.5">
                <li>AI generates {count} {difficulty} question(s) on "{topic}" with test cases</li>
                <li>Questions are saved to the question bank</li>
                <li>AI validates all test cases and checks coverage</li>
                <li>You select candidates and launch — one click</li>
              </ol>
            </div>

            <Button
              size="lg"
              className="w-full bg-blue-600 hover:bg-blue-700 text-white"
              onClick={runGenerateAndValidate}
              disabled={!topic.trim()}
            >
              <Zap className="w-5 h-5 mr-2" />
              Generate & Validate Questions Automatically
              <ChevronRight className="w-5 h-5 ml-2" />
            </Button>
          </CardContent>
        </Card>
      )}

      {/* ── STEP 2+3: Auto-running ───────────────────────────────────────────────── */}
      {isAuto && (
        <Card className="border-2 border-purple-100 shadow-sm">
          <CardHeader>
            <CardTitle className="flex items-center gap-2 text-lg">
              <Loader2 className="w-5 h-5 text-purple-600 animate-spin" />
              {step === "generating" ? "Generating Questions…" : step === "validating" ? "Validating Test Cases…" : "Assigning to Candidates…"}
            </CardTitle>
            <CardDescription>Sit back — the AI is working automatically</CardDescription>
          </CardHeader>
          <CardContent>
            <div className="rounded-lg bg-slate-900 p-4 font-mono text-xs text-green-300 space-y-1 max-h-64 overflow-y-auto">
              {genLog.map((line, i) => (
                <div key={i} className="flex items-start gap-2">
                  <span className="text-slate-500 shrink-0">{String(i + 1).padStart(2, "0")}</span>
                  <span>{line}</span>
                </div>
              ))}
              <div className="flex items-center gap-2 text-purple-300">
                <Loader2 className="w-3 h-3 animate-spin shrink-0" />
                <span>Working…</span>
              </div>
            </div>
          </CardContent>
        </Card>
      )}

      {/* ── STEP 4: Assign ───────────────────────────────────────────────────────── */}
      {step === "assign" && (
        <div className="space-y-4">
          {/* Generation log summary */}
          <Card className="border border-green-200 bg-green-50/40">
            <CardContent className="pt-4 pb-3">
              <div className="flex items-center gap-2 text-sm font-semibold text-green-800 mb-3">
                <CheckCircle className="w-4 h-4" /> Generation &amp; Validation Complete
              </div>
              <div className="space-y-2">
                {questions.map((q, i) => (
                  <div key={i} className="flex items-center gap-3 bg-white border border-green-100 rounded-lg px-3 py-2">
                    <input
                      type="checkbox"
                      checked={selectedQuestionIds.has(q.savedId ?? "")}
                      onChange={(e) => {
                        if (!q.savedId) return;
                        setSelectedQuestionIds((p) => {
                          const n = new Set(p);
                          e.target.checked ? n.add(q.savedId!) : n.delete(q.savedId!);
                          return n;
                        });
                      }}
                      className="w-4 h-4 accent-blue-600"
                      disabled={!q.savedId}
                    />
                    <div className="flex-1 min-w-0">
                      <p className="text-sm font-medium truncate">{q.title}</p>
                      <p className="text-xs text-muted-foreground font-mono">ID: {q.savedId ?? "unsaved"}</p>
                    </div>
                    {q.validation ? (
                      <div className="flex items-center gap-1.5 shrink-0">
                        {q.validation.valid
                          ? <Badge className="bg-green-100 text-green-800 text-xs">✓ Valid</Badge>
                          : <Badge className="bg-amber-100 text-amber-800 text-xs">⚠ Issues</Badge>}
                        <Badge variant="outline" className="text-xs">{q.validation.coverage_score}% coverage</Badge>
                      </div>
                    ) : q.validationError ? (
                      <Badge className="bg-red-100 text-red-700 text-xs">Validation failed</Badge>
                    ) : null}
                  </div>
                ))}
              </div>
            </CardContent>
          </Card>

          {/* Candidate selection */}
          <Card className="border-2 border-blue-100 shadow-sm">
            <CardHeader className="pb-3">
              <CardTitle className="flex items-center gap-2 text-base">
                <Users className="w-5 h-5 text-blue-600" /> Step 4 — Select Candidates
              </CardTitle>
            </CardHeader>
            <CardContent className="space-y-4">
              {existingEmails.length > 0 && (
                <div className="space-y-2">
                  <Label className="text-xs font-medium">Existing Candidates</Label>
                  <div className="space-y-1.5 max-h-40 overflow-y-auto">
                    {existingEmails.map((email) => (
                      <label key={email} className="flex items-center gap-2 text-sm cursor-pointer hover:bg-gray-50 px-2 py-1 rounded">
                        <input
                          type="checkbox"
                          checked={selectedEmails.has(email)}
                          onChange={(e) => setSelectedEmails((p) => {
                            const n = new Set(p);
                            e.target.checked ? n.add(email) : n.delete(email);
                            return n;
                          })}
                          className="w-4 h-4 accent-blue-600"
                        />
                        {email}
                      </label>
                    ))}
                  </div>
                  <div className="flex gap-2">
                    <button className="text-xs text-blue-600 hover:underline" onClick={() => setSelectedEmails(new Set(existingEmails))}>Select all</button>
                    <span className="text-xs text-gray-300">|</span>
                    <button className="text-xs text-gray-500 hover:underline" onClick={() => setSelectedEmails(new Set())}>Clear</button>
                  </div>
                </div>
              )}

              <div className="space-y-1.5">
                <Label className="text-xs font-medium">
                  {existingEmails.length > 0 ? "Add New Candidate Emails" : "Candidate Emails *"}
                </Label>
                <Input
                  placeholder="alice@company.com, bob@company.com, …"
                  value={newEmailsRaw}
                  onChange={(e) => setNewEmailsRaw(e.target.value)}
                />
                <p className="text-xs text-muted-foreground">Comma-separated. They'll each get a unique test link.</p>
              </div>

              <div className="space-y-1.5">
                <Label className="text-xs font-medium">Test Duration</Label>
                <select
                  value={duration}
                  onChange={(e) => setDuration(Number(e.target.value))}
                  className="flex h-10 w-48 rounded-md border border-input bg-background px-3 py-2 text-sm"
                >
                  <option value={1800}>30 minutes</option>
                  <option value={3600}>1 hour</option>
                  <option value={5400}>90 minutes</option>
                  <option value={7200}>2 hours</option>
                </select>
              </div>

              <Button
                size="lg"
                className="w-full bg-green-600 hover:bg-green-700 text-white"
                onClick={runAssign}
                disabled={selectedQuestionIds.size === 0 || (selectedEmails.size === 0 && !newEmailsRaw.trim())}
              >
                <Send className="w-5 h-5 mr-2" />
                Assign &amp; Launch Assessment
                <ChevronRight className="w-5 h-5 ml-2" />
              </Button>
            </CardContent>
          </Card>
        </div>
      )}

      {/* ── STEP 5: Done ─────────────────────────────────────────────────────────── */}
      {step === "done" && (
        <div className="space-y-4">
          <Card className="border-2 border-green-200 bg-green-50/30">
            <CardHeader>
              <CardTitle className="flex items-center gap-2 text-lg text-green-800">
                <CheckCircle className="w-6 h-6 text-green-600" />
                Assessment Launched Successfully!
              </CardTitle>
              <CardDescription>
                {sessions.length} session(s) created. Share the links below with candidates.
                Results will appear in the Admin Results page automatically after candidates submit.
              </CardDescription>
            </CardHeader>
          </Card>

          <Card className="border border-gray-100 shadow-sm">
            <CardHeader className="pb-2">
              <CardTitle className="text-base flex items-center gap-2">
                <Send className="w-4 h-4 text-blue-600" /> Candidate Session Links
              </CardTitle>
              <CardDescription className="text-xs">
                Share these links with candidates. Each link opens the test directly.
              </CardDescription>
            </CardHeader>
            <CardContent className="space-y-2">
              {sessions.map((s, i) => (
                <div key={i} className="border border-gray-100 rounded-lg px-3 py-2.5 bg-white space-y-1.5">
                  <div className="flex items-center justify-between gap-2">
                    <div>
                      <span className="text-sm font-medium">{s.email}</span>
                      <span className="text-xs text-muted-foreground ml-2">→ {s.questionTitle}</span>
                    </div>
                    <Badge variant="secondary" className="text-xs shrink-0">
                      {s.token ? "Active" : "Failed"}
                    </Badge>
                  </div>
                  {s.token && (
                    <div className="flex items-center gap-2">
                      <code className="flex-1 text-xs bg-slate-50 border border-slate-100 rounded px-2 py-1 text-blue-700 truncate">
                        {s.link}
                      </code>
                      <Button
                        variant="outline"
                        size="sm"
                        className="shrink-0"
                        onClick={() => copyText(s.link, `link-${i}`)}
                      >
                        {copied === `link-${i}` ? <CheckCircle className="w-3.5 h-3.5 text-green-600" /> : <Copy className="w-3.5 h-3.5" />}
                      </Button>
                      <Button
                        variant="outline"
                        size="sm"
                        className="shrink-0"
                        onClick={() => window.open(s.link, "_blank")}
                      >
                        <ExternalLink className="w-3.5 h-3.5" />
                      </Button>
                    </div>
                  )}
                </div>
              ))}

              <Button
                variant="outline"
                size="sm"
                className="w-full mt-2"
                onClick={() => {
                  const all = sessions.map((s) => `${s.email}\t${s.questionTitle}\t${s.link}`).join("\n");
                  copyText(all, "all");
                }}
              >
                {copied === "all" ? <CheckCircle className="w-4 h-4 mr-2 text-green-600" /> : <Copy className="w-4 h-4 mr-2" />}
                Copy All Links
              </Button>
            </CardContent>
          </Card>

          {/* Live monitoring */}
          <Card className="border border-blue-100 shadow-sm">
            <CardHeader className="pb-2">
              <CardTitle className="text-base flex items-center gap-2">
                <Activity className="w-4 h-4 text-blue-600" />
                Live Test Monitor
                {liveSessions.filter((s) => s.startedAt && !s.submitted).length > 0 && (
                  <Badge className="bg-green-100 text-green-800 text-xs">
                    {liveSessions.filter((s) => s.startedAt && !s.submitted).length} active
                  </Badge>
                )}
              </CardTitle>
              <CardDescription className="text-xs">
                Real-time status of launched sessions. Auto-refreshes every 8s.
              </CardDescription>
            </CardHeader>
            <CardContent className="space-y-2">
              {liveSessions.length === 0 ? (
                <p className="text-sm text-muted-foreground py-2">
                  Waiting for candidates to open their test links…
                </p>
              ) : (
                liveSessions.map((s) => (
                  <LiveSessionRow
                    key={s.sessionId}
                    session={s}
                    onForceEnd={(id) => setLiveSessions((prev) => prev.map((x) => x.sessionId === id ? { ...x, submitted: true } : x))}
                  />
                ))
              )}
            </CardContent>
          </Card>

          {/* Next actions */}
          <div className="grid grid-cols-2 gap-3">
            <a href="/admin/results">
              <Card className="border border-blue-100 hover:border-blue-300 hover:shadow-md transition-all cursor-pointer h-full">
                <CardContent className="pt-4 flex items-center gap-3">
                  <div className="p-2 bg-blue-50 rounded-lg">
                    <BarChart2 className="w-5 h-5 text-blue-600" />
                  </div>
                  <div>
                    <p className="font-semibold text-sm">View Results</p>
                    <p className="text-xs text-muted-foreground">Auto-refreshes as candidates submit</p>
                  </div>
                </CardContent>
              </Card>
            </a>
            <Card
              className="border border-purple-100 hover:border-purple-300 hover:shadow-md transition-all cursor-pointer"
              onClick={() => {
                setStep("configure");
                setQuestions([]);
                setGenLog([]);
                setSessions([]);
                setSelectedEmails(new Set());
                setNewEmailsRaw("");
                setError("");
              }}
            >
              <CardContent className="pt-4 flex items-center gap-3">
                <div className="p-2 bg-purple-50 rounded-lg">
                  <RefreshCw className="w-5 h-5 text-purple-600" />
                </div>
                <div>
                  <p className="font-semibold text-sm">Launch Another</p>
                  <p className="text-xs text-muted-foreground">Start a new assessment</p>
                </div>
              </CardContent>
            </Card>
          </div>
        </div>
      )}
    </div>
  );
}
