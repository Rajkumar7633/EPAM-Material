"use client";

import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
  type ReactNode,
} from "react";
import { usePathname, useRouter } from "next/navigation";
import { clearSession, getEmail, getToken, saveSession } from "@/lib/auth";

type AuthContextValue = {
  token: string | null;
  email: string | null;
  hydrated: boolean;
  logout: () => void;
  refreshAuth: () => void;
  login: (accessToken: string, email: string, role: string) => void;
};

const AuthContext = createContext<AuthContextValue | null>(null);

export function CandidateProviders({ children }: { children: ReactNode }) {
  const [token, setToken] = useState<string | null>(null);
  const [email, setEmail] = useState<string | null>(null);
  const [hydrated, setHydrated] = useState(false);
  const pathname = usePathname() ?? "/";
  const router = useRouter();

  const refreshAuth = useCallback(() => {
    setToken(getToken());
    setEmail(getEmail());
  }, []);

  const login = useCallback(
    (accessToken: string, mail: string, role: string) => {
      saveSession(accessToken, mail, role);
      refreshAuth();
    },
    [refreshAuth]
  );

  const logout = useCallback(() => {
    clearSession();
    setToken(null);
    setEmail(null);
    router.push("/login");
  }, [router]);

  useEffect(() => {
    refreshAuth();
    setHydrated(true);
  }, [refreshAuth]);

  useEffect(() => {
    if (!hydrated) return;
    if (pathname === "/login" && getToken()) {
      router.replace("/");
    }
  }, [hydrated, pathname, router]);

  useEffect(() => {
    if (!hydrated) return;
    const publicPaths = ["/login"];
    const publicPrefixes = ["/test/", "/results/"];
    const isPublic =
      publicPaths.some((p) => pathname === p) ||
      publicPrefixes.some((p) => pathname.startsWith(p));
    if (!isPublic && !getToken()) {
      const next = pathname ? encodeURIComponent(pathname) : "%2F";
      router.replace(`/login?next=${next}`);
    }
  }, [hydrated, pathname, router]);

  const value = useMemo(
    () => ({ token, email, hydrated, logout, refreshAuth, login }),
    [token, email, hydrated, logout, refreshAuth, login]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useCandidateAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error("useCandidateAuth must be used inside CandidateProviders");
  return ctx;
}
