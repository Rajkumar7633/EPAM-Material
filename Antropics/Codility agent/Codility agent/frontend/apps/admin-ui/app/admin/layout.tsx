"use client";

import { type ReactNode, useEffect, useState } from "react";
import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import {
  BarChart3,
  Users,
  FileText,
  Settings,
  TestTube,
  Shield,
  TrendingUp,
  LogOut,
  Bell,
  Bot,
  BrainCircuit,
  Rocket,
} from "lucide-react";

const navigation = [
  { id: "wizard", label: "🚀 Launch Wizard", icon: Rocket, href: "/admin/wizard" },
  { id: "overview", label: "Dashboard", icon: BarChart3, href: "/admin" },
  { id: "assessments", label: "Assessments", icon: FileText, href: "/admin/assessments" },
  { id: "questions", label: "Questions", icon: TestTube, href: "/admin/questions" },
  { id: "candidates", label: "Candidates", icon: Users, href: "/admin/candidates" },
  { id: "results", label: "Results", icon: TrendingUp, href: "/admin/results" },
  { id: "proctoring", label: "Proctoring", icon: Bot, href: "/admin/proctoring" },
  { id: "agents", label: "AI Agents", icon: BrainCircuit, href: "/admin/agents" },
  { id: "settings", label: "Settings", icon: Settings, href: "/admin/settings" },
];

export default function AdminLayout({ children }: { children: ReactNode }) {
  const pathname = usePathname();
  const router = useRouter();

  const [adminEmail, setAdminEmail] = useState("Admin");

  useEffect(() => {
    setAdminEmail(localStorage.getItem("codeval_email") ?? "Admin");
  }, []);

  const handleLogout = () => {
    localStorage.removeItem("codeval_token");
    localStorage.removeItem("codeval_email");
    router.push("/login");
  };

  return (
    <div className="min-h-screen bg-gray-50 flex flex-col">
      {/* Top Header */}
      <header className="bg-slate-900 text-white px-6 py-3 flex items-center justify-between shrink-0 z-30 sticky top-0">
        <div className="flex items-center gap-3">
          <div className="w-9 h-9 rounded-xl bg-gradient-to-br from-blue-500 to-green-500 flex items-center justify-center font-bold text-sm">
            CV
          </div>
          <div>
            <span className="font-semibold text-sm">CodEval Admin Console</span>
            <Badge variant="secondary" className="ml-2 bg-green-900 text-green-300 text-xs">
              Live
            </Badge>
          </div>
        </div>
        <div className="flex items-center gap-3">
          <Button variant="ghost" size="sm" className="text-slate-300 hover:text-white hover:bg-slate-700">
            <Bell className="w-4 h-4" />
          </Button>
          <span className="text-slate-400 text-sm hidden sm:block">{adminEmail}</span>
          <Button
            variant="ghost"
            size="sm"
            className="text-slate-300 hover:text-red-400 hover:bg-slate-700"
            onClick={handleLogout}
          >
            <LogOut className="w-4 h-4 mr-1" />
            <span className="hidden sm:inline">Logout</span>
          </Button>
        </div>
      </header>

      <div className="flex flex-1 overflow-hidden">
        {/* Sidebar */}
        <aside className="w-56 bg-white border-r border-gray-200 shrink-0 overflow-y-auto">
          <nav className="p-3 space-y-1">
            {navigation.map((item) => {
              const Icon = item.icon;
              const isActive =
                item.href === "/admin"
                  ? pathname === "/admin"
                  : pathname.startsWith(item.href);
              return (
                <Link
                  key={item.id}
                  href={item.href}
                  className={`flex items-center gap-3 px-3 py-2 rounded-lg text-sm transition-colors ${
                    isActive
                      ? "bg-blue-50 text-blue-700 font-medium border-r-2 border-blue-600"
                      : "text-gray-600 hover:bg-gray-100 hover:text-gray-900"
                  }`}
                >
                  <Icon className="w-4 h-4 shrink-0" />
                  {item.label}
                </Link>
              );
            })}
          </nav>

          {/* Service status pills */}
          <div className="px-3 py-4 border-t border-gray-100 space-y-1.5">
            <p className="text-xs font-semibold text-gray-400 uppercase tracking-wider mb-2">Services</p>
            {[
              { name: "Gateway :8080", color: "bg-green-500" },
              { name: "Auth :8081", color: "bg-green-500" },
              { name: "Agent :8090", color: "bg-green-500" },
              { name: "Redis :6379", color: "bg-amber-400" },
              { name: "Kafka :9092", color: "bg-amber-400" },
            ].map((s) => (
              <div key={s.name} className="flex items-center gap-2 text-xs text-gray-500">
                <span className={`w-2 h-2 rounded-full ${s.color}`} />
                {s.name}
              </div>
            ))}
          </div>
        </aside>

        {/* Page content */}
        <main className="flex-1 overflow-y-auto">{children}</main>
      </div>
    </div>
  );
}
