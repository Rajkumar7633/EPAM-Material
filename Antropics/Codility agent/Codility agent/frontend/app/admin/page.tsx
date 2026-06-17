"use client";

import React from "react";
import Link from "next/link";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Separator } from "@/components/ui/separator";
import {
  FileText,
  Users,
  MessageSquareCode,
  CircleCheckBig,
  Clock,
  UserPlus,
  AlertTriangle,
  TrendingUp,
  ClipboardList,
  FilePlus,
} from "lucide-react";

/* ------------------------------------------------------------------ */
/*  Mock data                                                          */
/* ------------------------------------------------------------------ */

const stats = [
  {
    title: "Total Assessments",
    value: "24",
    change: "+12%",
    subtitle: "from last month",
    icon: FileText,
  },
  {
    title: "Active Candidates",
    value: "156",
    change: "+8%",
    subtitle: "from last month",
    icon: Users,
  },
  {
    title: "Questions Created",
    value: "342",
    change: "+23%",
    subtitle: "from last month",
    icon: MessageSquareCode,
  },
  {
    title: "Avg. Completion Rate",
    value: "87%",
    change: "+5%",
    subtitle: "from last month",
    icon: CircleCheckBig,
  },
];

const recentActivity = [
  {
    icon: ClipboardList,
    iconBg: "bg-blue-100 text-blue-600",
    text: 'New assessment "Java Fundamentals" created',
    time: "2 hours ago",
  },
  {
    icon: UserPlus,
    iconBg: "bg-amber-100 text-amber-600",
    text: "45 candidates registered for Spring Boot test",
    time: "4 hours ago",
  },
  {
    icon: TrendingUp,
    iconBg: "bg-purple-100 text-purple-600",
    text: 'Test results for "React Components" are ready',
    time: "6 hours ago",
  },
  {
    icon: AlertTriangle,
    iconBg: "bg-red-100 text-red-600",
    text: "Proctoring alert: Candidate #123 suspicious activity",
    time: "8 hours ago",
  },
];

const quickActions = [
  {
    title: "Create Assessment",
    description: "Set up a new coding test",
    icon: FilePlus,
    href: "/admin/assessments",
  },
  {
    title: "Invite Candidates",
    description: "Send assessment invites",
    icon: Users,
    href: "/admin/candidates",
  },
  {
    title: "View Reports",
    description: "Check performance analytics",
    icon: TrendingUp,
    href: "/admin/results",
  },
];

/* ------------------------------------------------------------------ */
/*  Page                                                               */
/* ------------------------------------------------------------------ */

export default function AdminDashboard() {
  return (
    <div className="p-6 lg:p-8 space-y-8 max-w-[1400px]">
      {/* Page Header */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div className="flex items-center gap-3">
          <h1 className="text-2xl font-bold text-foreground tracking-tight">
            CodEval Admin Dashboard
          </h1>
          <Badge className="bg-emerald-100 text-emerald-700 border-emerald-200 hover:bg-emerald-100">
            Live
          </Badge>
        </div>

        <div className="flex items-center gap-3">
          <Button
            variant="outline"
            className="border-primary text-primary hover:bg-primary hover:text-primary-foreground transition-colors"
            asChild
          >
            <Link href="/admin/results">
              <Clock className="w-4 h-4 mr-2" />
              Live Monitoring
            </Link>
          </Button>
          <Button asChild>
            <Link href="/admin/assessments">Create Assessment</Link>
          </Button>
        </div>
      </div>

      {/* Stats Cards */}
      <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-4">
        {stats.map((stat) => {
          const Icon = stat.icon;
          return (
            <Card
              key={stat.title}
              className="group hover:shadow-md transition-shadow duration-200"
            >
              <CardHeader className="flex flex-row items-center justify-between pb-2">
                <CardTitle className="text-sm font-medium text-muted-foreground">
                  {stat.title}
                </CardTitle>
                <Icon className="w-4 h-4 text-muted-foreground group-hover:text-primary transition-colors" />
              </CardHeader>
              <CardContent>
                <div className="text-3xl font-bold text-foreground">
                  {stat.value}
                </div>
                <p className="text-xs text-muted-foreground mt-1">
                  <span className="text-emerald-600 font-medium">
                    {stat.change}
                  </span>{" "}
                  {stat.subtitle}
                </p>
              </CardContent>
            </Card>
          );
        })}
      </div>

      {/* Recent Activity */}
      <div>
        <div className="mb-4">
          <h2 className="text-lg font-semibold text-foreground">
            Recent Activity
          </h2>
          <p className="text-sm text-muted-foreground">
            Latest updates from your assessment platform
          </p>
        </div>

        <Card>
          <CardContent className="p-0">
            {recentActivity.map((item, idx) => {
              const Icon = item.icon;
              return (
                <React.Fragment key={idx}>
                  <div className="flex items-start gap-4 px-6 py-4 hover:bg-secondary/50 transition-colors">
                    <div
                      className={`w-9 h-9 rounded-full flex items-center justify-center shrink-0 ${item.iconBg}`}
                    >
                      <Icon className="w-4 h-4" />
                    </div>
                    <div className="min-w-0 flex-1">
                      <p className="text-sm font-medium text-foreground leading-snug">
                        {item.text}
                      </p>
                      <p className="text-xs text-muted-foreground mt-0.5">
                        {item.time}
                      </p>
                    </div>
                  </div>
                  {idx < recentActivity.length - 1 && <Separator />}
                </React.Fragment>
              );
            })}
          </CardContent>
        </Card>
      </div>

      {/* Quick Actions */}
      <div>
        <div className="mb-4">
          <h2 className="text-lg font-semibold text-foreground">
            Quick Actions
          </h2>
          <p className="text-sm text-muted-foreground">
            Common tasks to get you started
          </p>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
          {quickActions.map((action) => {
            const Icon = action.icon;
            return (
              <Link key={action.title} href={action.href} className="group">
                <div className="bg-primary rounded-xl p-6 text-primary-foreground hover:bg-primary/90 transition-colors h-full">
                  <Icon className="w-8 h-8 mb-4 opacity-90" />
                  <h3 className="font-semibold text-base">{action.title}</h3>
                  <p className="text-sm opacity-80 mt-1">
                    {action.description}
                  </p>
                </div>
              </Link>
            );
          })}
        </div>
      </div>
    </div>
  );
}
