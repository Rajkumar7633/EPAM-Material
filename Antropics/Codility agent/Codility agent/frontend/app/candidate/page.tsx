'use client';

import { useState, useEffect } from 'react';
import Link from 'next/link';
import { CandidateNavbar } from '@/components/shared/candidate-navbar';
import { Button } from '@/components/ui/button';
import { Clock, CheckCircle, AlertCircle } from 'lucide-react';

interface Assessment {
  id: string;
  title: string;
  status: 'PENDING' | 'STARTED' | 'COMPLETED';
  durationMinutes: number;
  expiresAt?: string;
  score?: number;
}

export default function CandidatePortal() {
  const [assessments, setAssessments] = useState<Assessment[]>([]);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    // Mock data - replace with API call
    setTimeout(() => {
      setAssessments([
        {
          id: '1',
          title: 'Java Developer Assessment',
          status: 'PENDING',
          durationMinutes: 90,
          expiresAt: '2024-02-15',
        },
        {
          id: '2',
          title: 'Python Basics Test',
          status: 'COMPLETED',
          durationMinutes: 60,
          score: 85,
        },
        {
          id: '3',
          title: 'Advanced Data Structures',
          status: 'STARTED',
          durationMinutes: 120,
        },
      ]);
      setIsLoading(false);
    }, 500);
  }, []);

  const getStatusBadge = (status: string) => {
    switch (status) {
      case 'PENDING':
        return 'bg-amber-100 text-amber-800';
      case 'STARTED':
        return 'bg-blue-100 text-blue-800';
      case 'COMPLETED':
        return 'bg-accent/20 text-accent';
      default:
        return 'bg-gray-100 text-gray-800';
    }
  };

  const getStatusIcon = (status: string) => {
    switch (status) {
      case 'PENDING':
        return <AlertCircle className="w-4 h-4" />;
      case 'STARTED':
        return <Clock className="w-4 h-4" />;
      case 'COMPLETED':
        return <CheckCircle className="w-4 h-4" />;
      default:
        return null;
    }
  };

  return (
    <div className="min-h-screen bg-background">
      <CandidateNavbar />

      <main className="max-w-4xl mx-auto px-4 sm:px-6 py-12">
        <div className="mb-8">
          <h1 className="text-3xl font-bold text-foreground">My Assessments</h1>
          <p className="text-sm text-muted-foreground mt-1">View and take your coding assessments</p>
        </div>

        {isLoading ? (
          <div className="space-y-3 animate-pulse">
            {[...Array(3)].map((_, i) => (
              <div key={i} className="border border-border rounded-lg p-6 h-24"></div>
            ))}
          </div>
        ) : assessments.length === 0 ? (
          <div className="border border-dashed border-border rounded-lg p-12 text-center">
            <p className="text-muted-foreground mb-2">No assessments assigned</p>
            <p className="text-xs text-muted-foreground">Check back later or contact your administrator</p>
          </div>
        ) : (
          <div className="space-y-3">
            {assessments.map((assessment) => (
              <div key={assessment.id} className="border border-border rounded-lg p-6 hover:bg-secondary/30 transition-colors">
                <div className="flex items-start justify-between">
                  <div className="flex-1">
                    <div className="flex items-center gap-3 mb-2">
                      <h3 className="text-lg font-semibold text-foreground">{assessment.title}</h3>
                      <span className={`px-2 py-1 rounded text-xs font-medium flex items-center gap-1 ${getStatusBadge(assessment.status)}`}>
                        {getStatusIcon(assessment.status)}
                        {assessment.status}
                      </span>
                    </div>
                    <div className="flex items-center gap-4 text-sm text-muted-foreground">
                      <span className="flex items-center gap-1">
                        <Clock className="w-4 h-4" />
                        {assessment.durationMinutes} minutes
                      </span>
                      {assessment.expiresAt && (
                        <span>Expires: {assessment.expiresAt}</span>
                      )}
                      {assessment.score !== undefined && (
                        <span className="text-accent font-medium">Score: {assessment.score}%</span>
                      )}
                    </div>
                  </div>

                  <div className="ml-4">
                    {assessment.status === 'PENDING' && (
                      <Link href={`/candidate/assessment/${assessment.id}`}>
                        <Button size="sm">Start Assessment</Button>
                      </Link>
                    )}
                    {assessment.status === 'STARTED' && (
                      <Link href={`/candidate/assessment/${assessment.id}`}>
                        <Button size="sm" variant="outline">Continue</Button>
                      </Link>
                    )}
                    {assessment.status === 'COMPLETED' && (
                      <Link href={`/candidate/results/${assessment.id}`}>
                        <Button size="sm" variant="outline">View Results</Button>
                      </Link>
                    )}
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}

        {/* Info Section */}
        <div className="mt-12 border border-border rounded-lg p-6 bg-secondary/10">
          <h2 className="text-lg font-bold text-foreground mb-3">Important Information</h2>
          <ul className="space-y-2 text-sm text-muted-foreground">
            <li>• Complete assessments within the scheduled time period</li>
            <li>• You have a limited number of submissions per question</li>
            <li>• Auto-submission will occur when the timer expires</li>
            <li>• Results will be available immediately after submission</li>
          </ul>
        </div>
      </main>
    </div>
  );
}
