/**
 * API Client for communicating with backend microservices
 * Handles request/response formatting, authentication, and error handling
 */

const API_BASE_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8000';

export interface ApiResponse<T> {
  success: boolean;
  data?: T;
  error?: string;
  message?: string;
}

export class ApiError extends Error {
  constructor(
    public status: number,
    public message: string,
    public data?: any
  ) {
    super(message);
    this.name = 'ApiError';
  }
}

export const apiClient = {
  /**
   * Perform a GET request
   */
  async get<T>(
    endpoint: string,
    options?: RequestInit
  ): Promise<T> {
    return this.request<T>(endpoint, {
      ...options,
      method: 'GET',
    });
  },

  /**
   * Perform a POST request
   */
  async post<T>(
    endpoint: string,
    body?: any,
    options?: RequestInit
  ): Promise<T> {
    return this.request<T>(endpoint, {
      ...options,
      method: 'POST',
      body: body ? JSON.stringify(body) : undefined,
    });
  },

  /**
   * Perform a PUT request
   */
  async put<T>(
    endpoint: string,
    body?: any,
    options?: RequestInit
  ): Promise<T> {
    return this.request<T>(endpoint, {
      ...options,
      method: 'PUT',
      body: body ? JSON.stringify(body) : undefined,
    });
  },

  /**
   * Perform a DELETE request
   */
  async delete<T>(
    endpoint: string,
    options?: RequestInit
  ): Promise<T> {
    return this.request<T>(endpoint, {
      ...options,
      method: 'DELETE',
    });
  },

  /**
   * Generic request method with error handling
   */
  async request<T>(
    endpoint: string,
    options: RequestInit = {}
  ): Promise<T> {
    const url = `${API_BASE_URL}${endpoint}`;
    
    const headers: HeadersInit = {
      'Content-Type': 'application/json',
      ...options.headers,
    };

    // Add authorization token if available
    const token = typeof window !== 'undefined' 
      ? localStorage.getItem('auth_token')
      : null;
    
    if (token) {
      headers['Authorization'] = `Bearer ${token}`;
    }

    try {
      const response = await fetch(url, {
        ...options,
        headers,
      });

      if (!response.ok) {
        const errorData = await response.json().catch(() => ({}));
        throw new ApiError(
          response.status,
          errorData.message || `HTTP ${response.status}`,
          errorData
        );
      }

      const data = await response.json();
      return data;
    } catch (error) {
      if (error instanceof ApiError) {
        throw error;
      }
      throw new ApiError(
        0,
        error instanceof Error ? error.message : 'Unknown error occurred'
      );
    }
  },
};

/**
 * Auth Service API endpoints
 */
export const authApi = {
  register: (email: string, password: string, name: string, role: 'admin' | 'candidate') =>
    apiClient.post('/api/auth/register', { email, password, name, role }),
  
  login: (email: string, password: string) =>
    apiClient.post('/api/auth/login', { email, password }),
  
  refresh: () =>
    apiClient.post('/api/auth/refresh'),
  
  validate: (token: string) =>
    apiClient.post('/api/auth/validate', { token }),
  
  getUser: (id: string) =>
    apiClient.get(`/api/users/${id}`),
  
  updateUser: (id: string, data: any) =>
    apiClient.put(`/api/users/${id}`, data),
};

/**
 * Test Management Service API endpoints
 */
export const testApi = {
  listTests: (params?: any) =>
    apiClient.get('/api/tests', { body: JSON.stringify(params) }),
  
  getTest: (id: string) =>
    apiClient.get(`/api/tests/${id}`),
  
  createTest: (data: any) =>
    apiClient.post('/api/tests', data),
  
  updateTest: (id: string, data: any) =>
    apiClient.put(`/api/tests/${id}`, data),
  
  deleteTest: (id: string) =>
    apiClient.delete(`/api/tests/${id}`),
  
  getQuestions: (testId: string) =>
    apiClient.get(`/api/tests/${testId}/questions`),
  
  addQuestion: (testId: string, data: any) =>
    apiClient.post(`/api/tests/${testId}/questions`, data),
  
  updateQuestion: (testId: string, questionId: string, data: any) =>
    apiClient.put(`/api/tests/${testId}/questions/${questionId}`, data),
  
  deleteQuestion: (testId: string, questionId: string) =>
    apiClient.delete(`/api/tests/${testId}/questions/${questionId}`),
  
  getTestConfig: (testId: string) =>
    apiClient.get(`/api/tests/${testId}/config`),
};

/**
 * Candidate Service API endpoints
 */
export const candidateApi = {
  listSessions: () =>
    apiClient.get('/api/sessions'),
  
  createSession: (testId: string) =>
    apiClient.post('/api/sessions', { testId }),
  
  getSession: (id: string) =>
    apiClient.get(`/api/sessions/${id}`),
  
  submitTest: (sessionId: string, data: any) =>
    apiClient.post(`/api/sessions/${sessionId}/submit`, data),
  
  listInvitations: () =>
    apiClient.get('/api/invitations'),
  
  acceptInvitation: (invitationId: string) =>
    apiClient.post(`/api/invitations/${invitationId}/accept`),
  
  rejectInvitation: (invitationId: string) =>
    apiClient.post(`/api/invitations/${invitationId}/reject`),
  
  getCandidateHistory: (candidateId: string) =>
    apiClient.get(`/api/candidates/${candidateId}/history`),
};

/**
 * Execution Service API endpoints
 */
export const executionApi = {
  executeCode: (code: string, language: string, testCases?: any[]) =>
    apiClient.post('/api/execute', { code, language, testCases }),
  
  getExecutionResult: (executionId: string) =>
    apiClient.get(`/api/execution/${executionId}`),
  
  stopExecution: (executionId: string) =>
    apiClient.post(`/api/stop/${executionId}`),
  
  getSupportedLanguages: () =>
    apiClient.get('/api/languages'),
};

/**
 * Scoring Service API endpoints
 */
export const scoringApi = {
  scoreTest: (sessionId: string, submissionData: any) =>
    apiClient.post('/api/score', { sessionId, ...submissionData }),
  
  evaluateWithAgent: (sessionId: string, evaluationData: any) =>
    apiClient.post('/api/evaluate', { sessionId, ...evaluationData }),
  
  getScores: (sessionId: string) =>
    apiClient.get(`/api/scores/${sessionId}`),
  
  getLeaderboard: (testId?: string) =>
    apiClient.get(`/api/leaderboard${testId ? `?testId=${testId}` : ''}`),
  
  generateFeedback: (sessionId: string) =>
    apiClient.post(`/api/feedback/${sessionId}`),
};
