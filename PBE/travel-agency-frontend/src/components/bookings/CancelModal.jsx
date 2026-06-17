import { useState } from 'react';
import { AGENT_CANCEL_REASONS, cancelBooking } from '../../api/bookings';

function CloseIcon() {
  return (
    <svg viewBox="0 0 24 24" className="w-5 h-5" fill="none" stroke="currentColor" strokeWidth="2">
      <line x1="18" y1="6" x2="6" y2="18" />
      <line x1="6" y1="6" x2="18" y2="18" />
    </svg>
  );
}

/** Deadline = tour start (ISO) minus N days */
function deadlineFromIsoStart(startIso, daysBefore) {
  if (!startIso || !/^\d{4}-\d{2}-\d{2}$/.test(startIso)) return null;
  const n = Number(daysBefore);
  if (!Number.isFinite(n) || n < 0) return null;
  const [y, mo, day] = startIso.split('-').map(Number);
  const start = new Date(y, mo - 1, day, 12, 0, 0);
  start.setDate(start.getDate() - n);
  return start.toLocaleDateString('en-US', { month: 'long', day: 'numeric', year: 'numeric' });
}

/** Fallback: parse "Feb 10, 2025 (7 days)" without relying on Date.parse(month name) — works in all browsers */
function parseDisplayedStartDate(displayDateStr) {
  if (!displayDateStr || typeof displayDateStr !== 'string') return null;
  const head = displayDateStr.split('(')[0].trim();
  const isoMatch = head.match(/^(\d{4})-(\d{2})-(\d{2})$/);
  if (isoMatch) {
    const d = new Date(Number(isoMatch[1]), Number(isoMatch[2]) - 1, Number(isoMatch[3]), 12, 0, 0);
    return Number.isNaN(d.getTime()) ? null : d;
  }
  const m = head.match(/^([A-Za-z]+)\s+(\d{1,2}),\s*(\d{4})$/);
  if (!m) return null;
  const monthKeys = 'jan,feb,mar,apr,may,jun,jul,aug,sep,oct,nov,dec'.split(',');
  const idx = monthKeys.indexOf(m[1].slice(0, 3).toLowerCase());
  if (idx === -1) return null;
  const d = new Date(Number(m[3]), idx, Number(m[2]), 12, 0, 0);
  return Number.isNaN(d.getTime()) ? null : d;
}

function fallbackDeadline(displayDateStr, daysBefore = 10) {
  const start = parseDisplayedStartDate(displayDateStr);
  if (!start) return null;
  const deadline = new Date(start);
  deadline.setDate(deadline.getDate() - daysBefore);
  return deadline.toLocaleDateString('en-US', { month: 'long', day: 'numeric', year: 'numeric' });
}

/**
 * Prefer API text, then ISO-based math from tourDetails, then parsed display date.
 */
export function getFreeCancellationDeadlineDisplay(booking) {
  const raw = booking?.freeCancelation || booking?.freeCancellationDate;
  if (raw && String(raw).trim() !== '') return String(raw).trim();

  const td = booking?.tourDetails;
  const isoStart = td?.tourStartDateIso;
  const days = td?.freeCancelationDaysBefore;

  if (isoStart != null && days != null) {
    const fromIso = deadlineFromIsoStart(isoStart, days);
    if (fromIso) return fromIso;
  }

  const parsed = fallbackDeadline(td?.date, typeof days === 'number' ? days : 10);
  return parsed || null;
}

