const _BACKEND = import.meta.env.VITE_BACKEND_URL || 'http://localhost:8080';
const API_BASE = `${_BACKEND}/api/v1`;

const PROHIBITED_KEYWORDS = ['scam', 'terrible', 'fraud', 'awful', 'dangerous'];

const INITIAL_FEEDBACKS = [
  {
    id: 1,
    tourId: 1,
    authorName: 'John Doe',
    tourName: 'Bali Paradise',
    category: 'Relaxation',
    rate: 5,
    reviewContent: 'Amazing experience! Highly recommended.',
    status: 'Published',
    createdAt: 'Oct 02, 2023'
  },
  {
    id: 2,
    tourId: 1,
    authorName: 'Jane Smith',
    tourName: 'Swiss Alps Hiking',
    category: 'Adventure',
    rate: 1,
    reviewContent: 'This was a terrible scam. The tour guide was completely useless.',
    status: 'Pending',
    createdAt: 'Jan 15, 2024'
  },
  {
    id: 3,
    tourId: 2,
    authorName: 'Mike Johnson',
    tourName: 'Rome City Walk',
    category: 'Cultural',
    rate: 3,
    reviewContent: 'It was okay, but the hotel was a bit loud.',
    status: 'Published',
    createdAt: 'Mar 10, 2024'
  },
  {
    id: 4,
    tourId: 2,
    authorName: 'Sarah Williams',
    tourName: 'Amazon Safari',
    category: 'Nature',
    rate: 2,
    reviewContent: 'Very dangerous routes and awful food.',
    status: 'Hidden',
    createdAt: 'Apr 05, 2024'
  },
  {
    id: 5,
    tourId: 3,
    authorName: 'David Lee',
    tourName: 'Paris Colosseum Tour',
    category: 'Cultural',
    rate: 4,
    reviewContent: 'Great sights, but a lot of walking.',
    status: 'Published',
    createdAt: 'May 01, 2024'
  }
];

export function getMockFeedbacks() {
  const stored = localStorage.getItem('mockFeedbacks');
  if (stored) return JSON.parse(stored);

  const processed = INITIAL_FEEDBACKS.map(fb => {
    const hasProhibited = PROHIBITED_KEYWORDS.some(kw =>
      fb.reviewContent.toLowerCase().includes(kw)
    );
    if (hasProhibited && (fb.status === 'Published' || fb.status === 'Pending')) {
      return { ...fb, status: 'Flagged' };
    }
    return fb;
  });
  localStorage.setItem('mockFeedbacks', JSON.stringify(processed));
  return processed;
}

function getAuthHeaders() {
  const token = localStorage.getItem('idToken');
  return {
    'Content-Type': 'application/json',
    ...(token && { Authorization: `Bearer ${token}` }),
  };
}

export async function createBooking({ userId, tourId, date, duration, mealPlan, guests, personalDetails }) {
  const res = await fetch(`${API_BASE}/bookings`, {
    method: 'POST',
    headers: getAuthHeaders(),
    body: JSON.stringify({ userId, tourId, date, duration, mealPlan, guests, personalDetails }),
  });

  if (!res.ok) {
    const data = await res.json().catch(() => ({}));
    throw new Error(data.message || `Booking failed (${res.status})`);
  }

  return res.json();
}

export async function getMyBookings(userId) {
  const res = await fetch(`${API_BASE}/bookings?userId=${encodeURIComponent(userId)}`, {
    headers: getAuthHeaders(),
  });

  if (!res.ok) {
    const data = await res.json().catch(() => ({}));
    throw new Error(data.message || `Failed to load bookings (${res.status})`);
  }

  return res.json();
}


export async function getAgentBookings() {
  const res = await fetch(`${API_BASE}/bookings?assignedToMe=true`, {
    headers: getAuthHeaders(),
  });

  if (!res.ok) {
    const data = await res.json().catch(() => ({}));
    throw new Error(data.message || `Failed to load bookings (${res.status})`);
  }

  return res.json();
}

