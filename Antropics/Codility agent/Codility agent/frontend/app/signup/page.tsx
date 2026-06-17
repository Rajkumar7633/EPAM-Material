"use client";

import { useState, type ChangeEvent, type FormEvent } from "react";
import { useRouter } from "next/navigation";
import Link from "next/link";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { authApi } from "@/lib/api-client";
import { AlertCircle, Loader2, UserPlus } from "lucide-react";

export default function SignupPage() {
  const router = useRouter();
  const [name, setName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [role, setRole] = useState<"admin" | "candidate">("admin");
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  const handleSubmit = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    setError("");
    setSuccess("");
    setIsLoading(true);

    try {
      await authApi.register(email, password, name, role);
      setSuccess("Account created successfully. Redirecting to login...");
      setTimeout(() => router.push("/login"), 1400);
    } catch (err: any) {
      setError(err?.message || "Failed to create account.");
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-slate-950 text-white flex items-center justify-center px-4 py-10">
      <div className="grid w-full max-w-6xl gap-8 lg:grid-cols-[0.9fr_1.1fr] rounded-4xl bg-slate-900/95 p-8 shadow-2xl ring-1 ring-white/10 backdrop-blur-xl">
        <div className="space-y-8">
          <div className="space-y-4">
            <div className="inline-flex items-center gap-3 rounded-full bg-sky-500/10 px-4 py-2 text-sm font-semibold text-sky-300">
              <UserPlus className="h-4 w-4" /> Register for a new account
            </div>
            <h1 className="text-4xl font-semibold tracking-tight">
              Get started with CodEval
            </h1>
            <p className="max-w-xl text-sm leading-7 text-slate-300">
              Create your admin or candidate account in seconds. Once
              registered, you can immediately access assessment workflows or
              candidate sessions.
            </p>
          </div>

          <div className="grid gap-4 sm:grid-cols-2">
            <div className="rounded-3xl bg-slate-800/80 p-5">
              <p className="text-sm text-slate-400">Admin account</p>
              <p className="mt-2 font-semibold text-slate-100">
                Manage tests, review analytics, and control candidate access.
              </p>
            </div>
            <div className="rounded-3xl bg-slate-800/80 p-5">
              <p className="text-sm text-slate-400">Candidate account</p>
              <p className="mt-2 font-semibold text-slate-100">
                Access secure assessments and submit code with auto-save
                support.
              </p>
            </div>
          </div>

          <div className="rounded-3xl bg-slate-800/80 p-6">
            <h2 className="text-lg font-semibold">Why CodEval?</h2>
            <ul className="mt-4 space-y-3 text-sm text-slate-300">
              <li>• Secure exam sessions with isolated execution.</li>
              <li>• Role-based admin and candidate workflows.</li>
              <li>• AI-assisted question creation and scoring support.</li>
            </ul>
          </div>
        </div>

        <div className="rounded-3xl bg-white/95 p-8 text-slate-900 shadow-lg ring-1 ring-slate-200/40">
          <div className="mb-8">
            <p className="text-sm font-medium uppercase tracking-[0.25em] text-slate-500">
              Create account
            </p>
            <h2 className="mt-3 text-3xl font-semibold">Sign up</h2>
            <p className="mt-2 text-sm text-slate-500">
              Choose your role and register for the platform.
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

            {success && (
              <div className="rounded-2xl border border-emerald-200 bg-emerald-50 p-4 text-sm text-emerald-700">
                {success}
              </div>
            )}

            <div>
              <label
                htmlFor="name"
                className="text-sm font-medium text-slate-700"
              >
                Full name
              </label>
              <Input
                id="name"
                type="text"
                placeholder="Jane Doe"
                value={name}
                onChange={(e: ChangeEvent<HTMLInputElement>) =>
                  setName(e.target.value)
                }
                disabled={isLoading}
                className="mt-2"
                required
              />
            </div>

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
                placeholder="name@example.com"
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
                placeholder="Create a strong password"
                value={password}
                onChange={(e: ChangeEvent<HTMLInputElement>) =>
                  setPassword(e.target.value)
                }
                disabled={isLoading}
                className="mt-2"
                required
              />
            </div>

            <div>
              <label
                htmlFor="role"
                className="text-sm font-medium text-slate-700"
              >
                Account type
              </label>
              <select
                id="role"
                value={role}
                onChange={(e) =>
                  setRole(e.target.value as "admin" | "candidate")
                }
                className="mt-2 w-full rounded-2xl border border-slate-300 bg-slate-50 px-4 py-3 text-sm text-slate-900 outline-none transition focus:border-sky-500 focus:ring-2 focus:ring-sky-100"
              >
                <option value="admin">Admin</option>
                <option value="candidate">Candidate</option>
              </select>
            </div>

            <Button
              type="submit"
              className="w-full rounded-2xl py-3"
              disabled={isLoading}
            >
              {isLoading ? (
                <span className="inline-flex items-center justify-center gap-2">
                  <Loader2 className="h-4 w-4 animate-spin" /> Creating
                  account...
                </span>
              ) : (
                "Create account"
              )}
            </Button>
          </form>

          <p className="mt-6 text-center text-sm text-slate-500">
            Already have an account?{" "}
            <Link
              href="/login"
              className="font-medium text-sky-600 hover:text-sky-500"
            >
              Sign in
            </Link>
          </p>
        </div>
      </div>
    </div>
  );
}
