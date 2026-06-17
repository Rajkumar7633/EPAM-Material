"use client";

import { useEffect, useState } from "react";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import {
  Plus, Search, Code, Brain, Loader2, Eye, Pencil, Trash2, Save,
  X, ChevronUp, CheckCircle, AlertCircle, Zap, ShieldCheck, UserPlus,
} from "lucide-react";
import { apiUrl, AGENT_API_BASE } from "../../lib/api";

function authHeaders(): Record<string, string> {
  const token = typeof window !== "undefined" ? (localStorage.getItem("codeval_token") ?? "") : "";
  return token ? { Authorization: `Bearer ${token}` } : {};
}

interface TestCase {
  inputData?: string;
  expectedOutput?: string;
  hiddenCase?: boolean;
  input?: string;
  expected_output?: string;
  hidden?: boolean;
}

interface Question {
  id: string;
  title: string;
  statement?: string;
  problemStatement?: string;
  languages?: string | string[];
  difficulty?: string;
  topic?: string;
  sampleSolution?: string;
  testCases?: TestCase[];
  // AI response field name
  test_cases?: TestCase[];
}

// Utility: fetch question detail from admin API (via gateway)
async function fetchQuestionDetail(id: string): Promise<Question | null> {
  try {
    const token = typeof window !== "undefined" ? (localStorage.getItem("codeval_token") ?? "") : "";
    const headers = token ? { Authorization: `Bearer ${token}` } : {};
    const res = await fetch(apiUrl(`/api/admin/questions/${id}`), { headers });
    if (res.ok) return await res.json() as Question;
  } catch { /* ignore */ }
  return null;
}

