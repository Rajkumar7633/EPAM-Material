'use client';

import { useState, useEffect } from 'react';
import dynamic from 'next/dynamic';
import { CandidateNavbar } from '@/components/shared/candidate-navbar';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { AlertCircle, Play, Save, SubmitIcon } from 'lucide-react';
import { getStoredUser, isAuthenticated } from '@/lib/auth';
import { useRouter, useParams } from 'next/navigation';
import { Loader2 } from 'lucide-react';

// Dynamically import Monaco Editor to avoid SSR issues
const Editor = dynamic(() => import('@monaco-editor/react'), { ssr: false });

interface Question {
  id: string;
  title: string;
  description: string;
  examples: Array<{ input: string; output: string }>;
  constraints: string[];
  testCases: Array<{ input: string; expected: string; visible: boolean }>;
}

interface TestState {
  currentQuestionIndex: number;
  code: string;
  language: string;
  output: string;
  isRunning: boolean;
  timeRemaining: number;
}

export default function TestPage() {
  const router = useRouter();
  const params = useParams();
  const user = getStoredUser();
  const [test, setTest] = useState<any>(null);
  const [testState, setTestState] = useState<TestState>({
    currentQuestionIndex: 0,
    code: '',
    language: 'javascript',
    output: '',
    isRunning: false,
    timeRemaining: 5400, // 90 minutes
  });
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    if (!isAuthenticated() || user?.role !== 'candidate') {
      router.push('/login');
      return;
    }

    // TODO: Fetch actual test data from API
    // Mock data for now
    setTest({
      id: params.id,
      title: 'React Fundamentals',
      duration: 90,
      questions: [
        {
          id: '1',
          title: 'Sum of Two Numbers',
          description: 'Write a function that returns the sum of two numbers.',
          examples: [
            { input: 'sum(1, 2)', output: '3' },
            { input: 'sum(5, 10)', output: '15' },
          ],
          constraints: ['Numbers can be positive or negative'],
          testCases: [
            { input: '1, 2', expected: '3', visible: true },
            { input: '5, 10', expected: '15', visible: true },
            { input: '-5, 5', expected: '0', visible: false },
          ],
        },
        {
          id: '2',
          title: 'Palindrome Check',
          description: 'Check if a string is a palindrome.',
          examples: [
            { input: 'racecar', output: 'true' },
            { input: 'hello', output: 'false' },
          ],
          constraints: ['Case-insensitive comparison'],
          testCases: [
            { input: 'racecar', expected: 'true', visible: true },
            { input: 'hello', expected: 'false', visible: true },
          ],
        },
      ],
    });
    setIsLoading(false);
  }, [router, user, params.id]);

  // Timer effect
  useEffect(() => {
    const timer = setInterval(() => {
      setTestState((prev) => ({
        ...prev,
        timeRemaining: Math.max(0, prev.timeRemaining - 1),
      }));
    }, 1000);
    return () => clearInterval(timer);
  }, []);

  if (isLoading) {
    return (
      <div className="min-h-screen bg-background">
        <CandidateNavbar isTestActive={true} />
        <div className="flex items-center justify-center h-96">
          <p className="text-muted-foreground">Loading test...</p>
        </div>
      </div>
    );
  }

  if (!test) return null;

  const currentQuestion = test.questions[testState.currentQuestionIndex];

  const handleCodeChange = (value: string | undefined) => {
    setTestState((prev) => ({ ...prev, code: value || '' }));
  };

  const handleRunCode = async () => {
    setTestState((prev) => ({ ...prev, isRunning: true }));
    // TODO: Call execution API
    setTimeout(() => {
      setTestState((prev) => ({
        ...prev,
        isRunning: false,
        output: 'Test case 1: PASSED\nTest case 2: PASSED\nTest case 3: FAILED',
      }));
    }, 2000);
  };

  const handleSubmit = async () => {
    if (confirm('Are you sure you want to submit the test? You cannot make changes after submission.')) {
      // TODO: Call submission API
      router.push(`/candidate/results/${params.id}`);
    }
  };

  const nextQuestion = () => {
    if (testState.currentQuestionIndex < test.questions.length - 1) {
      setTestState((prev) => ({
        ...prev,
        currentQuestionIndex: prev.currentQuestionIndex + 1,
        code: '',
        output: '',
      }));
    }
  };

  const prevQuestion = () => {
    if (testState.currentQuestionIndex > 0) {
      setTestState((prev) => ({
        ...prev,
        currentQuestionIndex: prev.currentQuestionIndex - 1,
        code: '',
        output: '',
      }));
    }
  };

  return (
    <div className="min-h-screen bg-background flex flex-col">
      <CandidateNavbar isTestActive={true} timeRemaining={testState.timeRemaining} />

      <main className="flex-1 max-w-7xl mx-auto w-full px-4 sm:px-6 lg:px-8 py-6">
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 h-[calc(100vh-150px)]">
          {/* Problem Statement */}
          <div className="overflow-y-auto">
            <Card>
              <CardHeader>
                <div className="flex items-start justify-between">
                  <div>
                    <CardTitle>Question {testState.currentQuestionIndex + 1}</CardTitle>
                    <CardDescription>{currentQuestion.title}</CardDescription>
                  </div>
                  <span className="text-xs bg-primary text-primary-foreground px-2 py-1 rounded">
                    {testState.currentQuestionIndex + 1} of {test.questions.length}
                  </span>
                </div>
              </CardHeader>
              <CardContent className="space-y-6">
                {/* Description */}
                <div>
                  <h4 className="font-semibold text-foreground mb-2">Description</h4>
                  <p className="text-sm text-muted-foreground">{currentQuestion.description}</p>
                </div>

                {/* Examples */}
                <div>
                  <h4 className="font-semibold text-foreground mb-2">Examples</h4>
                  <div className="space-y-2">
                    {currentQuestion.examples.map((example, idx) => (
                      <div
                        key={idx}
                        className="p-3 bg-secondary rounded-lg text-sm font-mono"
                      >
                        <p className="text-muted-foreground">Input: {example.input}</p>
                        <p className="text-accent">Output: {example.output}</p>
                      </div>
                    ))}
                  </div>
                </div>

                {/* Constraints */}
                <div>
                  <h4 className="font-semibold text-foreground mb-2">Constraints</h4>
                  <ul className="text-sm text-muted-foreground space-y-1">
                    {currentQuestion.constraints.map((constraint, idx) => (
                      <li key={idx}>• {constraint}</li>
                    ))}
                  </ul>
                </div>

                {/* Navigation */}
                <div className="flex gap-2 pt-4 border-t border-border">
                  <Button
                    variant="outline"
                    onClick={prevQuestion}
                    disabled={testState.currentQuestionIndex === 0}
                  >
                    Previous
                  </Button>
                  <Button
                    variant="outline"
                    onClick={nextQuestion}
                    disabled={testState.currentQuestionIndex === test.questions.length - 1}
                  >
                    Next
                  </Button>
                </div>
              </CardContent>
            </Card>
          </div>

          {/* Code Editor */}
          <div className="flex flex-col gap-4 overflow-hidden">
            {/* Editor */}
            <Card className="flex-1 overflow-hidden flex flex-col">
              <CardHeader className="pb-3 border-b border-border">
                <div className="flex items-center justify-between">
                  <CardTitle className="text-lg">Code Editor</CardTitle>
                  <select
                    value={testState.language}
                    onChange={(e) =>
                      setTestState((prev) => ({ ...prev, language: e.target.value }))
                    }
                    className="px-2 py-1 rounded border border-border text-sm bg-background"
                  >
                    <option value="javascript">JavaScript</option>
                    <option value="python">Python</option>
                    <option value="java">Java</option>
                    <option value="cpp">C++</option>
                  </select>
                </div>
              </CardHeader>
              <CardContent className="flex-1 p-0 overflow-hidden">
                <Editor
                  height="100%"
                  language={testState.language}
                  value={testState.code}
                  onChange={handleCodeChange}
                  theme="light"
                  options={{
                    minimap: { enabled: false },
                    fontSize: 13,
                    fontFamily: 'Roboto Mono, monospace',
                    wordWrap: 'on',
                  }}
                />
              </CardContent>
            </Card>

            {/* Output */}
            <Card className="flex-1 overflow-hidden flex flex-col">
              <CardHeader className="pb-3 border-b border-border">
                <CardTitle className="text-lg">Output</CardTitle>
              </CardHeader>
              <CardContent className="flex-1 overflow-y-auto p-4 font-mono text-sm bg-secondary">
                {testState.output ? (
                  <pre className="text-foreground">{testState.output}</pre>
                ) : (
                  <p className="text-muted-foreground">Run your code to see output</p>
                )}
              </CardContent>
            </Card>

            {/* Actions */}
            <div className="flex gap-2">
              <Button
                onClick={handleRunCode}
                disabled={testState.isRunning}
                className="flex-1"
                variant="outline"
              >
                {testState.isRunning ? (
                  <>
                    <Loader2 className="w-4 h-4 mr-2 animate-spin" />
                    Running...
                  </>
                ) : (
                  <>
                    <Play className="w-4 h-4 mr-2" />
                    Run Code
                  </>
                )}
              </Button>
              <Button onClick={handleSubmit} className="flex-1">
                <SubmitIcon className="w-4 h-4 mr-2" />
                Submit Test
              </Button>
            </div>
          </div>
        </div>
      </main>
    </div>
  );
}
