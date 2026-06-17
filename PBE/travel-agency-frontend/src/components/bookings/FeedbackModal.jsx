import { useState } from 'react';

const StarIcon = ({ filled }) => (
  <svg
    xmlns="http://www.w3.org/2000/svg"
    viewBox="0 0 24 24"
    className="w-8 h-8"
    fill={filled ? '#0B3857' : 'none'}
    stroke="#0B3857"
    strokeWidth={1.5}
    strokeLinecap="round"
    strokeLinejoin="round"
  >
    <polygon points="12,2 15.09,8.26 22,9.27 17,14.14 18.18,21.02 12,17.77 5.82,21.02 7,14.14 2,9.27 8.91,8.26" />
  </svg>
);

const FeedbackModal = ({ bookingId, onClose, onSubmit, existingFeedback }) => {
  const [rate, setRate] = useState(existingFeedback?.rate ?? 0);
  const [hoveredRate, setHoveredRate] = useState(0);
  const [comment, setComment] = useState(existingFeedback?.reviewContent ?? '');
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState(null);

  const displayRate = hoveredRate || rate;
  const needsComment = rate > 0 && rate <= 3;
  const canSubmit = rate > 0 && !submitting && (!needsComment || comment.trim().length > 0);

  const handleSubmit = async () => {
    if (!canSubmit) return;
    setSubmitting(true);
    setError(null);
    const payload = { rate, reviewContent: comment.trim() || undefined };
    try {
      if (onSubmit) await onSubmit(payload);
      onClose();
    } catch (err) {
      setError(err.message || 'Something went wrong. Please try again.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div
      className="fixed inset-0 flex items-center justify-center z-50"
      style={{ backgroundColor: 'rgba(0,0,0,0.25)', backdropFilter: 'blur(2px)' }}
      onClick={(e) => e.target === e.currentTarget && onClose()}
    >
      <div className="bg-white rounded-2xl p-8 w-full max-w-md mx-4 shadow-xl relative">
        {/* Header */}
        <div className="flex items-center justify-between mb-6">
          <h2 className="text-2xl font-bold" style={{ color: '#0B3857' }}>
            Feedback
          </h2>
          <button
            onClick={onClose}
            className="text-gray-400 hover:text-gray-600 transition-colors"
            aria-label="Close"
          >
            <svg
              xmlns="http://www.w3.org/2000/svg"
              className="w-5 h-5"
              fill="none"
              stroke="currentColor"
              strokeWidth={2}
              strokeLinecap="round"
              strokeLinejoin="round"
              viewBox="0 0 24 24"
            >
              <line x1="18" y1="6" x2="6" y2="18" />
              <line x1="6" y1="6" x2="18" y2="18" />
            </svg>
          </button>
        </div>

        {/* Star Rating */}
        <div className="mb-6">
          <p className="text-sm font-medium mb-3" style={{ color: '#0B3857' }}>
            Please rate your experience<span className="text-red-500">*</span>
          </p>
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-1">
              {[1, 2, 3, 4, 5].map((star) => (
                <button
                  key={star}
                  onClick={() => setRate(star)}
                  onMouseEnter={() => setHoveredRate(star)}
                  onMouseLeave={() => setHoveredRate(0)}
                  className="transition-transform hover:scale-110 focus:outline-none"
                  aria-label={`Rate ${star} out of 5`}
                >
                  <StarIcon filled={star <= displayRate} />
                </button>
              ))}
            </div>
            <span className="text-sm font-medium ml-4" style={{ color: '#0B3857' }}>
              {rate}/5 stars
            </span>
          </div>
        </div>

        {/* Comment */}
        <div className="mb-8">
          <label className="block text-sm font-medium mb-2" style={{ color: '#0B3857' }}>
            Comment{needsComment && <span className="text-red-500">*</span>}
          </label>
          <div className="relative">
            <textarea
              value={comment}
              onChange={(e) => setComment(e.target.value.slice(0, 500))}
              placeholder="Add your comments"
              rows={4}
              maxLength={500}
              className="w-full border border-gray-300 rounded-lg p-3 text-sm resize-none focus:outline-none focus:ring-1 focus:border-transparent"
              style={{ '--tw-ring-color': '#027EAC' }}
            />
            <span className="absolute bottom-2 right-3 text-xs text-gray-400">
              {comment.length}/500
            </span>
          </div>
          {needsComment && comment.trim().length === 0 && (
            <p className="mt-1 text-xs text-red-500">
              A comment is required for ratings of 1–3 stars.
            </p>
          )}
        </div>

        {/* Error */}
        {error && (
          <p className="text-red-500 text-sm mb-4">{error}</p>
        )}

        {/* Actions */}
        <div className="flex justify-end gap-3">
          <button
            onClick={onClose}
            className="px-5 py-2 rounded-lg text-sm font-semibold border-2 transition-colors"
            style={{ borderColor: '#027EAC', color: '#027EAC' }}
          >
            Cancel
          </button>
          <button
            onClick={handleSubmit}
            disabled={!canSubmit}
            className="px-5 py-2 rounded-lg text-sm font-semibold text-white transition-opacity"
            style={{
              backgroundColor: canSubmit ? '#027EAC' : 'rgba(2,126,172,0.4)',
              cursor: canSubmit ? 'pointer' : 'not-allowed',
            }}
          >
            {submitting ? 'Submitting…' : 'Submit'}
          </button>
        </div>
      </div>
    </div>
  );
};

export default FeedbackModal;