export async function fetchTourDetails(tourId) {
  const res = await fetch(`${API_BASE}/tours/${tourId}`);

  if (!res.ok) {
    throw new Error(`Failed to load tour details (${res.status})`);
  }

  return res.json();
}

export async function fetchTourReviews(tourId, page = 1, pageSize = 4, sortBy = 'RATING_DESC') {
  const res = await fetch(
    `${API_BASE}/tours/${tourId}/reviews?page=${page}&pageSize=${pageSize}&sortBy=${sortBy}`
  );
  if (!res.ok) {
    throw new Error(`Failed to load reviews (${res.status})`);
  }
  const data = await res.json();
  return {
    reviews:      data.reviews      || [],
    totalPages:   data.totalPages   || 1,
    totalElements: data.totalItems  || 0,
  };
}

export const AGENT_CANCEL_REASONS = [
  { value: 'CUSTOMER_EMERGENCY', label: "Customer's Emergency" },
  { value: 'HOTEL_EMERGENCY', label: 'Hotel Emergency' },
  { value: 'SAFETY_CONCERNS', label: 'Safety concerns' },
  { value: 'INSUFFICIENT_BOOKINGS', label: 'Insufficient bookings' },
];

export async function getBookingById(bookingId) {
  const res = await fetch(`${API_BASE}/bookings/${bookingId}`, {
    headers: getAuthHeaders(),
  });

  if (!res.ok) {
    const data = await res.json().catch(() => ({}));
    throw new Error(data.message || `Failed to load booking (${res.status})`);
  }

  return res.json();
}

export async function confirmBooking(bookingId) {
  const res = await fetch(`${API_BASE}/bookings/${bookingId}/confirm`, {
    method: 'POST',
    headers: getAuthHeaders(),
  });

  if (!res.ok) {
    const data = await res.json().catch(() => ({}));
    throw new Error(data.message || `Confirm failed (${res.status})`);
  }

  return res.json();
}

export async function updateBooking(bookingId, payload) {
  const res = await fetch(`${API_BASE}/bookings/${bookingId}`, {
    method: 'PUT',
    headers: getAuthHeaders(),
    body: JSON.stringify(payload),
  });

  if (!res.ok) {
    const data = await res.json().catch(() => ({}));
    throw new Error(data.message || `Update failed (${res.status})`);
  }

  return res.json();
}

export async function createChangeRequest(bookingId, payload) {
  const res = await fetch(`${API_BASE}/bookings/${bookingId}/change-requests`, {
    method: 'POST',
    headers: getAuthHeaders(),
    body: JSON.stringify(payload),
  });

  if (!res.ok) {
    const data = await res.json().catch(() => ({}));
    throw new Error(data.message || `Change request failed (${res.status})`);
  }

  return res.json();
}

export async function approveChangeRequest(bookingId) {
  const res = await fetch(`${API_BASE}/bookings/${bookingId}/change-requests/approve`, {
    method: 'POST',
    headers: getAuthHeaders(),
  });

  if (!res.ok) {
    const data = await res.json().catch(() => ({}));
    throw new Error(data.message || `Approve failed (${res.status})`);
  }

  return res.json();
}

export async function rejectChangeRequest(bookingId) {
  const res = await fetch(`${API_BASE}/bookings/${bookingId}/change-requests/reject`, {
    method: 'POST',
    headers: getAuthHeaders(),
  });

  if (!res.ok) {
    const data = await res.json().catch(() => ({}));
    throw new Error(data.message || `Reject failed (${res.status})`);
  }

  return res.json();
}

export async function uploadDocuments(bookingId, documentUrls) {
  const res = await fetch(`${API_BASE}/bookings/${bookingId}/documents`, {
    method: 'POST',
    headers: getAuthHeaders(),
    body: JSON.stringify(documentUrls),
  });

  if (!res.ok) {
    const data = await res.json().catch(() => ({}));
    throw new Error(data.message || `Upload failed (${res.status})`);
  }

  return res.json();
}

