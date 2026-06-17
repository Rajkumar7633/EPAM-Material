import { useEffect, useState } from 'react';
import { createPortal } from 'react-dom';
import { confirmBooking, getBookingById } from '../../api/bookings';
import {
  getBookingContactEmail,
  getBookingDuration,
} from './bookingDisplayUtils';

function CloseIcon() {
  return (
    <svg viewBox="0 0 24 24" className="w-5 h-5" fill="none" stroke="currentColor" strokeWidth="2">
      <line x1="18" y1="6" x2="6" y2="18" />
      <line x1="6" y1="6" x2="18" y2="18" />
    </svg>
  );
}

function DetailRow({ label, value }) {
  return (
    <p className="text-sm text-gray-700">
      <span className="font-semibold text-gray-800">{label}: </span>
      {value || '—'}
    </p>
  );
}

export default function BookingDetailsModal({
  bookingId,
  initialBooking,
  onClose,
  onConfirmed,
}) {
  const [detail, setDetail] = useState(null);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState(null);

  useEffect(() => {
    const prev = document.body.style.overflow;
    document.body.style.overflow = 'hidden';
    return () => {
      document.body.style.overflow = prev;
    };
  }, []);

  useEffect(() => {
    let cancelled = false;
    setLoading(true);
    getBookingById(bookingId)
      .then((data) => {
        if (!cancelled) setDetail(mergeDetailWithListCard(data, initialBooking));
      })
      .catch((err) => {
        if (!cancelled) setError(err.message);
      })
      .finally(() => {
        if (!cancelled) setLoading(false);
      });
    return () => { cancelled = true; };
  }, [bookingId, initialBooking]);

  async function handleConfirm() {
    setSubmitting(true);
    setError(null);
    try {
      const result = await confirmBooking(bookingId);
      onConfirmed?.(result.booking || { ...detail, state: 'CONFIRMED' });
    } catch (err) {
      setError(err.message);
    } finally {
      setSubmitting(false);
    }
  }

  const td = detail?.tourDetails;
  const customer = detail?.customerDetails;
  const contactEmail = getBookingContactEmail(detail);
  const durationLabel = getBookingDuration(td);
  const hasDocuments = (detail?.documentUrls?.length ?? 0) > 0;

  const modal = (
    <ModalOverlay onClose={onClose}>
      <ModalPanel>
        <div className="flex justify-between items-start p-6 pb-4 border-b border-gray-100">
          <div className="flex gap-3 flex-1 min-w-0">
            {detail?.tourImageUrl && (
              <img
                src={detail.tourImageUrl}
                alt=""
                className="w-24 h-16 object-cover rounded-lg flex-shrink-0"
              />
            )}
            <div className="min-w-0">
              <h2 id="booking-details-title" className="text-lg font-bold text-gray-900 leading-tight">
                {detail?.name || 'Booking details'}
              </h2>
              {detail?.rating != null && (
                <p className="text-sm text-amber-600 font-semibold mt-0.5">
                  {Number(detail.rating).toFixed(1)} ★
                </p>
              )}
              <p className="text-xs text-gray-500 mt-0.5">{detail?.destination}</p>
            </div>
          </div>
          <button
            type="button"
            onClick={onClose}
            className="text-gray-400 hover:text-gray-600 flex-shrink-0 ml-2"
            aria-label="Close"
          >
            <CloseIcon />
          </button>
        </div>

        <div className="px-6 py-4">
          {loading ? (
            <p className="text-sm text-gray-500 py-8 text-center">Loading booking details...</p>
          ) : error && !detail ? (
            <p className="text-sm text-red-500 py-4">{error}</p>
          ) : (
            <>
              <h3 className="text-sm font-bold text-gray-900 mb-3">Booking details</h3>
              <div className="space-y-2 mb-5">
                <DetailRow label="Customer" value={customer?.name || td?.guests} />
                <DetailRow label="Contact email" value={contactEmail} />
                <DetailRow
                  label="Start date"
                  value={td?.startDateDisplay || td?.date?.split('(')[0]?.trim()}
                />
                <DetailRow label="Duration" value={durationLabel} />
                <DetailRow label="Meal plan" value={td?.mealPlan} />
              </div>

              <h3 className="text-sm font-bold text-gray-900 mb-2">Documents</h3>
              {detail?.documentUrls?.length ? (
                <ul className="space-y-2 mb-5">
                  {detail.documentUrls.map((url, i) => (
                    <li key={`${url}-${i}`}>
                      <a
                        href={url}
                        target="_blank"
                        rel="noopener noreferrer"
                        className="text-[#027EAC] text-sm font-medium underline hover:text-[#025e82]"
                      >
                        {url.split('/').pop() || url}
                      </a>
                    </li>
                  ))}
                </ul>
              ) : (
                <p className="text-sm text-gray-500 mb-5">No documents uploaded yet.</p>
              )}

              <div className="flex justify-end mb-4">
                <p className="text-sm text-gray-700">
                  Total price:{' '}
                  <span className="font-bold text-gray-900 text-base">{td?.totalPrice}</span>
                </p>
              </div>

              {error && <p className="text-sm text-red-500 mb-3">{error}</p>}

              {detail?.state === 'BOOKED' && (
                <>
                  {!hasDocuments && (
                    <p className="text-xs text-amber-700 mb-2">
                      Customer must upload documents before you can confirm this booking.
                    </p>
                  )}
                  <button
                    type="button"
                    onClick={handleConfirm}
                    disabled={submitting || !hasDocuments}
                    className="w-full bg-[#015878] text-white rounded-lg py-3 text-sm font-bold hover:bg-[#013d5c] disabled:bg-gray-300 disabled:text-gray-500 disabled:cursor-not-allowed transition-colors"
                  >
                    {submitting ? 'Confirming...' : 'Confirm'}
                  </button>
                </>
              )}
            </>
          )}
        </div>
      </ModalPanel>
    </ModalOverlay>
  );

  return createPortal(modal, document.body);
}

function ModalOverlay({ children, onClose }) {
  return (
    <div
      className="fixed inset-0 z-[100] flex items-center justify-center p-4"
      style={{ backgroundColor: 'rgba(0, 0, 0, 0.35)', backdropFilter: 'blur(2px)' }}
      onClick={(e) => e.target === e.currentTarget && onClose()}
      role="dialog"
      aria-modal="true"
    >
      {children}
    </div>
  );
}

function mergeDetailWithListCard(apiDetail, listCard) {
  if (!apiDetail) return listCard || null;
  if (!listCard) return apiDetail;

  const listTd = listCard.tourDetails;
  const apiTd = apiDetail.tourDetails || {};

  return {
    ...apiDetail,
    contactEmail: apiDetail.contactEmail || listCard.contactEmail,
    customerDetails: {
      ...listCard.customerDetails,
      ...apiDetail.customerDetails,
      email:
        apiDetail.customerDetails?.email
        || listCard.customerDetails?.email
        || '',
      name:
        apiDetail.customerDetails?.name
        || listCard.customerDetails?.name,
    },
    tourDetails: {
      ...listTd,
      ...apiTd,
      duration: apiTd.duration || listTd?.duration,
      startDateDisplay: apiTd.startDateDisplay || listTd?.startDateDisplay,
      date: apiTd.date || listTd?.date,
    },
  };
}

function ModalPanel({ children }) {
  return (
    <div
      className="bg-white rounded-2xl shadow-2xl w-full max-w-lg max-h-[90vh] overflow-y-auto"
      onClick={(e) => e.stopPropagation()}
    >
      {children}
    </div>
  );
}
