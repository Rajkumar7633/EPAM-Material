"use client";

import { Suspense, useState, type FormEvent } from "react";
import Link from "next/link";
import { useRouter, useSearchParams } from "next/navigation";
import { Code2, Loader2, Lock, Mail, Shield } from "lucide-react";
import { apiUrl } from "@/lib/api";
import { isCandidateRole } from "@/lib/auth";
import { useCandidateAuth } from "@/components/CandidateProviders";

type AuthResponse = {
  accessToken: string;
  refreshToken: string;
  role: string;
};

function LoginForm() {
  const router = useRouter();
  const search = useSearchParams();
  const { login } = useCandidateAuth();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [err, setErr] = useState("");
  const [loading, setLoading] = useState(false);

  const onSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setErr("");
    setLoading(true);
    try {
      const res = await fetch(apiUrl("/api/auth/login"), {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ email, password }),
      });
      if (!res.ok) {
        const t = await res.text();
        setErr(t || "Sign-in failed. Check your email and password.");
        return;
      }
      const data: AuthResponse = await res.json();
      if (!isCandidateRole(data.role)) {
        setErr("This portal is for candidates. Use the admin app for administrator access.");
        return;
      }
      login(data.accessToken, email, data.role);
      const next = search.get("next");
      router.push(next && next.startsWith("/") ? next : "/");
    } catch {
      setErr("Network error. Is the API gateway running on port 8080?");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="relative min-h-screen overflow-hidden bg-slate-950">
      <div className="pointer-events-none absolute inset-0 bg-[radial-gradient(ellipse_80%_50%_at_50%_-20%,rgba(34,211,238,0.12),transparent)]" />
      <div className="pointer-events-none absolute bottom-0 left-0 right-0 h-px bg-gradient-to-r from-transparent via-cyan-500/30 to-transparent" />

      <div className="relative mx-auto flex min-h-screen max-w-6xl flex-col items-center justify-center px-4 py-12 sm:px-6">
        <div className="mb-10 text-center">
          <div className="mx-auto mb-4 flex h-14 w-14 items-center justify-center rounded-2xl bg-gradient-to-br from-cyan-400 to-blue-600 text-lg font-bold text-slate-950 shadow-xl shadow-cyan-500/25">
            CE
          </div>
          <h1 className="text-2xl font-bold tracking-tight text-white sm:text-3xl">Candidate sign in</h1>
          <p className="mt-2 text-sm text-slate-400">Use your organization email to access scheduled assessments.</p>
        </div>

        <div className="w-full max-w-md rounded-2xl border border-slate-800/80 bg-slate-900/50 p-8 shadow-2xl shadow-black/40 backdrop-blur-sm">
          <form onSubmit={onSubmit} className="space-y-5">
            <div>
              <label htmlFor="email" className="mb-1.5 block text-sm font-medium text-slate-300">
                Work email
              </label>
              <div className="relative">
                <Mail className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-500" />
                <input
                  id="email"
                  name="email"
                  type="email"
                  autoComplete="email"
                  required
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  className="w-full rounded-xl border border-slate-700 bg-slate-950/80 py-2.5 pl-10 pr-3 text-sm text-white placeholder:text-slate-600 focus:border-cyan-500/50 focus:outline-none focus:ring-2 focus:ring-cyan-500/20"
                  placeholder="you@company.com"
                />
              </div>
            </div>
            <div>
              <label htmlFor="password" className="mb-1.5 block text-sm font-medium text-slate-300">
                Password
              </label>
              <div className="relative">
                <Lock className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-500" />
                <input
                  id="password"
                  name="password"
                  type="password"
                  autoComplete="current-password"
                  required
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  className="w-full rounded-xl border border-slate-700 bg-slate-950/80 py-2.5 pl-10 pr-3 text-sm text-white placeholder:text-slate-600 focus:border-cyan-500/50 focus:outline-none focus:ring-2 focus:ring-cyan-500/20"
                  placeholder="••••••••"
                />
              </div>
            </div>

            {err ? (
              <p className="rounded-lg border border-red-500/30 bg-red-950/40 px-3 py-2 text-sm text-red-200">{err}</p>
            ) : null}

            <button
              type="submit"
              disabled={loading}
              className="flex w-full items-center justify-center gap-2 rounded-xl bg-gradient-to-r from-cyan-500 to-blue-600 py-2.5 text-sm font-semibold text-slate-950 shadow-lg shadow-cyan-500/20 transition hover:from-cyan-400 hover:to-blue-500 disabled:opacity-60"
            >
              {loading ? <Loader2 className="h-4 w-4 animate-spin" /> : <Code2 className="h-4 w-4" />}
              Continue
            </button>
          </form>

          <p className="mt-6 flex items-start gap-2 text-xs text-slate-500">
            <Shield className="mt-0.5 h-3.5 w-3.5 shrink-0 text-slate-600" />
            Sessions are monitored per your assessment policy. Contact your recruiter if you cannot sign in.
          </p>
        </div>

        <p className="mt-10 text-center text-xs text-slate-600">
          Invited via email? Open your assessment link after signing in, or go to the{" "}
          <Link href="/" className="text-cyan-500/90 hover:underline">
            home dashboard
          </Link>
          .
        </p>
      </div>
    </div>
  );
}

export default function LoginPage() {
  return (
    <Suspense
      fallback={
        <div className="flex min-h-screen items-center justify-center bg-slate-950">
          <Loader2 className="h-8 w-8 animate-spin text-cyan-500" />
        </div>
      }
    >
      <LoginForm />
    </Suspense>
  );
}
