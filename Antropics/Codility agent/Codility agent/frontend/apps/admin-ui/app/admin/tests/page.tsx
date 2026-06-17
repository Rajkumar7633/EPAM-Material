"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { Search, Shield, FileText, Loader2, ExternalLink } from "lucide-react";
import { apiUrl } from "../../lib/api";

type TestEntity = {
  id: string | number;
  title: string;
  status: string;
};

export default function AdminTestsPage() {
  const [tests, setTests] = useState<TestEntity[]>([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState("");

  useEffect(() => {
    fetch(apiUrl("/api/test-management/tests"))
      .then((r) => r.json())
      .then((data) => setTests(Array.isArray(data) ? data : []))
      .catch(() => setTests([]))
      .finally(() => setLoading(false));
  }, []);

  const filtered = tests.filter((t) =>
    String(t.title ?? "").toLowerCase().includes(search.toLowerCase()) ||
    String(t.id ?? "").toLowerCase().includes(search.toLowerCase())
  );

  return (
    <div className="p-6 space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold">Tests</h1>
          <p className="text-sm text-muted-foreground">All tests stored in test-management-service</p>
        </div>
        <Button asChild>
          <Link href="/admin/assessments">
            <FileText className="w-4 h-4 mr-2" />
            Go to Assessments
          </Link>
        </Button>
      </div>

      <div className="relative max-w-sm">
        <Search className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-muted-foreground" />
        <Input
          placeholder="Search tests…"
          className="pl-9"
          value={search}
          onChange={(e) => setSearch(e.target.value)}
        />
      </div>

      {loading ? (
        <div className="flex items-center gap-2 text-muted-foreground">
          <Loader2 className="w-4 h-4 animate-spin" /> Loading…
        </div>
      ) : filtered.length === 0 ? (
        <Card className="border-0 shadow-sm">
          <CardContent className="py-16 text-center">
            <Shield className="w-10 h-10 mx-auto mb-3 text-muted-foreground/30" />
            <p className="text-muted-foreground text-sm">
              No tests found. Create one from{" "}
              <Link href="/admin/assessments" className="underline">
                Assessments
              </Link>
              .
            </p>
          </CardContent>
        </Card>
      ) : (
        <div className="grid gap-3">
          {filtered.map((t) => (
            <Card key={t.id} className="border-0 shadow-sm hover:shadow-md transition-shadow">
              <CardHeader className="py-3 px-4">
                <div className="flex items-center gap-3">
                  <div className="p-2 bg-blue-50 rounded-lg shrink-0">
                    <Shield className="w-4 h-4 text-blue-600" />
                  </div>
                  <div className="flex-1 min-w-0">
                    <CardTitle className="text-base truncate">{t.title || "Untitled test"}</CardTitle>
                    <CardDescription>
                      ID: <code className="text-xs">{t.id}</code>
                    </CardDescription>
                  </div>
                  <Badge variant={t.status === "ACTIVE" ? "default" : "secondary"} className="shrink-0">
                    {t.status ?? "DRAFT"}
                  </Badge>
                  <Button variant="ghost" size="sm" asChild>
                    <Link href={`/admin/candidates`}>
                      <ExternalLink className="w-3.5 h-3.5 mr-1" />
                      Invite
                    </Link>
                  </Button>
                </div>
              </CardHeader>
            </Card>
          ))}
        </div>
      )}
    </div>
  );
}
