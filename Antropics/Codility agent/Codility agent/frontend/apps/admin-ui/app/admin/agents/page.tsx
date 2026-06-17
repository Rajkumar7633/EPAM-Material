"use client";

import { useState } from "react";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import {
  Loader2,
  Brain,
  User,
  Copy,
  Shield,
  TestTube,
  BarChart2,
  FileText,
  CheckCircle,
  AlertCircle,
  Zap,
} from "lucide-react";
import { AGENT_API_BASE } from "../../lib/api";

// ── helpers ───────────────────────────────────────────────────────────────────

async function callAgent(endpoint: string, body: object) {
  const res = await fetch(`${AGENT_API_BASE}${endpoint}`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(body),
  });
  if (!res.ok) {
    const err = await res.json().catch(() => ({}));
    throw new Error((err as { detail?: string }).detail ?? `${res.status}`);
  }
  return res.json();
}

function ResultBox({ result, error }: { result: unknown; error: string }) {
  if (error)
    return (
      <div className="flex items-start gap-2 p-3 rounded-lg bg-red-50 border border-red-200 text-red-700 text-sm mt-3">
        <AlertCircle className="w-4 h-4 mt-0.5 shrink-0" />
        <pre className="whitespace-pre-wrap break-all font-mono text-xs">{error}</pre>
      </div>
    );
  if (!result) return null;
  return (
    <div className="mt-3 rounded-lg bg-slate-50 border border-slate-200 overflow-hidden">
      <div className="flex items-center gap-2 px-3 py-2 bg-slate-100 border-b border-slate-200">
        <CheckCircle className="w-4 h-4 text-green-600" />
        <span className="text-xs font-semibold text-slate-600">Agent Response</span>
      </div>
      <pre className="p-3 text-xs text-slate-800 whitespace-pre-wrap break-all overflow-x-auto max-h-96 overflow-y-auto">
        {JSON.stringify(result, null, 2)}
      </pre>
    </div>
  );
}

function AgentCard({
  title,
  description,
  icon: Icon,
  color,
  children,
}: {
  title: string;
  description: string;
  icon: React.ElementType;
  color: string;
  children: React.ReactNode;
}) {
  return (
    <Card className="border-0 shadow-sm">
      <CardHeader className="pb-3">
        <div className="flex items-center gap-3">
          <div className={`p-2 rounded-lg ${color}`}>
            <Icon className="w-5 h-5 text-white" />
          </div>
          <div>
            <CardTitle className="text-base">{title}</CardTitle>
            <CardDescription className="text-xs">{description}</CardDescription>
          </div>
        </div>
      </CardHeader>
      <CardContent>{children}</CardContent>
    </Card>
  );
}

// ── Agent panels ──────────────────────────────────────────────────────────────

function QuestionGenAgent() {
  const [topic, setTopic] = useState("Arrays");
  const [subtopic, setSubtopic] = useState("");
  const [difficulty, setDifficulty] = useState("Medium");
  const [count, setCount] = useState(2);
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState<unknown>(null);
  const [error, setError] = useState("");

  const run = async () => {
    setLoading(true); setResult(null); setError("");
    try {
      const r = await callAgent("/generate-questions", { topic, subtopic, difficulty, count, include_test_cases: true });
      setResult(r);
    } catch (e) { setError(String(e)); }
    finally { setLoading(false); }
  };

  return (
    <AgentCard title="Question Generator" description="Generate coding problems with test cases using AI" icon={Brain} color="bg-blue-500">
      <div className="grid grid-cols-2 gap-3">
        <div className="space-y-1.5">
          <Label className="text-xs">Topic</Label>
          <Input value={topic} onChange={(e) => setTopic(e.target.value)} placeholder="Arrays, Trees, DP…" />
        </div>
        <div className="space-y-1.5">
          <Label className="text-xs">Subtopic (optional)</Label>
          <Input value={subtopic} onChange={(e) => setSubtopic(e.target.value)} placeholder="Two pointers…" />
        </div>
        <div className="space-y-1.5">
          <Label className="text-xs">Difficulty</Label>
          <Select value={difficulty} onValueChange={setDifficulty}>
            <SelectTrigger><SelectValue /></SelectTrigger>
            <SelectContent>
              <SelectItem value="Easy">Easy</SelectItem>
              <SelectItem value="Medium">Medium</SelectItem>
              <SelectItem value="Hard">Hard</SelectItem>
            </SelectContent>
          </Select>
        </div>
        <div className="space-y-1.5">
          <Label className="text-xs">Count (1-10)</Label>
          <Input type="number" min={1} max={10} value={count} onChange={(e) => setCount(Number(e.target.value))} />
        </div>
      </div>
      <Button className="mt-3 w-full" onClick={run} disabled={loading}>
        {loading ? <Loader2 className="w-4 h-4 mr-2 animate-spin" /> : <Zap className="w-4 h-4 mr-2" />}
        {loading ? "Generating…" : "Generate Questions"}
      </Button>
      <ResultBox result={result} error={error} />
    </AgentCard>
  );
}

