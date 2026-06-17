import os
import json
import re
import asyncio
import httpx
from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel, Field
from typing import Optional

from app.agents.candidate_summary_agent import SYSTEM_PROMPT as CANDIDATE_SUMMARY_PROMPT
from app.agents.difficulty_calibration_agent import SYSTEM_PROMPT as DIFFICULTY_PROMPT
from app.agents.plagiarism_detection_agent import SYSTEM_PROMPT as PLAGIARISM_PROMPT
from app.agents.proctoring_risk_agent import SYSTEM_PROMPT as PROCTORING_PROMPT
from app.agents.question_generation_agent import SYSTEM_PROMPT as QUESTION_PROMPT
from app.agents.report_generation_agent import SYSTEM_PROMPT as REPORT_PROMPT
from app.agents.test_case_generation_agent import SYSTEM_PROMPT as TEST_CASE_PROMPT
from app.agents.test_case_validation_agent import SYSTEM_PROMPT as VALIDATION_PROMPT

app = FastAPI(title="Codeval Agent Service", version="2.0.0")

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# ── Provider config ───────────────────────────────────────────────────────────
GROQ_API_KEY       = os.getenv("GROQ_API_KEY", "")
GROQ_MODEL         = os.getenv("GROQ_MODEL", "llama-3.3-70b-versatile")
GEMINI_API_KEY     = os.getenv("GEMINI_API_KEY", "")
GEMINI_MODEL       = os.getenv("GEMINI_MODEL", "gemini-2.0-flash")
EPAM_DIAL_API_KEY  = os.getenv("EPAM_DIAL_API_KEY", "")
EPAM_DIAL_ENDPOINT = os.getenv("EPAM_DIAL_ENDPOINT", "")
ANTHROPIC_API_KEY  = os.getenv("ANTHROPIC_API_KEY", "")
ANTHROPIC_MODEL    = os.getenv("ANTHROPIC_MODEL", "claude-haiku-4-5-20251001")
AGENT_LLM_PROVIDER = os.getenv("AGENT_LLM_PROVIDER", "groq").lower()

AGENT_REGISTRY = {
    "question-generation": QUESTION_PROMPT,
    "difficulty-calibration": DIFFICULTY_PROMPT,
    "test-case-generation": TEST_CASE_PROMPT,
    "test-case-validation": VALIDATION_PROMPT,
    "candidate-summary": CANDIDATE_SUMMARY_PROMPT,
    "plagiarism-detection": PLAGIARISM_PROMPT,
    "proctoring-risk": PROCTORING_PROMPT,
    "report-generation": REPORT_PROMPT,
}


def _extract_json(text: str):
    """Extract first JSON object or array from a text response."""
    # Try extracting JSON from a markdown code fence first (non-greedy to avoid
    # stripping backticks that appear inside JSON string values like sample_solution)
    fence_match = re.search(r'```(?:\w+)?\s*([\s\S]*?)```', text)
    if fence_match:
        try:
            return json.loads(fence_match.group(1).strip())
        except Exception:
            pass

    # Fallback: scan for the first { or [ and use raw_decode so inner content
    # (including embedded code fences) is preserved exactly as-is
    decoder = json.JSONDecoder()
    for i, ch in enumerate(text):
        if ch in ('{', '['):
            try:
                result, _ = decoder.raw_decode(text, i)
                return result
            except json.JSONDecodeError:
                pass
    return None


async def _call_groq(system_prompt: str, user_prompt: str) -> str:
    async with httpx.AsyncClient(timeout=60) as client:
        resp = await client.post(
            "https://api.groq.com/openai/v1/chat/completions",
            headers={
                "Authorization": f"Bearer {GROQ_API_KEY}",
                "Content-Type": "application/json",
            },
            json={
                "model": GROQ_MODEL,
                "messages": [
                    {"role": "system", "content": system_prompt},
                    {"role": "user", "content": user_prompt},
                ],
                "temperature": 0.4,
                "max_tokens": 4096,
            },
        )
        resp.raise_for_status()
        return resp.json()["choices"][0]["message"]["content"]


async def _call_gemini(system_prompt: str, user_prompt: str) -> str:
    gemini_url = (
        f"https://generativelanguage.googleapis.com/v1beta/models/"
        f"{GEMINI_MODEL}:generateContent?key={GEMINI_API_KEY}"
    )
    async with httpx.AsyncClient(timeout=60) as client:
        resp = await client.post(
            gemini_url,
            json={
                "contents": [
                    {"role": "user", "parts": [{"text": f"{system_prompt}\n\n{user_prompt}"}]}
                ],
                "generationConfig": {"temperature": 0.4, "maxOutputTokens": 4096},
            },
        )
        resp.raise_for_status()
        return resp.json()["candidates"][0]["content"]["parts"][0]["text"]


