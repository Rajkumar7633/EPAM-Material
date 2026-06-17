'use client';

import { useState, useEffect } from 'react';
import Link from 'next/link';
import { Button } from '@/components/ui/button';
import { AdminNavbar } from '@/components/shared/admin-navbar';
import { Plus, Search, Trash2, Edit, Eye } from 'lucide-react';

interface Question {
  id: string;
  title: string;
  topic: string;
  difficulty: 'EASY' | 'MEDIUM' | 'HARD';
  status: 'DRAFT' | 'PUBLISHED' | 'ARCHIVED';
  createdAt: string;
}

const SAMPLE_QUESTIONS: Question[] = [
  {
    id: '1',
    title: 'Two Sum Problem',
    topic: 'Arrays',
    difficulty: 'EASY',
    status: 'PUBLISHED',
    createdAt: '2024-01-15',
  },
  {
    id: '2',
    title: 'Binary Tree Traversal',
    topic: 'Trees',
    difficulty: 'MEDIUM',
    status: 'PUBLISHED',
    createdAt: '2024-01-14',
  },
  {
    id: '3',
    title: 'Dynamic Programming Complex',
    topic: 'DP',
    difficulty: 'HARD',
    status: 'DRAFT',
    createdAt: '2024-01-13',
  },
];

export default function QuestionsPage() {
  const [questions, setQuestions] = useState<Question[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState('');

  useEffect(() => {
    // Simulate loading
    setTimeout(() => {
      setQuestions(SAMPLE_QUESTIONS);
      setIsLoading(false);
    }, 500);
  }, []);

  const getDifficultyColor = (difficulty: string) => {
    switch (difficulty) {
      case 'EASY':
        return 'text-accent';
      case 'MEDIUM':
        return 'text-primary';
      case 'HARD':
        return 'text-destructive';
      default:
        return 'text-muted-foreground';
    }
  };

  const getStatusBadge = (status: string) => {
    const baseClass = 'px-2 py-1 rounded text-xs font-medium';
    switch (status) {
      case 'PUBLISHED':
        return `${baseClass} bg-accent/20 text-accent`;
      case 'DRAFT':
        return `${baseClass} bg-muted text-muted-foreground`;
      case 'ARCHIVED':
        return `${baseClass} bg-destructive/20 text-destructive`;
      default:
        return `${baseClass} bg-muted text-muted-foreground`;
    }
  };

  const filteredQuestions = questions.filter(q =>
    q.title.toLowerCase().includes(searchTerm.toLowerCase()) ||
    q.topic.toLowerCase().includes(searchTerm.toLowerCase())
  );

  return (
    <div className="min-h-screen bg-background">
      <AdminNavbar />

      <main className="max-w-6xl mx-auto px-4 sm:px-6 py-8">
        <div className="flex items-center justify-between mb-8">
          <div>
            <h1 className="text-3xl font-bold text-foreground">Questions Bank</h1>
            <p className="text-sm text-muted-foreground mt-1">Manage and organize your questions</p>
          </div>
          <div className="flex gap-3">
            <Link href="/admin/questions/generate">
              <Button size="sm" className="gap-2">
                <Plus className="w-4 h-4" />
                Generate with AI
              </Button>
            </Link>
            <Link href="/admin/questions/create">
              <Button size="sm" variant="outline" className="gap-2">
                <Plus className="w-4 h-4" />
                Create Manual
              </Button>
            </Link>
          </div>
        </div>

        {/* Search Bar */}
        <div className="mb-6 relative">
          <Search className="absolute left-3 top-3 w-4 h-4 text-muted-foreground" />
          <input
            type="text"
            placeholder="Search questions..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            className="w-full pl-10 pr-4 py-2 border border-border rounded-lg bg-background text-foreground placeholder-muted-foreground"
          />
        </div>

        {/* Questions Table */}
        {isLoading ? (
          <div className="space-y-2 animate-pulse">
            {[...Array(5)].map((_, i) => (
              <div key={i} className="border border-border rounded-lg p-4 h-12"></div>
            ))}
          </div>
        ) : filteredQuestions.length === 0 ? (
          <div className="border border-border rounded-lg p-8 text-center">
            <p className="text-sm text-muted-foreground">No questions found</p>
          </div>
        ) : (
          <div className="border border-border rounded-lg overflow-hidden">
            <table className="w-full">
              <thead className="border-b border-border bg-secondary/30">
                <tr>
                  <th className="px-4 py-3 text-left text-xs font-semibold text-foreground">Title</th>
                  <th className="px-4 py-3 text-left text-xs font-semibold text-foreground">Topic</th>
                  <th className="px-4 py-3 text-left text-xs font-semibold text-foreground">Difficulty</th>
                  <th className="px-4 py-3 text-left text-xs font-semibold text-foreground">Status</th>
                  <th className="px-4 py-3 text-left text-xs font-semibold text-foreground">Created</th>
                  <th className="px-4 py-3 text-right text-xs font-semibold text-foreground">Actions</th>
                </tr>
              </thead>
              <tbody>
                {filteredQuestions.map((question, idx) => (
                  <tr key={question.id} className={idx !== filteredQuestions.length - 1 ? 'border-b border-border' : ''}>
                    <td className="px-4 py-3 text-sm text-foreground">{question.title}</td>
                    <td className="px-4 py-3 text-sm text-muted-foreground">{question.topic}</td>
                    <td className="px-4 py-3 text-sm">
                      <span className={`font-medium ${getDifficultyColor(question.difficulty)}`}>
                        {question.difficulty}
                      </span>
                    </td>
                    <td className="px-4 py-3">
                      <span className={getStatusBadge(question.status)}>{question.status}</span>
                    </td>
                    <td className="px-4 py-3 text-sm text-muted-foreground">{question.createdAt}</td>
                    <td className="px-4 py-3 text-right">
                      <div className="flex gap-2 justify-end">
                        <Link href={`/admin/questions/${question.id}`}>
                          <Button size="xs" variant="ghost" className="w-8 h-8 p-0">
                            <Eye className="w-4 h-4" />
                          </Button>
                        </Link>
                        <Link href={`/admin/questions/${question.id}/edit`}>
                          <Button size="xs" variant="ghost" className="w-8 h-8 p-0">
                            <Edit className="w-4 h-4" />
                          </Button>
                        </Link>
                        <Button size="xs" variant="ghost" className="w-8 h-8 p-0 text-destructive hover:text-destructive">
                          <Trash2 className="w-4 h-4" />
                        </Button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </main>
    </div>
  );
}
