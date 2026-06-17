'use client';

import { useState, useEffect } from 'react';
import dynamic from 'next/dynamic';
import { CandidateNavbar } from '@/components/shared/candidate-navbar';
import { Button } from '@/components/ui/button';
import { Play, Send, Copy, Check } from 'lucide-react';

const Editor = dynamic(() => import('@monaco-editor/react'), { ssr: false });

interface TestCase {
  id: string;
  input: string;
  expectedOutput: string;
  isVisible: boolean;
}

interface Question {
  id: string;
  title: string;
  problemStatement: string;
  exampleInput: string;
  exampleOutput: string;
  constraints: string[];
  testCases: TestCase[];
}

interface AssessmentData {
  id: string;
  title: string;
  durationMinutes: number;
  questions: Question[];
  maxSubmissions: number;
}

export default function AssessmentPage({ params }: { params: { id: string } }) {
  const [assessment, setAssessment] = useState<AssessmentData | null>(null);
  const [currentQuestionIdx, setCurrentQuestionIdx] = useState(0);
  const [code, setCode] = useState('');
  const [isRunning, setIsRunning] = useState(false);
  const [results, setResults] = useState<any[]>([]);
  const [timeRemaining, setTimeRemaining] = useState(5400); // 90 minutes
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    // Mock data - replace with API call
    setAssessment({
      id: params.id,
      title: 'Java Developer Assessment',
      durationMinutes: 90,
      maxSubmissions: 3,
      questions: [
        {
          id: '1',
          title: 'Two Sum',
          problemStatement: 'Given an array of integers nums and an integer target, return the indices of the two numbers that add up to target. You may assume each input has exactly one solution, and you cannot use the same element twice.',
          exampleInput: 'nums = [2,7,11,15], target = 9',
          exampleOutput: '[0,1]',
          constraints: ['2 <= nums.length <= 10^4', '-10^9 <= nums[i] <= 10^9', '-10^9 <= target <= 10^9'],
          testCases: [
            { id: '1', input: '[2,7,11,15], 9', expectedOutput: '[0,1]', isVisible: true },
            { id: '2', input: '[3,2,4], 6', expectedOutput: '[1,2]', isVisible: true },
            { id: '3', input: '[3,3], 6', expectedOutput: '[0,1]', isVisible: false },
          ],
        },
        {
          id: '2',
          title: 'Reverse String',
          problemStatement: 'Write a function that reverses a string. The input string is given as an array of characters s.',
          exampleInput: 's = ["h","e","l","l","o"]',
          exampleOutput: '["o","l","l","e","h"]',
          constraints: ['1 <= s.length <= 10^5'],
          testCases: [
            { id: '1', input: '["h","e","l","l","o"]', expectedOutput: '["o","l","l","e","h"]', isVisible: true },
            { id: '2', input: '["H","a","n","n","a","h"]', expectedOutput: '["h","a","n","n","a","H"]', isVisible: false },
          ],
        },
      ],
    });
    setIsLoading(false);
  }, [params.id]);

  useEffect(() => {
    const interval = setInterval(() => {
      setTimeRemaining(prev => {
        if (prev <= 0) {
          clearInterval(interval);
          handleAutoSubmit();
          return 0;
        }
        return prev - 1;
      });
    }, 1000);
    return () => clearInterval(interval);
  }, []);

  const handleAutoSubmit = () => {
    // Auto submit when time is up
  };

  const handleRunCode = async () => {
    setIsRunning(true);
    // Simulate execution
    setTimeout(() => {
      setResults([
        { testCase: 1, passed: true, time: 125 },
        { testCase: 2, passed: true, time: 89 },
        { testCase: 3, passed: false, time: 0 },
      ]);
      setIsRunning(false);
    }, 1500);
  };

  const handleSubmit = async () => {
    if (confirm('Submit assessment? You cannot make changes after submission.')) {
      // Call API to submit
    }
  };

  if (isLoading || !assessment) {
    return (
      <div className="min-h-screen bg-background">
        <CandidateNavbar isTestActive timeRemaining={timeRemaining} />
        <div className="flex items-center justify-center h-96">
          <p className="text-muted-foreground">Loading assessment...</p>
        </div>
      </div>
    );
  }

  const currentQuestion = assessment.questions[currentQuestionIdx];
  const totalQuestions = assessment.questions.length;

  return (
    <div className="min-h-screen bg-background flex flex-col">
      <CandidateNavbar isTestActive timeRemaining={timeRemaining} />

      <main className="flex-1 grid grid-cols-1 lg:grid-cols-2 gap-6 max-w-7xl mx-auto w-full px-4 sm:px-6 py-6">
        {/* Problem Panel */}
        <div className="overflow-y-auto border border-border rounded-lg p-6">
          <div className="mb-6">
            <div className="flex items-center justify-between mb-3">
              <span className="text-xs font-semibold text-primary uppercase">
                Question {currentQuestionIdx + 1} of {totalQuestions}
              </span>
              <span className="text-xs text-muted-foreground">{currentQuestion.title}</span>
            </div>
            <h2 className="text-2xl font-bold text-foreground">{currentQuestion.title}</h2>
          </div>

          <div className="space-y-6 mb-6">
            {/* Description */}
            <div>
              <h3 className="font-semibold text-foreground mb-2">Description</h3>
              <p className="text-sm text-muted-foreground leading-relaxed">{currentQuestion.problemStatement}</p>
            </div>

            {/* Example */}
            <div>
              <h3 className="font-semibold text-foreground mb-2">Example</h3>
              <div className="bg-secondary/30 border border-border rounded-lg p-4 font-mono text-sm space-y-2">
                <p><span className="text-muted-foreground">Input:</span> <span className="text-foreground">{currentQuestion.exampleInput}</span></p>
                <p><span className="text-muted-foreground">Output:</span> <span className="text-accent">{currentQuestion.exampleOutput}</span></p>
              </div>
            </div>

            {/* Constraints */}
            <div>
              <h3 className="font-semibold text-foreground mb-2">Constraints</h3>
              <ul className="space-y-1 text-sm text-muted-foreground">
                {currentQuestion.constraints.map((c, i) => (
                  <li key={i}>• {c}</li>
                ))}
              </ul>
            </div>
          </div>

          {/* Navigation */}
          <div className="flex gap-2 pt-6 border-t border-border">
            <Button
              variant="outline"
              size="sm"
              onClick={() => setCurrentQuestionIdx(Math.max(0, currentQuestionIdx - 1))}
              disabled={currentQuestionIdx === 0}
            >
              Previous
            </Button>
            <Button
              variant="outline"
              size="sm"
              onClick={() => setCurrentQuestionIdx(Math.min(totalQuestions - 1, currentQuestionIdx + 1))}
              disabled={currentQuestionIdx === totalQuestions - 1}
            >
              Next
            </Button>
          </div>
        </div>

        {/* Editor Panel */}
        <div className="flex flex-col gap-4">
          {/* Editor */}
          <div className="border border-border rounded-lg overflow-hidden flex flex-col h-1/2">
            <div className="border-b border-border px-4 py-3 flex items-center justify-between bg-secondary/30">
              <span className="text-sm font-semibold text-foreground">Code Editor</span>
              <select
                defaultValue="java"
                className="px-2 py-1 rounded border border-border text-xs bg-background"
              >
                <option value="java">Java</option>
                <option value="python">Python</option>
                <option value="cpp">C++</option>
              </select>
            </div>
            <Editor
              height="100%"
              language="java"
              value={code}
              onChange={(value) => setCode(value || '')}
              theme="light"
              options={{
                minimap: { enabled: false },
                fontSize: 12,
                fontFamily: 'Fira Code, monospace',
                wordWrap: 'on',
              }}
            />
          </div>

          {/* Results */}
          <div className="border border-border rounded-lg overflow-hidden flex flex-col h-1/2">
            <div className="border-b border-border px-4 py-3 bg-secondary/30">
              <span className="text-sm font-semibold text-foreground">Test Results</span>
            </div>
            <div className="flex-1 overflow-y-auto p-4 font-mono text-xs space-y-2">
              {results.length === 0 ? (
                <p className="text-muted-foreground">Run your code to see results</p>
              ) : (
                results.map((r) => (
                  <div key={r.testCase} className={`flex items-center gap-2 p-2 rounded ${r.passed ? 'bg-accent/10' : 'bg-destructive/10'}`}>
                    <span className={`w-2 h-2 rounded-full ${r.passed ? 'bg-accent' : 'bg-destructive'}`}></span>
                    <span className="text-foreground">Test Case {r.testCase}: {r.passed ? 'PASSED' : 'FAILED'}</span>
                    {r.passed && <span className="text-muted-foreground ml-auto">{r.time}ms</span>}
                  </div>
                ))
              )}
            </div>
          </div>

          {/* Actions */}
          <div className="flex gap-2">
            <Button
              onClick={handleRunCode}
              disabled={isRunning}
              variant="outline"
              className="flex-1 gap-2"
            >
              <Play className="w-4 h-4" />
              {isRunning ? 'Running...' : 'Run Code'}
            </Button>
            <Button onClick={handleSubmit} className="flex-1 gap-2">
              <Send className="w-4 h-4" />
              Submit
            </Button>
          </div>
        </div>
      </main>
    </div>
  );
}