async def _call_epam(system_prompt: str, user_prompt: str) -> str:
    async with httpx.AsyncClient(timeout=60) as client:
        resp = await client.post(
            EPAM_DIAL_ENDPOINT,
            headers={"api-key": EPAM_DIAL_API_KEY, "Content-Type": "application/json"},
            json={
                "messages": [
                    {"role": "system", "content": system_prompt},
                    {"role": "user", "content": user_prompt},
                ]
            },
        )
        resp.raise_for_status()
        return resp.json()["choices"][0]["message"]["content"]


async def _call_anthropic(system_prompt: str, user_prompt: str) -> str:
    async with httpx.AsyncClient(timeout=60) as client:
        resp = await client.post(
            "https://api.anthropic.com/v1/messages",
            headers={
                "x-api-key": ANTHROPIC_API_KEY,
                "anthropic-version": "2023-06-01",
                "Content-Type": "application/json",
            },
            json={
                "model": ANTHROPIC_MODEL,
                "max_tokens": 4096,
                "system": system_prompt,
                "messages": [{"role": "user", "content": user_prompt}],
            },
        )
        resp.raise_for_status()
        return resp.json()["content"][0]["text"]


async def _call_with_retry(call_fn, retries: int = 3, base_delay: float = 3.0) -> str:
    """Retry on HTTP 429 with exponential backoff (3s, 6s, 12s)."""
    for attempt in range(retries):
        try:
            return await call_fn()
        except httpx.HTTPStatusError as e:
            if e.response.status_code == 429 and attempt < retries - 1:
                await asyncio.sleep(base_delay * (2 ** attempt))
                continue
            raise


async def invoke_llm(system_prompt: str, user_prompt: str) -> str:
    """Try providers in order: groq → gemini → epam → anthropic. Raises 503 if all fail."""
    providers_tried: list[str] = []

    async def try_groq() -> Optional[str]:
        if not GROQ_API_KEY:
            return None
        try:
            return await _call_with_retry(lambda: _call_groq(system_prompt, user_prompt))
        except Exception as e:
            providers_tried.append(f"groq: {e}")
            return None

    async def try_gemini() -> Optional[str]:
        if not GEMINI_API_KEY:
            return None
        try:
            return await _call_with_retry(lambda: _call_gemini(system_prompt, user_prompt))
        except Exception as e:
            providers_tried.append(f"gemini: {e}")
            return None

    async def try_epam() -> Optional[str]:
        if not (EPAM_DIAL_API_KEY and EPAM_DIAL_ENDPOINT):
            return None
        try:
            return await _call_with_retry(lambda: _call_epam(system_prompt, user_prompt))
        except Exception as e:
            providers_tried.append(f"epam: {e}")
            return None

    async def try_anthropic() -> Optional[str]:
        if not ANTHROPIC_API_KEY:
            return None
        try:
            return await _call_with_retry(lambda: _call_anthropic(system_prompt, user_prompt))
        except Exception as e:
            providers_tried.append(f"anthropic: {e}")
            return None

    if AGENT_LLM_PROVIDER == "anthropic":
        result = (await try_anthropic() or await try_groq() or
                  await try_gemini() or await try_epam())
    elif AGENT_LLM_PROVIDER == "gemini":
        result = (await try_gemini() or await try_groq() or
                  await try_epam() or await try_anthropic())
    elif AGENT_LLM_PROVIDER == "epam":
        result = (await try_epam() or await try_groq() or
                  await try_gemini() or await try_anthropic())
    else:  # groq (default)
        result = (await try_groq() or await try_gemini() or
                  await try_epam() or await try_anthropic())

    if result is None:
        raise HTTPException(
            status_code=503,
            detail=f"All LLM providers failed. Tried: {providers_tried}. "
                   "Check GROQ_API_KEY, GEMINI_API_KEY, EPAM_DIAL_API_KEY or ANTHROPIC_API_KEY in .env",
        )
    return result


# ── Request / Response models ─────────────────────────────────────────────────

class GenerateQuestionsRequest(BaseModel):
    topic: str
    subtopic: Optional[str] = ""
    difficulty: str
    count: int = Field(ge=1, le=20)
    include_test_cases: bool = True


class GenerateTestCasesRequest(BaseModel):
    problem_statement: str
    sample_solution: str
    count: int = Field(default=10, ge=1, le=30)


class CandidateSummaryRequest(BaseModel):
    candidate_id: str
    score: float
    attempts: int
    passed_cases: int = 0
    total_cases: int = 0


class PlagiarismRequest(BaseModel):
    submission_a: str
    submission_b: str


class ProctoringRiskRequest(BaseModel):
    session_id: str
    events: list[str]


