const API_BASE = 'http://localhost:8080/api';

function getToken(): string | null {
  if (typeof window === 'undefined') return null;
  return localStorage.getItem('token');
}

function authHeaders(): HeadersInit {
  const token = getToken();
  const headers: Record<string, string> = { 'Content-Type': 'application/json' };
  if (token) headers['Authorization'] = `Bearer ${token}`;
  return headers;
}

async function handleResponse<T>(res: Response): Promise<T> {
  if (res.status === 401) {
    // Token expired or invalid — clear session and redirect to login
    if (typeof window !== 'undefined') {
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      window.location.href = '/';
    }
    throw new Error('Session expired. Please log in again.');
  }
  if (!res.ok) {
    const text = await res.text();
    throw new Error(text || `HTTP ${res.status}`);
  }
  return res.json();
}

// ===================== AUTH =====================

export interface LoginResponse {
  token: string;
  role: string;
  email: string;
}

export interface SignupResponse {
  message: string;
  email: string;
  role: string;
}

export async function login(email: string, password: string): Promise<LoginResponse> {
  const res = await fetch(`${API_BASE}/auth/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email, password }),
  });
  return handleResponse<LoginResponse>(res);
}

export async function signup(email: string, password: string, role: string): Promise<SignupResponse> {
  const res = await fetch(`${API_BASE}/auth/signup`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email, password, role }),
  });
  return handleResponse<SignupResponse>(res);
}

export async function getRole(email: string): Promise<{ email: string; role: string }> {
  const res = await fetch(`${API_BASE}/auth/role/${encodeURIComponent(email)}`, {
    headers: authHeaders(),
  });
  return handleResponse(res);
}

// ===================== INVENTORY =====================

export interface InventoryItemAPI {
  id: number;
  itemName: string;
  quantity: number;
}

export interface StockCheckResponse {
  itemName: string;
  available: number;
}

export async function getAllInventory(): Promise<InventoryItemAPI[]> {
  const res = await fetch(`${API_BASE}/inventory/all`, {
    headers: authHeaders(),
  });
  return handleResponse(res);
}

export async function checkStock(itemName: string): Promise<StockCheckResponse> {
  const res = await fetch(`${API_BASE}/inventory/check`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ itemName }),
  });
  return handleResponse(res);
}

export async function checkStockByName(itemName: string): Promise<StockCheckResponse> {
  const res = await fetch(`${API_BASE}/inventory/check/${encodeURIComponent(itemName)}`);
  return handleResponse(res);
}

export async function updateStock(itemName: string, quantity: number) {
  const res = await fetch(`${API_BASE}/inventory/update`, {
    method: 'PUT',
    headers: authHeaders(),
    body: JSON.stringify({ itemName, quantity }),
  });
  return handleResponse(res);
}

export async function addInventoryItem(itemName: string, quantity: number) {
  const res = await fetch(`${API_BASE}/inventory/add`, {
    method: 'POST',
    headers: authHeaders(),
    body: JSON.stringify({ itemName, quantity }),
  });
  return handleResponse(res);
}

// ===================== REQUESTS =====================

export interface SupplyRequestAPI {
  id: number;
  requestId: string;
  userEmail: string;
  itemName: string;
  quantity: number;
  remarks: string | null;
  status: 'PENDING' | 'APPROVED' | 'REJECTED';
  rejectionReason: string | null;
  submittedAt: string;
  resolvedAt: string | null;
}

export async function submitRequest(itemName: string, quantity: number, remarks: string): Promise<SupplyRequestAPI> {
  const res = await fetch(`${API_BASE}/requests/submit`, {
    method: 'POST',
    headers: authHeaders(),
    body: JSON.stringify({ itemName, quantity, remarks }),
  });
  return handleResponse(res);
}

export async function getMyRequests(): Promise<SupplyRequestAPI[]> {
  const res = await fetch(`${API_BASE}/requests/history`, {
    headers: authHeaders(),
  });
  return handleResponse(res);
}

export async function getAllRequests(): Promise<SupplyRequestAPI[]> {
  const res = await fetch(`${API_BASE}/requests/all`, {
    headers: authHeaders(),
  });
  return handleResponse(res);
}

export async function approveRequest(requestId: string, reason?: string): Promise<SupplyRequestAPI> {
  const res = await fetch(`${API_BASE}/requests/approve`, {
    method: 'POST',
    headers: authHeaders(),
    body: JSON.stringify({ requestId, action: 'approve', reason: reason || '' }),
  });
  return handleResponse(res);
}

export async function rejectRequest(requestId: string, reason: string): Promise<SupplyRequestAPI> {
  const res = await fetch(`${API_BASE}/requests/approve`, {
    method: 'POST',
    headers: authHeaders(),
    body: JSON.stringify({ requestId, action: 'reject', reason }),
  });
  return handleResponse(res);
}
