import { useState, useEffect, useContext } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  approveChangeRequest,
  getMyBookings,
  getAgentBookings,
  rejectChangeRequest,
  submitFeedback,
  updateFeedback,
  getFeedback,
} from '../api/bookings';
import FeedbackModal from '../components/bookings/FeedbackModal';
import Navbar from '../components/Navbar';
import BookingCard from '../components/bookings/BookingCard';
import CancelModal from '../components/bookings/CancelModal';
import BookingDetailsModal from '../components/bookings/BookingDetailsModal';
import EditBookingModal from '../components/bookings/EditBookingModal';
import { ToastContext } from '../contexts/ToastContext';

const TABS = ['All tours', 'Booked', 'Confirmed', 'Started', 'Finished', 'Canceled'];

function normalizeState(state) {
  if (!state) return '';
  const s = state.toLowerCase();
  if (s === 'cancelled') return 'canceled';
  return s;
}

export default function MyBookingsPage() {
  const navigate = useNavigate();
  const { showToast } = useContext(ToastContext);
  const [bookings, setBookings] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [activeTab, setActiveTab] = useState('All tours');
  const [cancellingBooking, setCancellingBooking] = useState(null);
  const [confirmingBookingId, setConfirmingBookingId] = useState(null);
  const [editingBooking, setEditingBooking] = useState(null);
  const [changeRequestBookingId, setChangeRequestBookingId] = useState(null);
  const [feedbackBooking, setFeedbackBooking] = useState(null);
  const [existingFeedback, setExistingFeedback] = useState(null);

  const isLoggedIn = !!localStorage.getItem('idToken');
  const isAgent = (localStorage.getItem('userRole') || '') === 'TRAVEL_AGENT';

  useEffect(() => {
    if (!isLoggedIn) {
      navigate('/login', { replace: true });
      return;
    }

    const userId = localStorage.getItem('userId') || '';
    if (!isAgent && !userId) {
      setError('User ID not found. Please log in again.');
      setLoading(false);
      return;
    }

    let cancelled = false;
    setLoading(true);
    (isAgent ? getAgentBookings() : getMyBookings(userId))
      .then((data) => {
        if (!cancelled) setBookings(data.bookings || []);
      })
      .catch((err) => {
        if (!cancelled) setError(err.message);
      })
      .finally(() => {
        if (!cancelled) setLoading(false);
      });
    return () => { cancelled = true; };
  }, [isLoggedIn, navigate, isAgent]);

  const filteredBookings = activeTab === 'All tours'
    ? bookings
    : bookings.filter((b) => normalizeState(b.state) === activeTab.toLowerCase());

  function refreshBooking(updated) {
    setBookings((prev) => prev.map((b) => (b.id === updated.id ? { ...b, ...updated } : b)));
  }

  async function handleApproveChangeRequest(booking) {
    setChangeRequestBookingId(booking.id);
    try {
      const result = await approveChangeRequest(booking.id);
      if (result.booking) refreshBooking(result.booking);
    } catch (err) {
      setError(err.message);
    } finally {
      setChangeRequestBookingId(null);
    }
  }

  async function handleRejectChangeRequest(booking) {
    setChangeRequestBookingId(booking.id);
    try {
      const result = await rejectChangeRequest(booking.id);
      if (result.booking) refreshBooking(result.booking);
    } catch (err) {
      setError(err.message);
    } finally {
      setChangeRequestBookingId(null);
    }
  }

  async function handleFeedbackOpen(booking) {
    setExistingFeedback(null);
    const normalizedState = booking.state?.charAt(0).toUpperCase() + booking.state?.slice(1).toLowerCase();
    // Fetch existing feedback first, then open modal so FeedbackModal
    // receives the correct initial values from the start (useState only runs once)
    let existing = null;
    if (normalizedState === 'Finished' || normalizedState === 'Started') {
      try {
        existing = await getFeedback(booking.id);
      } catch {
        // no existing feedback is fine
      }
    }
    setExistingFeedback(existing);
    setFeedbackBooking(booking);
  }

  async function handleFeedbackSubmit(payload) {
    const isUpdate = !!existingFeedback;
    let result;
    if (isUpdate) {
      result = await updateFeedback(feedbackBooking.id, payload);
    } else {
      result = await submitFeedback(feedbackBooking.id, payload);
    }
    setBookings((prev) =>
      prev.map((b) =>
        b.id === feedbackBooking.id ? { ...b, hasFeedback: true } : b
      )
    );

    // Show success toast with moderation status
    const moderationMsg = result?.moderationStatus === 'APPROVED'
      ? 'Your review has been published.'
      : result?.moderationStatus === 'FLAGGED'
        ? 'Your review is pending moderation and will be reviewed shortly.'
        : 'Your feedback has been submitted successfully.';
    showToast({
      title: isUpdate ? 'Feedback Updated' : 'Feedback Submitted',
      message: moderationMsg,
      duration: 5000,
    });
  }

  return (
    <div className="min-h-screen" style={{ backgroundColor: '#e8f4f8' }}>
      <Navbar activePage={isAgent ? 'bookings' : 'my-tours'} />

      <div className="text-center py-6">
        <h1 className="text-2xl font-semibold text-gray-800">
          {isAgent ? 'Bookings' : 'My tours'}
        </h1>
      </div>

      <div className="max-w-6xl mx-auto px-6 mb-6">
        <div className="flex gap-4 border-b border-gray-200 overflow-x-auto">
          {TABS.map((tab) => (
            <button
              key={tab}
              onClick={() => setActiveTab(tab)}
              className={`pb-2 text-sm font-medium whitespace-nowrap transition-colors ${
                activeTab === tab
                  ? 'text-[#027EAC] border-b-2 border-[#027EAC]'
                  : 'text-gray-500 hover:text-gray-700'
              }`}
            >
              {tab}
            </button>
          ))}
        </div>
      </div>

      <div className="max-w-6xl mx-auto px-6 pb-12">
        {loading ? (
          <div className="text-center py-20 text-gray-500">
            <p className="text-sm">Loading bookings...</p>
          </div>
        ) : error ? (
          <motionBookingsError message={error} />
        ) : filteredBookings.length === 0 ? (
          <div className="text-center py-20 text-gray-500">
            <p className="text-lg font-medium mb-2">No bookings found</p>
            <p className="text-sm">
              {activeTab === 'All tours'
                ? (isAgent ? 'No customer bookings assigned to you yet.' : "You haven't booked any tours yet.")
                : `No ${activeTab.toLowerCase()} tours.`}
            </p>
            {!isAgent && (
              <button
                onClick={() => navigate('/tours')}
                className="mt-4 text-[#027EAC] underline text-sm"
              >
                Browse available tours
              </button>
            )}
          </div>
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            {filteredBookings.map((booking) => (
              <BookingCard
                key={booking.id}
                booking={booking}
                isAgent={isAgent}
                changeRequestProcessing={changeRequestBookingId === booking.id}
                onCancel={(b) => setCancellingBooking(b)}
                onEdit={(b) => setEditingBooking(b)}
                onCheckAndConfirm={(b) => setConfirmingBookingId(b.id)}
                onFeedback={handleFeedbackOpen}
                onApproveChangeRequest={handleApproveChangeRequest}
                onRejectChangeRequest={handleRejectChangeRequest}
              />
            ))}
          </div>
        )}
      </div>

      {cancellingBooking && (
        <CancelModal
          booking={cancellingBooking}
          isAgent={isAgent}
          onClose={() => setCancellingBooking(null)}
          onCancelled={(result, cancelReason) => {
            setBookings((prev) =>
              prev.map((b) =>
                b.id === cancellingBooking.id
                  ? {
                      ...b,
                      state: 'CANCELED',
                      canceledBy: isAgent ? 'TRAVEL AGENT' : 'CUSTOMER',
                      cancelReason,
                    }
                  : b
              )
            );
            setCancellingBooking(null);
          }}
        />
      )}

      {confirmingBookingId && (
        <BookingDetailsModal
          bookingId={confirmingBookingId}
          initialBooking={bookings.find((b) => b.id === confirmingBookingId)}
          onClose={() => setConfirmingBookingId(null)}
          onConfirmed={(updated) => {
            refreshBooking(updated);
            setConfirmingBookingId(null);
          }}
        />
      )}

      {editingBooking && (
        <EditBookingModal
          booking={editingBooking}
          tourId={editingBooking.tourId}
          onClose={() => setEditingBooking(null)}
          onUpdated={(updated) => {
            refreshBooking(updated);
          }}
        />
      )}

      {feedbackBooking && (
        <FeedbackModal
          bookingId={feedbackBooking.id}
          existingFeedback={existingFeedback}
          onClose={() => { setFeedbackBooking(null); setExistingFeedback(null); }}
          onSubmit={handleFeedbackSubmit}
        />
      )}
    </div>
  );
}

function motionBookingsError({ message }) {
  return (
    <div className="text-center py-20 text-red-500">
      <p className="text-sm">{message}</p>
    </div>
  );
}