function CandidateSummaryAgent() {
  const [candidateId, setCandidateId] = useState("");
  const [score, setScore] = useState(75);
  const [attempts, setAttempts] = useState(3);
  const [passed, setPassed] = useState(8);
  const [total, setTotal] = useState(10);
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState<unknown>(null);
  const [error, setError] = useState("");

  const run = async () => {
    setLoading(true); setResult(null); setError("");
    try {
      const r = await callAgent("/generate-candidate-summary", {
        candidate_id: candidateId || "anon",
        score,
        attempts,
        passed_cases: passed,
        total_cases: total,
      });
      setResult(r);
    } catch (e) { setError(String(e)); }
    finally { setLoading(false); }
  };

  return (
    <AgentCard title="Candidate Summary" description="AI-written performance assessment for a candidate" icon={User} color="bg-green-500">
      <div className="grid grid-cols-2 gap-3">
        <div className="col-span-2 space-y-1.5">
          <Label className="text-xs">Candidate ID / Email</Label>
          <Input value={candidateId} onChange={(e) => setCandidateId(e.target.value)} placeholder="candidate@email.com or session-id" />
        </div>
        <div className="space-y-1.5">
          <Label className="text-xs">Score (%)</Label>
          <Input type="number" min={0} max={100} value={score} onChange={(e) => setScore(Number(e.target.value))} />
        </div>
        <div className="space-y-1.5">
          <Label className="text-xs">Attempts</Label>
          <Input type="number" min={0} value={attempts} onChange={(e) => setAttempts(Number(e.target.value))} />
        </div>
        <div className="space-y-1.5">
          <Label className="text-xs">Passed cases</Label>
          <Input type="number" min={0} value={passed} onChange={(e) => setPassed(Number(e.target.value))} />
        </div>
        <div className="space-y-1.5">
          <Label className="text-xs">Total cases</Label>
          <Input type="number" min={0} value={total} onChange={(e) => setTotal(Number(e.target.value))} />
        </div>
      </div>
      <Button className="mt-3 w-full" onClick={run} disabled={loading}>
        {loading ? <Loader2 className="w-4 h-4 mr-2 animate-spin" /> : <Zap className="w-4 h-4 mr-2" />}
        {loading ? "Generating…" : "Generate Summary"}
      </Button>
      <ResultBox result={result} error={error} />
    </AgentCard>
  );
}