export async function submitFeedback(bookingId, payload) {
  const res = await fetch(`${API_BASE}/bookings/${bookingId}/feedback`, {
    method: 'POST',
    headers: getAuthHeaders(),
    body: JSON.stringify(payload),
  });

  if (!res.ok) {
    const data = await res.json().catch(() => ({}));
    throw new Error(data.message || `Submit feedback failed (${res.status})`);
  }

  return res.json();
}

export async function updateFeedback(bookingId, payload) {
  const res = await fetch(`${API_BASE}/bookings/${bookingId}/feedback`, {
    method: 'PUT',
    headers: getAuthHeaders(),
    body: JSON.stringify(payload),
  });

  if (!res.ok) {
    const data = await res.json().catch(() => ({}));
    throw new Error(data.message || `Update feedback failed (${res.status})`);
  }

  return res.json();
}

export async function getFeedback(bookingId) {
  const res = await fetch(`${API_BASE}/bookings/${bookingId}/feedback`, {
    headers: getAuthHeaders(),
  });

  if (res.status === 404) return null;

  if (!res.ok) {
    const data = await res.json().catch(() => ({}));
    throw new Error(data.message || `Get feedback failed (${res.status})`);
  }

  return res.json();
}

export async function cancelBooking(bookingId, reason) {
  const body = reason ? JSON.stringify({ reason }) : undefined;

  const res = await fetch(`${API_BASE}/bookings/${bookingId}/cancel`, {
    method: 'POST',
    headers: getAuthHeaders(),
    ...(body && { body }),
  });

  if (!res.ok) {
    const data = await res.json().catch(() => ({}));
    throw new Error(data.message || `Cancel failed (${res.status})`);
  }

  return res.json();
}

/**
 * Upload documents to a booking via multipart/form-data.
 * Files are sent as the "files" field (multiple).
 * Backend validates format (PDF/JPEG) + size (≤200KB), uploads to S3,
 * stores URLs in BookingEntity.documentUrls, and returns DocumentUploadResponseDTO.
 *
 * @param {string}  bookingId
 * @param {File[]}  files  - array of File objects
 * @returns {Promise<{message, totalDocuments, documentUrls}>}
 */
export async function uploadBookingDocuments(bookingId, files) {
  const token = localStorage.getItem('idToken');
  const formData = new FormData();
  files.forEach((file) => formData.append('files', file));

  const res = await fetch(`${API_BASE}/bookings/${bookingId}/documents`, {
    method: 'POST',
    // Do NOT set Content-Type — browser adds multipart boundary automatically
    headers: token ? { Authorization: `Bearer ${token}` } : {},
    body: formData,
  });

  if (!res.ok) {
    const data = await res.json().catch(() => ({}));
    throw new Error(data.message || `Upload failed (${res.status})`);
  }

  return res.json();
}

/**
 * Delete all documents from a booking.
 */
export async function deleteBookingDocuments(bookingId) {
  const res = await fetch(`${API_BASE}/bookings/${bookingId}/documents`, {
    method: 'DELETE',
    headers: getAuthHeaders(),
  });

  if (!res.ok) {
    const data = await res.json().catch(() => ({}));
    throw new Error(data.message || `Delete failed (${res.status})`);
  }

  return res.json();
}

/**
 * Get pre-signed 1-hour view URLs for all documents of a booking.
 * Returns [{key, presignedUrl, filename}, ...]
 */
export async function getDocumentViewUrls(bookingId) {
  const res = await fetch(`${API_BASE}/bookings/${bookingId}/documents/view`, {
    headers: getAuthHeaders(),
  });

  if (!res.ok) {
    const data = await res.json().catch(() => ({}));
    throw new Error(data.message || `Failed to load document URLs (${res.status})`);
  }

  return res.json();
}

/**
 * Delete a single document by its S3 key from a booking.
 */
export async function deleteBookingDocument(bookingId, key) {
  const res = await fetch(
    `${API_BASE}/bookings/${bookingId}/documents/single?key=${encodeURIComponent(key)}`,
    {
      method: 'DELETE',
      headers: getAuthHeaders(),
    }
  );

  if (!res.ok) {
    const data = await res.json().catch(() => ({}));
    throw new Error(data.message || `Delete failed (${res.status})`);
  }

  return res.json();
}
