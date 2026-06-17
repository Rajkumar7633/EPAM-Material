"use client";

import { useState, type ChangeEvent, type FormEvent } from "react";
import { useRouter } from "next/navigation";
import Link from "next/link";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { authApi } from "@/lib/api-client";
import { saveToken, saveUser, User } from "@/lib/auth";
import { AlertCircle, Loader2, ShieldCheck, ArrowRight } from "lucide-react";

export default function LoginPage() {
  const router = useRouter();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState("");

  const handleSubmit = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    setError("");
    setIsLoading(true);

    try {
      const response: any = await authApi.login(email, password);

      if (response.token && response.user) {
        saveToken(response.token);
        saveUser(response.user as User);
        router.push(response.user.role === "admin" ? "/admin" : "/candidate");
      } else {
        setError("Invalid credentials. Please try again.");
      }
    } catch (err: any) {
      setError(err?.message || "Unable to authenticate.");
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-slate-950 text-white flex items-center justify-center px-4 py-10">
      <div className="grid w-full max-w-6xl gap-8 lg:grid-cols-[1.2fr_0.8fr] rounded-4xl bg-slate-900/95 p-8 shadow-2xl ring-1 ring-white/10 backdrop-blur-xl">
        <div className="space-y-8">
          <div className="space-y-4">
            <div className="inline-flex items-center gap-3 rounded-full bg-sky-500/10 px-4 py-2 text-sm font-semibold text-sky-300">
              <ShieldCheck className="h-4 w-4" /> Secure Exam Platform
            </div>
            <div>
              <h1 className="text-4xl font-semibold tracking-tight">
                Sign in to CodEval
              </h1>
              <p className="mt-3 max-w-xl text-sm leading-6 text-slate-300">
                Access the admin console or candidate test platform with one
                secure authentication flow.
              </p>
            </div>
          </div>

          <div className="grid gap-4 sm:grid-cols-2">
            <div className="rounded-3xl bg-slate-800/80 p-5">
              <p className="text-sm text-slate-400">Admin access</p>
              <p className="mt-2 font-semibold text-slate-100">
                Create tests and review results
              </p>
            </div>
            <div className="rounded-3xl bg-slate-800/80 p-5">
              <p className="text-sm text-slate-400">Candidate access</p>
              <p className="mt-2 font-semibold text-slate-100">
                Start your live coding assessment
              </p>
            </div>
          </div>

          <div className="rounded-3xl bg-slate-800/80 p-6">
            <h2 className="text-lg font-semibold">Platform benefits</h2>
            <ul className="mt-4 space-y-3 text-sm text-slate-300">
              <li>
                • Modern exam dashboard with AI-assisted question workflows
              </li>
              <li>
                • Secure candidate sessions, auto-save and hidden test case
                evaluation
              </li>
              <li>
                • Fast code execution and scoring with complete audit trails
              </li>
            </ul>
          </div>
        </div>

        <div className="rounded-3xl bg-white/95 p-8 text-slate-900 shadow-lg ring-1 ring-slate-200/40">
          <div className="mb-8">
            <p className="text-sm font-medium uppercase tracking-[0.25em] text-slate-500">
              Welcome back
            </p>
            <h2 className="mt-3 text-3xl font-semibold">Sign in</h2>
            <p className="mt-2 text-sm text-slate-500">
              Enter your credentials to access the platform.
            </p>
          </div>

          <form onSubmit={handleSubmit} className="space-y-5">
            {error && (
              <div className="rounded-2xl border border-destructive/20 bg-destructive/10 p-4 text-sm text-destructive">
                <div className="flex items-start gap-2">
                  <AlertCircle className="h-4 w-4 shrink-0" />
                  <p>{error}</p>
                </div>
              </div>
            )}

            <div className="space-y-4">
              <div>
                <label
                  htmlFor="email"
                  className="text-sm font-medium text-slate-700"
                >
                  Email
                </label>
                <Input
                  id="email"
                  type="email"
                  placeholder="your@email.com"
                  value={email}
                  onChange={(e: ChangeEvent<HTMLInputElement>) =>
                    setEmail(e.target.value)
                  }
                  disabled={isLoading}
                  className="mt-2"
                  required
                />
              </div>

              <div>
                <label
                  htmlFor="password"
                  className="text-sm font-medium text-slate-700"
                >
                  Password
                </label>
                <Input
                  id="password"
                  type="password"
                  placeholder="Enter your password"
                  value={password}
                  onChange={(e: ChangeEvent<HTMLInputElement>) =>
                    setPassword(e.target.value)
                  }
                  disabled={isLoading}
                  className="mt-2"
                  required
                />
              </div>
            </div>

            <div className="flex items-center justify-between text-sm text-slate-500">
              <span>Need an account?</span>
              <Link
                href="/signup"
                className="font-medium text-sky-600 hover:text-sky-500"
              >
                Create one
              </Link>
            </div>

            <Button
              type="submit"
              className="w-full rounded-2xl py-3"
              disabled={isLoading}
            >
              {isLoading ? (
                <span className="inline-flex items-center justify-center gap-2">
                  <Loader2 className="h-4 w-4 animate-spin" /> Signing in...
                </span>
              ) : (
                <span className="inline-flex items-center justify-center gap-2">
                  Sign in <ArrowRight className="h-4 w-4" />
                </span>
              )}
            </Button>
          </form>

          <div className="mt-7 rounded-3xl bg-slate-50 p-4 text-sm text-slate-600">
            <p className="font-semibold text-slate-900">Secure exam mode</p>
            <p className="mt-2">
              Your session is protected and monitored. Only approved languages
              and exam flows are allowed.
            </p>
          </div>
        </div>
      </div>
    </div>
  );
}