function PlagiarismAgent() {
  const [solA, setSolA] = useState("");
  const [solB, setSolB] = useState("");
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState<unknown>(null);
  const [error, setError] = useState("");

  const run = async () => {
    setLoading(true); setResult(null); setError("");
    try {
      const r = await callAgent("/detect-plagiarism", { submission_a: solA, submission_b: solB });
      setResult(r);
    } catch (e) { setError(String(e)); }
    finally { setLoading(false); }
  };

  return (
    <AgentCard title="Plagiarism Detector" description="Compare two Java submissions for code similarity" icon={Copy} color="bg-red-500">
      <div className="grid grid-cols-2 gap-3">
        <div className="space-y-1.5">
          <Label className="text-xs">Solution A (Java code)</Label>
          <textarea
            className="w-full h-36 rounded-md border border-input bg-background px-3 py-2 text-sm font-mono resize-y"
            placeholder="public class Solution { ... }"
            value={solA}
            onChange={(e) => setSolA(e.target.value)}
          />
        </div>
        <div className="space-y-1.5">
          <Label className="text-xs">Solution B (Java code)</Label>
          <textarea
            className="w-full h-36 rounded-md border border-input bg-background px-3 py-2 text-sm font-mono resize-y"
            placeholder="public class Solution { ... }"
            value={solB}
            onChange={(e) => setSolB(e.target.value)}
          />
        </div>
      </div>
      <Button className="mt-3 w-full" onClick={run} disabled={loading || !solA || !solB}>
        {loading ? <Loader2 className="w-4 h-4 mr-2 animate-spin" /> : <Zap className="w-4 h-4 mr-2" />}
        {loading ? "Analyzing…" : "Detect Plagiarism"}
      </Button>
      <ResultBox result={result} error={error} />
    </AgentCard>
  );
}

function ProctoringRiskAgent() {
  const [sessionId, setSessionId] = useState("");
  const [eventsText, setEventsText] = useState("TAB_SWITCH\nCOPY_ATTEMPT\nWINDOW_BLUR");
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState<unknown>(null);
  const [error, setError] = useState("");

  const run = async () => {
    setLoading(true); setResult(null); setError("");
    try {
      const events = eventsText.split("\n").map((l) => l.trim()).filter(Boolean);
      const r = await callAgent("/evaluate-proctoring-risk", {
        session_id: sessionId || "session-demo",
        events,
      });
      setResult(r);
    } catch (e) { setError(String(e)); }
    finally { setLoading(false); }
  };

  return (
    <AgentCard title="Proctoring Risk" description="Evaluate suspicious activity risk from session events" icon={Shield} color="bg-amber-500">
      <div className="space-y-3">
        <div className="space-y-1.5">
          <Label className="text-xs">Session ID</Label>
          <Input value={sessionId} onChange={(e) => setSessionId(e.target.value)} placeholder="session-uuid or candidate email" />
        </div>
        <div className="space-y-1.5">
          <Label className="text-xs">Events (one per line)</Label>
          <textarea
            className="w-full h-28 rounded-md border border-input bg-background px-3 py-2 text-sm font-mono resize-y"
            placeholder={"TAB_SWITCH\nCOPY_ATTEMPT\nWINDOW_BLUR"}
            value={eventsText}
            onChange={(e) => setEventsText(e.target.value)}
          />
        </div>
      </div>
      <Button className="mt-3 w-full" onClick={run} disabled={loading}>
        {loading ? <Loader2 className="w-4 h-4 mr-2 animate-spin" /> : <Zap className="w-4 h-4 mr-2" />}
        {loading ? "Evaluating…" : "Evaluate Risk"}
      </Button>
      <ResultBox result={result} error={error} />
    </AgentCard>
  );
}

function TestCaseGenAgent() {
  const [statement, setStatement] = useState("");
  const [solution, setSolution] = useState("");
  const [count, setCount] = useState(10);
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState<unknown>(null);
  const [error, setError] = useState("");

  const run = async () => {
    setLoading(true); setResult(null); setError("");
    try {
      const r = await callAgent("/generate-test-cases", {
        problem_statement: statement,
        sample_solution: solution,
        count,
      });
      setResult(r);
    } catch (e) { setError(String(e)); }
    finally { setLoading(false); }
  };

  return (
    <AgentCard title="Test Case Generator" description="Generate comprehensive test cases for a coding problem" icon={TestTube} color="bg-purple-500">
      <div className="space-y-3">
        <div className="space-y-1.5">
          <Label className="text-xs">Problem Statement</Label>
          <textarea
            className="w-full h-24 rounded-md border border-input bg-background px-3 py-2 text-sm resize-y"
            placeholder="Given an array of integers, return indices of the two numbers that sum to target…"
            value={statement}
            onChange={(e) => setStatement(e.target.value)}
          />
        </div>
        <div className="space-y-1.5">
          <Label className="text-xs">Sample Solution (Java)</Label>
          <textarea
            className="w-full h-24 rounded-md border border-input bg-background px-3 py-2 text-sm font-mono resize-y"
            placeholder="public int[] twoSum(int[] nums, int target) { ... }"
            value={solution}
            onChange={(e) => setSolution(e.target.value)}
          />
        </div>
        <div className="space-y-1.5">
          <Label className="text-xs">Count</Label>
          <Input type="number" min={1} max={30} value={count} onChange={(e) => setCount(Number(e.target.value))} className="w-24" />
        </div>
      </div>
      <Button className="mt-3 w-full" onClick={run} disabled={loading || !statement}>
        {loading ? <Loader2 className="w-4 h-4 mr-2 animate-spin" /> : <Zap className="w-4 h-4 mr-2" />}
        {loading ? "Generating…" : "Generate Test Cases"}
      </Button>
      <ResultBox result={result} error={error} />
    </AgentCard>
  );
}