export default function QuestionsPage() {
  const [questions, setQuestions] = useState<Question[]>([]);
  const [search, setSearch] = useState("");
  const [loading, setLoading] = useState(true);
  const [statusMsg, setStatusMsg] = useState<{ text: string; ok: boolean } | null>(null);

  // Expanded inline preview state
  const [expanded, setExpanded] = useState<Record<string, Question | null>>({});
  const [expandLoading, setExpandLoading] = useState<Set<string>>(new Set());

  // Inline Edit state
  const [editingId, setEditingId] = useState<string | null>(null);
  const [editTitle, setEditTitle] = useState("");
  const [editStatement, setEditStatement] = useState("");
  const [editSolution, setEditSolution] = useState("");
  const [editSaving, setEditSaving] = useState(false);

  // Inline Create form
  const [showCreate, setShowCreate] = useState(false);
  const [createTitle, setCreateTitle] = useState("");
  const [createStatement, setCreateStatement] = useState("");
  const [createLangs, setCreateLangs] = useState("java");
  const [createSaving, setCreateSaving] = useState(false);

  // Validate state (per question id)
  const [validating, setValidating] = useState<Set<string>>(new Set());
  const [validationResults, setValidationResults] = useState<Record<string, { valid: boolean; issues: string[]; coverage_score: number; suggestions: string[] }>>({});

  // Assign state (per question id)
  const [assigning, setAssigning] = useState<Set<string>>(new Set());
  const [assignResults, setAssignResults] = useState<Record<string, { text: string; ok: boolean }>>({});

  // AI Generate form
  const [showGen, setShowGen] = useState(false);
  const [genTopic, setGenTopic] = useState("Arrays");
  const [genSubtopic, setGenSubtopic] = useState("");
  const [genDifficulty, setGenDifficulty] = useState("Medium");
  const [genCount, setGenCount] = useState(2);
  const [generating, setGenerating] = useState(false);
  const [genMsg, setGenMsg] = useState<{ text: string; ok: boolean } | null>(null);

  // ── Fetch list ────────────────────────────────────────────────────────────
  const fetchQuestions = async () => {
    setLoading(true);
    try {
      // Try /api/test-management/tests first — it has all questions regardless of status
      const res = await fetch(apiUrl("/api/test-management/tests"), { headers: authHeaders() });
      if (res.ok) {
        const data = await res.json() as unknown;
        const list = Array.isArray(data) ? (data as Question[]) : [];
        if (list.length > 0) { setQuestions(list); setLoading(false); return; }
      }
    } catch { /* fall through */ }

    // Fallback: admin paginated endpoint
    try {
      const res = await fetch(apiUrl("/api/admin/questions"), { headers: authHeaders() });
      if (res.ok) {
        const data = await res.json() as unknown;
        const list = Array.isArray(data)
          ? (data as Question[])
          : Array.isArray((data as { questions?: Question[] }).questions)
            ? (data as { questions: Question[] }).questions
            : [];
        setQuestions(list);
      }
    } catch { setQuestions([]); }
    finally { setLoading(false); }
  };

  useEffect(() => { void fetchQuestions(); }, []);

  // ── Expand / Preview ─────────────────────────────────────────────────────
  const toggleExpand = async (q: Question) => {
    if (expanded[q.id] !== undefined) {
      setExpanded((p) => { const n = { ...p }; delete n[q.id]; return n; });
      return;
    }
    setExpandLoading((p) => new Set(p).add(q.id));
    const detail = await fetchQuestionDetail(q.id);
    setExpanded((p) => ({ ...p, [q.id]: detail ?? q }));
    setExpandLoading((p) => { const n = new Set(p); n.delete(q.id); return n; });
  };

  // ── Edit ──────────────────────────────────────────────────────────────────
  const openEdit = async (q: Question) => {
    setEditingId(q.id);
    setEditTitle(q.title ?? "");
    setEditStatement(q.statement ?? q.problemStatement ?? "");
    setEditSolution(q.sampleSolution ?? "");
    const detail = await fetchQuestionDetail(q.id);
    if (detail) {
      setEditTitle(detail.title ?? q.title ?? "");
      setEditStatement(detail.statement ?? detail.problemStatement ?? q.statement ?? "");
      setEditSolution(detail.sampleSolution ?? "");
    }
  };

  const saveEdit = async () => {
    if (!editingId) return;
    setEditSaving(true);
    try {
      const res = await fetch(apiUrl(`/api/admin/questions/${editingId}/publish`), {
        method: "POST",
        headers: { "Content-Type": "application/json", ...authHeaders() },
        body: JSON.stringify({ problemStatement: editStatement, sampleSolution: editSolution, testCases: [] }),
      });
      if (!res.ok) throw new Error(await res.text());
      setStatusMsg({ text: "Question saved and published.", ok: true });
      setEditingId(null);
      await fetchQuestions();
    } catch (e) {
      setStatusMsg({ text: "Save error: " + String(e), ok: false });
    } finally { setEditSaving(false); }
  };

  // ── Create ────────────────────────────────────────────────────────────────
  const handleCreate = async () => {
    if (!createTitle.trim() || !createStatement.trim()) return;
    setCreateSaving(true);
    try {
      const res = await fetch(apiUrl("/api/test-management/questions"), {
        method: "POST",
        headers: { "Content-Type": "application/json", ...authHeaders() },
        body: JSON.stringify({
          title: createTitle.trim(),
          statement: createStatement.trim(),
          languages: createLangs.split(",").map((l) => l.trim()).filter(Boolean),
          testCases: [],
        }),
      });
      if (!res.ok) throw new Error(`${res.status} ${await res.text()}`);
      setCreateTitle(""); setCreateStatement(""); setCreateLangs("java");
      setShowCreate(false);
      setStatusMsg({ text: `Question "${createTitle.trim()}" created.`, ok: true });
      await fetchQuestions();
    } catch (e) {
      setStatusMsg({ text: "Create error: " + String(e), ok: false });
    } finally { setCreateSaving(false); }
  };

  // ── Delete ────────────────────────────────────────────────────────────────
  const deleteQuestion = async (id: string, title: string) => {
    if (!confirm(`Delete "${title}"?`)) return;
    try {
      const res = await fetch(apiUrl("/api/admin/questions/delete"), {
        method: "DELETE",
        headers: { "Content-Type": "application/json", ...authHeaders() },
        body: JSON.stringify({ questionIds: [id] }),
      });
      if (!res.ok) throw new Error(await res.text());
      setStatusMsg({ text: "Question deleted.", ok: true });
      await fetchQuestions();
    } catch (e) {
      setStatusMsg({ text: "Delete error: " + String(e), ok: false });
    }
  };

  // ── Validate Test Cases ───────────────────────────────────────────────────
  const validateQuestion = async (q: Question) => {
    setValidating((p) => new Set(p).add(q.id));
    try {
      const detail = await fetchQuestionDetail(q.id) ?? q;
      const stmt = detail.statement ?? detail.problemStatement ?? q.statement ?? q.problemStatement ?? q.title;
      const rawCases = (detail.testCases ?? detail.test_cases ?? q.testCases ?? []) as Array<Record<string, unknown>>;
      const testCases = rawCases.map((tc) => ({
        input: String(tc.inputData ?? tc.input ?? ""),
        expected_output: String(tc.expectedOutput ?? tc.expected_output ?? ""),
        hidden: Boolean(tc.hiddenCase ?? tc.hidden ?? false),
      }));
      const res = await fetch(`${AGENT_API_BASE}/validate-test-cases`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ problem_statement: stmt, test_cases: testCases }),
      });
      if (!res.ok) throw new Error(await res.text());
      const result = await res.json() as { valid: boolean; issues: string[]; coverage_score: number; suggestions: string[] };
      setValidationResults((p) => ({ ...p, [q.id]: result }));
    } catch (e) {
      setValidationResults((p) => ({ ...p, [q.id]: { valid: false, issues: [String(e)], coverage_score: 0, suggestions: [] } }));
    } finally {
      setValidating((p) => { const n = new Set(p); n.delete(q.id); return n; });
    }
  };

  // ── Assign to All Candidates ──────────────────────────────────────────────
  const assignToAllCandidates = async (q: Question) => {
    setAssigning((p) => new Set(p).add(q.id));
    setAssignResults((p) => ({ ...p, [q.id]: { text: "Fetching candidates…", ok: true } }));
    try {
      const sessRes = await fetch(apiUrl("/api/candidate/admin/sessions"), { headers: authHeaders() });
      const sessions = sessRes.ok ? (await sessRes.json() as { candidateEmail: string }[]) : [];
      const emails = [...new Set(sessions.map((s) => s.candidateEmail).filter(Boolean))];
      if (emails.length === 0) {
        setAssignResults((p) => ({ ...p, [q.id]: { text: "No candidates found. Go to Candidates page to invite someone first.", ok: false } }));
        return;
      }
      let assigned = 0;
      for (const email of emails) {
        const r = await fetch(apiUrl("/api/candidate/invite"), {
          method: "POST",
          headers: { "Content-Type": "application/json", ...authHeaders() },
          body: JSON.stringify({ email, questionId: q.id, durationSeconds: 3600 }),
        });
        if (r.ok) assigned++;
      }
      setAssignResults((p) => ({ ...p, [q.id]: { text: `Assigned to ${assigned}/${emails.length} candidate(s): ${emails.join(", ")}`, ok: true } }));
    } catch (e) {
      setAssignResults((p) => ({ ...p, [q.id]: { text: `Assign error: ${String(e)}`, ok: false } }));
    } finally {
      setAssigning((p) => { const n = new Set(p); n.delete(q.id); return n; });
    }
  };

  // ── AI Generate ───────────────────────────────────────────────────────────
  const handleGenerate = async () => {
    setGenerating(true);
    setGenMsg({ text: "Calling AI agent (via /api/agent proxy)…", ok: true });
    try {
      const res = await fetch(`${AGENT_API_BASE}/generate-questions`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          topic: genTopic, subtopic: genSubtopic,
          difficulty: genDifficulty, count: genCount, include_test_cases: true,
        }),
      });
      if (!res.ok) {
        const err = await res.json().catch(() => ({ detail: res.statusText })) as { detail?: string };
        throw new Error(err.detail ?? String(res.status));
      }
      const result = await res.json() as { questions: Question[]; provider?: string };
      const generated = Array.isArray(result.questions) ? result.questions : [];
      setGenMsg({ text: `Got ${generated.length} question(s) from ${result.provider ?? "AI"}. Saving…`, ok: true });

      let saved = 0;
      for (const q of generated) {
        const rawCases = (q.test_cases ?? q.testCases ?? []) as Array<Record<string, unknown>>;
        const testCases = rawCases.map((tc) => ({
          inputData: String(tc.input ?? tc.inputData ?? ""),
          expectedOutput: String(tc.expected_output ?? tc.expectedOutput ?? ""),
          hiddenCase: Boolean(tc.hidden ?? tc.hiddenCase ?? false),
        }));
        const r = await fetch(apiUrl("/api/test-management/questions"), {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({
            title: q.title ?? "Untitled",
            statement: q.statement ?? q.problemStatement ?? "",
            languages: ["java"],
            testCases,
          }),
        });
        if (r.ok) saved++;
      }
      setGenMsg({ text: `${saved} question(s) saved to Question Bank.`, ok: true });
      setShowGen(false);
      await fetchQuestions();
    } catch (e) {
      const msg = String(e);
      const hint = msg.includes("502") || msg.includes("unreachable")
        ? " (Agent service not running — check logs/agent-service.log)"
        : msg.includes("503") ? " (Agent service is offline — check logs/agent-service.log)" : "";
      setGenMsg({ text: `Error: ${msg}${hint}`, ok: false });
    } finally { setGenerating(false); }
  };

  const filtered = questions.filter((q) =>
    (q.title ?? "").toLowerCase().includes(search.toLowerCase()) ||
    (q.topic ?? "").toLowerCase().includes(search.toLowerCase())
  );

  return (
    <div className="p-6 space-y-5">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold">Questions</h1>
          <p className="text-sm text-muted-foreground">Create and manage coding questions</p>
        </div>
        <div className="flex gap-2">
          <Button variant="outline" onClick={() => { setShowGen(!showGen); setShowCreate(false); }}>
            <Brain className="w-4 h-4 mr-2" />AI Generate
          </Button>
          <Button onClick={() => { setShowCreate(!showCreate); setShowGen(false); }}>
            <Plus className="w-4 h-4 mr-2" />Create Question
          </Button>
        </div>
      </div>

      {/* Status banner */}
      {statusMsg && (
        <div className={`flex items-center gap-2 px-4 py-2.5 rounded-lg text-sm border ${statusMsg.ok ? "bg-green-50 text-green-800 border-green-200" : "bg-red-50 text-red-800 border-red-200"}`}>
          {statusMsg.ok ? <CheckCircle className="w-4 h-4 shrink-0" /> : <AlertCircle className="w-4 h-4 shrink-0" />}
          <span>{statusMsg.text}</span>
          <button className="ml-auto" onClick={() => setStatusMsg(null)}><X className="w-3.5 h-3.5" /></button>
        </div>
      )}

      {/* ── Inline Create Form ─────────────────────────────────────────────── */}
      {showCreate && (
        <Card className="border-blue-200 bg-blue-50/60">
          <CardHeader className="pb-3">
            <CardTitle className="text-base flex items-center gap-2">
              <Plus className="w-4 h-4" />New Question
            </CardTitle>
          </CardHeader>
          <CardContent className="space-y-3">
            <div className="grid grid-cols-2 gap-3">
              <div className="col-span-2 space-y-1">
                <Label className="text-xs">Title *</Label>
                <Input
                  placeholder="e.g. Two Sum"
                  value={createTitle}
                  onChange={(e) => setCreateTitle(e.target.value)}
                  autoFocus
                />
              </div>
              <div className="col-span-2 space-y-1">
                <Label className="text-xs">Problem Statement *</Label>
                <textarea
                  className="w-full h-28 rounded-md border border-input bg-background px-3 py-2 text-sm resize-y"
                  placeholder="Describe the problem with examples…"
                  value={createStatement}
                  onChange={(e) => setCreateStatement(e.target.value)}
                />
              </div>
              <div className="space-y-1">
                <Label className="text-xs">Languages (comma-separated)</Label>
                <Input
                  placeholder="java, python"
                  value={createLangs}
                  onChange={(e) => setCreateLangs(e.target.value)}
                />
              </div>
            </div>
            <div className="flex gap-2">
              <Button
                onClick={handleCreate}
                disabled={createSaving || !createTitle.trim() || !createStatement.trim()}
              >
                {createSaving ? <Loader2 className="w-4 h-4 mr-2 animate-spin" /> : <Save className="w-4 h-4 mr-2" />}
                {createSaving ? "Saving…" : "Save Question"}
              </Button>
              <Button variant="ghost" onClick={() => { setShowCreate(false); setCreateTitle(""); setCreateStatement(""); }}>
                <X className="w-4 h-4 mr-1" />Cancel
              </Button>
            </div>
          </CardContent>
        </Card>
      )}

      {/* ── AI Generate Form ───────────────────────────────────────────────── */}
      {showGen && (
        <Card className="border-purple-200 bg-purple-50/60">
          <CardHeader className="pb-3">
            <CardTitle className="text-base flex items-center gap-2">
              <Brain className="w-4 h-4 text-purple-600" />AI Question Generation
            </CardTitle>
            <CardDescription>Powered by Groq (llama-3.3-70b) + Gemini fallback → questions saved automatically</CardDescription>
          </CardHeader>
          <CardContent className="space-y-3">
            <div className="flex gap-3 flex-wrap">
              <div className="space-y-1">
                <Label className="text-xs">Topic</Label>
                <Input value={genTopic} onChange={(e) => setGenTopic(e.target.value)} className="w-36" />
              </div>
              <div className="space-y-1">
                <Label className="text-xs">Subtopic</Label>
                <Input value={genSubtopic} onChange={(e) => setGenSubtopic(e.target.value)} className="w-36" placeholder="optional" />
              </div>
              <div className="space-y-1">
                <Label className="text-xs">Difficulty</Label>
                <select
                  value={genDifficulty}
                  onChange={(e) => setGenDifficulty(e.target.value)}
                  className="flex h-10 w-32 rounded-md border border-input bg-background px-3 py-2 text-sm"
                >
                  <option>Easy</option><option>Medium</option><option>Hard</option>
                </select>
              </div>
              <div className="space-y-1">
                <Label className="text-xs">Count (1-10)</Label>
                <Input type="number" min={1} max={10} value={genCount} onChange={(e) => setGenCount(Number(e.target.value))} className="w-20" />
              </div>
            </div>
            <div className="flex gap-2 items-center">
              <Button onClick={handleGenerate} disabled={generating}>
                {generating ? <Loader2 className="w-4 h-4 mr-2 animate-spin" /> : <Zap className="w-4 h-4 mr-2" />}
                {generating ? "Generating…" : "Generate"}
              </Button>
              <Button variant="ghost" onClick={() => { setShowGen(false); setGenMsg(null); }}>
                <X className="w-4 h-4" />
              </Button>
            </div>
            {genMsg && (
              <div className={`flex items-start gap-2 text-sm px-3 py-2 rounded-lg border ${genMsg.ok ? "bg-white border-purple-200 text-purple-800" : "bg-red-50 border-red-200 text-red-700"}`}>
                {genMsg.ok ? <CheckCircle className="w-4 h-4 shrink-0 mt-0.5" /> : <AlertCircle className="w-4 h-4 shrink-0 mt-0.5" />}
                <pre className="whitespace-pre-wrap text-xs font-sans">{genMsg.text}</pre>
              </div>
            )}
          </CardContent>
        </Card>
      )}

      {/* Search */}
      <div className="relative max-w-sm">
        <Search className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400 w-4 h-4" />
        <Input placeholder="Search questions…" className="pl-10" value={search} onChange={(e) => setSearch(e.target.value)} />
      </div>

      {/* Question list */}
      {loading ? (
        <div className="flex items-center gap-2 text-muted-foreground"><Loader2 className="w-4 h-4 animate-spin" /> Loading…</div>
      ) : filtered.length === 0 ? (
        <p className="text-muted-foreground text-sm">No questions yet — use Create Question or AI Generate above.</p>
      ) : (
        <div className="grid gap-3">
          {filtered.map((q) => {
            const isEditing = editingId === q.id;
            const isExpanded = q.id in expanded;
            const expandData = expanded[q.id];
            const stmt = expandData?.statement ?? expandData?.problemStatement ?? q.statement ?? q.problemStatement ?? "";
            return (
              <Card key={q.id} className="border-0 shadow-sm">
                <CardHeader className="py-3 px-4">
                  <div className="flex items-start gap-3 justify-between">
                    <div className="flex items-start gap-3 flex-1 min-w-0">
                      <div className="p-1.5 bg-blue-50 rounded-lg shrink-0 mt-0.5">
                        <Code className="w-4 h-4 text-blue-600" />
                      </div>
                      <div className="min-w-0">
                        <p className="font-semibold text-sm truncate">{q.title}</p>
                        <div className="flex flex-wrap gap-1.5 mt-1">
                          {q.difficulty && <Badge variant="outline" className="text-xs">{q.difficulty}</Badge>}
                          {q.topic && <Badge variant="secondary" className="text-xs">{q.topic}</Badge>}
                          <span className="text-xs text-muted-foreground font-mono">
                            {typeof q.languages === "string" ? q.languages : (q.languages ?? []).join(", ")}
                          </span>
                        </div>
                      </div>
                    </div>
                    <div className="flex gap-1.5 shrink-0 flex-wrap justify-end">
                      <Button
                        variant="ghost" size="sm"
                        onClick={() => void toggleExpand(q)}
                        disabled={expandLoading.has(q.id)}
                      >
                        {expandLoading.has(q.id)
                          ? <Loader2 className="w-3.5 h-3.5 animate-spin" />
                          : isExpanded ? <ChevronUp className="w-3.5 h-3.5" /> : <Eye className="w-3.5 h-3.5 mr-1" />}
                        {!expandLoading.has(q.id) && !isExpanded && <span className="text-xs">Preview</span>}
                      </Button>
                      <Button variant="outline" size="sm" onClick={() => void openEdit(q)}>
                        <Pencil className="w-3.5 h-3.5 mr-1" />Edit
                      </Button>
                      <Button
                        variant="outline" size="sm"
                        className="text-purple-600 border-purple-200 hover:bg-purple-50"
                        onClick={() => void validateQuestion(q)}
                        disabled={validating.has(q.id)}
                      >
                        {validating.has(q.id) ? <Loader2 className="w-3.5 h-3.5 mr-1 animate-spin" /> : <ShieldCheck className="w-3.5 h-3.5 mr-1" />}
                        Validate
                      </Button>
                      <Button
                        variant="outline" size="sm"
                        className="text-green-600 border-green-200 hover:bg-green-50"
                        onClick={() => void assignToAllCandidates(q)}
                        disabled={assigning.has(q.id)}
                      >
                        {assigning.has(q.id) ? <Loader2 className="w-3.5 h-3.5 mr-1 animate-spin" /> : <UserPlus className="w-3.5 h-3.5 mr-1" />}
                        Assign
                      </Button>
                      <Button
                        variant="ghost" size="sm"
                        className="text-red-500 hover:text-red-700 hover:bg-red-50"
                        onClick={() => void deleteQuestion(q.id, q.title)}
                      >
                        <Trash2 className="w-3.5 h-3.5" />
                      </Button>
                    </div>
                  </div>
                </CardHeader>

                {/* Validation Result */}
                {validationResults[q.id] && (
                  <CardContent className="pt-0 px-4 pb-3 border-t border-purple-100 bg-purple-50/30">
                    <div className="mt-2 space-y-1">
                      <div className="flex items-center gap-2 text-xs font-semibold">
                        {validationResults[q.id].valid
                          ? <><CheckCircle className="w-3.5 h-3.5 text-green-600" /><span className="text-green-700">Test Cases Valid</span></>
                          : <><AlertCircle className="w-3.5 h-3.5 text-red-500" /><span className="text-red-700">Issues Found</span></>
                        }
                        <span className="ml-auto text-muted-foreground">Coverage: {validationResults[q.id].coverage_score}%</span>
                      </div>
                      {validationResults[q.id].issues.length > 0 && (
                        <ul className="text-xs text-red-700 list-disc list-inside space-y-0.5">
                          {validationResults[q.id].issues.map((issue, i) => <li key={i}>{issue}</li>)}
                        </ul>
                      )}
                      {validationResults[q.id].suggestions.length > 0 && (
                        <ul className="text-xs text-blue-700 list-disc list-inside space-y-0.5">
                          {validationResults[q.id].suggestions.map((s, i) => <li key={i}>{s}</li>)}
                        </ul>
                      )}
                    </div>
                  </CardContent>
                )}

                {/* Assign Result */}
                {assignResults[q.id] && (
                  <CardContent className="pt-0 px-4 pb-3 border-t border-green-100 bg-green-50/30">
                    <div className={`flex items-center gap-2 text-xs mt-2 ${assignResults[q.id].ok ? "text-green-700" : "text-red-700"}`}>
                      {assignResults[q.id].ok ? <CheckCircle className="w-3.5 h-3.5 shrink-0" /> : <AlertCircle className="w-3.5 h-3.5 shrink-0" />}
                      <span>{assignResults[q.id].text}</span>
                    </div>
                  </CardContent>
                )}

                {/* Inline Preview */}
                {isExpanded && !isEditing && (
                  <CardContent className="pt-0 px-4 pb-4 border-t border-gray-100 mt-0">
                    <div className="mt-3 rounded-lg bg-gray-50 border border-gray-100 p-3 text-sm whitespace-pre-wrap leading-relaxed">
                      {stmt || <span className="text-muted-foreground italic">No statement saved yet.</span>}
                    </div>
                    {expandData?.sampleSolution && (
                      <div className="mt-3">
                        <p className="text-xs font-semibold text-muted-foreground mb-1 uppercase tracking-wide">Sample Solution</p>
                        <pre className="rounded-lg bg-slate-900 text-green-300 p-3 text-xs overflow-x-auto max-h-48">{expandData.sampleSolution}</pre>
                      </div>
                    )}
                    {expandData?.testCases && expandData.testCases.length > 0 && (
                      <div className="mt-3">
                        <p className="text-xs font-semibold text-muted-foreground mb-2 uppercase tracking-wide">
                          Test Cases ({expandData.testCases.length})
                        </p>
                        <div className="grid gap-1">
                          {expandData.testCases.slice(0, 6).map((tc, i) => (
                            <div key={i} className="flex items-center gap-3 text-xs font-mono bg-slate-50 rounded px-2 py-1.5 border border-slate-100">
                              <span className="text-slate-400 shrink-0">#{i + 1}</span>
                              <span className="text-blue-700 truncate">in: {tc.inputData ?? (tc as Record<string,string>).input}</span>
                              <span className="text-green-700 truncate">→ {tc.expectedOutput ?? (tc as Record<string,string>).expected_output}</span>
                              {(tc.hiddenCase || (tc as Record<string,boolean>).hidden) && (
                                <Badge variant="outline" className="ml-auto text-xs shrink-0">hidden</Badge>
                              )}
                            </div>
                          ))}
                        </div>
                      </div>
                    )}
                  </CardContent>
                )}

                {/* Inline Edit */}
                {isEditing && (
                  <CardContent className="pt-0 px-4 pb-4 border-t border-gray-100">
                    <div className="mt-3 space-y-3">
                      <div className="space-y-1">
                        <Label className="text-xs">Title</Label>
                        <Input value={editTitle} onChange={(e) => setEditTitle(e.target.value)} />
                      </div>
                      <div className="space-y-1">
                        <Label className="text-xs">Problem Statement</Label>
                        <textarea
                          className="w-full h-36 rounded-md border border-input bg-background px-3 py-2 text-sm resize-y"
                          value={editStatement}
                          onChange={(e) => setEditStatement(e.target.value)}
                        />
                      </div>
                      <div className="space-y-1">
                        <Label className="text-xs">Sample Solution (Java)</Label>
                        <textarea
                          className="w-full h-28 rounded-md border border-input bg-background px-3 py-2 text-sm font-mono resize-y"
                          value={editSolution}
                          onChange={(e) => setEditSolution(e.target.value)}
                        />
                      </div>
                      <div className="flex gap-2">
                        <Button onClick={saveEdit} disabled={editSaving}>
                          {editSaving ? <Loader2 className="w-4 h-4 mr-2 animate-spin" /> : <Save className="w-4 h-4 mr-2" />}
                          {editSaving ? "Saving…" : "Save & Publish"}
                        </Button>
                        <Button variant="ghost" onClick={() => setEditingId(null)}>
                          <X className="w-4 h-4 mr-1" />Cancel
                        </Button>
                      </div>
                    </div>
                  </CardContent>
                )}
              </Card>
            );
          })}
        </div>
      )}
    </div>
  );
}
