'use client'

import { useState, useEffect } from 'react'
import { useRouter } from 'next/navigation'

interface Question {
  id: string
  title: string
  problemStatement: string
  difficulty: 'Easy' | 'Medium' | 'Hard'
  topic: string
  subtopic: string
  usageCount: number
  createdAt: string
  isPublished: boolean
}

interface FilterOptions {
  difficulty: string
  topic: string
  subtopic: string
  search: string
}

export default function QuestionBank() {
  const [questions, setQuestions] = useState<Question[]>([])
  const [loading, setLoading] = useState(true)
  const [filters, setFilters] = useState<FilterOptions>({
    difficulty: '',
    topic: '',
    subtopic: '',
    search: ''
  })
  const [selectedQuestions, setSelectedQuestions] = useState<string[]>([])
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

  useEffect(() => {
    fetchQuestions()
  }, [filters])

  const fetchQuestions = async () => {
    setLoading(true)
    try {
      const token = localStorage.getItem('authToken')
      const queryParams = new URLSearchParams()
      
      if (filters.difficulty) queryParams.append('difficulty', filters.difficulty)
      if (filters.topic) queryParams.append('topic', filters.topic)
      if (filters.subtopic) queryParams.append('subtopic', filters.subtopic)
      if (filters.search) queryParams.append('search', filters.search)

      const response = await fetch(`http://localhost:8082/api/admin/questions?${queryParams}`, {
        headers: {
          'Authorization': `Bearer ${token}`
        }
      })

      if (response.ok) {
        const data = await response.json()
        setQuestions(data.questions)
      }
    } catch (error) {
      console.error('Failed to fetch questions:', error)
    } finally {
      setLoading(false)
    }
  }

  const handleSelectQuestion = (questionId: string) => {
    setSelectedQuestions(prev => 
      prev.includes(questionId) 
        ? prev.filter(id => id !== questionId)
        : [...prev, questionId]
    )
  }

  const handleSelectAll = () => {
    if (selectedQuestions.length === questions.length) {
      setSelectedQuestions([])
    } else {
      setSelectedQuestions(questions.map(q => q.id))
    }
  }

  const handleEditQuestion = (questionId: string) => {
    router.push(`/admin/questions/edit/${questionId}`)
  }

  const handleDeleteQuestions = async () => {
    if (selectedQuestions.length === 0) return

    try {
      const token = localStorage.getItem('authToken')
      const response = await fetch('http://localhost:8082/api/admin/questions/delete', {
        method: 'DELETE',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify({ questionIds: selectedQuestions })
      })

      if (response.ok) {
        setSelectedQuestions([])
        fetchQuestions()
      }
    } catch (error) {
      console.error('Failed to delete questions:', error)
    }
  }

  const clearFilters = () => {
    setFilters({
      difficulty: '',
      topic: '',
      subtopic: '',
      search: ''
    })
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
              <h1 className="text-2xl font-bold text-gray-900">Question Bank</h1>
            </div>
            <div className="flex items-center space-x-4">
              <button
                onClick={() => router.push('/admin/questions/generate')}
                className="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700"
              >
                Generate New Question
              </button>
            </div>
          </div>
        </div>
      </header>

      <main className="max-w-7xl mx-auto py-6 sm:px-6 lg:px-8">
        {/* Filters */}
        <div className="bg-white shadow rounded-lg p-6 mb-6">
          <div className="flex justify-between items-center mb-4">
            <h2 className="text-lg font-medium text-gray-900">Filters</h2>
            <button
              onClick={clearFilters}
              className="text-sm text-blue-600 hover:text-blue-800"
            >
              Clear Filters
            </button>
          </div>
          
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">Search</label>
              <input
                type="text"
                value={filters.search}
                onChange={(e) => setFilters({...filters, search: e.target.value})}
                placeholder="Search questions..."
                className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-blue-500 focus:border-blue-500"
              />
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">Difficulty</label>
              <select
                value={filters.difficulty}
                onChange={(e) => setFilters({...filters, difficulty: e.target.value})}
                className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-blue-500 focus:border-blue-500"
              >
                <option value="">All Difficulties</option>
                <option value="Easy">Easy</option>
                <option value="Medium">Medium</option>
                <option value="Hard">Hard</option>
              </select>
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">Topic</label>
              <select
                value={filters.topic}
                onChange={(e) => setFilters({...filters, topic: e.target.value, subtopic: ''})}
                className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-blue-500 focus:border-blue-500"
              >
                <option value="">All Topics</option>
                {topics.map(topic => (
                  <option key={topic} value={topic}>{topic}</option>
                ))}
              </select>
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">Subtopic</label>
              <select
                value={filters.subtopic}
                onChange={(e) => setFilters({...filters, subtopic: e.target.value})}
                disabled={!filters.topic}
                className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-blue-500 focus:border-blue-500 disabled:bg-gray-100"
              >
                <option value="">All Subtopics</option>
                {filters.topic && subtopics[filters.topic]?.map(subtopic => (
                  <option key={subtopic} value={subtopic}>{subtopic}</option>
                ))}
              </select>
            </div>
          </div>
        </div>

        {/* Actions */}
        {selectedQuestions.length > 0 && (
          <div className="bg-blue-50 border border-blue-200 rounded-lg p-4 mb-6">
            <div className="flex justify-between items-center">
              <span className="text-blue-800">
                {selectedQuestions.length} question{selectedQuestions.length > 1 ? 's' : ''} selected
              </span>
              <div className="flex space-x-2">
                <button
                  onClick={handleDeleteQuestions}
                  className="px-4 py-2 bg-red-600 text-white rounded hover:bg-red-700"
                >
                  Delete Selected
                </button>
              </div>
            </div>
          </div>
        )}

        {/* Questions List */}
        <div className="bg-white shadow rounded-lg overflow-hidden">
          <div className="px-6 py-4 border-b border-gray-200">
            <div className="flex items-center">
              <input
                type="checkbox"
                checked={selectedQuestions.length === questions.length && questions.length > 0}
                onChange={handleSelectAll}
                className="rounded border-gray-300 text-blue-600 focus:ring-blue-500"
              />
              <span className="ml-3 text-lg font-medium text-gray-900">
                Questions ({questions.length})
              </span>
            </div>
          </div>

          {questions.length === 0 ? (
            <div className="px-6 py-12 text-center">
              <div className="text-gray-500">
                <div className="text-4xl mb-4">📚</div>
                <h3 className="text-lg font-medium text-gray-900 mb-2">No questions found</h3>
                <p className="text-sm text-gray-500 mb-4">
                  {filters.search || filters.difficulty || filters.topic || filters.subtopic
                    ? 'Try adjusting your filters or search terms'
                    : 'Get started by generating your first question'}
                </p>
                <button
                  onClick={() => router.push('/admin/questions/generate')}
                  className="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700"
                >
                  Generate Question
                </button>
              </div>
            </div>
          ) : (
            <div className="divide-y divide-gray-200">
              {questions.map((question) => (
                <div key={question.id} className="px-6 py-4 hover:bg-gray-50">
                  <div className="flex items-start">
                    <input
                      type="checkbox"
                      checked={selectedQuestions.includes(question.id)}
                      onChange={() => handleSelectQuestion(question.id)}
                      className="mt-1 rounded border-gray-300 text-blue-600 focus:ring-blue-500"
                    />
                    
                    <div className="ml-3 flex-1">
                      <div className="flex items-start justify-between">
                        <div className="flex-1">
                          <div className="flex items-center space-x-2 mb-2">
                            <span className={`px-2 py-1 text-xs font-semibold rounded ${getDifficultyColor(question.difficulty)}`}>
                              {question.difficulty}
                            </span>
                            <span className="px-2 py-1 text-xs bg-green-100 text-green-800 rounded">
                              {question.topic}
                            </span>
                            <span className="px-2 py-1 text-xs bg-purple-100 text-purple-800 rounded">
                              {question.subtopic}
                            </span>
                            {question.isPublished && (
                              <span className="px-2 py-1 text-xs bg-blue-100 text-blue-800 rounded">
                                Published
                              </span>
                            )}
                          </div>
                          
                          <h3 className="text-lg font-medium text-gray-900 mb-2">
                            {question.title || 'Untitled Question'}
                          </h3>
                          
                          <p className="text-sm text-gray-600 mb-3 line-clamp-2">
                            {question.problemStatement}
                          </p>
                          
                          <div className="flex items-center space-x-4 text-sm text-gray-500">
                            <span>Used {question.usageCount} times</span>
                            <span>Created {new Date(question.createdAt).toLocaleDateString()}</span>
                          </div>
                        </div>
                        
                        <div className="ml-4 flex space-x-2">
                          <button
                            onClick={() => handleEditQuestion(question.id)}
                            className="px-3 py-1 text-sm bg-blue-600 text-white rounded hover:bg-blue-700"
                          >
                            Edit
                          </button>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      </main>
    </div>
  )
}