function DifficultyAgent() {
  const [statement, setStatement] = useState("");
  const [currentDifficulty, setCurrentDifficulty] = useState("Medium");
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState<unknown>(null);
  const [error, setError] = useState("");

  const run = async () => {
    setLoading(true); setResult(null); setError("");
    try {
      const r = await callAgent("/calibrate-difficulty", {
        problem_statement: statement,
        current_difficulty: currentDifficulty,
      });
      setResult(r);
    } catch (e) { setError(String(e)); }
    finally { setLoading(false); }
  };

  return (
    <AgentCard title="Difficulty Calibrator" description="AI verifies or corrects the difficulty tag for a problem" icon={BarChart2} color="bg-indigo-500">
      <div className="space-y-3">
        <div className="space-y-1.5">
          <Label className="text-xs">Problem Statement</Label>
          <textarea
            className="w-full h-28 rounded-md border border-input bg-background px-3 py-2 text-sm resize-y"
            placeholder="Paste the full problem statement here…"
            value={statement}
            onChange={(e) => setStatement(e.target.value)}
          />
        </div>
        <div className="space-y-1.5">
          <Label className="text-xs">Current tagged difficulty</Label>
          <Select value={currentDifficulty} onValueChange={setCurrentDifficulty}>
            <SelectTrigger className="w-40"><SelectValue /></SelectTrigger>
            <SelectContent>
              <SelectItem value="Easy">Easy</SelectItem>
              <SelectItem value="Medium">Medium</SelectItem>
              <SelectItem value="Hard">Hard</SelectItem>
            </SelectContent>
          </Select>
        </div>
      </div>
      <Button className="mt-3 w-full" onClick={run} disabled={loading || !statement}>
        {loading ? <Loader2 className="w-4 h-4 mr-2 animate-spin" /> : <Zap className="w-4 h-4 mr-2" />}
        {loading ? "Calibrating…" : "Calibrate Difficulty"}
      </Button>
      <ResultBox result={result} error={error} />
    </AgentCard>
  );
}

function ReportAgent() {
  const [candidateId, setCandidateId] = useState("");
  const [score, setScore] = useState(75);
  const [riskScore, setRiskScore] = useState(20);
  const [summary, setSummary] = useState("");
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState<unknown>(null);
  const [error, setError] = useState("");

  const run = async () => {
    setLoading(true); setResult(null); setError("");
    try {
      const r = await callAgent("/generate-candidate-report", {
        candidate_id: candidateId || "anon",
        score,
        risk_score: riskScore,
        summary: summary || `Candidate scored ${score}%`,
      });
      setResult(r);
    } catch (e) { setError(String(e)); }
    finally { setLoading(false); }
  };

  return (
    <AgentCard title="Hiring Report" description="Generate a full hiring recommendation report" icon={FileText} color="bg-teal-500">
      <div className="grid grid-cols-2 gap-3">
        <div className="col-span-2 space-y-1.5">
          <Label className="text-xs">Candidate ID / Email</Label>
          <Input value={candidateId} onChange={(e) => setCandidateId(e.target.value)} placeholder="candidate@email.com" />
        </div>
        <div className="space-y-1.5">
          <Label className="text-xs">Score (%)</Label>
          <Input type="number" min={0} max={100} value={score} onChange={(e) => setScore(Number(e.target.value))} />
        </div>
        <div className="space-y-1.5">
          <Label className="text-xs">Risk Score (0-100)</Label>
          <Input type="number" min={0} max={100} value={riskScore} onChange={(e) => setRiskScore(Number(e.target.value))} />
        </div>
        <div className="col-span-2 space-y-1.5">
          <Label className="text-xs">Performance Summary</Label>
          <textarea
            className="w-full h-20 rounded-md border border-input bg-background px-3 py-2 text-sm resize-y"
            placeholder="Optional — paste the candidate summary here for a richer report"
            value={summary}
            onChange={(e) => setSummary(e.target.value)}
          />
        </div>
      </div>
      <Button className="mt-3 w-full" onClick={run} disabled={loading}>
        {loading ? <Loader2 className="w-4 h-4 mr-2 animate-spin" /> : <Zap className="w-4 h-4 mr-2" />}
        {loading ? "Generating…" : "Generate Report"}
      </Button>
      <ResultBox result={result} error={error} />
    </AgentCard>
  );
}

