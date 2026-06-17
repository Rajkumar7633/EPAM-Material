'use client'

import { useState, useEffect } from 'react'
import { useRouter, useParams } from 'next/navigation'
import dynamic from 'next/dynamic'

const MonacoEditor = dynamic(() => import('@monaco-editor/react'), { ssr: false })

interface Question {
  id: string
  problemStatement: string
  sampleSolution: string
  testCases: TestCase[]
  difficulty: string
  topic: string
  subtopic: string
  drafts: QuestionDraft[]
}

interface TestCase {
  id: string
  input: string
  expectedOutput: string
  isHidden: boolean
}

interface QuestionDraft {
  id: string
  problemStatement: string
  sampleSolution: string
  testCases: TestCase[]
  createdAt: string
}

export default function QuestionEditor() {
  const [question, setQuestion] = useState<Question | null>(null)
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [testing, setTesting] = useState(false)
  const [testResults, setTestResults] = useState<any[]>([])
  const [selectedDraft, setSelectedDraft] = useState<string | null>(null)
  const [error, setError] = useState('')
  
  const [editedQuestion, setEditedQuestion] = useState({
    problemStatement: '',
    sampleSolution: '',
    testCases: [] as TestCase[]
  })

  const router = useRouter()
  const params = useParams()

  useEffect(() => {
    fetchQuestion()
  }, [params.questionId])

  const fetchQuestion = async () => {
    try {
      const token = localStorage.getItem('authToken')
      const response = await fetch(`http://localhost:8082/api/admin/questions/${params.questionId}`, {
        headers: {
          'Authorization': `Bearer ${token}`
        }
      })

      if (response.ok) {
        const data = await response.json()
        setQuestion(data)
        setEditedQuestion({
          problemStatement: data.problemStatement,
          sampleSolution: data.sampleSolution,
          testCases: data.testCases
        })
      } else {
        setError('Failed to load question')
      }
    } catch (error) {
      setError('Network error. Please try again.')
    } finally {
      setLoading(false)
    }
  }

  const handleSaveAsDraft = async () => {
    setSaving(true)
    try {
      const token = localStorage.getItem('authToken')
      const response = await fetch(`http://localhost:8082/api/admin/questions/${params.questionId}/drafts`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify(editedQuestion),
      })

      if (response.ok) {
        await fetchQuestion() // Refresh to get updated drafts
        setError('')
      } else {
        setError('Failed to save draft')
      }
    } catch (error) {
      setError('Network error. Please try again.')
    } finally {
      setSaving(false)
    }
  }

  const handlePublish = async () => {
    setSaving(true)
    try {
      const token = localStorage.getItem('authToken')
      const response = await fetch(`http://localhost:8082/api/admin/questions/${params.questionId}/publish`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify(editedQuestion),
      })

      if (response.ok) {
        router.push('/admin/questions/bank')
      } else {
        setError('Failed to publish question')
      }
    } catch (error) {
      setError('Network error. Please try again.')
    } finally {
      setSaving(false)
    }
  }

  const handleRunTests = async () => {
    setTesting(true)
    setTestResults([])
    try {
      const token = localStorage.getItem('authToken')
      const response = await fetch(`http://localhost:8082/api/admin/questions/${params.questionId}/test`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify({
          code: editedQuestion.sampleSolution,
          testCases: editedQuestion.testCases
        }),
      })

      if (response.ok) {
        const data = await response.json()
        setTestResults(data.results)
      } else {
        setError('Failed to run tests')
      }
    } catch (error) {
      setError('Network error. Please try again.')
    } finally {
      setTesting(false)
    }
  }

  const handleLoadDraft = (draftId: string) => {
    const draft = question?.drafts.find(d => d.id === draftId)
    if (draft) {
      setEditedQuestion({
        problemStatement: draft.problemStatement,
        sampleSolution: draft.sampleSolution,
        testCases: draft.testCases
      })
      setSelectedDraft(draftId)
    }
  }

  const addTestCase = () => {
    setEditedQuestion({
      ...editedQuestion,
      testCases: [
        ...editedQuestion.testCases,
        {
          id: Date.now().toString(),
          input: '',
          expectedOutput: '',
          isHidden: false
        }
      ]
    })
  }

  const updateTestCase = (index: number, field: keyof TestCase, value: any) => {
    const updatedTestCases = [...editedQuestion.testCases]
    updatedTestCases[index] = { ...updatedTestCases[index], [field]: value }
    setEditedQuestion({ ...editedQuestion, testCases: updatedTestCases })
  }

  const removeTestCase = (index: number) => {
    setEditedQuestion({
      ...editedQuestion,
      testCases: editedQuestion.testCases.filter((_, i) => i !== index)
    })
  }

  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="animate-spin rounded-full h-32 w-32 border-b-2 border-blue-600"></div>
      </div>
    )
  }

  if (!question) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="text-center">
          <h1 className="text-2xl font-bold text-gray-900 mb-4">Question not found</h1>
          <button
            onClick={() => router.push('/admin/questions/generate')}
            className="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700"
          >
            Back to Generation
          </button>
        </div>
      </div>
    )
  }

  return (
    <div className="min-h-screen bg-gray-50">
      {/* Header */}
      <header className="bg-white shadow">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex justify-between h-16">
            <div className="flex items-center">
              <button
                onClick={() => router.push('/admin/questions/generate')}
                className="text-gray-500 hover:text-gray-700 mr-4"
              >
                ← Back
              </button>
              <h1 className="text-2xl font-bold text-gray-900">Question Editor</h1>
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

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          {/* Main Editor */}
          <div className="lg:col-span-2 space-y-6">
            {/* Problem Statement Editor */}
            <div className="bg-white shadow rounded-lg p-6">
              <h2 className="text-lg font-medium text-gray-900 mb-4">Problem Statement</h2>
              <textarea
                value={editedQuestion.problemStatement}
                onChange={(e) => setEditedQuestion({...editedQuestion, problemStatement: e.target.value})}
                className="w-full h-32 px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-blue-500 focus:border-blue-500"
                placeholder="Enter the problem statement..."
              />
            </div>

            {/* Sample Solution Editor */}
            <div className="bg-white shadow rounded-lg p-6">
              <div className="flex justify-between items-center mb-4">
                <h2 className="text-lg font-medium text-gray-900">Sample Solution (Java)</h2>
                <button
                  onClick={handleRunTests}
                  disabled={testing}
                  className="px-4 py-2 bg-green-600 text-white rounded hover:bg-green-700 disabled:opacity-50"
                >
                  {testing ? 'Testing...' : 'Run Tests'}
                </button>
              </div>
              <div className="h-96 border border-gray-300 rounded">
                <MonacoEditor
                  height="100%"
                  defaultLanguage="java"
                  value={editedQuestion.sampleSolution}
                  onChange={(value) => setEditedQuestion({...editedQuestion, sampleSolution: value || ''})}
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

            {/* Test Cases */}
            <div className="bg-white shadow rounded-lg p-6">
              <div className="flex justify-between items-center mb-4">
                <h2 className="text-lg font-medium text-gray-900">Test Cases</h2>
                <button
                  onClick={addTestCase}
                  className="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700"
                >
                  Add Test Case
                </button>
              </div>
              
              <div className="space-y-4">
                {editedQuestion.testCases.map((testCase, index) => (
                  <div key={testCase.id} className="border border-gray-200 rounded-lg p-4">
                    <div className="flex justify-between items-center mb-2">
                      <span className="font-medium">Test Case {index + 1}</span>
                      <div className="flex items-center space-x-2">
                        <label className="flex items-center">
                          <input
                            type="checkbox"
                            checked={testCase.isHidden}
                            onChange={(e) => updateTestCase(index, 'isHidden', e.target.checked)}
                            className="rounded border-gray-300 text-blue-600 focus:ring-blue-500"
                          />
                          <span className="ml-2 text-sm text-gray-700">Hidden</span>
                        </label>
                        <button
                          onClick={() => removeTestCase(index)}
                          className="text-red-600 hover:text-red-800"
                        >
                          Remove
                        </button>
                      </div>
                    </div>
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                      <div>
                        <label className="block text-sm font-medium text-gray-700 mb-1">Input</label>
                        <input
                          type="text"
                          value={testCase.input}
                          onChange={(e) => updateTestCase(index, 'input', e.target.value)}
                          className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-blue-500 focus:border-blue-500"
                          placeholder="Test input"
                        />
                      </div>
                      <div>
                        <label className="block text-sm font-medium text-gray-700 mb-1">Expected Output</label>
                        <input
                          type="text"
                          value={testCase.expectedOutput}
                          onChange={(e) => updateTestCase(index, 'expectedOutput', e.target.value)}
                          className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-blue-500 focus:border-blue-500"
                          placeholder="Expected output"
                        />
                      </div>
                    </div>
                  </div>
                ))}
              </div>

              {/* Test Results */}
              {testResults.length > 0 && (
                <div className="mt-6">
                  <h3 className="text-md font-medium text-gray-900 mb-3">Test Results</h3>
                  <div className="space-y-2">
                    {testResults.map((result, index) => (
                      <div key={index} className={`p-3 rounded ${result.passed ? 'bg-green-50 border border-green-200' : 'bg-red-50 border border-red-200'}`}>
                        <div className="flex justify-between items-center">
                          <span className="font-medium">Test Case {index + 1}</span>
                          <span className={`text-sm ${result.passed ? 'text-green-800' : 'text-red-800'}`}>
                            {result.passed ? '✓ Passed' : '✗ Failed'}
                          </span>
                        </div>
                        {!result.passed && result.error && (
                          <p className="text-sm text-red-700 mt-1">{result.error}</p>
                        )}
                      </div>
                    ))}
                  </div>
                </div>
              )}
            </div>
          </div>

          {/* Sidebar */}
          <div className="space-y-6">
            {/* Question Info */}
            <div className="bg-white shadow rounded-lg p-6">
              <h3 className="text-lg font-medium text-gray-900 mb-4">Question Info</h3>
              <div className="space-y-3">
                <div>
                  <span className="text-sm font-medium text-gray-700">Difficulty:</span>
                  <span className="ml-2 px-2 py-1 text-xs bg-blue-100 text-blue-800 rounded">{question.difficulty}</span>
                </div>
                <div>
                  <span className="text-sm font-medium text-gray-700">Topic:</span>
                  <span className="ml-2 px-2 py-1 text-xs bg-green-100 text-green-800 rounded">{question.topic}</span>
                </div>
                <div>
                  <span className="text-sm font-medium text-gray-700">Subtopic:</span>
                  <span className="ml-2 px-2 py-1 text-xs bg-purple-100 text-purple-800 rounded">{question.subtopic}</span>
                </div>
              </div>
            </div>

            {/* Drafts */}
            {question.drafts.length > 0 && (
              <div className="bg-white shadow rounded-lg p-6">
                <h3 className="text-lg font-medium text-gray-900 mb-4">Drafts</h3>
                <div className="space-y-2">
                  {question.drafts.map((draft) => (
                    <button
                      key={draft.id}
                      onClick={() => handleLoadDraft(draft.id)}
                      className={`w-full text-left p-3 rounded border ${
                        selectedDraft === draft.id
                          ? 'border-blue-500 bg-blue-50'
                          : 'border-gray-200 hover:border-gray-300'
                      }`}
                    >
                      <div className="text-sm font-medium">Draft</div>
                      <div className="text-xs text-gray-500">
                        {new Date(draft.createdAt).toLocaleString()}
                      </div>
                    </button>
                  ))}
                </div>
              </div>
            )}

            {/* Actions */}
            <div className="bg-white shadow rounded-lg p-6">
              <h3 className="text-lg font-medium text-gray-900 mb-4">Actions</h3>
              <div className="space-y-3">
                <button
                  onClick={handleSaveAsDraft}
                  disabled={saving}
                  className="w-full px-4 py-2 bg-gray-600 text-white rounded hover:bg-gray-700 disabled:opacity-50"
                >
                  {saving ? 'Saving...' : 'Save as Draft'}
                </button>
                <button
                  onClick={handlePublish}
                  disabled={saving}
                  className="w-full px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700 disabled:opacity-50"
                >
                  {saving ? 'Publishing...' : 'Publish Question'}
                </button>
              </div>
            </div>
          </div>
        </div>
      </main>
    </div>
  )
}
