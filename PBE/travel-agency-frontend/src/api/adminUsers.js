const _BACKEND = import.meta.env.VITE_BACKEND_URL || 'http://localhost:8080';
const API_BASE = `${_BACKEND}/api/v1`;

function getAuthHeaders() {
  const token = localStorage.getItem('idToken') || sessionStorage.getItem('idToken') || '';
  return {
    'Content-Type': 'application/json',
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
  };
}

async function parseOrThrow(res, fallback) {
  const data = await res.json().catch(() => ({}));
  if (!res.ok) throw new Error(data.message || fallback);
  return data;
}

export async function fetchAdminUsers({ type, showArchived = false, page = 0, size = 10 }) {
  const params = new URLSearchParams({
    type,
    showArchived: String(showArchived),
    page: String(page),
    size: String(size),
  });
  const res = await fetch(`${API_BASE}/admin/users?${params}`, {
    headers: getAuthHeaders(),
  });
  return parseOrThrow(res, `Failed to load users (${res.status})`);
}

export async function inviteAdminUser(email, type) {
  const res = await fetch(`${API_BASE}/admin/users/invitations`, {
    method: 'POST',
    headers: getAuthHeaders(),
    body: JSON.stringify({ email, type }),
  });
  return parseOrThrow(res, `Failed to invite user (${res.status})`);
}

export async function resendAdminInvitation(userId, type) {
  const params = new URLSearchParams({ type });
  const res = await fetch(`${API_BASE}/admin/users/${userId}/invitations/resend?${params}`, {
    method: 'POST',
    headers: getAuthHeaders(),
  });
  return parseOrThrow(res, `Failed to resend invitation (${res.status})`);
}

export async function updateAdminUserStatus(userId, status) {
  const res = await fetch(`${API_BASE}/admin/users/${userId}/status`, {
    method: 'PATCH',
    headers: getAuthHeaders(),
    body: JSON.stringify({ status }),
  });
  return parseOrThrow(res, `Failed to update user (${res.status})`);
}

