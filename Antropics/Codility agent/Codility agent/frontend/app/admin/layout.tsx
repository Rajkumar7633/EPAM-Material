"use client";

import React, { useState } from "react";
import Link from "next/link";
import { usePathname } from "next/navigation";
import { cn } from "@/lib/utils";
import {
  BarChart3,
  FileText,
  Users,
  MessageSquareCode,
  TrendingUp,
  Settings,
  CircleDot,
  Menu,
  X,
} from "lucide-react";

const sidebarNavItems = [
  { label: "Overview", href: "/admin", icon: BarChart3 },
  { label: "Assessments", href: "/admin/assessments", icon: FileText },
  { label: "Candidates", href: "/admin/candidates", icon: Users },
  { label: "Questions", href: "/admin/questions", icon: MessageSquareCode },
  { label: "Results", href: "/admin/results", icon: TrendingUp },
  { label: "Settings", href: "/admin/settings", icon: Settings },
  { label: "Tests", href: "/admin/tests", icon: CircleDot },
];

export default function AdminLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  const pathname = usePathname();
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);

  return (
    <div className="min-h-screen bg-background text-foreground">
      {/* Top Header Bar */}
      <header className="bg-slate-800 text-white">
        <div className="px-6 py-3">
          <h2 className="text-sm font-semibold tracking-wide">
            CodEval Admin Console
          </h2>
          <p className="text-xs text-slate-300 mt-0.5">
            Assessment setup, monitoring, scoring and proctoring overview.
          </p>
        </div>
      </header>

      {/* Secondary Nav */}
      <nav className="border-b border-border bg-background px-6 py-2 flex items-center justify-between">
        <div className="flex items-center gap-4">
          <Link
            href="/"
            className="text-sm font-medium text-primary hover:underline"
          >
            Home
          </Link>
          <Link
            href="/login"
            className="text-sm font-medium text-primary hover:underline"
          >
            Login
          </Link>
          <Link
            href="/signup"
            className="text-sm font-medium text-primary hover:underline"
          >
            Sign Up
          </Link>
        </div>

        {/* Mobile menu toggle */}
        <button
          className="md:hidden p-1.5 rounded-md hover:bg-secondary transition-colors"
          onClick={() => setMobileMenuOpen(!mobileMenuOpen)}
          aria-label="Toggle navigation menu"
        >
          {mobileMenuOpen ? (
            <X className="w-5 h-5" />
          ) : (
            <Menu className="w-5 h-5" />
          )}
        </button>
      </nav>

      {/* Main Content Area */}
      <div className="flex">
        {/* Sidebar - Desktop */}
        <aside className="hidden md:flex flex-col w-52 min-h-[calc(100vh-5.5rem)] border-r border-border bg-background pt-6 px-3 shrink-0">
          <nav className="space-y-1">
            {sidebarNavItems.map((item) => {
              const isActive =
                item.href === "/admin"
                  ? pathname === "/admin"
                  : pathname.startsWith(item.href);
              const Icon = item.icon;
              return (
                <Link
                  key={item.href}
                  href={item.href}
                  className={cn(
                    "flex items-center gap-3 px-3 py-2.5 rounded-lg text-sm font-medium transition-colors",
                    isActive
                      ? "bg-primary/10 text-primary"
                      : "text-muted-foreground hover:bg-secondary hover:text-foreground"
                  )}
                >
                  <Icon className="w-4 h-4 shrink-0" />
                  {item.label}
                </Link>
              );
            })}
          </nav>
        </aside>

        {/* Sidebar - Mobile Overlay */}
        {mobileMenuOpen && (
          <div
            className="md:hidden fixed inset-0 z-40 bg-black/40"
            onClick={() => setMobileMenuOpen(false)}
          >
            <aside
              className="w-64 bg-background h-full border-r border-border pt-6 px-3 animate-in slide-in-from-left duration-200"
              onClick={(e) => e.stopPropagation()}
            >
              <nav className="space-y-1">
                {sidebarNavItems.map((item) => {
                  const isActive =
                    item.href === "/admin"
                      ? pathname === "/admin"
                      : pathname.startsWith(item.href);
                  const Icon = item.icon;
                  return (
                    <Link
                      key={item.href}
                      href={item.href}
                      onClick={() => setMobileMenuOpen(false)}
                      className={cn(
                        "flex items-center gap-3 px-3 py-2.5 rounded-lg text-sm font-medium transition-colors",
                        isActive
                          ? "bg-primary/10 text-primary"
                          : "text-muted-foreground hover:bg-secondary hover:text-foreground"
                      )}
                    >
                      <Icon className="w-4 h-4 shrink-0" />
                      {item.label}
                    </Link>
                  );
                })}
              </nav>
            </aside>
          </div>
        )}

        {/* Page Content */}
        <main className="flex-1 min-w-0 overflow-auto">{children}</main>
      </div>
    </div>
  );
}
