"use client";

import type { ReactNode } from "react";
import Link from "next/link";
import { usePathname } from "next/navigation";
import { LayoutDashboard, LogOut } from "lucide-react";
import { useCandidateAuth } from "./CandidateProviders";
import { LoadingShell } from "./LoadingShell";

export function AppChrome({ children }: { children: ReactNode }) {
  const pathname = usePathname() ?? "/";
  const { token, email, logout, hydrated } = useCandidateAuth();
  const onLogin = pathname === "/login";
  const showNav = hydrated && !!token && !onLogin;

  if (hydrated && !onLogin && !token) {
    return <LoadingShell label="Redirecting to sign in…" />;
  }

  if (!hydrated && !onLogin) {
    return <LoadingShell label="Loading workspace…" />;
  }

  return (
    <>
      {showNav ? (
        <header className="sticky top-0 z-50 border-b border-slate-800/90 bg-[#0a0f1a]/95 backdrop-blur-md">
          <div className="mx-auto flex max-w-[1800px] items-center justify-between gap-4 px-4 py-3 sm:px-6">
            <div className="flex items-center gap-3">
              <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-gradient-to-br from-cyan-400 to-blue-600 text-sm font-bold text-slate-950 shadow-lg shadow-cyan-500/20">
                CE
              </div>
              <div>
                <p className="text-sm font-semibold tracking-tight text-white">CodEval</p>
                <p className="text-xs text-slate-500">Secure assessment workspace</p>
              </div>
            </div>
            <div className="flex items-center gap-3 sm:gap-4">
              <span className="hidden max-w-[200px] truncate text-sm text-slate-400 sm:inline">{email}</span>
              <Link
                href="/"
                className="inline-flex items-center gap-1.5 rounded-lg px-2 py-1.5 text-sm font-medium text-cyan-400 transition hover:bg-slate-800/80 hover:text-cyan-300"
              >
                <LayoutDashboard className="h-4 w-4 shrink-0" />
                <span className="hidden sm:inline">Dashboard</span>
              </Link>
              <button
                type="button"
                onClick={logout}
                className="inline-flex items-center gap-1.5 rounded-lg border border-slate-700 bg-slate-900/50 px-3 py-1.5 text-sm text-slate-200 transition hover:border-slate-600 hover:bg-slate-800"
              >
                <LogOut className="h-4 w-4" />
                Sign out
              </button>
            </div>
          </div>
        </header>
      ) : null}
      {children}
    </>
  );
}
