'use client'

import { useState } from 'react'
import { useRouter } from 'next/navigation'

interface QuestionGenerationParams {
  difficulty: 'Easy' | 'Medium' | 'Hard'
  topic: string
  subtopic: string
  numberOfQuestions: number
  includeTestCases: boolean
}

interface GeneratedQuestion {
  id: string
  problemStatement: string
  sampleSolution: string
  testCases: TestCase[]
  difficulty: string
  topic: string
  subtopic: string
}

interface TestCase {
  input: string
  expectedOutput: string
  isHidden: boolean
}

export default function QuestionGeneration() {
  const [params, setParams] = useState<QuestionGenerationParams>({
    difficulty: 'Medium',
    topic: '',
    subtopic: '',
    numberOfQuestions: 1,
    includeTestCases: true
  })
  const [generatedQuestions, setGeneratedQuestions] = useState<GeneratedQuestion[]>([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const router = useRouter()

  const topics = [
    'Arrays', 'Strings', 'Trees', 'Dynamic Programming', 
    'Graphs', 'Sorting', 'Searching', 'Linked Lists',
    'Stacks', 'Queues', 'Hash Tables', 'Recursion'
  ]

  const subtopics: Record<string, string[]> = {
    'Arrays': ['Two Pointer', 'Sliding Window', 'Binary Search', 'Sorting', 'Prefix Sum'],
    'Strings': ['Pattern Matching', 'Manipulation', 'Parsing', 'Validation'],
    'Trees': ['Binary Trees', 'BST', 'Traversal', 'Balanced Trees'],
    'Dynamic Programming': ['Memoization', 'Tabulation', 'Optimization'],
    'Graphs': ['DFS', 'BFS', 'Shortest Path', 'Cycle Detection'],
    'Sorting': ['Quick Sort', 'Merge Sort', 'Heap Sort', 'Counting Sort'],
    'Searching': ['Binary Search', 'Linear Search', 'Interpolation Search'],
    'Linked Lists': ['Singly', 'Doubly', 'Circular', 'Reversal'],
    'Stacks': ['Array-based', 'Linked List-based', 'Applications'],
    'Queues': ['Circular', 'Priority', 'Deque'],
    'Hash Tables': ['Collision Resolution', 'Open Addressing', 'Chaining'],
    'Recursion': ['Backtracking', 'Divide and Conquer', 'Tree Recursion']
  }

  const handleGenerate = async () => {
    if (!params.topic || !params.subtopic) {
      setError('Please select both topic and subtopic')
      return
    }

    setLoading(true)
    setError('')

    try {
      const response = await fetch('http://localhost:8090/generate-questions', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          topic: params.topic,
          subtopic: params.subtopic,
          difficulty: params.difficulty,
          count: params.numberOfQuestions,
          include_test_cases: params.includeTestCases,
        }),
      })

      if (response.ok) {
        const data = await response.json()
        const mapped = (data.questions || []).map((q: any, i: number) => ({
          id: q.id || `generated-${i}-${Date.now()}`,
          problemStatement: q.problem_statement || q.problemStatement || '',
          sampleSolution: q.sample_solution || q.sampleSolution || '',
          difficulty: q.difficulty || params.difficulty,
          topic: q.topic || params.topic,
          subtopic: q.subtopic || params.subtopic,
          testCases: (q.test_cases || q.testCases || []).map((tc: any) => ({
            input: tc.input || '',
            expectedOutput: tc.expected_output || tc.expectedOutput || '',
            isHidden: tc.hidden ?? tc.isHidden ?? false,
          })),
        }))
        setGeneratedQuestions(mapped)
      } else {
        const errorData = await response.json().catch(() => ({}))
        setError(errorData.detail || errorData.message || 'Failed to generate questions')
      }
    } catch (error) {
      setError('Network error. Please try again.')
    } finally {
      setLoading(false)
    }
  }

  const handleEditQuestion = (questionId: string) => {
    router.push(`/admin/questions/edit/${questionId}`)
  }

  const handleSaveAsDraft = (question: GeneratedQuestion) => {
    // Save question as draft
    console.log('Saving as draft:', question)
  }

  const handleRegenerate = () => {
    handleGenerate()
  }

  return (
    <div className="min-h-screen bg-gray-50">
      {/* Header */}
      <header className="bg-white shadow">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex justify-between h-16">
            <div className="flex items-center">
              <button 
                onClick={() => router.push('/admin/dashboard')}
                className="text-gray-500 hover:text-gray-700 mr-4"
              >
                ← Back
              </button>
              <h1 className="text-2xl font-bold text-gray-900">AI Question Generation</h1>
            </div>
          </div>
        </div>
      </header>

      <main className="max-w-7xl mx-auto py-6 sm:px-6 lg:px-8">
        {/* Generation Parameters */}
        <div className="bg-white shadow rounded-lg p-6 mb-6">
          <h2 className="text-lg font-medium text-gray-900 mb-4">Generation Parameters</h2>
          
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Difficulty Level
              </label>
              <select
                value={params.difficulty}
                onChange={(e) => setParams({...params, difficulty: e.target.value as any})}
                className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-blue-500 focus:border-blue-500"
              >
                <option value="Easy">Easy</option>
                <option value="Medium">Medium</option>
                <option value="Hard">Hard</option>
              </select>
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Topic
              </label>
              <select
                value={params.topic}
                onChange={(e) => setParams({...params, topic: e.target.value, subtopic: ''})}
                className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-blue-500 focus:border-blue-500"
              >
                <option value="">Select Topic</option>
                {topics.map(topic => (
                  <option key={topic} value={topic}>{topic}</option>
                ))}
              </select>
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Subtopic
              </label>
              <select
                value={params.subtopic}
                onChange={(e) => setParams({...params, subtopic: e.target.value})}
                disabled={!params.topic}
                className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-blue-500 focus:border-blue-500 disabled:bg-gray-100"
              >
                <option value="">Select Subtopic</option>
                {params.topic && subtopics[params.topic]?.map(subtopic => (
                  <option key={subtopic} value={subtopic}>{subtopic}</option>
                ))}
              </select>
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Number of Questions
              </label>
              <input
                type="number"
                min="1"
                max="10"
                value={params.numberOfQuestions}
                onChange={(e) => setParams({...params, numberOfQuestions: parseInt(e.target.value)})}
                className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-blue-500 focus:border-blue-500"
              />
            </div>
          </div>

          <div className="mt-4">
            <label className="flex items-center">
              <input
                type="checkbox"
                checked={params.includeTestCases}
                onChange={(e) => setParams({...params, includeTestCases: e.target.checked})}
                className="rounded border-gray-300 text-blue-600 focus:ring-blue-500"
              />
              <span className="ml-2 text-sm text-gray-700">Include Test Cases</span>
            </label>
          </div>

          {error && (
            <div className="mt-4 bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded">
              {error}
            </div>
          )}

          <div className="mt-6 flex space-x-4">
            <button
              onClick={handleGenerate}
              disabled={loading}
              className="px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700 disabled:opacity-50 disabled:cursor-not-allowed"
            >
              {loading ? 'Generating...' : 'Generate Questions'}
            </button>
            
            {generatedQuestions.length > 0 && (
              <button
                onClick={handleRegenerate}
                disabled={loading}
                className="px-4 py-2 bg-gray-600 text-white rounded-md hover:bg-gray-700 disabled:opacity-50"
              >
                Regenerate
              </button>
            )}
          </div>
        </div>

        {/* Generated Questions */}
        {generatedQuestions.length > 0 && (
          <div className="space-y-6">
            <h2 className="text-lg font-medium text-gray-900">Generated Questions</h2>
            {generatedQuestions.map((question, index) => (
              <div key={question.id} className="bg-white shadow rounded-lg p-6">
                <div className="flex justify-between items-start mb-4">
                  <div>
                    <span className="inline-block px-2 py-1 text-xs font-semibold text-blue-800 bg-blue-100 rounded">
                      {question.difficulty}
                    </span>
                    <span className="ml-2 inline-block px-2 py-1 text-xs font-semibold text-green-800 bg-green-100 rounded">
                      {question.topic}
                    </span>
                    <span className="ml-2 inline-block px-2 py-1 text-xs font-semibold text-purple-800 bg-purple-100 rounded">
                      {question.subtopic}
                    </span>
                  </div>
                  <div className="flex space-x-2">
                    <button
                      onClick={() => handleEditQuestion(question.id)}
                      className="px-3 py-1 text-sm bg-blue-600 text-white rounded hover:bg-blue-700"
                    >
                      Edit
                    </button>
                    <button
                      onClick={() => handleSaveAsDraft(question)}
                      className="px-3 py-1 text-sm bg-gray-600 text-white rounded hover:bg-gray-700"
                    >
                      Save as Draft
                    </button>
                  </div>
                </div>

                <div className="mb-4">
                  <h3 className="text-md font-medium text-gray-900 mb-2">Problem Statement</h3>
                  <div className="bg-gray-50 p-4 rounded text-sm text-gray-700 whitespace-pre-wrap">
                    {question.problemStatement}
                  </div>
                </div>

                <div className="mb-4">
                  <h3 className="text-md font-medium text-gray-900 mb-2">Sample Solution</h3>
                  <div className="bg-gray-900 text-green-400 p-4 rounded text-sm font-mono overflow-x-auto">
                    <pre>{question.sampleSolution}</pre>
                  </div>
                </div>

                {params.includeTestCases && question.testCases.length > 0 && (
                  <div>
                    <h3 className="text-md font-medium text-gray-900 mb-2">Test Cases</h3>
                    <div className="space-y-2">
                      {question.testCases.map((testCase, tcIndex) => (
                        <div key={tcIndex} className="bg-gray-50 p-3 rounded text-sm">
                          <div className="flex justify-between items-center mb-1">
                            <span className="font-medium">Test Case {tcIndex + 1}</span>
                            {testCase.isHidden && (
                              <span className="px-2 py-1 text-xs bg-red-100 text-red-800 rounded">Hidden</span>
                            )}
                          </div>
                          <div className="grid grid-cols-1 md:grid-cols-2 gap-2">
                            <div>
                              <span className="font-medium">Input:</span>
                              <code className="ml-2 text-xs bg-gray-200 px-1 rounded">{testCase.input}</code>
                            </div>
                            <div>
                              <span className="font-medium">Expected Output:</span>
                              <code className="ml-2 text-xs bg-gray-200 px-1 rounded">{testCase.expectedOutput}</code>
                            </div>
                          </div>
                        </div>
                      ))}
                    </div>
                  </div>
                )}
              </div>
            ))}
          </div>
        )}
      </main>
    </div>
  )
}