function ValidateTestCasesAgent() {
  const [statement, setStatement] = useState("");
  const [testCasesJson, setTestCasesJson] = useState(
    JSON.stringify([{ input: "1 2", expected_output: "3", hidden: false }], null, 2)
  );
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState<unknown>(null);
  const [error, setError] = useState("");

  const run = async () => {
    setLoading(true); setResult(null); setError("");
    try {
      let test_cases: object[];
      try { test_cases = JSON.parse(testCasesJson) as object[]; }
      catch { setError("Invalid JSON in test cases field."); setLoading(false); return; }
      const r = await callAgent("/validate-test-cases", { problem_statement: statement, test_cases });
      setResult(r);
    } catch (e) { setError(String(e)); }
    finally { setLoading(false); }
  };

  return (
    <AgentCard title="Test Case Validator" description="AI checks your test cases for coverage and correctness" icon={CheckCircle} color="bg-pink-500">
      <div className="space-y-3">
        <div className="space-y-1.5">
          <Label className="text-xs">Problem Statement</Label>
          <textarea
            className="w-full h-24 rounded-md border border-input bg-background px-3 py-2 text-sm resize-y"
            placeholder="Describe the problem…"
            value={statement}
            onChange={(e) => setStatement(e.target.value)}
          />
        </div>
        <div className="space-y-1.5">
          <Label className="text-xs">Test Cases (JSON array)</Label>
          <textarea
            className="w-full h-32 rounded-md border border-input bg-background px-3 py-2 text-sm font-mono resize-y"
            value={testCasesJson}
            onChange={(e) => setTestCasesJson(e.target.value)}
          />
        </div>
      </div>
      <Button className="mt-3 w-full" onClick={run} disabled={loading || !statement}>
        {loading ? <Loader2 className="w-4 h-4 mr-2 animate-spin" /> : <Zap className="w-4 h-4 mr-2" />}
        {loading ? "Validating…" : "Validate Test Cases"}
      </Button>
      <ResultBox result={result} error={error} />
    </AgentCard>
  );
}

// ── Health check ──────────────────────────────────────────────────────────────
function AgentHealth() {
  const [health, setHealth] = useState<Record<string, unknown> | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const check = async () => {
    setLoading(true); setError(""); setHealth(null);
    try {
      const r = await fetch(`${AGENT_API_BASE}/health`);
      if (!r.ok) throw new Error(`HTTP ${r.status}`);
      const data = (await r.json()) as Record<string, unknown>;
      setHealth(data);
    } catch (e) { setError(String(e)); }
    finally { setLoading(false); }
  };

  return (
    <Card className="border-0 shadow-sm mb-4">
      <CardContent className="p-4 flex flex-wrap items-center gap-4">
        <div className="flex items-center gap-2">
          <Brain className="w-5 h-5 text-blue-600" />
          <span className="font-semibold text-sm">AI Agent Service</span>
          <Badge variant="outline" className="text-xs">{AGENT_API_BASE}</Badge>
        </div>
        <Button size="sm" variant="outline" onClick={check} disabled={loading}>
          {loading ? <Loader2 className="w-3.5 h-3.5 mr-1 animate-spin" /> : null}
          Check Health
        </Button>
        {health && (
          <div className="flex flex-wrap gap-2">
            <Badge className="bg-green-100 text-green-800 border-green-200">
              {String(health.status)} · {String(health.provider)}
            </Badge>
            {Object.entries((health.providers_available ?? {}) as Record<string, boolean>).map(([k, v]) => (
              <Badge key={k} variant="outline" className={v ? "text-green-700" : "text-gray-400"}>
                {k}: {v ? "✓" : "✗"}
              </Badge>
            ))}
          </div>
        )}
        {error && <span className="text-red-600 text-sm">{error}</span>}
      </CardContent>
    </Card>
  );
}

