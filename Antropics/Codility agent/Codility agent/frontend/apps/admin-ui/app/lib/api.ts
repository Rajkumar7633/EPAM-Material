/** All backend calls proxied through Next.js to avoid duplicate CORS headers */
export const AGENT_API_BASE = "/api/agent";

/** Candidate UI base for "copy session link" helpers in admin. */
export const CANDIDATE_UI_BASE =
  process.env.NEXT_PUBLIC_CANDIDATE_UI_URL ?? "http://localhost:3000";

export function apiUrl(path: string): string {
  const p = path.startsWith("/") ? path : `/${path}`;
  return `/api/proxy${p}`;
}

function authHeaders(): Record<string, string> {
  const token =
    typeof window !== "undefined" ? (localStorage.getItem("codeval_token") ?? "") : "";
  return token ? { Authorization: `Bearer ${token}` } : {};
}

async function get<T>(url: string): Promise<T> {
  const res = await fetch(url, { headers: authHeaders() });
  if (!res.ok) throw new Error(`GET ${url} → ${res.status}`);
  return res.json() as Promise<T>;
}

async function post<T>(url: string, body: unknown): Promise<T> {
  const res = await fetch(url, {
    method: "POST",
    headers: { "Content-Type": "application/json", ...authHeaders() },
    body: JSON.stringify(body),
  });
  if (!res.ok) {
    const text = await res.text().catch(() => "");
    throw new Error(`POST ${url} → ${res.status}${text ? `: ${text.slice(0, 200)}` : ""}`);
  }
  return res.json() as Promise<T>;
}

// ── Questions / tests ──────────────────────────────────────────────────────
export const getQuestions = () =>
  get<{ id: string; title: string; statement: string; languages: string }[]>(
    apiUrl("/api/test-management/tests")
  );

export const createQuestion = (body: {
  title: string;
  statement: string;
  languages: string[];
  testCases: { inputData: string; expectedOutput: string; hiddenCase: boolean }[];
}) => post<{ id: string }>(apiUrl("/api/test-management/questions"), body);

export const generateQuestionsAI = (body: {
  topic: string;
  subtopic?: string;
  difficulty: string;
  count: number;
  include_test_cases: boolean;
}) => post<{ questions: unknown[] }>(`${AGENT_API_BASE}/generate-questions`, body);

// ── Candidates / Sessions ─────────────────────────────────────────────────
export const getSessions = () => get<unknown[]>(apiUrl("/api/candidate/admin/sessions"));

export const inviteCandidate = (body: {
  email: string;
  questionId: string;
  durationSeconds: number;
}) =>
  post<{ message?: string; sessionToken?: string }>(apiUrl("/api/candidate/invite"), body);

// ── Scoring / Analytics ───────────────────────────────────────────────────
export const getAllResults = () => get<unknown[]>(apiUrl("/api/scoring/results"));

export const getLeaderboard = () => get<[string, number][]>(apiUrl("/api/scoring/leaderboard"));

// ── Agent helpers (all via gateway /api/agent/*) ──────────────────────────
export const generateCandidateSummary = (body: {
  candidate_id: string;
  score: number;
  attempts: number;
  passed_cases?: number;
  total_cases?: number;
}) =>
  post<{ summary: string; recommendation: string }>(
    `${AGENT_API_BASE}/generate-candidate-summary`,
    body
  );

export const generateReport = (body: {
  candidate_id: string;
  score: number;
  risk_score: number;
  summary: string;
}) =>
  post<{ report: string; hiring_signal: string }>(
    `${AGENT_API_BASE}/generate-candidate-report`,
    body
  );
