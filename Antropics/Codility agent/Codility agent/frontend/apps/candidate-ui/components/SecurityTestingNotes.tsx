"use client";

import { KeyRound, Link2, ShieldAlert, Globe } from "lucide-react";

/**
 * Four security-related checks useful when validating the candidate experience end-to-end.
 */
export function SecurityTestingNotes() {
  const items = [
    {
      icon: KeyRound,
      title: "Authenticated access",
      body:
        "Sign in posts to the API gateway at /api/auth/login. JWT access tokens are intended for browser-side calls only over HTTPS in production; never embed secrets in the exam bundle.",
    },
    {
      icon: Link2,
      title: "Session-bound assessment",
      body:
        "Each invite produces a unique session id in the URL (/test/{sessionId}). Treat the link like a capability token—do not forward it to untrusted parties.",
    },
    {
      icon: ShieldAlert,
      title: "Proctoring & integrity signals",
      body:
        "Camera permission and proctoring events (focus loss, risk hints) are recorded server-side and appear in Admin → session detail and Proctoring for reviewers.",
    },
    {
      icon: Globe,
      title: "Gateway boundary",
      body:
        "The candidate UI should call http://localhost:8080 (NEXT_PUBLIC_API_BASE) so CORS and routing stay consistent; avoid pointing the browser at raw service ports (8081–8085) except for debugging.",
    },
  ];

  return (
    <section className="mt-10 rounded-2xl border border-slate-800 bg-slate-900/50 p-6">
      <h2 className="text-sm font-semibold uppercase tracking-wide text-cyan-400/90">
        Security checks for testing (candidate side)
      </h2>
      <p className="mt-1 text-xs text-slate-500">
        Use these four areas when validating local or staging builds before a live assessment.
      </p>
      <ul className="mt-5 grid gap-4 sm:grid-cols-2">
        {items.map(({ icon: Icon, title, body }) => (
          <li
            key={title}
            className="rounded-xl border border-slate-800/80 bg-slate-950/40 p-4 text-left"
          >
            <div className="flex gap-3">
              <Icon className="mt-0.5 h-5 w-5 shrink-0 text-cyan-500/80" aria-hidden />
              <div>
                <h3 className="text-sm font-medium text-slate-200">{title}</h3>
                <p className="mt-1 text-xs leading-relaxed text-slate-400">{body}</p>
              </div>
            </div>
          </li>
        ))}
      </ul>
    </section>
  );
}