// ── Question Lab ──────────────────────────────────────────────────────────────

function QuestionLab() {
  const [title, setTitle] = useState("");
  const [statement, setStatement] = useState("");
  const [difficulty, setDifficulty] = useState("Medium");
  const [testCasesJson, setTestCasesJson] = useState(
    JSON.stringify([{ input: "", expected_output: "", hidden: false }], null, 2)
  );
  const [results, setResults] = useState<Record<string, { data: unknown; error: string; loading: boolean }>>({});

  const runAgent = async (key: string, endpoint: string, body: object) => {
    setResults((p) => ({ ...p, [key]: { data: null, error: "", loading: true } }));
    try {
      const r = await callAgent(endpoint, body);
      setResults((p) => ({ ...p, [key]: { data: r, error: "", loading: false } }));
    } catch (e) {
      setResults((p) => ({ ...p, [key]: { data: null, error: String(e), loading: false } }));
    }
  };

  const getTestCases = () => {
    try { return JSON.parse(testCasesJson) as object[]; } catch { return []; }
  };

  const actions = [
    {
      key: "validate",
      label: "Validate Test Cases",
      color: "bg-purple-600 hover:bg-purple-700",
      run: () => runAgent("validate", "/validate-test-cases", { problem_statement: statement, test_cases: getTestCases() }),
    },
    {
      key: "generate_tc",
      label: "Generate Test Cases",
      color: "bg-blue-600 hover:bg-blue-700",
      run: () => runAgent("generate_tc", "/generate-test-cases", { problem_statement: statement, sample_solution: "", count: 5 }),
    },
    {
      key: "difficulty",
      label: "Calibrate Difficulty",
      color: "bg-amber-600 hover:bg-amber-700",
      run: () => runAgent("difficulty", "/calibrate-difficulty", { problem_statement: statement, current_difficulty: difficulty }),
    },
    {
      key: "plagiarism",
      label: "Check Plagiarism",
      color: "bg-red-600 hover:bg-red-700",
      run: () => runAgent("plagiarism", "/detect-plagiarism", { code: statement, candidate_id: title || "lab-test" }),
    },
  ];

  return (
    <Card className="border-0 shadow-sm">
      <CardHeader className="pb-3">
        <div className="flex items-center gap-3">
          <div className="p-2 rounded-lg bg-gradient-to-br from-blue-500 to-purple-600">
            <Zap className="w-5 h-5 text-white" />
          </div>
          <div>
            <CardTitle className="text-base">Question Lab</CardTitle>
            <CardDescription className="text-xs">Paste any question and run all AI agents on it dynamically</CardDescription>
          </div>
        </div>
      </CardHeader>
      <CardContent className="space-y-4">
        <div className="grid grid-cols-2 gap-3">
          <div className="space-y-1.5">
            <Label className="text-xs">Question Title</Label>
            <Input value={title} onChange={(e) => setTitle(e.target.value)} placeholder="e.g. Two Sum" />
          </div>
          <div className="space-y-1.5">
            <Label className="text-xs">Current Difficulty</Label>
            <select
              value={difficulty}
              onChange={(e) => setDifficulty(e.target.value)}
              className="flex h-10 w-full rounded-md border border-input bg-background px-3 py-2 text-sm"
            >
              <option>Easy</option><option>Medium</option><option>Hard</option>
            </select>
          </div>
        </div>

        <div className="space-y-1.5">
          <Label className="text-xs">Problem Statement *</Label>
          <textarea
            className="w-full h-32 rounded-md border border-input bg-background px-3 py-2 text-sm resize-y font-sans"
            placeholder="Paste or type the full problem statement here…"
            value={statement}
            onChange={(e) => setStatement(e.target.value)}
          />
        </div>

        <div className="space-y-1.5">
          <Label className="text-xs">Test Cases (JSON array)</Label>
          <textarea
            className="w-full h-28 rounded-md border border-input bg-background px-3 py-2 text-xs resize-y font-mono"
            value={testCasesJson}
            onChange={(e) => setTestCasesJson(e.target.value)}
          />
        </div>

        <div className="flex flex-wrap gap-2">
          {actions.map((a) => (
            <Button
              key={a.key}
              size="sm"
              className={`text-white ${a.color}`}
              disabled={!statement.trim() || results[a.key]?.loading}
              onClick={a.run}
            >
              {results[a.key]?.loading
                ? <Loader2 className="w-3.5 h-3.5 mr-1.5 animate-spin" />
                : <Zap className="w-3.5 h-3.5 mr-1.5" />}
              {a.label}
            </Button>
          ))}
        </div>

        {/* Results per agent */}
        {actions.map((a) => {
          const r = results[a.key];
          if (!r || (!r.data && !r.error)) return null;
          return (
            <div key={a.key} className="rounded-lg border overflow-hidden">
              <div className="flex items-center gap-2 px-3 py-2 bg-slate-100 border-b text-xs font-semibold text-slate-600">
                {r.error ? <AlertCircle className="w-3.5 h-3.5 text-red-500" /> : <CheckCircle className="w-3.5 h-3.5 text-green-600" />}
                {a.label} Result
              </div>
              {r.error
                ? <div className="p-3 text-xs text-red-700 bg-red-50">{r.error}</div>
                : <pre className="p-3 text-xs text-slate-800 whitespace-pre-wrap break-all overflow-x-auto max-h-60 overflow-y-auto bg-slate-50">
                    {JSON.stringify(r.data, null, 2)}
                  </pre>
              }
            </div>
          );
        })}
      </CardContent>
    </Card>
  );
}