export default function CancelModal({ booking, onClose, onCancelled, isAgent = false }) {
  const [reason, setReason] = useState(isAgent ? AGENT_CANCEL_REASONS[0].value : '');
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState(null);

  const { id, name, destination, tourDetails, customerDetails, tourType } = booking;

  const freeCancelDeadline = getFreeCancellationDeadlineDisplay(booking);

  async function handleCancel() {
    if (isAgent && !reason) {
      setError('Please select a cancellation reason.');
      return;
    }
    setSubmitting(true);
    setError(null);
    try {
      const result = await cancelBooking(id, reason.trim() || undefined);
      onCancelled(result, reason.trim() || null);
    } catch (err) {
      setError(err.message);
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div
      className="fixed inset-0 flex items-center justify-center z-50"
      style={{ backgroundColor: 'rgba(0,0,0,0.25)', backdropFilter: 'blur(2px)' }}
      onClick={(e) => e.target === e.currentTarget && onClose()}
    >
      <div className="bg-white rounded-2xl shadow-2xl w-full max-w-md mx-4 p-6">
        <div className="flex justify-between items-center mb-5">
          <h2 className="text-lg font-bold text-gray-900">Cancel</h2>
          <button type="button" onClick={onClose} className="text-gray-400 hover:text-gray-600">
            <CloseIcon />
          </button>
        </div>

        <div className="bg-[#FEFCE8] border border-[#FEF08A] rounded-lg px-4 py-3 mb-4">
          <p className="text-sm text-gray-700">
            {freeCancelDeadline ? (
              <>
                Free cancellation is possible until <span className="font-bold">{freeCancelDeadline}</span>.
              </>
            ) : (
              <span className="font-medium">
                Free cancellation deadline could not be calculated. Check your booking confirmation email or contact
                support before cancelling.
              </span>
            )}
          </p>
        </div>

        {isAgent ? (
          <div className="space-y-1.5 text-sm text-gray-700 mb-4">
            <p><span className="font-bold">Customer:</span> {customerDetails?.name || tourDetails?.guests}</p>
            <p><span className="font-bold">Contact email:</span> {customerDetails?.email}</p>
            <p><span className="font-bold">Tour name:</span> {name}</p>
            <p><span className="font-bold">Location:</span> {destination}</p>
            <p><span className="font-bold">Start date:</span> {tourDetails?.startDateDisplay || tourDetails?.date?.split('(')[0]?.trim()}</p>
            <p><span className="font-bold">Duration:</span> {tourDetails?.duration}</p>
            <p><span className="font-bold">Tour type:</span> {tourType || '—'}</p>
            <p><span className="font-bold">Meal plan:</span> {tourDetails?.mealPlan}</p>
          </div>
        ) : (
          <p className="text-sm text-gray-700 mb-4">
            Are you sure you want to cancel the tour at <span className="font-bold">{name}</span>, starting date{' '}
            <span className="font-bold">{tourDetails?.date}</span>. <span className="font-bold">{tourDetails?.mealPlan}</span>{' '}
            for <span className="font-bold">{tourDetails?.guests}</span>?
          </p>
        )}

        <div className="mb-4">
          <label className="block text-xs font-bold text-gray-700 mb-1">
            {isAgent ? 'Cancellation reason' : 'Reason (optional)'}
          </label>
          {isAgent ? (
            <select
              value={reason}
              onChange={(e) => setReason(e.target.value)}
              className="w-full border border-gray-200 rounded-lg px-3 py-2.5 text-sm focus:outline-none focus:border-[#027EAC]"
            >
              {AGENT_CANCEL_REASONS.map((r) => (
                <option key={r.value} value={r.value}>{r.label}</option>
              ))}
            </select>
          ) : (
            <input
              type="text"
              value={reason}
              onChange={(e) => setReason(e.target.value)}
              placeholder="e.g. Schedule conflict"
              className="w-full border border-gray-200 rounded-lg px-3 py-2.5 text-sm focus:outline-none focus:border-[#027EAC] focus:ring-1 focus:ring-[#027EAC]"
            />
          )}
        </div>

        {error && <p className="text-sm text-red-500 mb-3">{error}</p>}

        <div className="flex gap-3">
          <button
            type="button"
            onClick={handleCancel}
            disabled={submitting}
            className="flex-1 border border-red-500 text-red-500 rounded-lg py-2.5 text-sm font-medium hover:bg-red-50 transition-colors disabled:opacity-50"
          >
            {submitting ? 'Cancelling...' : 'Cancel the booking'}
          </button>
          <button
            type="button"
            onClick={onClose}
            className="flex-1 bg-[#027EAC] text-white rounded-lg py-2.5 text-sm font-medium hover:bg-[#025e82] transition-colors"
          >
            Keep the booking
          </button>
        </div>
      </div>
    </div>
  );
}
