'use client';

import { useState, useEffect } from 'react';
import Link from 'next/link';
import { Button } from '@/components/ui/button';
import { AdminNavbar } from '@/components/shared/admin-navbar';
import { Plus, Settings, Users, Clock, Edit, Trash2 } from 'lucide-react';

interface Assessment {
  id: string;
  title: string;
  questionCount: number;
  duration: number;
  maxSubmissions: number;
  status: 'DRAFT' | 'PUBLISHED' | 'CLOSED';
  createdAt: string;
}

const SAMPLE_ASSESSMENTS: Assessment[] = [
  {
    id: '1',
    title: 'Java Developer Assessment',
    questionCount: 5,
    duration: 90,
    maxSubmissions: 3,
    status: 'PUBLISHED',
    createdAt: '2024-01-15',
  },
  {
    id: '2',
    title: 'Python Basics Test',
    questionCount: 3,
    duration: 60,
    maxSubmissions: 2,
    status: 'DRAFT',
    createdAt: '2024-01-14',
  },
];

export default function AssessmentsPage() {
  const [assessments, setAssessments] = useState<Assessment[]>([]);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    setTimeout(() => {
      setAssessments(SAMPLE_ASSESSMENTS);
      setIsLoading(false);
    }, 500);
  }, []);

  const getStatusBadge = (status: string) => {
    const baseClass = 'px-2 py-1 rounded text-xs font-medium';
    switch (status) {
      case 'PUBLISHED':
        return `${baseClass} bg-accent/20 text-accent`;
      case 'DRAFT':
        return `${baseClass} bg-muted text-muted-foreground`;
      case 'CLOSED':
        return `${baseClass} bg-destructive/20 text-destructive`;
      default:
        return `${baseClass} bg-muted text-muted-foreground`;
    }
  };

  return (
    <div className="min-h-screen bg-background">
      <AdminNavbar />

      <main className="max-w-6xl mx-auto px-4 sm:px-6 py-8">
        <div className="flex items-center justify-between mb-8">
          <div>
            <h1 className="text-3xl font-bold text-foreground">Assessments</h1>
            <p className="text-sm text-muted-foreground mt-1">Create and manage coding tests</p>
          </div>
          <Link href="/admin/assessments/create">
            <Button size="sm" className="gap-2">
              <Plus className="w-4 h-4" />
              Create Assessment
            </Button>
          </Link>
        </div>

        {isLoading ? (
          <div className="space-y-2 animate-pulse">
            {[...Array(3)].map((_, i) => (
              <div key={i} className="border border-border rounded-lg p-6 h-20"></div>
            ))}
          </div>
        ) : assessments.length === 0 ? (
          <div className="border border-border rounded-lg p-12 text-center">
            <p className="text-sm text-muted-foreground">No assessments yet</p>
          </div>
        ) : (
          <div className="space-y-4">
            {assessments.map((assessment) => (
              <div key={assessment.id} className="border border-border rounded-lg p-6">
                <div className="flex items-start justify-between mb-4">
                  <div className="flex-1">
                    <h3 className="font-semibold text-foreground text-lg">{assessment.title}</h3>
                    <p className="text-xs text-muted-foreground mt-1">
                      Created on {assessment.createdAt}
                    </p>
                  </div>
                  <span className={getStatusBadge(assessment.status)}>{assessment.status}</span>
                </div>

                <div className="grid grid-cols-3 gap-4 mb-4 py-3 border-y border-border">
                  <div className="flex items-center gap-2 text-sm">
                    <span className="text-muted-foreground">Questions:</span>
                    <span className="font-medium text-foreground">{assessment.questionCount}</span>
                  </div>
                  <div className="flex items-center gap-2 text-sm">
                    <Clock className="w-4 h-4 text-muted-foreground" />
                    <span className="font-medium text-foreground">{assessment.duration} min</span>
                  </div>
                  <div className="flex items-center gap-2 text-sm">
                    <span className="text-muted-foreground">Submissions:</span>
                    <span className="font-medium text-foreground">{assessment.maxSubmissions} max</span>
                  </div>
                </div>

                <div className="flex gap-2">
                  <Link href={`/admin/assessments/${assessment.id}/configure`}>
                    <Button size="sm" variant="outline" className="gap-2">
                      <Settings className="w-4 h-4" />
                      Configure
                    </Button>
                  </Link>
                  <Link href={`/admin/assessments/${assessment.id}/invite`}>
                    <Button size="sm" variant="outline" className="gap-2">
                      <Users className="w-4 h-4" />
                      Invite Users
                    </Button>
                  </Link>
                  <Link href={`/admin/assessments/${assessment.id}/edit`}>
                    <Button size="sm" variant="outline" className="w-10 h-10 p-0">
                      <Edit className="w-4 h-4" />
                    </Button>
                  </Link>
                  <Button size="sm" variant="ghost" className="w-10 h-10 p-0 text-destructive hover:text-destructive">
                    <Trash2 className="w-4 h-4" />
                  </Button>
                </div>
              </div>
            ))}
          </div>
        )}
      </main>
    </div>
  );
}