// ── Page ──────────────────────────────────────────────────────────────────────

export default function AgentsPage() {
  return (
    <div className="p-6 space-y-4">
      <div>
        <h1 className="text-2xl font-bold">AI Agents</h1>
        <p className="text-sm text-muted-foreground">
          All 8 agents powered by Groq (llama-3.3-70b) with Gemini fallback
        </p>
      </div>

      <AgentHealth />

      <Tabs defaultValue="lab" className="space-y-4">
        <TabsList className="flex-wrap h-auto gap-1">
          <TabsTrigger value="lab" className="font-semibold">⚡ Question Lab</TabsTrigger>
          <TabsTrigger value="questions">Question Gen</TabsTrigger>
          <TabsTrigger value="summary">Candidate Summary</TabsTrigger>
          <TabsTrigger value="report">Hiring Report</TabsTrigger>
          <TabsTrigger value="plagiarism">Plagiarism</TabsTrigger>
          <TabsTrigger value="proctoring">Proctoring Risk</TabsTrigger>
          <TabsTrigger value="testcases">Test Cases</TabsTrigger>
          <TabsTrigger value="validate">Validate Cases</TabsTrigger>
          <TabsTrigger value="difficulty">Difficulty</TabsTrigger>
        </TabsList>

        <TabsContent value="lab"><QuestionLab /></TabsContent>
        <TabsContent value="questions"><QuestionGenAgent /></TabsContent>
        <TabsContent value="summary"><CandidateSummaryAgent /></TabsContent>
        <TabsContent value="report"><ReportAgent /></TabsContent>
        <TabsContent value="plagiarism"><PlagiarismAgent /></TabsContent>
        <TabsContent value="proctoring"><ProctoringRiskAgent /></TabsContent>
        <TabsContent value="testcases"><TestCaseGenAgent /></TabsContent>
        <TabsContent value="validate"><ValidateTestCasesAgent /></TabsContent>
        <TabsContent value="difficulty"><DifficultyAgent /></TabsContent>
      </Tabs>
    </div>
  );
}
