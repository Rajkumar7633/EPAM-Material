import React, { useState, useEffect, useCallback } from 'react';

const _BACKEND = import.meta.env.VITE_BACKEND_URL || 'http://localhost:8080';
const API_BASE = `${_BACKEND}/api/v1`;

function getAuthHeaders() {
  const token = localStorage.getItem('idToken') || sessionStorage.getItem('idToken') || '';
  return token ? { Authorization: `Bearer ${token}` } : {};
}

const STATUS_COLORS = {
  Published: 'bg-green-100 text-green-800 border-green-200',
  Hidden:    'bg-gray-100  text-gray-800  border-gray-200',
  Flagged:   'bg-red-100   text-red-800   border-red-200',
};

// Feedback moderation panel component
export default function FeedbackModeration() {
  const [feedbacks,       setFeedbacks]       = useState([]);
  const [loading,         setLoading]         = useState(true);
  const [error,           setError]           = useState(null);
  const [ratingFilter,    setRatingFilter]    = useState('');
  const [tourFilter,      setTourFilter]      = useState('');
  const [updatingId,      setUpdatingId]      = useState(null);

  // ── Fetch all reviews from backend ──────────────────────────────────────────
  const loadReviews = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const params = new URLSearchParams();
      if (ratingFilter) params.set('rating', ratingFilter);
      if (tourFilter)   params.set('tourId',  tourFilter);

      const res = await fetch(`${API_BASE}/admin/reviews?${params}`, {
        headers: getAuthHeaders(),
      });
      if (!res.ok) throw new Error(`HTTP ${res.status}`);
      const data = await res.json();
      setFeedbacks(data);
    } catch (e) {
      setError('Could not load reviews: ' + e.message);
    } finally {
      setLoading(false);
    }
  }, [ratingFilter, tourFilter]);

  useEffect(() => { loadReviews(); }, [loadReviews]);

  // ── Update status via PATCH ──────────────────────────────────────────────────
  const updateStatus = async (id, newStatus) => {
    setUpdatingId(id);
    try {
      const res = await fetch(`${API_BASE}/admin/reviews/${id}/status`, {
        method:  'PATCH',
        headers: { 'Content-Type': 'application/json', ...getAuthHeaders() },
        body:    JSON.stringify({ status: newStatus }),
      });
      if (!res.ok) throw new Error(`HTTP ${res.status}`);
      const updated = await res.json();
      setFeedbacks(prev => prev.map(fb => fb.id === id ? { ...fb, status: updated.status } : fb));
    } catch (e) {
      alert('Failed to update status: ' + e.message);
    } finally {
      setUpdatingId(null);
    }
  };
  console.log(feedbacks);
  // Unique tours for dropdown filter
  const tourOptions = [...new Map(feedbacks.map(f => [f.tourId, f.tourName])).entries()]
    .filter(([, name]) => name)
    .sort((a, b) => (a[1] || '').localeCompare(b[1] || ''));

  return (
    <div className="max-w-6xl mx-auto px-4 pb-12">
      <h2 className="text-2xl font-bold text-center text-gray-800 mb-7">Feedback Moderation</h2>

      {/* Filters */}
      <div className="bg-white rounded-2xl shadow-md p-6 mb-6 flex flex-wrap gap-4">
        <div className="flex-1 min-w-[200px]">
          <label className="block text-sm font-semibold text-gray-700 mb-2">Filter by Rating</label>
          <select
            value={ratingFilter}
            onChange={e => setRatingFilter(e.target.value)}
            className="w-full px-3 py-2 border border-gray-200 rounded-lg text-sm text-gray-700 focus:outline-none focus:border-[#027EAC]"
          >
            <option value="">All Ratings</option>
            {[5,4,3,2,1].map(n => (
              <option key={n} value={n}>{n} Star{n !== 1 ? 's' : ''}</option>
            ))}
          </select>
        </div>

        <div className="flex-1 min-w-[200px]">
          <label className="block text-sm font-semibold text-gray-700 mb-2">Filter by Tour</label>
          <select
            value={tourFilter}
            onChange={e => setTourFilter(e.target.value)}
            className="w-full px-3 py-2 border border-gray-200 rounded-lg text-sm text-gray-700 focus:outline-none focus:border-[#027EAC]"
          >
            <option value="">All Tours</option>
            {tourOptions.map(([id, name]) => (
              <option key={id} value={id}>{name}</option>
            ))}
          </select>
        </div>
      </div>

      {/* Table */}
      <div className="bg-white rounded-2xl shadow-md overflow-hidden">
        {loading && (
          <div className="py-12 text-center text-gray-400 text-sm">Loading reviews…</div>
        )}
        {error && (
          <div className="py-12 text-center text-red-500 text-sm">{error}</div>
        )}
        {!loading && !error && (
          <div className="overflow-x-auto">
            <table className="min-w-full text-sm border-collapse">
              <thead className="bg-[#F5F9FA] border-b border-[#D5E1E8]">
                <tr>
                  <th className="py-4 px-4 text-left font-extrabold text-[#0B3857]">Customer</th>
                  <th className="py-4 px-4 text-left font-extrabold text-[#0B3857]">Tour</th>
                  <th className="py-4 px-4 text-left font-extrabold text-[#0B3857]">Rating</th>
                  <th className="py-4 px-4 text-left font-extrabold text-[#0B3857]">Comment</th>
                  <th className="py-4 px-4 text-center font-extrabold text-[#0B3857]">Status</th>
                  <th className="py-4 px-4 text-center font-extrabold text-[#0B3857]">Actions</th>
                </tr>
              </thead>
              <tbody>
                {feedbacks.length === 0 ? (
                  <tr>
                    <td colSpan="6" className="py-8 text-center text-gray-500">
                      No feedback found matching the filters.
                    </td>
                  </tr>
                ) : (
                  feedbacks.map(fb => (
                    <tr key={fb.id} className="border-b border-gray-50 hover:bg-gray-50 transition-colors">
                      <td className="py-4 px-4 font-medium text-gray-800 whitespace-nowrap">{fb.authorName}</td>
                      <td className="py-4 px-4 text-[#027EAC] font-medium whitespace-nowrap">
                        {fb.tourName || fb.tourId}
                        <div className="text-xs text-gray-400">{fb.createdAt}</div>
                      </td>
                      <td className="py-4 px-4 text-yellow-500 whitespace-nowrap">
                        {'★'.repeat(fb.rate)}{'☆'.repeat(5 - fb.rate)}
                      </td>
                      <td className="py-4 px-4 text-gray-600 max-w-xs">
                        <span className="line-clamp-2" title={fb.reviewContent}>{fb.reviewContent}</span>
                        {fb.status === 'Flagged' && (
                          <span className="block text-xs text-red-500 mt-1 font-semibold">
                            ⚠️ Contains prohibited keywords
                          </span>
                        )}
                      </td>
                      <td className="py-4 px-4 text-center">
                        <span className={`inline-block px-2.5 py-1 text-xs font-semibold rounded-full border ${STATUS_COLORS[fb.status] || STATUS_COLORS.Hidden}`}>
                          {fb.status}
                        </span>
                      </td>
                      <td className="py-4 px-4 text-center space-x-2 whitespace-nowrap">
                        {fb.status !== 'Published' && (
                          <button
                            disabled={updatingId === fb.id}
                            onClick={() => updateStatus(fb.id, 'Published')}
                            className="text-xs px-3 py-1.5 bg-green-50 text-green-700 hover:bg-green-100 font-bold rounded disabled:opacity-50"
                          >
                            Publish
                          </button>
                        )}
                        {fb.status !== 'Hidden' && (
                          <button
                            disabled={updatingId === fb.id}
                            onClick={() => updateStatus(fb.id, 'Hidden')}
                            className="text-xs px-3 py-1.5 bg-gray-100 text-gray-700 hover:bg-gray-200 font-bold rounded disabled:opacity-50"
                          >
                            Hide
                          </button>
                        )}
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
