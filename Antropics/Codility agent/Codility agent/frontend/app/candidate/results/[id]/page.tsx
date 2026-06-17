'use client';

import { useState, useEffect } from 'react';
import Link from 'next/link';
import { CandidateNavbar } from '@/components/shared/candidate-navbar';
import { Button } from '@/components/ui/button';
import { CheckCircle, XCircle, Eye } from 'lucide-react';

interface QuestionResult {
  id: string;
  title: string;
  passedTestCases: number;
  totalTestCases: number;
  percentage: number;
}

interface AssessmentResult {
  assessmentId: string;
  assessmentTitle: string;
  submittedAt: string;
  totalScore: number;
  totalQuestions: number;
  passedQuestions: number;
  questions: QuestionResult[];
}

export default function ResultsPage({ params }: { params: { id: string } }) {
  const [result, setResult] = useState<AssessmentResult | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [expandedQuestion, setExpandedQuestion] = useState<string | null>(null);

  useEffect(() => {
    // Mock data - replace with API call
    setTimeout(() => {
      setResult({
        assessmentId: params.id,
        assessmentTitle: 'Java Developer Assessment',
        submittedAt: new Date().toLocaleString(),
        totalScore: 66,
        totalQuestions: 3,
        passedQuestions: 2,
        questions: [
          {
            id: '1',
            title: 'Two Sum',
            passedTestCases: 3,
            totalTestCases: 3,
            percentage: 100,
          },
          {
            id: '2',
            title: 'Reverse String',
            passedTestCases: 1,
            totalTestCases: 2,
            percentage: 50,
          },
          {
            id: '3',
            title: 'Palindrome Check',
            passedTestCases: 2,
            totalTestCases: 4,
            percentage: 50,
          },
        ],
      });
      setIsLoading(false);
    }, 500);
  }, [params.id]);

  if (isLoading) {
    return (
      <div className="min-h-screen bg-background">
        <CandidateNavbar />
        <div className="flex items-center justify-center h-96">
          <p className="text-muted-foreground">Loading results...</p>
        </div>
      </div>
    );
  }

  if (!result) return null;

  return (
    <div className="min-h-screen bg-background">
      <CandidateNavbar />

      <main className="max-w-4xl mx-auto px-4 sm:px-6 py-12">
        {/* Header */}
        <div className="text-center mb-12">
          <h1 className="text-3xl font-bold text-foreground mb-2">{result.assessmentTitle}</h1>
          <p className="text-sm text-muted-foreground">Submitted on {result.submittedAt}</p>
        </div>

        {/* Score Card */}
        <div className="border border-border rounded-lg p-8 mb-8 text-center">
          <p className="text-sm text-muted-foreground mb-4">Overall Score</p>
          <div className="flex items-end justify-center gap-1 mb-4">
            <span className="text-6xl font-bold text-primary">{result.totalScore}</span>
            <span className="text-2xl text-muted-foreground mb-2">/100</span>
          </div>
          <p className="text-sm text-muted-foreground">
            {result.passedQuestions} of {result.totalQuestions} questions passed
          </p>
        </div>

        {/* Progress Summary */}
        <div className="grid grid-cols-3 gap-4 mb-8">
          <div className="border border-border rounded-lg p-4 text-center">
            <p className="text-xs font-medium text-muted-foreground uppercase mb-2">Passed</p>
            <p className="text-2xl font-bold text-accent">{result.passedQuestions}</p>
          </div>
          <div className="border border-border rounded-lg p-4 text-center">
            <p className="text-xs font-medium text-muted-foreground uppercase mb-2">Total</p>
            <p className="text-2xl font-bold text-foreground">{result.totalQuestions}</p>
          </div>
          <div className="border border-border rounded-lg p-4 text-center">
            <p className="text-xs font-medium text-muted-foreground uppercase mb-2">Percentage</p>
            <p className="text-2xl font-bold text-primary">{Math.round((result.passedQuestions / result.totalQuestions) * 100)}%</p>
          </div>
        </div>

        {/* Detailed Results */}
        <div className="mb-8">
          <h2 className="text-lg font-bold text-foreground mb-4">Question Breakdown</h2>
          <div className="space-y-2">
            {result.questions.map((q) => (
              <div key={q.id}>
                <button
                  onClick={() => setExpandedQuestion(expandedQuestion === q.id ? null : q.id)}
                  className="w-full border border-border rounded-lg p-4 flex items-center justify-between hover:bg-secondary/30 transition-colors"
                >
                  <div className="flex items-center gap-3 flex-1">
                    <div className="flex-1 text-left">
                      <h3 className="font-semibold text-foreground text-sm">{q.title}</h3>
                      <p className="text-xs text-muted-foreground mt-1">
                        {q.passedTestCases}/{q.totalTestCases} test cases passed
                      </p>
                    </div>
                  </div>
                  <div className="flex items-center gap-3">
                    <span className={`text-lg font-bold ${q.percentage === 100 ? 'text-accent' : q.percentage >= 50 ? 'text-primary' : 'text-destructive'}`}>
                      {q.percentage}%
                    </span>
                    {q.percentage === 100 ? (
                      <CheckCircle className="w-5 h-5 text-accent flex-shrink-0" />
                    ) : (
                      <XCircle className="w-5 h-5 text-destructive flex-shrink-0" />
                    )}
                  </div>
                </button>

                {expandedQuestion === q.id && (
                  <div className="border border-t-0 border-border rounded-b-lg p-4 bg-secondary/10">
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                      <div>
                        <p className="text-xs font-medium text-muted-foreground uppercase mb-2">Test Cases</p>
                        <div className="space-y-1">
                          {Array.from({ length: q.totalTestCases }).map((_, i) => (
                            <div
                              key={i}
                              className={`text-xs px-2 py-1 rounded ${
                                i < q.passedTestCases
                                  ? 'bg-accent/20 text-accent'
                                  : 'bg-destructive/20 text-destructive'
                              }`}
                            >
                              Test {i + 1}: {i < q.passedTestCases ? 'PASSED' : 'FAILED'}
                            </div>
                          ))}
                        </div>
                      </div>
                      <div>
                        <Link href={`/candidate/assessment/${params.id}`}>
                          <Button size="sm" variant="outline" className="w-full gap-2">
                            <Eye className="w-4 h-4" />
                            View Code
                          </Button>
                        </Link>
                      </div>
                    </div>
                  </div>
                )}
              </div>
            ))}
          </div>
        </div>

        {/* Actions */}
        <div className="flex gap-3 justify-center">
          <Link href="/candidate">
            <Button variant="outline">Back to Assessments</Button>
          </Link>
          <Button>Download Results PDF</Button>
        </div>
      </main>
    </div>
  );
}
