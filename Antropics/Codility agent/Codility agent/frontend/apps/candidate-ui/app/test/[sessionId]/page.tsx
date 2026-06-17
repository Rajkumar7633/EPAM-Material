"use client";

import { useCallback, useEffect, useRef, useState } from "react";
import dynamic from "next/dynamic";
import { useParams, useRouter } from "next/navigation";
import {
  AlertTriangle,
  Camera,
  CameraOff,
  CheckCircle2,
  ChevronRight,
  Clock,
  Eye,
  EyeOff,
  Lock,
  Play,
  Send,
  ShieldAlert,
  XCircle,
} from "lucide-react";
import clsx from "clsx";
import { apiUrl } from "@/lib/api";

const Editor = dynamic(() => import("@monaco-editor/react"), { ssr: false });

// ── Types ────────────────────────────────────────────────────────────────────

type SampleCase = { inputData: string; expectedOutput: string };

type CaseResult = {
  index: number;
  inputData: string;
  expectedOutput: string;
  actualOutput: string;
  passed: boolean;
  error?: string;
};

type RunStatus = "idle" | "running" | "done" | "error";

// ── Helpers ───────────────────────────────────────────────────────────────────

function formatTime(total: number) {
  const m = Math.floor(total / 60);
  const s = total % 60;
  return `${m.toString().padStart(2, "0")}:${s.toString().padStart(2, "0")}`;
}

function parseStatement(raw: string): { description: string; examples: string[]; constraints: string } {
  const exampleIdx = raw.search(/example[s]?\s*[:\n]/i);
  const constraintIdx = raw.search(/constraint[s]?\s*[:\n]/i);

  let description = raw;
  let examplesRaw = "";
  let constraints = "";

  if (constraintIdx > -1) {
    constraints = raw.slice(constraintIdx).replace(/^constraints?\s*[:\n]/i, "").trim();
    description = raw.slice(0, constraintIdx);
  }
  if (exampleIdx > -1) {
    examplesRaw = description.slice(exampleIdx).replace(/^examples?\s*[:\n]/i, "").trim();
    description = description.slice(0, exampleIdx);
  }

  const examples = examplesRaw ? examplesRaw.split(/\n\s*\n/).filter(Boolean) : [];
  return { description: description.trim(), examples, constraints };
}

// ── Main Component ────────────────────────────────────────────────────────────

