function CloseIcon() {
  return (
    <svg viewBox="0 0 24 24" className="w-5 h-5" fill="none" stroke="currentColor" strokeWidth="2">
      <line x1="18" y1="6" x2="6" y2="18" />
      <line x1="6" y1="6" x2="18" y2="18" />
    </svg>
  );
}

export default function BookingSuccessModal({ bookingResult, onClose }) {
  if (!bookingResult) return null;

  const { freeCancelation, details } = bookingResult;

  const freeCancelDate = freeCancelation
    ? new Date(freeCancelation).toLocaleDateString('en-US', { month: 'long', day: 'numeric', year: 'numeric' })
    : null;

  return (
    <div
      className="fixed inset-0 flex items-center justify-center z-50"
      style={{ backgroundColor: 'rgba(0,0,0,0.25)', backdropFilter: 'blur(2px)' }}
      onClick={(e) => e.target === e.currentTarget && onClose()}
    >
      <div className="bg-white rounded-2xl shadow-2xl w-full max-w-lg mx-4 p-6">
        {/* Header */}
        <div className="flex justify-between items-center mb-5">
          <h2 className="text-lg font-bold text-gray-900">Booking confirmation</h2>
          <button onClick={onClose} className="text-gray-400 hover:text-gray-600">
            <CloseIcon />
          </button>
        </div>

        {/* Free cancellation banner */}
        {freeCancelDate && (
          <div className="bg-[#FEFCE8] border border-[#FEF08A] rounded-lg px-4 py-3 mb-4">
            <p className="text-sm text-gray-700">
              Free cancellation is possible until <span className="font-bold">{freeCancelDate}</span>.
            </p>
          </div>
        )}

        {/* Booking details */}
        <p className="text-sm text-gray-700 mb-4 leading-relaxed">{details}</p>

        {/* Upload prompt */}
        <p className="text-sm text-green-700">
          Please upload your travel documents to the booking on the &quot;My Tours&quot; page and wait for the Travel Agent to contact you.
        </p>
      </div>
    </div>
  );
}
