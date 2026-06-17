'use client'

import { useState, useEffect } from 'react'
import { useRouter, useParams } from 'next/navigation'
import dynamic from 'next/dynamic'

const MonacoEditor = dynamic(() => import('@monaco-editor/react'), { ssr: false })

interface Question {
  id: string
  title: string
  problemStatement: string
  difficulty: string
  topic: string
  subtopic: string
  sampleSolution?: string
}

interface Assessment {
  id: string
  title: string
  description: string
  duration: number
  maxAttempts: number
  questions: Question[]
  startTime?: string
  endTime?: string
}

interface TestCase {
  input: string
  expectedOutput: string
  isHidden: boolean
  actualOutput?: string
  passed?: boolean
  error?: string
}

interface SubmissionResult {
  passed: boolean
  testCases: TestCase[]
  score: number
  totalScore: number
  compilationError?: string
}

export default function AssessmentPage() {
  const [assessment, setAssessment] = useState<Assessment | null>(null)
  const [currentQuestionIndex, setCurrentQuestionIndex] = useState(0)
  const [code, setCode] = useState('')
  const [timeRemaining, setTimeRemaining] = useState(0)
  const [attempts, setAttempts] = useState(0)
  const [loading, setLoading] = useState(true)
  const [submitting, setSubmitting] = useState(false)
  const [testResults, setTestResults] = useState<SubmissionResult | null>(null)
  const [error, setError] = useState('')
  const [assessmentStarted, setAssessmentStarted] = useState(false)
  
  const router = useRouter()
  const params = useParams()

  useEffect(() => {
    fetchAssessment()
  }, [params.assessmentId])

  useEffect(() => {
    if (assessmentStarted && timeRemaining > 0) {
      const timer = setInterval(() => {
        setTimeRemaining((prev) => {
          if (prev <= 1) {
            handleSubmit(true) // Auto-submit when time expires
            return 0
          }
          return prev - 1
        })
      }, 1000)

      return () => clearInterval(timer)
    }
  }, [assessmentStarted, timeRemaining])

  const fetchAssessment = async () => {
    try {
      const token = localStorage.getItem('authToken')
      const response = await fetch(`http://localhost:8083/api/candidate/sessions/${params.assessmentId}/context`, {
        headers: {
          'Authorization': `Bearer ${token}`
        }
      })

      if (response.ok) {
        const data = await response.json()
        setAssessment(data.assessment)
        setAttempts(data.attempts || 0)
        
        // Set default Java code template
        setCode(`public class Solution {
    public static void main(String[] args) {
        // Write your code here
        System.out.println("Hello, World!");
    }
}`)
      } else {
        setError('Failed to load assessment')
      }
    } catch (error) {
      setError('Network error. Please try again.')
    } finally {
      setLoading(false)
    }
  }

  const startAssessment = () => {
    if (!assessment) return
    
    setAssessmentStarted(true)
    setTimeRemaining(assessment.duration * 60) // Convert minutes to seconds
    
    // Record start time
    const token = localStorage.getItem('authToken')
    fetch(`http://localhost:8083/api/candidate/sessions/${params.assessmentId}/start`, {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${token}`
      }
    })
  }

  const runCode = async () => {
    if (!assessment) return
    
    setSubmitting(true)
    setTestResults(null)
    
    try {
      const token = localStorage.getItem('authToken')
      const response = await fetch(`http://localhost:8083/api/candidate/sessions/${params.assessmentId}/run-attempt`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify({
          questionId: assessment.questions[currentQuestionIndex].id,
          code: code
        }),
      })

      if (response.ok) {
        const data = await response.json()
        setTestResults(data)
      } else {
        const errorData = await response.json()
        setError(errorData.message || 'Failed to run code')
      }
    } catch (error) {
      setError('Network error. Please try again.')
    } finally {
      setSubmitting(false)
    }
  }

  const handleSubmit = async (autoSubmit = false) => {
    if (!assessment) return
    
    setSubmitting(true)
    
    try {
      const token = localStorage.getItem('authToken')
      const response = await fetch(`http://localhost:8083/api/candidate/sessions/${params.assessmentId}/submit`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify({
          questionId: assessment.questions[currentQuestionIndex].id,
          code: code,
          autoSubmit
        }),
      })

      if (response.ok) {
        const data = await response.json()
        
        if (data.completed) {
          // Assessment completed, redirect to results
          router.push(`/candidate/assessment/${params.assessmentId}/results`)
        } else {
          // Move to next question or finish
          if (currentQuestionIndex < assessment.questions.length - 1) {
            setCurrentQuestionIndex(prev => prev + 1)
            setCode(`public class Solution {
    public static void main(String[] args) {
        // Write your code here
        System.out.println("Hello, World!");
    }
}`)
            setTestResults(null)
          } else {
            router.push(`/candidate/assessment/${params.assessmentId}/results`)
          }
        }
      } else {
        const errorData = await response.json()
        setError(errorData.message || 'Failed to submit')
      }
    } catch (error) {
      setError('Network error. Please try again.')
    } finally {
      setSubmitting(false)
    }
  }

  const formatTime = (seconds: number) => {
    const hours = Math.floor(seconds / 3600)
    const minutes = Math.floor((seconds % 3600) / 60)
    const secs = seconds % 60
    
    if (hours > 0) {
      return `${hours}:${minutes.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
    }
    return `${minutes}:${secs.toString().padStart(2, '0')}`
  }

  const getDifficultyColor = (difficulty: string) => {
    switch (difficulty) {
      case 'Easy': return 'bg-green-100 text-green-800'
      case 'Medium': return 'bg-yellow-100 text-yellow-800'
      case 'Hard': return 'bg-red-100 text-red-800'
      default: return 'bg-gray-100 text-gray-800'
    }
  }

  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="animate-spin rounded-full h-32 w-32 border-b-2 border-blue-600"></div>
      </div>
    )
  }

  if (!assessment) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="text-center">
          <h1 className="text-2xl font-bold text-gray-900 mb-4">Assessment not found</h1>
          <button
            onClick={() => router.push('/candidate/dashboard')}
            className="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700"
          >
            Back to Dashboard
          </button>
        </div>
      </div>
    )
  }

  if (!assessmentStarted) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="max-w-2xl w-full bg-white shadow rounded-lg p-8">
          <div className="text-center">
            <h1 className="text-3xl font-bold text-gray-900 mb-4">{assessment.title}</h1>
            <p className="text-lg text-gray-600 mb-8">{assessment.description}</p>
            
            <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
              <div className="bg-blue-50 rounded-lg p-4">
                <div className="text-2xl mb-2">⏱️</div>
                <div className="text-sm text-gray-600">Duration</div>
                <div className="text-lg font-semibold">{assessment.duration} minutes</div>
              </div>
              
              <div className="bg-green-50 rounded-lg p-4">
                <div className="text-2xl mb-2">📝</div>
                <div className="text-sm text-gray-600">Questions</div>
                <div className="text-lg font-semibold">{assessment.questions.length}</div>
              </div>
              
              <div className="bg-purple-50 rounded-lg p-4">
                <div className="text-2xl mb-2">🔄</div>
                <div className="text-sm text-gray-600">Max Attempts</div>
                <div className="text-lg font-semibold">{assessment.maxAttempts}</div>
              </div>
            </div>

            <div className="mb-8">
              <h3 className="text-lg font-medium text-gray-900 mb-4">Questions Overview</h3>
              <div className="space-y-2">
                {assessment.questions.map((question, index) => (
                  <div key={question.id} className="flex items-center justify-between bg-gray-50 rounded-lg p-3">
                    <div className="flex items-center space-x-3">
                      <span className="font-medium">Q{index + 1}</span>
                      <span className="text-sm text-gray-600">{question.title || 'Untitled'}</span>
                    </div>
                    <div className="flex items-center space-x-2">
                      <span className={`px-2 py-1 text-xs font-semibold rounded ${getDifficultyColor(question.difficulty)}`}>
                        {question.difficulty}
                      </span>
                      <span className="px-2 py-1 text-xs bg-gray-100 text-gray-800 rounded">
                        {question.topic}
                      </span>
                    </div>
                  </div>
                ))}
              </div>
            </div>

            <button
              onClick={startAssessment}
              className="w-full px-6 py-3 bg-blue-600 text-white rounded-lg hover:bg-blue-700 text-lg font-medium"
            >
              Start Assessment
            </button>
          </div>
        </div>
      </div>
    )
  }

  const currentQuestion = assessment.questions[currentQuestionIndex]

  return (
    <div className="min-h-screen bg-gray-50">
      {/* Header */}
      <header className="bg-white shadow">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex justify-between items-center h-16">
            <div className="flex items-center space-x-4">
              <h1 className="text-xl font-bold text-gray-900">{assessment.title}</h1>
              <span className="text-sm text-gray-500">
                Question {currentQuestionIndex + 1} of {assessment.questions.length}
              </span>
            </div>
            <div className="flex items-center space-x-4">
              <div className={`text-lg font-medium ${timeRemaining < 300 ? 'text-red-600' : 'text-gray-900'}`}>
                ⏱️ {formatTime(timeRemaining)}
              </div>
              <div className="text-sm text-gray-500">
                Attempts: {attempts}/{assessment.maxAttempts}
              </div>
            </div>
          </div>
        </div>
      </header>

      <main className="max-w-7xl mx-auto py-6 sm:px-6 lg:px-8">
        {error && (
          <div className="mb-6 bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded">
            {error}
          </div>
        )}

        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
          {/* Question Panel */}
          <div className="space-y-6">
            <div className="bg-white shadow rounded-lg p-6">
              <div className="flex items-center space-x-2 mb-4">
                <span className={`px-2 py-1 text-xs font-semibold rounded ${getDifficultyColor(currentQuestion.difficulty)}`}>
                  {currentQuestion.difficulty}
                </span>
                <span className="px-2 py-1 text-xs bg-green-100 text-green-800 rounded">
                  {currentQuestion.topic}
                </span>
                <span className="px-2 py-1 text-xs bg-purple-100 text-purple-800 rounded">
                  {currentQuestion.subtopic}
                </span>
              </div>
              
              <h2 className="text-lg font-medium text-gray-900 mb-4">
                {currentQuestion.title || `Question ${currentQuestionIndex + 1}`}
              </h2>
              
              <div className="prose max-w-none">
                <div className="whitespace-pre-wrap text-gray-700">
                  {currentQuestion.problemStatement}
                </div>
              </div>
            </div>
          </div>

          {/* Code Editor Panel */}
          <div className="space-y-6">
            <div className="bg-white shadow rounded-lg p-6">
              <div className="flex justify-between items-center mb-4">
                <h3 className="text-lg font-medium text-gray-900">Code Editor (Java)</h3>
                <div className="flex space-x-2">
                  <button
                    onClick={runCode}
                    disabled={submitting}
                    className="px-4 py-2 bg-green-600 text-white rounded hover:bg-green-700 disabled:opacity-50"
                  >
                    {submitting ? 'Running...' : 'Run Code'}
                  </button>
                  <button
                    onClick={() => handleSubmit(false)}
                    disabled={submitting || attempts >= assessment.maxAttempts}
                    className="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700 disabled:opacity-50"
                  >
                    {submitting ? 'Submitting...' : 'Submit'}
                  </button>
                </div>
              </div>
              
              <div className="h-96 border border-gray-300 rounded">
                <MonacoEditor
                  height="100%"
                  defaultLanguage="java"
                  value={code}
                  onChange={(value) => setCode(value || '')}
                  theme="vs-dark"
                  options={{
                    minimap: { enabled: false },
                    fontSize: 14,
                    lineNumbers: 'on',
                    automaticLayout: true,
                  }}
                />
              </div>
            </div>

            {/* Test Results */}
            {testResults && (
              <div className="bg-white shadow rounded-lg p-6">
                <h3 className="text-lg font-medium text-gray-900 mb-4">Test Results</h3>
                
                {testResults.compilationError ? (
                  <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded">
                    <div className="font-medium mb-2">Compilation Error</div>
                    <pre className="text-sm">{testResults.compilationError}</pre>
                  </div>
                ) : (
                  <div>
                    <div className="flex justify-between items-center mb-4">
                      <span className="text-sm text-gray-600">
                        Score: {testResults.score}/{testResults.totalScore}
                      </span>
                      <span className={`text-sm font-medium ${testResults.passed ? 'text-green-600' : 'text-red-600'}`}>
                        {testResults.passed ? '✓ All tests passed' : '✗ Some tests failed'}
                      </span>
                    </div>
                    
                    <div className="space-y-2">
                      {testResults.testCases.map((testCase, index) => (
                        <div
                          key={index}
                          className={`p-3 rounded border ${
                            testCase.passed
                              ? 'bg-green-50 border-green-200'
                              : 'bg-red-50 border-red-200'
                          }`}
                        >
                          <div className="flex justify-between items-center mb-2">
                            <span className="font-medium">Test Case {index + 1}</span>
                            <div className="flex items-center space-x-2">
                              {testCase.isHidden && (
                                <span className="px-2 py-1 text-xs bg-red-100 text-red-800 rounded">Hidden</span>
                              )}
                              <span className={`text-sm ${testCase.passed ? 'text-green-800' : 'text-red-800'}`}>
                                {testCase.passed ? '✓ Passed' : '✗ Failed'}
                              </span>
                            </div>
                          </div>
                          
                          <div className="grid grid-cols-1 md:grid-cols-2 gap-2 text-sm">
                            <div>
                              <span className="font-medium">Input:</span>
                              <code className="ml-2 bg-gray-100 px-1 rounded">{testCase.input}</code>
                            </div>
                            <div>
                              <span className="font-medium">Expected:</span>
                              <code className="ml-2 bg-gray-100 px-1 rounded">{testCase.expectedOutput}</code>
                            </div>
                            {!testCase.passed && testCase.actualOutput && (
                              <div className="md:col-span-2">
                                <span className="font-medium">Actual:</span>
                                <code className="ml-2 bg-red-100 px-1 rounded">{testCase.actualOutput}</code>
                              </div>
                            )}
                            {!testCase.passed && testCase.error && (
                              <div className="md:col-span-2 text-red-700 text-xs">
                                Error: {testCase.error}
                              </div>
                            )}
                          </div>
                        </div>
                      ))}
                    </div>
                  </div>
                )}
              </div>
            )}
          </div>
        </div>
      </main>
    </div>
  )
}