class CandidateReportRequest(BaseModel):
    candidate_id: str
    score: float
    risk_score: float
    summary: str


class DifficultyCalibrateRequest(BaseModel):
    problem_statement: str
    current_difficulty: str


class ValidateTestCasesRequest(BaseModel):
    problem_statement: str
    test_cases: list[dict]


# ── Endpoints ─────────────────────────────────────────────────────────────────

@app.get("/health")
def health() -> dict:
    return {
        "service": "agent-service",
        "status": "UP",
        "provider": AGENT_LLM_PROVIDER,
        "providers_available": {
            "groq":       bool(GROQ_API_KEY),
            "gemini":     bool(GEMINI_API_KEY),
            "epam":       bool(EPAM_DIAL_API_KEY and EPAM_DIAL_ENDPOINT),
            "anthropic":  bool(ANTHROPIC_API_KEY),
        },
        "groq_model":      GROQ_MODEL,
        "gemini_model":    GEMINI_MODEL,
        "anthropic_model": ANTHROPIC_MODEL,
    }


@app.get("/agents")
def list_agents() -> dict:
    return {"agents": list(AGENT_REGISTRY.keys())}


@app.post("/generate-questions")
async def generate_questions(payload: GenerateQuestionsRequest) -> dict:
    subtopic_line = f"Subtopic: {payload.subtopic}" if payload.subtopic else ""
    tc_line = "Include 5 test cases per question (mix of visible and hidden)." if payload.include_test_cases else "Do not include test cases."
    user_prompt = f"""Generate {payload.count} coding question(s) with these parameters:
- Topic: {payload.topic}
{subtopic_line}
- Difficulty: {payload.difficulty}
- Language: Java
{tc_line}

Return ONLY valid JSON with this structure:
{{
  "questions": [
    {{
      "title": "string",
      "statement": "string (detailed, with examples)",
      "problem_statement": "string (same as statement)",
      "sample_solution": "string (complete Java class)",
      "difficulty": "{payload.difficulty}",
      "topic": "{payload.topic}",
      "test_cases": [
        {{"input": "string", "expected_output": "string", "hidden": false}},
        {{"input": "string", "expected_output": "string", "hidden": true}}
      ]
    }}
  ]
}}"""

    raw = await invoke_llm(QUESTION_PROMPT, user_prompt)
    parsed = _extract_json(raw)
    questions = parsed.get("questions", []) if isinstance(parsed, dict) else []
    return {
        "topic": payload.topic,
        "difficulty": payload.difficulty,
        "count": len(questions),
        "questions": questions,
        "provider": AGENT_LLM_PROVIDER,
    }


@app.post("/generate-test-cases")
async def generate_test_cases(payload: GenerateTestCasesRequest) -> dict:
    user_prompt = f"""Generate {payload.count} test cases for the following problem.

Problem Statement:
{payload.problem_statement}

Sample Solution (Java):
{payload.sample_solution}

Return ONLY valid JSON:
{{
  "test_cases": [
    {{"input": "string", "expected_output": "string", "hidden": false, "description": "string"}}
  ]
}}
Include edge cases, boundary values, and both sample and hidden test cases."""

    raw = await invoke_llm(TEST_CASE_PROMPT, user_prompt)
    parsed = _extract_json(raw)
    test_cases = parsed.get("test_cases", []) if isinstance(parsed, dict) else []
    return {"test_cases": test_cases, "count": len(test_cases), "provider": AGENT_LLM_PROVIDER}


@app.post("/validate-test-cases")
async def validate_test_cases(payload: ValidateTestCasesRequest) -> dict:
    user_prompt = f"""Validate the following test cases for correctness and coverage.

Problem Statement:
{payload.problem_statement}

Test Cases:
{json.dumps(payload.test_cases, indent=2)}

Return ONLY valid JSON:
{{
  "valid": true,
  "issues": ["list of issues if any"],
  "coverage_score": 85,
  "suggestions": ["improvement suggestions"]
}}"""

    raw = await invoke_llm(VALIDATION_PROMPT, user_prompt)
    parsed = _extract_json(raw)
    return parsed if parsed else {"valid": True, "issues": [], "coverage_score": 80, "suggestions": []}


@app.post("/calibrate-difficulty")
async def calibrate_difficulty(payload: DifficultyCalibrateRequest) -> dict:
    user_prompt = f"""Assess the actual difficulty of this coding problem:

{payload.problem_statement}

Current tagged difficulty: {payload.current_difficulty}

Return ONLY valid JSON:
{{
  "suggested_difficulty": "Easy",
  "confidence": 85,
  "reasoning": "explanation string"
}}"""

    raw = await invoke_llm(DIFFICULTY_PROMPT, user_prompt)
    parsed = _extract_json(raw)
    return parsed if parsed else {"suggested_difficulty": payload.current_difficulty, "confidence": 50, "reasoning": "Unable to calibrate"}


