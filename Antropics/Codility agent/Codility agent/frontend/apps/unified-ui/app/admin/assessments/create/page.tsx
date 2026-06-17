'use client'

import { useState, useEffect } from 'react'
import { useRouter } from 'next/navigation'

interface Question {
  id: string
  title: string
  difficulty: string
  topic: string
  subtopic: string
  problemStatement: string
}

interface Candidate {
  id: string
  email: string
  name: string
}

interface AssessmentConfig {
  title: string
  description: string
  duration: number // in minutes
  maxAttempts: number
  questions: string[] // question IDs
  selectedCandidates: string[] // candidate IDs
  scheduledDate: string
  scheduledTime: string
}

export default function CreateAssessment() {
  const [config, setConfig] = useState<AssessmentConfig>({
    title: '',
    description: '',
    duration: 60,
    maxAttempts: 3,
    questions: [],
    selectedCandidates: [],
    scheduledDate: '',
    scheduledTime: ''
  })
  
  const [availableQuestions, setAvailableQuestions] = useState<Question[]>([])
  const [candidates, setCandidates] = useState<Candidate[]>([])
  const [loading, setLoading] = useState(true)
  const [creating, setCreating] = useState(false)
  const [error, setError] = useState('')
  const [activeTab, setActiveTab] = useState<'questions' | 'candidates'>('questions')
  
  const router = useRouter()

  useEffect(() => {
    fetchData()
  }, [])

  const fetchData = async () => {
    try {
      const token = localStorage.getItem('authToken')
      
      const [questionsRes, candidatesRes] = await Promise.all([
        fetch('http://localhost:8082/api/admin/questions?published=true', {
          headers: { 'Authorization': `Bearer ${token}` }
        }),
        fetch('http://localhost:8083/api/candidate/admin/sessions', {
          headers: { 'Authorization': `Bearer ${token}` }
        })
      ])

      if (questionsRes.ok) {
        const questionsData = await questionsRes.json()
        setAvailableQuestions(questionsData.questions)
      }

      if (candidatesRes.ok) {
        const candidatesData = await candidatesRes.json()
        const sessions = Array.isArray(candidatesData) ? candidatesData : (candidatesData.candidates || [])
        setCandidates(sessions.map((s: any) => ({
          id: s.id || s.sessionId || s.candidateEmail,
          email: s.candidateEmail || s.email || '',
          name: s.candidateName || s.name || s.candidateEmail || '',
        })))
      }
    } catch (error) {
      setError('Failed to load data')
    } finally {
      setLoading(false)
    }
  }

  const handleQuestionSelect = (questionId: string) => {
    setConfig(prev => ({
      ...prev,
      questions: prev.questions.includes(questionId)
        ? prev.questions.filter(id => id !== questionId)
        : [...prev.questions, questionId]
    }))
  }

  const handleCandidateSelect = (candidateId: string) => {
    setConfig(prev => ({
      ...prev,
      selectedCandidates: prev.selectedCandidates.includes(candidateId)
        ? prev.selectedCandidates.filter(id => id !== candidateId)
        : [...prev.selectedCandidates, candidateId]
    }))
  }

  const handleCreateAssessment = async () => {
    if (!config.title || config.questions.length === 0 || config.selectedCandidates.length === 0) {
      setError('Please fill in all required fields and select at least one question and one candidate')
      return
    }

    setCreating(true)
    setError('')

    try {
      const token = localStorage.getItem('authToken')
      const response = await fetch('http://localhost:8082/api/test-management/tests', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${token}`
        },
        body: JSON.stringify({
          ...config,
          scheduledDateTime: config.scheduledDate && config.scheduledTime 
            ? `${config.scheduledDate}T${config.scheduledTime}`
            : null
        }),
      })

      if (response.ok) {
        const data = await response.json()
        router.push(`/admin/assessments/${data.id}`)
      } else {
        const errorData = await response.json()
        setError(errorData.message || 'Failed to create assessment')
      }
    } catch (error) {
      setError('Network error. Please try again.')
    } finally {
      setCreating(false)
    }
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
              <h1 className="text-2xl font-bold text-gray-900">Create Assessment</h1>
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
          {/* Configuration Panel */}
          <div className="lg:col-span-1">
            <div className="bg-white shadow rounded-lg p-6 sticky top-6">
              <h2 className="text-lg font-medium text-gray-900 mb-4">Assessment Configuration</h2>
              
              <div className="space-y-4">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">
                    Title *
                  </label>
                  <input
                    type="text"
                    value={config.title}
                    onChange={(e) => setConfig({...config, title: e.target.value})}
                    className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-blue-500 focus:border-blue-500"
                    placeholder="Assessment title"
                  />
                </div>

                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">
                    Description
                  </label>
                  <textarea
                    value={config.description}
                    onChange={(e) => setConfig({...config, description: e.target.value})}
                    rows={3}
                    className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-blue-500 focus:border-blue-500"
                    placeholder="Assessment description"
                  />
                </div>

                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">
                    Duration (minutes)
                  </label>
                  <input
                    type="number"
                    min="5"
                    max="480"
                    value={config.duration}
                    onChange={(e) => setConfig({...config, duration: parseInt(e.target.value)})}
                    className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-blue-500 focus:border-blue-500"
                  />
                </div>

                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">
                    Maximum Attempts
                  </label>
                  <input
                    type="number"
                    min="1"
                    max="10"
                    value={config.maxAttempts}
                    onChange={(e) => setConfig({...config, maxAttempts: parseInt(e.target.value)})}
                    className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-blue-500 focus:border-blue-500"
                  />
                </div>

                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">
                    Schedule (Optional)
                  </label>
                  <div className="space-y-2">
                    <input
                      type="date"
                      value={config.scheduledDate}
                      onChange={(e) => setConfig({...config, scheduledDate: e.target.value})}
                      className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-blue-500 focus:border-blue-500"
                    />
                    <input
                      type="time"
                      value={config.scheduledTime}
                      onChange={(e) => setConfig({...config, scheduledTime: e.target.value})}
                      className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-blue-500 focus:border-blue-500"
                    />
                  </div>
                </div>

                {/* Summary */}
                <div className="border-t pt-4">
                  <div className="space-y-2 text-sm">
                    <div className="flex justify-between">
                      <span className="text-gray-600">Questions:</span>
                      <span className="font-medium">{config.questions.length}</span>
                    </div>
                    <div className="flex justify-between">
                      <span className="text-gray-600">Candidates:</span>
                      <span className="font-medium">{config.selectedCandidates.length}</span>
                    </div>
                  </div>
                </div>

                <button
                  onClick={handleCreateAssessment}
                  disabled={creating || !config.title || config.questions.length === 0 || config.selectedCandidates.length === 0}
                  className="w-full px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700 disabled:opacity-50 disabled:cursor-not-allowed"
                >
                  {creating ? 'Creating...' : 'Create Assessment'}
                </button>
              </div>
            </div>
          </div>

          {/* Selection Panel */}
          <div className="lg:col-span-2">
            <div className="bg-white shadow rounded-lg">
              {/* Tabs */}
              <div className="border-b border-gray-200">
                <nav className="flex -mb-px">
                  <button
                    onClick={() => setActiveTab('questions')}
                    className={`py-2 px-4 border-b-2 font-medium text-sm ${
                      activeTab === 'questions'
                        ? 'border-blue-500 text-blue-600'
                        : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'
                    }`}
                  >
                    Select Questions ({config.questions.length})
                  </button>
                  <button
                    onClick={() => setActiveTab('candidates')}
                    className={`py-2 px-4 border-b-2 font-medium text-sm ${
                      activeTab === 'candidates'
                        ? 'border-blue-500 text-blue-600'
                        : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'
                    }`}
                  >
                    Select Candidates ({config.selectedCandidates.length})
                  </button>
                </nav>
              </div>

              {/* Questions Tab */}
              {activeTab === 'questions' && (
                <div className="p-6">
                  <div className="space-y-4">
                    {availableQuestions.length === 0 ? (
                      <div className="text-center py-12">
                        <div className="text-gray-500">
                          <div className="text-4xl mb-4">📚</div>
                          <h3 className="text-lg font-medium text-gray-900 mb-2">No questions available</h3>
                          <p className="text-sm text-gray-500 mb-4">
                            Generate and publish some questions first
                          </p>
                          <button
                            onClick={() => router.push('/admin/questions/generate')}
                            className="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700"
                          >
                            Generate Questions
                          </button>
                        </div>
                      </div>
                    ) : (
                      availableQuestions.map((question) => (
                        <div
                          key={question.id}
                          className={`border rounded-lg p-4 cursor-pointer transition-colors ${
                            config.questions.includes(question.id)
                              ? 'border-blue-500 bg-blue-50'
                              : 'border-gray-200 hover:border-gray-300'
                          }`}
                          onClick={() => handleQuestionSelect(question.id)}
                        >
                          <div className="flex items-start">
                            <input
                              type="checkbox"
                              checked={config.questions.includes(question.id)}
                              onChange={() => handleQuestionSelect(question.id)}
                              className="mt-1 rounded border-gray-300 text-blue-600 focus:ring-blue-500"
                            />
                            
                            <div className="ml-3 flex-1">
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
                              </div>
                              
                              <h3 className="text-lg font-medium text-gray-900 mb-2">
                                {question.title || 'Untitled Question'}
                              </h3>
                              
                              <p className="text-sm text-gray-600 line-clamp-2">
                                {question.problemStatement}
                              </p>
                            </div>
                          </div>
                        </div>
                      ))
                    )}
                  </div>
                </div>
              )}

              {/* Candidates Tab */}
              {activeTab === 'candidates' && (
                <div className="p-6">
                  <div className="space-y-4">
                    {candidates.length === 0 ? (
                      <div className="text-center py-12">
                        <div className="text-gray-500">
                          <div className="text-4xl mb-4">👥</div>
                          <h3 className="text-lg font-medium text-gray-900 mb-2">No candidates available</h3>
                          <p className="text-sm text-gray-500">
                            Add candidates to the system first
                          </p>
                        </div>
                      </div>
                    ) : (
                      candidates.map((candidate) => (
                        <div
                          key={candidate.id}
                          className={`border rounded-lg p-4 cursor-pointer transition-colors ${
                            config.selectedCandidates.includes(candidate.id)
                              ? 'border-blue-500 bg-blue-50'
                              : 'border-gray-200 hover:border-gray-300'
                          }`}
                          onClick={() => handleCandidateSelect(candidate.id)}
                        >
                          <div className="flex items-center">
                            <input
                              type="checkbox"
                              checked={config.selectedCandidates.includes(candidate.id)}
                              onChange={() => handleCandidateSelect(candidate.id)}
                              className="rounded border-gray-300 text-blue-600 focus:ring-blue-500"
                            />
                            
                            <div className="ml-3">
                              <h3 className="text-lg font-medium text-gray-900">
                                {candidate.name}
                              </h3>
                              <p className="text-sm text-gray-600">{candidate.email}</p>
                            </div>
                          </div>
                        </div>
                      ))
                    )}
                  </div>
                </div>
              )}
            </div>
          </div>
        </div>
      </main>
    </div>
  )
}
