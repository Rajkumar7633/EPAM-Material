const TOKEN_KEY = "codeval_candidate_token";
const EMAIL_KEY = "codeval_candidate_email";
const ROLE_KEY = "codeval_candidate_role";

export type StoredRole = string;

export function getToken(): string | null {
  if (typeof window === "undefined") return null;
  return localStorage.getItem(TOKEN_KEY);
}

export function getEmail(): string | null {
  if (typeof window === "undefined") return null;
  return localStorage.getItem(EMAIL_KEY);
}

export function getRole(): string | null {
  if (typeof window === "undefined") return null;
  return localStorage.getItem(ROLE_KEY);
}

export function saveSession(accessToken: string, email: string, role: string) {
  localStorage.setItem(TOKEN_KEY, accessToken);
  localStorage.setItem(EMAIL_KEY, email);
  localStorage.setItem(ROLE_KEY, role);
}

export function clearSession() {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(EMAIL_KEY);
  localStorage.removeItem(ROLE_KEY);
}

export function isCandidateRole(role: string | null): boolean {
  if (!role) return false;
  const r = role.toUpperCase();
  return r === "CANDIDATE" || r === "USER";
}
