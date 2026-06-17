import { useEffect, useState } from 'react';
import { createChangeRequest, fetchTourDetails, updateBooking } from '../../api/bookings';

function CloseIcon() {
  return (
    <svg viewBox="0 0 24 24" className="w-5 h-5" fill="none" stroke="currentColor" strokeWidth="2">
      <line x1="18" y1="6" x2="6" y2="18" />
      <line x1="6" y1="6" x2="18" y2="18" />
    </svg>
  );
}

function mealCodeFromDisplay(display) {
  if (!display) return 'BB';
  const m = display.match(/\(([A-Z]+)\)/);
  return m ? m[1] : display;
}

export default function EditBookingModal({ booking, tourId, onClose, onUpdated }) {
  const td = booking?.tourDetails || {};
  const [tour, setTour] = useState(null);
  const [date, setDate] = useState(td.tourStartDateIso || '');
  const [duration, setDuration] = useState(td.duration || '');
  const [mealPlan, setMealPlan] = useState(mealCodeFromDisplay(td.mealPlan));
  const [adults, setAdults] = useState(1);
  const [children, setChildren] = useState(0);
  const [confirmationMode, setConfirmationMode] = useState('offline');
  const [offlineChannel, setOfflineChannel] = useState('PHONE');
  const [customerConfirmedOffline, setCustomerConfirmedOffline] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState(null);

  const hasPendingRequest = booking?.pendingChangeRequest?.status === 'PENDING';

  useEffect(() => {
    if (!tourId) return;
    fetchTourDetails(tourId).then(setTour).catch(() => {});
  }, [tourId]);

  useEffect(() => {
    const guestMatch = td.guests?.match(/(\d+)\s+adult/);
    if (guestMatch) setAdults(Number(guestMatch[1]));
    const childMatch = td.guests?.match(/(\d+)\s+children/);
    if (childMatch) setChildren(Number(childMatch[1]));
  }, [td.guests]);

  function buildPayload() {
    return {
      date: date || undefined,
      duration: duration || undefined,
      mealPlan: mealPlan || undefined,
      guests: { adult: adults, children },
    };
  }

  async function handleSave(e) {
    e.preventDefault();
    setSubmitting(true);
    setError(null);
    try {
      if (confirmationMode === 'offline') {
        if (!customerConfirmedOffline) {
          setError('Confirm that the customer agreed to these changes offline.');
          return;
        }
        const result = await updateBooking(booking.id, {
          ...buildPayload(),
          confirmationMode: 'OFFLINE',
          customerConfirmedOffline: true,
          offlineChannel,
        });
        onUpdated?.(result.booking || booking);
      } else {
        const result = await createChangeRequest(booking.id, buildPayload());
        onUpdated?.(result.booking || { ...booking, pendingChangeRequest: result.booking?.pendingChangeRequest });
      }
      onClose?.();
    } catch (err) {
      setError(err.message);
    } finally {
      setSubmitting(false);
    }
  }

  const durations = tour?.durations || (duration ? [duration] : []);
  const mealPlans = tour?.mealPlans || [];
  const offlineReady = customerConfirmedOffline && offlineChannel;
  const canSubmit =
    confirmationMode === 'in_app' || (confirmationMode === 'offline' && offlineReady);

  return (
    <div
      className="fixed inset-0 flex items-center justify-center z-50 p-4"
      style={{ backgroundColor: 'rgba(0,0,0,0.25)', backdropFilter: 'blur(2px)' }}
      onClick={(e) => e.target === e.currentTarget && onClose()}
    >
      <form onSubmit={handleSave} className="bg-white rounded-2xl shadow-2xl w-full max-w-md p-6 max-h-[90vh] overflow-y-auto">
        <div className="flex justify-between items-center mb-4">
          <h2 className="text-lg font-bold text-gray-900">Edit booking</h2>
          <button type="button" onClick={onClose} className="text-gray-400 hover:text-gray-600">
            <CloseIcon />
          </button>
        </div>

        {hasPendingRequest && (
          <p className="text-xs text-amber-700 bg-amber-50 border border-amber-200 rounded-lg p-2 mb-3">
            A change request is waiting for customer approval. Resolve it before applying offline updates.
          </p>
        )}

        <fieldset className="mb-4 border border-gray-100 rounded-lg p-3">
          <legend className="text-xs font-bold text-gray-700 px-1">Customer confirmation</legend>
          <label className="flex items-center gap-2 text-xs text-gray-700 mb-2 cursor-pointer">
            <input
              type="radio"
              name="confirmationMode"
              checked={confirmationMode === 'offline'}
              onChange={() => setConfirmationMode('offline')}
            />
            Offline (phone or in person)
          </label>
          {confirmationMode === 'offline' && (
            <div className="ml-5 space-y-2 mb-2">
              <select
                value={offlineChannel}
                onChange={(e) => setOfflineChannel(e.target.value)}
                className="w-full border border-gray-200 rounded-lg px-3 py-2 text-xs"
              >
                <option value="PHONE">By phone</option>
                <option value="IN_PERSON">In person</option>
              </select>
              <label className="flex items-start gap-2 text-xs text-gray-600 cursor-pointer">
                <input
                  type="checkbox"
                  checked={customerConfirmedOffline}
                  onChange={(e) => setCustomerConfirmedOffline(e.target.checked)}
                  className="mt-0.5"
                />
                I confirm the customer agreed to these booking changes.
              </label>
            </div>
          )}
          <label className="flex items-center gap-2 text-xs text-gray-700 cursor-pointer">
            <input
              type="radio"
              name="confirmationMode"
              checked={confirmationMode === 'in_app'}
              onChange={() => setConfirmationMode('in_app')}
            />
            Send change request in the app (customer approves)
          </label>
        </fieldset>

        <label className="block text-xs font-bold text-gray-700 mb-1">Start date</label>
        <input
          type="date"
          value={date}
          onChange={(e) => setDate(e.target.value)}
          className="w-full border border-gray-200 rounded-lg px-3 py-2 text-sm mb-3"
        />

        <label className="block text-xs font-bold text-gray-700 mb-1">Duration</label>
        <select
          value={duration}
          onChange={(e) => setDuration(e.target.value)}
          className="w-full border border-gray-200 rounded-lg px-3 py-2 text-sm mb-3"
        >
          {durations.map((d) => (
            <option key={d} value={d}>{d}</option>
          ))}
        </select>

        <label className="block text-xs font-bold text-gray-700 mb-1">Meal plan</label>
        <select
          value={mealPlan}
          onChange={(e) => setMealPlan(e.target.value)}
          className="w-full border border-gray-200 rounded-lg px-3 py-2 text-sm mb-3"
        >
          {mealPlans.length > 0
            ? mealPlans.map((mp) => (
                <option key={mp} value={mealCodeFromDisplay(mp)}>{mp}</option>
              ))
            : (
                <option value={mealPlan}>{td.mealPlan}</option>
              )}
        </select>

        <div className="grid grid-cols-2 gap-3 mb-4">
          <div>
            <label className="block text-xs font-bold text-gray-700 mb-1">Adults</label>
            <input
              type="number"
              min={1}
              value={adults}
              onChange={(e) => setAdults(Number(e.target.value))}
              className="w-full border border-gray-200 rounded-lg px-3 py-2 text-sm"
            />
          </div>
          <div>
            <label className="block text-xs font-bold text-gray-700 mb-1">Children</label>
            <input
              type="number"
              min={0}
              value={children}
              onChange={(e) => setChildren(Number(e.target.value))}
              className="w-full border border-gray-200 rounded-lg px-3 py-2 text-sm"
            />
          </div>
        </div>

        {error && <p className="text-sm text-red-500 mb-3">{error}</p>}

        <button
          type="submit"
          disabled={submitting || !canSubmit || (confirmationMode === 'offline' && hasPendingRequest)}
          className="w-full bg-[#027EAC] text-white rounded-lg py-2.5 text-sm font-bold hover:bg-[#025e82] disabled:opacity-50"
        >
          {submitting
            ? 'Saving...'
            : confirmationMode === 'in_app'
              ? 'Send change request'
              : 'Save changes'}
        </button>
      </form>
    </div>
  );
}
