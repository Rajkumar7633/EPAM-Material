"use client";

import { useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { Loader2, AlertCircle } from "lucide-react";

export default function LoginPage() {
  const router = useRouter();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const handleSubmit = async (event: React.FormEvent) => {
    event.preventDefault();
    setError("");
    setLoading(true);
    try {
      const res = await fetch(`/api/proxy/api/auth/login`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ email, password }),
      });
      if (!res.ok) {
        const body = await res.json().catch(() => ({}));
        setError((body as { message?: string }).message ?? `Login failed (${res.status})`);
        return;
      }
      const data = (await res.json()) as { accessToken?: string; token?: string; email?: string };
      const token = data.accessToken ?? data.token ?? "";
      if (token) {
        localStorage.setItem("codeval_token", token);
        localStorage.setItem("codeval_email", data.email ?? email);
      }
      router.push("/admin");
    } catch {
      setError("Cannot reach auth service — make sure run-services.ps1 is running.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <main className="auth-shell">
      <section className="auth-card">
        <div className="auth-brand">
          <span className="brand-mark">CV</span>
          <div>
            <p className="brand-label">CodEval Admin</p>
            <p className="brand-subtitle">Secure assessment platform</p>
          </div>
        </div>

        <div className="auth-hero">
          <h1>Welcome back.</h1>
          <p>Sign in to manage assessments, candidates, and scoring analytics.</p>
        </div>

        {error && (
          <div className="flex items-center gap-2 mt-4 p-3 rounded-xl bg-red-900/40 border border-red-700 text-red-300 text-sm">
            <AlertCircle className="w-4 h-4 shrink-0" />
            {error}
          </div>
        )}

        <form className="auth-form" onSubmit={handleSubmit}>
          <div className="input-group">
            <label htmlFor="email">Email</label>
            <input
              id="email"
              type="email"
              placeholder="admin@codeval.com"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
              autoComplete="email"
            />
          </div>

          <div className="input-group">
            <label htmlFor="password">Password</label>
            <input
              id="password"
              type="password"
              placeholder="Enter your password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
              autoComplete="current-password"
            />
          </div>

          <button type="submit" disabled={loading} style={{ display: "flex", alignItems: "center", justifyContent: "center", gap: 8 }}>
            {loading && <Loader2 className="w-4 h-4 animate-spin" />}
            {loading ? "Signing in…" : "Sign in"}
          </button>
        </form>

        <div className="auth-footer">
          <p>
            New to CodEval?{" "}
            <Link href="/signup" className="auth-link">
              Create account
            </Link>
          </p>
          <p style={{ marginTop: 8, fontSize: "0.8rem", color: "#475569" }}>
            Default admin: <code>admin@codeval.com</code> / <code>admin123</code>
          </p>
        </div>
      </section>
    </main>
  );
}