@app.post("/generate-candidate-summary")
async def generate_candidate_summary(payload: CandidateSummaryRequest) -> dict:
    user_prompt = f"""Summarize this candidate's coding assessment performance:
- Candidate ID: {payload.candidate_id}
- Score: {payload.score}%
- Attempts: {payload.attempts}
- Test cases passed: {payload.passed_cases}/{payload.total_cases}

Return ONLY valid JSON:
{{
  "summary": "3-sentence professional assessment of the candidate",
  "strengths": ["strength 1", "strength 2"],
  "areas_for_improvement": ["area 1", "area 2"],
  "recommendation": "Strong Pass"
}}
recommendation must be one of: Strong Pass, Pass, Borderline, Fail"""

    raw = await invoke_llm(CANDIDATE_SUMMARY_PROMPT, user_prompt)
    parsed = _extract_json(raw)
    return {
        "candidate_id": payload.candidate_id,
        **(parsed if parsed else {
            "summary": f"Candidate scored {payload.score}% with {payload.attempts} attempt(s).",
            "strengths": [],
            "areas_for_improvement": [],
            "recommendation": "Pass" if payload.score >= 60 else "Fail"
        }),
        "provider": AGENT_LLM_PROVIDER,
    }


@app.post("/detect-plagiarism")
async def detect_plagiarism(payload: PlagiarismRequest) -> dict:
    user_prompt = f"""Compare these two Java solutions for plagiarism/similarity:

Solution A:
```java
{payload.submission_a[:3000]}
```

Solution B:
```java
{payload.submission_b[:3000]}
```

Return ONLY valid JSON:
{{
  "similarity_score": 0.15,
  "is_plagiarism": false,
  "matching_patterns": ["list of suspicious patterns if any"],
  "verdict": "explanation string"
}}
similarity_score is 0.0 to 1.0"""

    raw = await invoke_llm(PLAGIARISM_PROMPT, user_prompt)
    parsed = _extract_json(raw)
    if parsed:
        return {**parsed, "provider": AGENT_LLM_PROVIDER}
    token_sim = len(set(payload.submission_a.split()) & set(payload.submission_b.split())) / max(1, len(set(payload.submission_a.split()) | set(payload.submission_b.split())))
    return {"similarity_score": round(token_sim, 3), "is_plagiarism": token_sim > 0.8, "matching_patterns": [], "verdict": "Analysis unavailable", "provider": AGENT_LLM_PROVIDER}


@app.post("/evaluate-proctoring-risk")
async def evaluate_proctoring_risk(payload: ProctoringRiskRequest) -> dict:
    user_prompt = f"""Evaluate proctoring risk for session {payload.session_id}.

Events detected:
{json.dumps(payload.events, indent=2)}

Return ONLY valid JSON:
{{
  "risk_score": 25,
  "risk_level": "Low",
  "suspicious_events": ["list of suspicious events"],
  "recommendation": "explanation string"
}}
risk_score is 0-100, risk_level is Low/Medium/High/Critical"""

    raw = await invoke_llm(PROCTORING_PROMPT, user_prompt)
    parsed = _extract_json(raw)
    if parsed:
        return {"session_id": payload.session_id, **parsed, "provider": AGENT_LLM_PROVIDER}
    risk = min(100, len(payload.events) * 15)
    return {"session_id": payload.session_id, "risk_score": risk, "risk_level": "High" if risk > 60 else "Medium" if risk > 30 else "Low", "provider": AGENT_LLM_PROVIDER}


@app.post("/generate-candidate-report")
async def generate_candidate_report(payload: CandidateReportRequest) -> dict:
    user_prompt = f"""Generate a professional candidate interview report:
- Candidate ID: {payload.candidate_id}
- Score: {payload.score}%
- Risk Score: {payload.risk_score}
- Summary: {payload.summary}

Return ONLY valid JSON:
{{
  "report": "full 3-4 paragraph narrative report suitable for a hiring manager",
  "hiring_signal": "Hire",
  "strengths": ["strength 1", "strength 2"],
  "concerns": ["concern 1 if any"],
  "next_steps": "recommended next steps string"
}}
hiring_signal must be one of: Strong Hire, Hire, No Hire"""

    raw = await invoke_llm(REPORT_PROMPT, user_prompt)
    parsed = _extract_json(raw)
    return {
        "candidate_id": payload.candidate_id,
        **(parsed if parsed else {
            "report": payload.summary,
            "hiring_signal": "Hire" if payload.score >= 60 else "No Hire",
            "strengths": [],
            "concerns": [],
            "next_steps": "Schedule technical interview"
        }),
        "provider": AGENT_LLM_PROVIDER,
    }
