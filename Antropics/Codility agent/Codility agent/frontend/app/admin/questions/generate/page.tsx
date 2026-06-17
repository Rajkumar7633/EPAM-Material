'use client';

import { useState } from 'react';
import Link from 'next/link';
import { Button } from '@/components/ui/button';
import { AdminNavbar } from '@/components/shared/admin-navbar';
import { ArrowLeft, Loader2, Sparkles } from 'lucide-react';

interface GenerationParams {
  difficulty: 'EASY' | 'MEDIUM' | 'HARD';
  topic: string;
  subtopic: string;
  count: number;
  testCaseCount: number;
}

export default function GenerateQuestionsPage() {
  const [isGenerating, setIsGenerating] = useState(false);
  const [params, setParams] = useState<GenerationParams>({
    difficulty: 'MEDIUM',
    topic: 'Arrays',
    subtopic: '',
    count: 1,
    testCaseCount: 3,
  });

  const [generatedQuestions, setGeneratedQuestions] = useState<any[]>([]);

  const handleGenerate = async () => {
    setIsGenerating(true);
    // Simulate API call
    setTimeout(() => {
      setGeneratedQuestions([
        {
          id: '1',
          title: `${params.topic} Problem - ${params.difficulty}`,
          description: `A comprehensive problem on ${params.topic} with ${params.difficulty} difficulty level`,
          problemStatement: 'Given an array of integers, find the two numbers that add up to a specific target.',
          difficulty: params.difficulty,
          topic: params.topic,
          testCases: Array.from({ length: params.testCaseCount }, (_, i) => ({
            input: `[1, 2, 3, 4, 5]\n${i + 6}`,
            expected: `[${i}, ${5 - i}]`,
          })),
        },
      ]);
      setIsGenerating(false);
    }, 2000);
  };

  return (
    <div className="min-h-screen bg-background">
      <AdminNavbar />

      <main className="max-w-6xl mx-auto px-4 sm:px-6 py-8">
        <Link href="/admin/questions" className="inline-flex items-center gap-2 text-sm text-primary hover:text-primary/80 mb-6">
          <ArrowLeft className="w-4 h-4" />
          Back to Questions
        </Link>

        <h1 className="text-3xl font-bold text-foreground mb-2">Generate Questions with AI</h1>
        <p className="text-sm text-muted-foreground mb-8">
          Use AI to automatically generate coding questions with test cases
        </p>

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
          {/* Configuration Panel */}
          <div className="border border-border rounded-lg p-6">
            <h2 className="text-lg font-bold text-foreground mb-4">Configuration</h2>

            <div className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-foreground mb-2">Difficulty</label>
                <select
                  value={params.difficulty}
                  onChange={(e) => setParams({ ...params, difficulty: e.target.value as any })}
                  className="w-full px-3 py-2 border border-border rounded-lg bg-background text-foreground"
                >
                  <option>EASY</option>
                  <option>MEDIUM</option>
                  <option>HARD</option>
                </select>
              </div>

              <div>
                <label className="block text-sm font-medium text-foreground mb-2">Topic</label>
                <select
                  value={params.topic}
                  onChange={(e) => setParams({ ...params, topic: e.target.value })}
                  className="w-full px-3 py-2 border border-border rounded-lg bg-background text-foreground"
                >
                  <option>Arrays</option>
                  <option>Strings</option>
                  <option>Trees</option>
                  <option>Graphs</option>
                  <option>Dynamic Programming</option>
                </select>
              </div>

              <div>
                <label className="block text-sm font-medium text-foreground mb-2">Subtopic (Optional)</label>
                <input
                  type="text"
                  value={params.subtopic}
                  onChange={(e) => setParams({ ...params, subtopic: e.target.value })}
                  placeholder="e.g., Two Pointers"
                  className="w-full px-3 py-2 border border-border rounded-lg bg-background text-foreground placeholder-muted-foreground"
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-foreground mb-2">
                  Number of Questions
                </label>
                <input
                  type="number"
                  min="1"
                  max="10"
                  value={params.count}
                  onChange={(e) => setParams({ ...params, count: parseInt(e.target.value) })}
                  className="w-full px-3 py-2 border border-border rounded-lg bg-background text-foreground"
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-foreground mb-2">
                  Test Cases per Question
                </label>
                <input
                  type="number"
                  min="1"
                  max="10"
                  value={params.testCaseCount}
                  onChange={(e) => setParams({ ...params, testCaseCount: parseInt(e.target.value) })}
                  className="w-full px-3 py-2 border border-border rounded-lg bg-background text-foreground"
                />
              </div>

              <Button
                onClick={handleGenerate}
                disabled={isGenerating}
                className="w-full gap-2"
              >
                {isGenerating && <Loader2 className="w-4 h-4 animate-spin" />}
                {isGenerating ? 'Generating...' : 'Generate Questions'}
              </Button>
            </div>
          </div>

          {/* Generated Questions Preview */}
          <div className="lg:col-span-2">
            {generatedQuestions.length === 0 ? (
              <div className="border border-dashed border-border rounded-lg p-12 text-center">
                <Sparkles className="w-12 h-12 text-muted-foreground mx-auto mb-4 opacity-50" />
                <p className="text-muted-foreground mb-2">No questions generated yet</p>
                <p className="text-xs text-muted-foreground">Configure parameters and click Generate</p>
              </div>
            ) : (
              <div className="space-y-4">
                {generatedQuestions.map((q, idx) => (
                  <div key={idx} className="border border-border rounded-lg p-6">
                    <div className="flex items-start justify-between mb-3">
                      <div>
                        <h3 className="font-semibold text-foreground">{q.title}</h3>
                        <p className="text-xs text-muted-foreground">{q.description}</p>
                      </div>
                      <span className={`px-2 py-1 rounded text-xs font-medium ${
                        q.difficulty === 'EASY' ? 'bg-accent/20 text-accent' :
                        q.difficulty === 'MEDIUM' ? 'bg-primary/20 text-primary' :
                        'bg-destructive/20 text-destructive'
                      }`}>
                        {q.difficulty}
                      </span>
                    </div>

                    <p className="text-sm text-muted-foreground mb-4 p-3 bg-secondary/30 rounded">
                      {q.problemStatement}
                    </p>

                    <div className="text-xs text-muted-foreground mb-3">
                      {q.testCases.length} test cases
                    </div>

                    <div className="flex gap-2">
                      <Button size="sm" variant="outline">Review</Button>
                      <Button size="sm">Save Question</Button>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      </main>
    </div>
  );
}
