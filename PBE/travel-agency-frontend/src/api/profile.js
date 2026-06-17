const BASE_URL = import.meta.env.VITE_BACKEND_URL || 'http://localhost:8080';

function getAuthHeaders() {
  return { Authorization: `Bearer ${localStorage.getItem('idToken')}` };
}

async function parseError(res) {
  try {
    const body = await res.json();
    return body.message || body.error || 'An error occurred';
  } catch {
    return 'An error occurred';
  }
}

export async function getProfile() {
  const res = await fetch(`${BASE_URL}/api/v1/users/me`, {
    headers: getAuthHeaders(),
  });
  if (!res.ok) throw new Error(await parseError(res));
  return res.json();
}

export async function updateProfile(data) {
  const res = await fetch(`${BASE_URL}/api/v1/users/me`, {
    method: 'PATCH',
    headers: { ...getAuthHeaders(), 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  });
  if (!res.ok) throw new Error(await parseError(res));
  return res.json();
}

export async function uploadProfilePhoto(file) {
  const form = new FormData();
  form.append('photo', file);
  const res = await fetch(`${BASE_URL}/api/v1/users/me/photo`, {
    method: 'POST',
    headers: getAuthHeaders(),
    body: form,
  });
  if (!res.ok) throw new Error(await parseError(res));
  return res.json();
}

export async function changePassword(data) {
  const res = await fetch(`${BASE_URL}/api/v1/users/me/password`, {
    method: 'PATCH',
    headers: { ...getAuthHeaders(), 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  });
  if (!res.ok) throw new Error(await parseError(res));
  return res.json();
}

export async function completeRequiredPasswordChange(newPassword) {
  const res = await fetch(`${BASE_URL}/api/v1/users/me/password/required`, {
    method: 'PATCH',
    headers: { ...getAuthHeaders(), 'Content-Type': 'application/json' },
    body: JSON.stringify({ newPassword }),
  });
  if (!res.ok) throw new Error(await parseError(res));
  return res.json();
}

export async function requestEmailChange(newEmail) {
  const res = await fetch(`${BASE_URL}/api/v1/users/me/email-change`, {
    method: 'POST',
    headers: { ...getAuthHeaders(), 'Content-Type': 'application/json' },
    body: JSON.stringify({ newEmail }),
  });
  if (!res.ok) throw new Error(await parseError(res));
  return res.json();
}

export async function verifyEmailChange(token) {
  const res = await fetch(`${BASE_URL}/api/v1/users/me/email-verify`, {
    method: 'POST',
    headers: { ...getAuthHeaders(), 'Content-Type': 'application/json' },
    body: JSON.stringify({ token }),
  });
  if (!res.ok) throw new Error(await parseError(res));
  return res.json();
}
