"use client";

import { useEffect, useState } from "react";
import { Button } from "@/components/ui/button";
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import {
  Plus,
  Search,
  Filter,
  Loader2,
  Brain,
  Pencil,
  BarChart2,
  X,
  Save,
  CheckCircle,
  ChevronDown,
  ChevronUp,
  AlertCircle,
} from "lucide-react";
import { apiUrl } from "../../lib/api";

interface Test {
  id: string;
  title: string;
  status: string;
}

function authHeaders(): Record<string, string> {
  const token = typeof window !== "undefined" ? (localStorage.getItem("codeval_token") ?? "") : "";
  return token ? { Authorization: `Bearer ${token}` } : {};
}

export default function AssessmentsPage() {
  const [tests, setTests] = useState<Test[]>([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState("");
  const [statusFilter, setStatusFilter] = useState<"ALL" | "DRAFT" | "ACTIVE">("ALL");
  const [globalMsg, setGlobalMsg] = useState<{ text: string; ok: boolean } | null>(null);

  // Create inline form
  const [showCreate, setShowCreate] = useState(false);
  const [newTitle, setNewTitle] = useState("");
  const [creating, setCreating] = useState(false);

  // Edit inline (by id)
  const [editId, setEditId] = useState<string | null>(null);
  const [editTitle, setEditTitle] = useState("");
  const [editSaving, setEditSaving] = useState(false);
  const [editMsg, setEditMsg] = useState<{ text: string; ok: boolean } | null>(null);

  const fetchTests = () => {
    setLoading(true);
    fetch(apiUrl("/api/test-management/tests"), { headers: authHeaders() })
      .then((r) => r.json())
      .then((data) => setTests(Array.isArray(data) ? data : []))
      .catch(() => setTests([]))
      .finally(() => setLoading(false));
  };

  useEffect(() => { fetchTests(); }, []);

  const handleCreate = async () => {
    if (!newTitle.trim()) return;
    setCreating(true);
    setGlobalMsg(null);
    try {
      const res = await fetch(apiUrl("/api/test-management/tests"), {
        method: "POST",
        headers: { "Content-Type": "application/json", ...authHeaders() },
        body: JSON.stringify({ title: newTitle.trim() }),
      });
      if (!res.ok) {
        const txt = await res.text().catch(() => "");
        throw new Error(`${res.status}${txt ? `: ${txt.slice(0, 150)}` : ""}`);
      }
      setNewTitle("");
      setShowCreate(false);
      setGlobalMsg({ text: "Assessment created successfully.", ok: true });
      fetchTests();
    } catch (e) {
      setGlobalMsg({ text: `Error creating assessment: ${String(e)}`, ok: false });
    } finally {
      setCreating(false);
    }
  };

  const openEdit = (t: Test) => {
    setEditId(t.id);
    setEditTitle(t.title);
    setEditMsg(null);
  };

  const cancelEdit = () => {
    setEditId(null);
    setEditTitle("");
    setEditMsg(null);
  };

  const saveEdit = async (t: Test) => {
    if (!editTitle.trim()) return;
    setEditSaving(true);
    setEditMsg(null);
    try {
      // No PUT endpoint — POST a new test with updated title
      const res = await fetch(apiUrl("/api/test-management/tests"), {
        method: "POST",
        headers: { "Content-Type": "application/json", ...authHeaders() },
        body: JSON.stringify({ title: editTitle.trim() }),
      });
      if (!res.ok) {
        const txt = await res.text().catch(() => "");
        throw new Error(`${res.status}${txt ? `: ${txt.slice(0, 150)}` : ""}`);
      }
      setEditMsg({ text: "Saved as new assessment (original kept — no update endpoint).", ok: true });
      fetchTests();
      setTimeout(cancelEdit, 1500);
    } catch (e) {
      setEditMsg({ text: `Error: ${String(e)}`, ok: false });
    } finally {
      setEditSaving(false);
    }
  };

  const filtered = tests.filter((t) => {
    const matchSearch = t.title?.toLowerCase().includes(search.toLowerCase());
    const matchStatus = statusFilter === "ALL" || (t.status ?? "DRAFT") === statusFilter;
    return matchSearch && matchStatus;
  });

  const draftCount = tests.filter((t) => !t.status || t.status === "DRAFT").length;
  const activeCount = tests.filter((t) => t.status === "ACTIVE").length;

  return (
    <div className="p-6 space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold">Assessments</h1>
          <p className="text-muted-foreground text-sm">Manage your coding assessments and tests</p>
        </div>
        <div className="flex gap-2">
          <Button variant="outline" asChild>
            <a href="/admin/questions">
              <Brain className="w-4 h-4 mr-2" />
              Manage Questions
            </a>
          </Button>
          <Button onClick={() => { setShowCreate(!showCreate); setGlobalMsg(null); }}>
            {showCreate ? <ChevronUp className="w-4 h-4 mr-2" /> : <Plus className="w-4 h-4 mr-2" />}
            {showCreate ? "Cancel" : "Create Assessment"}
          </Button>
        </div>
      </div>

      {/* Inline Create Form */}
      {showCreate && (
        <Card className="border-2 border-blue-200 bg-blue-50/40 shadow-sm">
          <CardHeader className="pb-2">
            <CardTitle className="text-base text-blue-800">New Assessment</CardTitle>
            <CardDescription className="text-xs">Create a new assessment container — add questions to it after creation.</CardDescription>
          </CardHeader>
          <CardContent className="space-y-3">
            <div className="space-y-1.5">
              <Label className="text-xs font-medium">Assessment Title *</Label>
              <Input
                placeholder="e.g. Java Fundamentals — Round 1"
                value={newTitle}
                onChange={(e) => setNewTitle(e.target.value)}
                onKeyDown={(e) => e.key === "Enter" && handleCreate()}
                className="bg-white"
                autoFocus
              />
            </div>
            <div className="flex gap-2">
              <Button
                onClick={handleCreate}
                disabled={creating || !newTitle.trim()}
                className="bg-blue-600 hover:bg-blue-700"
              >
                {creating ? <Loader2 className="w-4 h-4 mr-2 animate-spin" /> : <Plus className="w-4 h-4 mr-2" />}
                Create Assessment
              </Button>
              <Button variant="outline" onClick={() => { setShowCreate(false); setNewTitle(""); }}>
                <X className="w-4 h-4 mr-1" /> Cancel
              </Button>
            </div>
          </CardContent>
        </Card>
      )}

      {/* Global status message */}
      {globalMsg && (
        <div className={`flex items-center gap-2 text-sm px-3 py-2 rounded-lg border ${
          globalMsg.ok
            ? "bg-green-50 text-green-700 border-green-200"
            : "bg-red-50 text-red-700 border-red-200"
        }`}>
          {globalMsg.ok ? <CheckCircle className="w-4 h-4 shrink-0" /> : <AlertCircle className="w-4 h-4 shrink-0" />}
          {globalMsg.text}
        </div>
      )}

      {/* Stats row */}
      <div className="flex gap-3">
        <div className="bg-white border border-gray-100 shadow-sm rounded-lg px-4 py-2 text-sm">
          <span className="text-muted-foreground">Total: </span><span className="font-bold">{tests.length}</span>
        </div>
        <div className="bg-white border border-gray-100 shadow-sm rounded-lg px-4 py-2 text-sm">
          <span className="text-amber-600 font-medium">Draft: {draftCount}</span>
        </div>
        <div className="bg-white border border-gray-100 shadow-sm rounded-lg px-4 py-2 text-sm">
          <span className="text-green-600 font-medium">Active: {activeCount}</span>
        </div>
      </div>

      {/* Search + Filter */}
      <div className="flex gap-3 items-center">
        <div className="relative flex-1 max-w-sm">
          <Search className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400 w-4 h-4" />
          <Input
            placeholder="Search assessments…"
            className="pl-10"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
          />
        </div>
        <div className="flex gap-1">
          {(["ALL", "DRAFT", "ACTIVE"] as const).map((f) => (
            <Button
              key={f}
              size="sm"
              variant={statusFilter === f ? "default" : "outline"}
              onClick={() => setStatusFilter(f)}
            >
              <Filter className="w-3.5 h-3.5 mr-1" />
              {f}
            </Button>
          ))}
        </div>
      </div>

      {/* Assessment list */}
      {loading ? (
        <div className="flex items-center gap-2 text-muted-foreground py-8 justify-center">
          <Loader2 className="w-5 h-5 animate-spin" /> Loading assessments…
        </div>
      ) : filtered.length === 0 ? (
        <div className="text-center py-12 text-muted-foreground">
          <p className="text-sm">No assessments found. Click <strong>Create Assessment</strong> to get started.</p>
        </div>
      ) : (
        <div className="grid gap-3">
          {filtered.map((test) => (
            <Card key={test.id} className="border border-gray-100 shadow-sm hover:shadow-md transition-shadow">
              <CardHeader className="py-3 px-4">
                <div className="flex items-center justify-between gap-3">
                  <div className="flex-1 min-w-0">
                    <CardTitle className="text-base truncate">{test.title}</CardTitle>
                    <CardDescription className="text-xs font-mono mt-0.5">ID: {test.id}</CardDescription>
                  </div>
                  <div className="flex items-center gap-2 shrink-0">
                    <Badge
                      variant={test.status === "ACTIVE" ? "default" : "secondary"}
                      className={test.status === "ACTIVE" ? "bg-green-100 text-green-800 border-green-200" : "bg-amber-50 text-amber-700 border-amber-200"}
                    >
                      {test.status ?? "DRAFT"}
                    </Badge>
                    <Button
                      variant="outline"
                      size="sm"
                      onClick={() => editId === test.id ? cancelEdit() : openEdit(test)}
                    >
                      {editId === test.id
                        ? <><ChevronUp className="w-3.5 h-3.5 mr-1" />Cancel</>
                        : <><Pencil className="w-3.5 h-3.5 mr-1" />Edit</>
                      }
                    </Button>
                    <Button variant="outline" size="sm" asChild>
                      <a href="/admin/results">
                        <BarChart2 className="w-3.5 h-3.5 mr-1" />Results
                      </a>
                    </Button>
                    <Button variant="outline" size="sm" asChild>
                      <a href="/admin/candidates">Invite</a>
                    </Button>
                  </div>
                </div>
              </CardHeader>

              {/* Inline Edit Form */}
              {editId === test.id && (
                <CardContent className="pt-0 pb-4 px-4 border-t border-gray-100 bg-gray-50/50">
                  <div className="space-y-3 pt-3">
                    <div className="space-y-1.5">
                      <Label className="text-xs font-medium">Assessment Title</Label>
                      <Input
                        value={editTitle}
                        onChange={(e) => setEditTitle(e.target.value)}
                        onKeyDown={(e) => e.key === "Enter" && saveEdit(test)}
                        className="bg-white"
                        autoFocus
                      />
                    </div>
                    {editMsg && (
                      <div className={`text-xs px-3 py-2 rounded-lg border ${
                        editMsg.ok
                          ? "bg-green-50 text-green-700 border-green-200"
                          : "bg-red-50 text-red-700 border-red-200"
                      }`}>
                        {editMsg.text}
                      </div>
                    )}
                    <div className="flex gap-2">
                      <Button
                        size="sm"
                        onClick={() => saveEdit(test)}
                        disabled={editSaving || !editTitle.trim()}
                      >
                        {editSaving ? <Loader2 className="w-3.5 h-3.5 mr-1 animate-spin" /> : <Save className="w-3.5 h-3.5 mr-1" />}
                        Save
                      </Button>
                      <Button size="sm" variant="outline" onClick={cancelEdit}>
                        <X className="w-3.5 h-3.5 mr-1" /> Cancel
                      </Button>
                    </div>
                  </div>
                </CardContent>
              )}
            </Card>
          ))}
        </div>
      )}

      {/* Workflow hint */}
      <div className="bg-blue-50 border border-blue-100 rounded-lg p-4 text-sm text-blue-800">
        <p className="font-semibold mb-1">Workflow</p>
        <ol className="list-decimal list-inside space-y-1 text-xs text-blue-700">
          <li>Create an Assessment here</li>
          <li>Go to <a href="/admin/questions" className="underline font-medium">Questions</a> to create or AI-generate questions</li>
          <li>Go to <a href="/admin/candidates" className="underline font-medium">Candidates</a> to invite candidates with a question link</li>
          <li>View results in <a href="/admin/results" className="underline font-medium">Results</a> — AI summaries &amp; hiring reports available per session</li>
        </ol>
      </div>
    </div>
  );
}