export default function CandidateTestPage() {
  const router = useRouter();
  const { sessionId } = useParams<{ sessionId: string }>();

  // ── Session / question state
  const [secondsLeft, setSecondsLeft] = useState(60 * 60);
  const [questionId, setQuestionId] = useState("1");
  const [problemTitle, setProblemTitle] = useState("Loading…");
  const [problemStatement, setProblemStatement] = useState("");
  const [sampleCases, setSampleCases] = useState<SampleCase[]>([]);
  const [hiddenCaseCount, setHiddenCaseCount] = useState(0);
  const [allowedLanguages, setAllowedLanguages] = useState<string[]>(["java"]);
  const [selectedLanguage, setSelectedLanguage] = useState("java");
  const [code, setCode] = useState(DEFAULT_JAVA);
  const [submitted, setSubmitted] = useState(false);
  const [loadingQuestion, setLoadingQuestion] = useState(true);
  const [apiError, setApiError] = useState<string | null>(null);

  // ── UI state
  const [activeTab, setActiveTab] = useState<"description" | "testcases">("description");
  const [runStatus, setRunStatus] = useState<RunStatus>("idle");
  const [runResults, setRunResults] = useState<CaseResult[] | null>(null);
  const [runMessage, setRunMessage] = useState("");

  // ── Proctoring state
  const [cameraStatus, setCameraStatus] = useState<"checking" | "granted" | "blocked">("checking");
  const [violations, setViolations] = useState(0);
  const [showViolationOverlay, setShowViolationOverlay] = useState(false);
  const [violationText, setViolationText] = useState("");
  const tabSwitchCount = useRef(0);
  const focusLossCount = useRef(0);
  const codeLoadedRef = useRef(false);

  // ── Proctoring helper
  const sendProctoringEvent = useCallback(
    async (eventType: string, riskScore: number, details: string) => {
      try {
        const res = await fetch(apiUrl(`/api/candidate/sessions/${sessionId}/proctoring`), {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ eventType, riskScore, details }),
        });
        const data = await res.json().catch(() => ({}));
        if (data?.autoSubmitted) {
          setSubmitted(true);
          setRunMessage("Auto-submitted: proctoring violation threshold reached.");
        }
      } catch { /* ignore */ }
    },
    [sessionId]
  );

  const logViolation = useCallback(
    (message: string, eventType: string, risk: number) => {
      setViolations((v) => v + 1);
      setViolationText(message);
      setShowViolationOverlay(true);
      void sendProctoringEvent(eventType, risk, message);
    },
    [sendProctoringEvent]
  );

  // ── Security: block dev tools shortcuts & right-click
  useEffect(() => {
    if (submitted) return;

    const onKey = (e: KeyboardEvent) => {
      const forbidden =
        e.key === "F12" ||
        (e.ctrlKey && e.shiftKey && (e.key === "I" || e.key === "J" || e.key === "C")) ||
        (e.ctrlKey && e.key === "u");
      if (forbidden) {
        e.preventDefault();
        e.stopPropagation();
        logViolation("Developer tools shortcut detected. This action has been logged.", "DEV_TOOLS_ATTEMPT", 60);
      }
    };

    const onContext = (e: MouseEvent) => {
      e.preventDefault();
      logViolation("Right-click is disabled during the assessment.", "RIGHT_CLICK", 20);
    };

    window.addEventListener("keydown", onKey, true);
    document.addEventListener("contextmenu", onContext);
    return () => {
      window.removeEventListener("keydown", onKey, true);
      document.removeEventListener("contextmenu", onContext);
    };
  }, [submitted, logViolation]);

  // ── Security: tab switching & focus loss
  useEffect(() => {
    if (submitted) return;
    const onVis = () => {
      if (document.hidden) {
        tabSwitchCount.current += 1;
        logViolation(
          `Tab/window switch detected (count: ${tabSwitchCount.current}). Please stay on this page.`,
          "TAB_SWITCH",
          Math.min(100, 20 + tabSwitchCount.current * 20)
        );
      }
    };
    const onBlur = () => {
      focusLossCount.current += 1;
      void sendProctoringEvent(
        "FOCUS_LOSS",
        Math.min(100, 15 + focusLossCount.current * 15),
        `focusLossCount=${focusLossCount.current}`
      );
    };
    document.addEventListener("visibilitychange", onVis);
    window.addEventListener("blur", onBlur);
    return () => {
      document.removeEventListener("visibilitychange", onVis);
      window.removeEventListener("blur", onBlur);
    };
  }, [submitted, logViolation, sendProctoringEvent]);

  // ── Security: fullscreen exit
  useEffect(() => {
    if (submitted) return;
    const onFs = () => {
      if (!document.fullscreenElement) {
        logViolation("Fullscreen exited. Please stay in fullscreen mode.", "FULLSCREEN_EXIT", 70);
      }
    };
    document.addEventListener("fullscreenchange", onFs);
    return () => document.removeEventListener("fullscreenchange", onFs);
  }, [submitted, logViolation]);

  // ── Camera init
  useEffect(() => {
    if (submitted) return;
    navigator.mediaDevices
      .getUserMedia({ video: true, audio: false })
      .then((stream) => {
        setCameraStatus("granted");
        stream.getTracks().forEach((t) => t.stop());
      })
      .catch(() => {
        setCameraStatus("blocked");
        void sendProctoringEvent("CAMERA_BLOCKED", 85, "Camera permission denied");
      });
  }, [submitted, sendProctoringEvent]);

  // ── Session start
  useEffect(() => {
    fetch(apiUrl(`/api/candidate/sessions/${sessionId}/start`), { method: "POST" })
      .then(async (r) => {
        if (!r.ok) throw new Error(`HTTP ${r.status}`);
        return r.json();
      })
      .then((data) => {
        if (data?.submitted) {
          router.replace(`/results/${sessionId}`);
          return;
        }
        const q = data?.questionId != null ? String(data.questionId) : "1";
        setQuestionId(q);
        const duration = Number(data?.durationSeconds ?? 3600);
        const startedAt = data?.startedAt ? new Date(data.startedAt).getTime() : Date.now();
        const elapsed = Math.max(0, Math.floor((Date.now() - startedAt) / 1000));
        setSecondsLeft(Math.max(0, duration - elapsed));
        // Track this session in localStorage so the dashboard can show it
        try {
          const stored: string[] = JSON.parse(localStorage.getItem("codeval_my_sessions") ?? "[]");
          if (!stored.includes(sessionId)) {
            stored.push(sessionId);
            localStorage.setItem("codeval_my_sessions", JSON.stringify(stored));
          }
        } catch { /* ignore */ }
        // Request fullscreen on first start
        if (!document.fullscreenElement) {
          document.documentElement.requestFullscreen().catch(() => null);
        }
      })
      .catch((err) => {
        setApiError(`Session start failed: ${String(err)}`);
      });
  }, [sessionId]);

  // ── Load saved code
  useEffect(() => {
    fetch(apiUrl(`/api/candidate/sessions/${sessionId}/code`))
      .then((r) => (r.ok ? r.json() : null))
      .then((data) => {
        if (data?.sourceCode) {
          setCode(data.sourceCode);
          codeLoadedRef.current = true;
        }
        if (data?.submitted) setSubmitted(true);
      })
      .catch(() => null);
  }, [sessionId]);

  // ── Load question
  useEffect(() => {
    setLoadingQuestion(true);
    fetch(apiUrl(`/api/test-management/questions/${questionId}/candidate`))
      .then(async (r) => {
        if (!r.ok) throw new Error(`HTTP ${r.status}`);
        return r.json();
      })
      .then((data) => {
        setProblemTitle(data?.title ?? "Coding Question");
        setProblemStatement((data?.statement ?? "").trim());
        setSampleCases(Array.isArray(data?.sampleTestCases) ? data.sampleTestCases : []);
        setHiddenCaseCount(Number(data?.hiddenTestCaseCount ?? 0));
        // Handle both string ("java,python") and array (["java","python"]) formats, normalize to lowercase
        const rawLangs = data?.languages;
        let langs: string[] = [];
        if (Array.isArray(rawLangs)) {
          langs = rawLangs.map((l: unknown) => String(l).toLowerCase().trim()).filter(Boolean);
        } else if (typeof rawLangs === "string" && rawLangs.trim()) {
          langs = rawLangs.split(/[,\s]+/).map((l: string) => l.toLowerCase().trim()).filter(Boolean);
        }
        if (langs.length === 0) langs = ["java"];
        setAllowedLanguages(langs);
        const firstLang = langs[0];
        setSelectedLanguage(firstLang);
        if (!codeLoadedRef.current) setCode(getDefaultCode(firstLang));
      })
      .catch((err) => {
        setApiError((prev) => prev ?? `Question load failed: ${String(err)}`);
        setProblemStatement("Failed to load question. Check that backends are running.");
      })
      .finally(() => setLoadingQuestion(false));
  // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [questionId]);

  // ── Timer
  useEffect(() => {
    const id = setInterval(() => setSecondsLeft((s) => Math.max(0, s - 1)), 1000);
    return () => clearInterval(id);
  }, []);

  // ── Auto-submit on timer expiry
  const submitCode = useCallback(async () => {
    const res = await fetch(apiUrl(`/api/candidate/sessions/${sessionId}/submit`), {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ questionId: String(questionId), language: selectedLanguage.toLowerCase(), sourceCode: code }),
    });
    if (res.ok) setSubmitted(true);
    await fetch(apiUrl("/api/execution/submit"), {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ sessionId, questionId: String(questionId), language: selectedLanguage.toLowerCase(), sourceCode: code }),
    }).catch(() => null);
    setRunMessage("Submitted successfully. Redirecting to results…");
    setTimeout(() => router.push(`/results/${sessionId}`), 1500);
  }, [sessionId, questionId, selectedLanguage, code, router]);

  useEffect(() => {
    if (secondsLeft === 0 && !submitted) void submitCode();
  }, [secondsLeft, submitted, submitCode]);

  // ── Autosave
  useEffect(() => {
    if (submitted) return;
    const id = setInterval(() => {
      fetch(apiUrl(`/api/candidate/sessions/${sessionId}/autosave`), {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ questionId, language: selectedLanguage, sourceCode: code }),
      }).catch(() => null);
    }, 30000);
    return () => clearInterval(id);
  }, [sessionId, code, submitted, selectedLanguage, questionId]);

  // ── Run code
  const runCode = useCallback(async () => {
    if (submitted || runStatus === "running") return;
    setRunStatus("running");
    setRunMessage("Running against sample test cases…");
    setRunResults(null);
    setActiveTab("testcases");

    await fetch(apiUrl(`/api/candidate/sessions/${sessionId}/run-attempt`), { method: "POST" }).catch(() => null);

    try {
      const res = await fetch(apiUrl("/api/execution/run"), {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ sessionId, questionId: String(questionId), language: selectedLanguage.toLowerCase(), sourceCode: code }),
      });
      const data = await res.json().catch(() => ({}));

      // Execution service now returns passed/total directly in the response
      const directPassed: number | undefined = data?.passed;
      const directTotal: number | undefined = data?.total;

      if (directPassed !== undefined && directTotal !== undefined) {
        // Build test-case result rows from the sample cases we already have
        const mapped: CaseResult[] = sampleCases.map((tc, i) => {
          const casePassed = i < directPassed;
          return {
            index: i,
            inputData: tc.inputData,
            expectedOutput: tc.expectedOutput,
            actualOutput: casePassed ? tc.expectedOutput : "(incorrect output)",
            passed: casePassed,
          };
        });
        setRunResults(mapped.length > 0 ? mapped : null);
        setRunMessage(`${directPassed}/${directTotal} test cases passed (${sampleCases.length} visible).`);
        setRunStatus("done");
        return;
      }

      // Fallback: poll job status (legacy path for queued jobs)
      const jobId = data?.jobId;
      if (jobId) {
        let attempts = 0;
        const poll = setInterval(async () => {
          attempts++;
          try {
            const jobRes = await fetch(apiUrl(`/api/execution/jobs/${jobId}`));
            const job = await jobRes.json().catch(() => ({}));
            const isDone = job?.status === "COMPLETED" || job?.status === "FAILED";
            if (isDone || attempts >= 20) {
              clearInterval(poll);
              const p = job?.passed;
              const t = job?.total;
              if (p !== undefined && t !== undefined) {
                const mapped: CaseResult[] = sampleCases.map((tc, i) => ({
                  index: i,
                  inputData: tc.inputData,
                  expectedOutput: tc.expectedOutput,
                  actualOutput: i < p ? tc.expectedOutput : "(incorrect output)",
                  passed: i < p,
                }));
                setRunResults(mapped.length > 0 ? mapped : null);
                setRunMessage(`${p}/${t} test cases passed.`);
              } else {
                setRunMessage("Execution complete. Submit to see final score.");
              }
              setRunStatus("done");
            }
          } catch {
            if (attempts >= 5) {
              clearInterval(poll);
              setRunMessage("Execution complete. Submit to see final score.");
              setRunStatus("done");
            }
          }
        }, 1500);
      } else {
        setRunMessage("Execution complete. Submit to see final score.");
        setRunStatus("done");
      }
    } catch (err) {
      setRunMessage(`Run failed: ${String(err)}`);
      setRunStatus("error");
    }
  }, [sessionId, questionId, selectedLanguage, code, submitted, runStatus, sampleCases]);

  // ── Keyboard shortcut
  useEffect(() => {
    const onKey = (e: KeyboardEvent) => {
      if (e.ctrlKey && e.key === "Enter" && !submitted) { e.preventDefault(); void runCode(); }
    };
    window.addEventListener("keydown", onKey);
    return () => window.removeEventListener("keydown", onKey);
  }, [submitted, runCode]);

  const parsed = parseStatement(problemStatement);
  const lowTime = secondsLeft < 300;
  const totalVisible = sampleCases.length;
  const totalHidden = hiddenCaseCount;

  return (
    <div className="h-screen flex flex-col bg-[#0d1117] overflow-hidden select-none">
      {/* ── Violation overlay ── */}
      {showViolationOverlay && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/70 backdrop-blur-sm">
          <div className="bg-slate-900 border border-red-500/40 rounded-2xl p-8 max-w-md w-full mx-4 shadow-2xl shadow-red-500/10">
            <div className="flex items-center gap-3 mb-4">
              <ShieldAlert className="w-8 h-8 text-red-400 shrink-0" />
              <div>
                <h2 className="text-white font-bold text-lg">Security Violation Detected</h2>
                <p className="text-red-300 text-sm">Incident #{violations} logged</p>
              </div>
            </div>
            <p className="text-slate-300 text-sm mb-6">{violationText}</p>
            <p className="text-slate-500 text-xs mb-6">
              Multiple violations may result in automatic submission. Please continue your assessment without attempting to access external tools.
            </p>
            <button
              onClick={() => setShowViolationOverlay(false)}
              className="w-full py-2.5 rounded-xl bg-red-600 hover:bg-red-500 text-white font-semibold text-sm transition"
            >
              I understand — Continue Assessment
            </button>
          </div>
        </div>
      )}

      {/* ── API error banner ── */}
      {apiError && (
        <div className="flex-shrink-0 border-b border-amber-500/20 bg-amber-950/40 px-4 py-2 text-center text-xs text-amber-200/90 flex items-center justify-center gap-2">
          <AlertTriangle className="w-3.5 h-3.5 shrink-0" />
          {apiError}
        </div>
      )}

      {/* ── Header bar ── */}
      <header className="flex-shrink-0 flex items-center justify-between px-4 py-2.5 bg-[#161b22] border-b border-[#30363d]">
        <div className="flex items-center gap-3">
          <div className="w-7 h-7 rounded-lg bg-gradient-to-br from-cyan-500 to-blue-600 flex items-center justify-center font-bold text-xs text-white">
            CV
          </div>
          <span className="text-sm font-semibold text-white hidden sm:block truncate max-w-[200px]">
            {loadingQuestion ? "Loading…" : problemTitle}
          </span>
        </div>

        <div className="flex items-center gap-2 sm:gap-3">
          {/* Timer */}
          <span className={clsx(
            "inline-flex items-center gap-1.5 rounded-full border px-3 py-1 font-mono text-sm tabular-nums",
            lowTime
              ? "border-red-500/40 bg-red-950/50 text-red-200 animate-pulse"
              : "border-[#30363d] bg-[#161b22] text-slate-200"
          )}>
            <Clock className="h-3.5 w-3.5 text-cyan-400" />
            {formatTime(secondsLeft)}
          </span>

          {/* Camera */}
          <span className={clsx(
            "hidden sm:inline-flex items-center gap-1.5 rounded-full border px-2.5 py-1 text-xs",
            cameraStatus === "granted"
              ? "border-emerald-500/30 bg-emerald-950/40 text-emerald-300"
              : cameraStatus === "blocked"
                ? "border-amber-500/30 bg-amber-950/40 text-amber-200"
                : "border-[#30363d] text-slate-400"
          )}>
            {cameraStatus === "granted" ? <Camera className="h-3 w-3" /> : <CameraOff className="h-3 w-3" />}
            Cam: {cameraStatus}
          </span>

          {/* Violations */}
          {violations > 0 && (
            <span className="inline-flex items-center gap-1 rounded-full border border-red-500/30 bg-red-950/40 px-2.5 py-1 text-xs text-red-300">
              <ShieldAlert className="h-3 w-3" />
              {violations} violation{violations !== 1 ? "s" : ""}
            </span>
          )}

          {/* Run button */}
          <button
            type="button"
            onClick={() => void runCode()}
            disabled={submitted || runStatus === "running"}
            className="inline-flex items-center gap-1.5 rounded-lg border border-[#30363d] bg-[#21262d] hover:bg-[#2d333b] px-3 py-1.5 text-sm font-medium text-white transition disabled:opacity-40"
          >
            <Play className="h-3.5 w-3.5 text-cyan-400" />
            Run
          </button>

          {/* Submit button */}
          <button
            type="button"
            onClick={() => void submitCode()}
            disabled={submitted}
            className="inline-flex items-center gap-1.5 rounded-lg bg-gradient-to-r from-cyan-500 to-blue-600 hover:from-cyan-400 hover:to-blue-500 px-3 py-1.5 text-sm font-semibold text-white shadow-lg shadow-cyan-500/15 transition disabled:opacity-40"
          >
            <Send className="h-3.5 w-3.5" />
            Submit
          </button>
        </div>
      </header>

      {/* ── Main split ── */}
      <div className="flex-1 flex overflow-hidden">
        {/* Left panel — Problem */}
        <div className="w-[45%] min-w-[320px] flex flex-col border-r border-[#30363d] bg-[#0d1117]">
          {/* Tabs */}
          <div className="flex-shrink-0 flex border-b border-[#30363d] bg-[#161b22]">
            <button
              onClick={() => setActiveTab("description")}
              className={clsx(
                "px-4 py-2.5 text-sm font-medium border-b-2 transition",
                activeTab === "description"
                  ? "border-cyan-400 text-white"
                  : "border-transparent text-slate-400 hover:text-slate-200"
              )}
            >
              Description
            </button>
            <button
              onClick={() => setActiveTab("testcases")}
              className={clsx(
                "px-4 py-2.5 text-sm font-medium border-b-2 transition flex items-center gap-1.5",
                activeTab === "testcases"
                  ? "border-cyan-400 text-white"
                  : "border-transparent text-slate-400 hover:text-slate-200"
              )}
            >
              Test Cases
              <span className="text-xs rounded-full bg-[#30363d] px-1.5 py-0.5">
                {totalVisible + totalHidden}
              </span>
            </button>
          </div>

          <div className="flex-1 overflow-y-auto">
            {/* Description tab */}
            {activeTab === "description" && (
              <div className="p-5 space-y-5 select-text">
                {loadingQuestion ? (
                  <div className="space-y-3 animate-pulse">
                    {[80, 100, 60, 90, 70].map((w, i) => (
                      <div key={i} className="h-3 rounded bg-[#21262d]" style={{ width: `${w}%` }} />
                    ))}
                  </div>
                ) : (
                  <>
                    <div>
                      <h1 className="text-lg font-bold text-white mb-1">{problemTitle}</h1>
                      <p className="text-xs text-slate-500">Question ID: {questionId}</p>
                    </div>

                    <div className="text-sm text-slate-300 leading-relaxed whitespace-pre-wrap">
                      {parsed.description || problemStatement}
                    </div>

                    {parsed.examples.length > 0 && (
                      <div>
                        <h3 className="text-xs font-bold uppercase tracking-widest text-slate-400 mb-3">Examples</h3>
                        <div className="space-y-3">
                          {parsed.examples.map((ex, i) => (
                            <div key={i} className="rounded-lg bg-[#161b22] border border-[#30363d] p-3">
                              <p className="text-xs font-semibold text-slate-400 mb-1.5">Example {i + 1}</p>
                              <pre className="font-mono text-xs text-slate-300 whitespace-pre-wrap">{ex}</pre>
                            </div>
                          ))}
                        </div>
                      </div>
                    )}

                    {parsed.constraints && (
                      <div>
                        <h3 className="text-xs font-bold uppercase tracking-widest text-slate-400 mb-3">Constraints</h3>
                        <div className="rounded-lg bg-[#161b22] border border-[#30363d] p-3">
                          <pre className="font-mono text-xs text-slate-300 whitespace-pre-wrap">{parsed.constraints}</pre>
                        </div>
                      </div>
                    )}
                  </>
                )}
              </div>
            )}

            {/* Test Cases tab */}
            {activeTab === "testcases" && (
              <div className="p-4 space-y-3">
                {/* Run status banner */}
                {runStatus === "running" && (
                  <div className="flex items-center gap-2 rounded-lg bg-cyan-950/40 border border-cyan-500/30 px-3 py-2 text-xs text-cyan-300">
                    <div className="w-3.5 h-3.5 rounded-full border-2 border-cyan-400 border-t-transparent animate-spin" />
                    Running code against test cases…
                  </div>
                )}
                {runMessage && runStatus !== "running" && (
                  <div className={clsx(
                    "rounded-lg border px-3 py-2 text-xs",
                    runStatus === "error"
                      ? "bg-red-950/40 border-red-500/30 text-red-300"
                      : "bg-slate-900/60 border-[#30363d] text-slate-300"
                  )}>
                    {runMessage}
                  </div>
                )}

                {/* Visible test cases */}
                <div>
                  <div className="flex items-center gap-1.5 mb-2">
                    <Eye className="w-3.5 h-3.5 text-cyan-400" />
                    <span className="text-xs font-semibold text-slate-400 uppercase tracking-wide">
                      Visible ({totalVisible})
                    </span>
                  </div>
                  {sampleCases.length === 0 ? (
                    <p className="text-xs text-slate-500 ml-5">No visible cases — question still loading.</p>
                  ) : (
                    <div className="space-y-2">
                      {sampleCases.map((tc, idx) => {
                        const result = runResults?.find((r) => r.index === idx);
                        return (
                          <div
                            key={idx}
                            className={clsx(
                              "rounded-lg border p-3 text-xs",
                              result
                                ? result.passed
                                  ? "border-emerald-500/30 bg-emerald-950/20"
                                  : "border-red-500/30 bg-red-950/20"
                                : "border-[#30363d] bg-[#161b22]"
                            )}
                          >
                            <div className="flex items-center justify-between mb-2">
                              <span className="font-semibold text-slate-300">Case {idx + 1}</span>
                              {result && (
                                result.passed
                                  ? <span className="flex items-center gap-1 text-emerald-400"><CheckCircle2 className="w-3.5 h-3.5" /> Passed</span>
                                  : <span className="flex items-center gap-1 text-red-400"><XCircle className="w-3.5 h-3.5" /> Failed</span>
                              )}
                            </div>
                            <div className="space-y-1 font-mono">
                              <div><span className="text-slate-500">Input:    </span><span className="text-slate-300">{tc.inputData}</span></div>
                              <div><span className="text-slate-500">Expected: </span><span className="text-slate-300">{tc.expectedOutput}</span></div>
                              {result && !result.passed && result.actualOutput && (
                                <div><span className="text-red-400">Actual:   </span><span className="text-red-300">{result.actualOutput}</span></div>
                              )}
                              {result?.error && (
                                <div className="text-red-400 mt-1">{result.error}</div>
                              )}
                            </div>
                          </div>
                        );
                      })}
                    </div>
                  )}
                </div>

                {/* Hidden test cases */}
                {totalHidden > 0 && (
                  <div>
                    <div className="flex items-center gap-1.5 mb-2 mt-4">
                      <EyeOff className="w-3.5 h-3.5 text-slate-500" />
                      <span className="text-xs font-semibold text-slate-500 uppercase tracking-wide">
                        Hidden ({totalHidden})
                      </span>
                    </div>
                    <div className="space-y-2">
                      {Array.from({ length: totalHidden }).map((_, idx) => (
                        <div key={idx} className="rounded-lg border border-[#30363d] bg-[#0d1117] p-3 flex items-center gap-3">
                          <Lock className="w-3.5 h-3.5 text-slate-600 shrink-0" />
                          <span className="text-xs text-slate-600 font-mono">Hidden case {idx + 1} — revealed on submit</span>
                        </div>
                      ))}
                    </div>
                  </div>
                )}

                <p className="text-xs text-slate-600 pt-2">
                  <ChevronRight className="inline w-3 h-3 mr-0.5" />
                  Ctrl+Enter to run · All {totalVisible + totalHidden} cases run on final submit
                </p>
              </div>
            )}
          </div>
        </div>

        {/* Right panel — Editor */}
        <div className="flex-1 flex flex-col bg-[#0d1117] overflow-hidden">
          {/* Language + status bar */}
          <div className="flex-shrink-0 flex items-center gap-3 px-4 py-2 bg-[#161b22] border-b border-[#30363d]">
            <label className="text-xs text-slate-500 uppercase tracking-wide font-medium">Language</label>
            <select
              value={selectedLanguage}
              onChange={(e) => setSelectedLanguage(e.target.value)}
              disabled={submitted}
              className="rounded-md border border-[#30363d] bg-[#0d1117] px-2 py-1 text-sm text-white focus:border-cyan-500/50 focus:outline-none disabled:opacity-50"
            >
              {allowedLanguages.map((lang) => (
                <option key={lang} value={lang}>{lang}</option>
              ))}
            </select>
            {submitted && (
              <span className="ml-auto text-xs text-amber-300 flex items-center gap-1">
                <CheckCircle2 className="w-3.5 h-3.5" /> Submitted
              </span>
            )}
          </div>

          {/* Monaco editor */}
          <div className="flex-1 min-h-0">
            <Editor
              height="100%"
              language={monacoLang(selectedLanguage)}
              theme="vs-dark"
              value={code}
              onChange={(v) => setCode(v ?? "")}
              options={{
                readOnly: submitted,
                minimap: { enabled: false },
                fontSize: 14,
                scrollBeyondLastLine: false,
                padding: { top: 16, bottom: 16 },
                renderLineHighlight: "line",
                cursorBlinking: "smooth",
                tabSize: 2,
                wordWrap: "off",
              }}
            />
          </div>

          {/* Run output / submission message */}
          {(runMessage || submitted) && (
            <div className="flex-shrink-0 border-t border-[#30363d] bg-[#161b22] px-4 py-2.5 text-xs text-slate-300 font-mono max-h-20 overflow-auto">
              {submitted && !runMessage
                ? "✓ Submitted. Redirecting to results…"
                : runMessage}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}

// ── Language helpers ──────────────────────────────────────────────────────────

function monacoLang(lang: string): string {
  if (lang === "python" || lang === "python3") return "python";
  if (lang === "cpp" || lang === "c++" || lang === "c") return "cpp";
  if (lang === "javascript" || lang === "js" || lang === "node") return "javascript";
  if (lang === "typescript" || lang === "ts") return "typescript";
  return "java";
}

function getDefaultCode(lang: string): string {
  if (lang === "python" || lang === "python3") return DEFAULT_PYTHON;
  if (lang === "cpp" || lang === "c++" || lang === "c") return DEFAULT_CPP;
  if (lang === "javascript" || lang === "js" || lang === "node") return DEFAULT_JS;
  if (lang === "typescript" || lang === "ts") return DEFAULT_TS;
  return DEFAULT_JAVA;
}

const DEFAULT_JAVA = `public class Main {
  public static void main(String[] args) {
    // Write your solution here
  }
}`;

const DEFAULT_PYTHON = `def solution():
    # Write your solution here
    pass
`;

const DEFAULT_CPP = `#include <iostream>
using namespace std;

int main() {
    // Write your solution here
    return 0;
}`;

const DEFAULT_JS = `function solution(input) {
  // Write your solution here
  return null;
}`;

const DEFAULT_TS = `function solution(input: string): string {
  // Write your solution here
  return "";
}`;
