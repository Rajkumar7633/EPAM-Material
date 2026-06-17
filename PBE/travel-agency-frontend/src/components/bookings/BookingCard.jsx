import { useState, useContext } from 'react';
import UploadDocumentsModal from './UploadDocumentsModal';
import { getFreeCancellationDeadlineDisplay } from './CancelModal';
import ChangeRequestBanner from './ChangeRequestBanner';
import { ToastContext } from '../../contexts/ToastContext';

const STATES = ['Booked', 'Confirmed', 'Started', 'Finished'];
const CANCELED = 'Canceled';

function getStateIndex(state) {
  const normalized = state?.charAt(0).toUpperCase() + state?.slice(1).toLowerCase();
  if (normalized === 'Canceled' || normalized === 'Cancelled') return -1;
  return STATES.indexOf(normalized);
}

function isCanceled(state) {
  const s = state?.toLowerCase();
  return s === 'canceled' || s === 'cancelled';
}

function StateProgressBar({ state, canceledAfter }) {
  const canceled = isCanceled(state);
  const activeIdx = getStateIndex(state);

  // canceledAfter = index of last completed step before cancel (0=Booked, 1=Confirmed)
  const canceledAtIdx = canceled ? (canceledAfter ?? 0) : -1;

  // Build display steps
  let displaySteps;
  if (canceled) {
    // Only show completed steps + Canceled (no grey steps after)
    const completed = STATES.slice(0, canceledAtIdx + 1).map((step) => ({
      label: step, completed: true, active: false, isCanceled: false,
    }));
    completed.push({ label: CANCELED, completed: false, active: false, isCanceled: true });
    displaySteps = completed;
  } else {
    displaySteps = STATES.map((step, idx) => ({
      label: step, completed: idx <= activeIdx, active: idx === activeIdx, isCanceled: false,
    }));
  }

  const totalWidth = 480;
  const h = 28;
  const arrow = 10;
  const stepCount = displaySteps.length;
  const stepWidth = totalWidth / STATES.length;
  const visibleWidth = stepCount * stepWidth;

  function getOuterPath() {
    return `M0,0 L${visibleWidth - arrow},0 L${visibleWidth},${h / 2} L${visibleWidth - arrow},${h} L0,${h} Z`;
  }

  // Combined path for a range of steps (from startIdx to endIdx inclusive)
  function getCombinedPath(startIdx, endIdx) {
    const x0 = startIdx * stepWidth;
    const x1 = (endIdx + 1) * stepWidth;
    const isFirst = startIdx === 0;
    const isLast = endIdx === stepCount - 1;

    const topRight = isLast ? `L${x1 - arrow},0 L${x1},${h / 2} L${x1 - arrow},${h}` : `L${x1 - arrow},0 L${x1},${h / 2} L${x1 - arrow},${h}`;
    const bottomLeft = isFirst ? `L0,${h} Z` : `L${x0},${h} L${x0 + arrow},${h / 2} Z`;

    if (isFirst) {
      return `M0,0 ${topRight} ${bottomLeft}`;
    }
    return `M${x0},0 ${topRight} ${bottomLeft}`;
  }

  function getStepPath(idx) {
    const x0 = idx * stepWidth;
    const x1 = (idx + 1) * stepWidth;

    if (idx === 0) {
      return `M0,0 L${x1 - arrow},0 L${x1},${h / 2} L${x1 - arrow},${h} L0,${h} Z`;
    } else if (idx === stepCount - 1) {
      return `M${x0},0 L${x1 - arrow},0 L${x1},${h / 2} L${x1 - arrow},${h} L${x0},${h} L${x0 + arrow},${h / 2} Z`;
    } else {
      return `M${x0},0 L${x1 - arrow},0 L${x1},${h / 2} L${x1 - arrow},${h} L${x0},${h} L${x0 + arrow},${h / 2} Z`;
    }
  }

  function getDividerPoints(idx) {
    const x = (idx + 1) * stepWidth;
    return `${x - arrow},0 ${x},${h / 2} ${x - arrow},${h}`;
  }

  // For canceled: find range of completed steps
  const completedEndIdx = canceled ? canceledAtIdx : -1;
  const canceledIdx = canceled ? canceledAtIdx + 1 : -1;

  return (
    <svg viewBox={`0 0 ${totalWidth} ${h}`} className="block w-full h-7 mb-4 overflow-visible -ml-2" xmlns="http://www.w3.org/2000/svg">
      {/* Outer border - only for non-canceled */}
      {!canceled && <path d={getOuterPath()} fill="#EDF4FA" stroke="#D3E0ED" strokeWidth="1.5" />}

      {canceled ? (
        <>
          {/* Single combined shape for all completed steps */}
          <path d={getCombinedPath(0, completedEndIdx)} fill="#FFFFFF" stroke="#027EAC" strokeWidth="2" />
          {/* Canceled step */}
          {(() => {
            const x0 = canceledIdx * stepWidth;
            const x1 = (canceledIdx + 1) * stepWidth;
            const cancelPath = `M${x0 - arrow},0 L${x1 - arrow},0 L${x1},${h / 2} L${x1 - arrow},${h} L${x0 - arrow},${h} L${x0},${h / 2} Z`;
            return (
              <>
                <path d={cancelPath} fill="#FFFFFF" stroke="#B70B0B" strokeWidth="2" />
                {/* Overlay shared chevron edge with teal to hide red on that edge */}
                <polyline points={`${x0 - arrow},0 ${x0},${h / 2} ${x0 - arrow},${h}`} fill="none" stroke="#027EAC" strokeWidth="2" />
              </>
            );
          })()}
        </>
      ) : (
        <>
          {/* Completed and active steps get white background */}
          {displaySteps.map((ds, idx) => {
            if (!ds.active && !ds.completed) return null;
            const x0 = idx * stepWidth;
            const x1 = (idx + 1) * stepWidth;
            let path;
            if (idx === 0) {
              path = `M0,0 L${x1 - arrow},0 L${x1},${h / 2} L${x1 - arrow},${h} L0,${h} Z`;
            } else if (idx === stepCount - 1) {
              path = `M${x0 - arrow},0 L${x1 - arrow},0 L${x1},${h / 2} L${x1 - arrow},${h} L${x0 - arrow},${h} L${x0},${h / 2} Z`;
            } else {
              path = `M${x0 - arrow},0 L${x1 - arrow},0 L${x1},${h / 2} L${x1 - arrow},${h} L${x0 - arrow},${h} L${x0},${h / 2} Z`;
            }
            return (
              <path key={`fill-${idx}`} d={path} fill="#FFFFFF" stroke="#027EAC" strokeWidth="1.5" />
            );
          })}
          {/* Divider arrows */}
          {Array.from({ length: stepCount - 1 }, (_, idx) => (
            <polyline
              key={`div-${idx}`}
              points={getDividerPoints(idx)}
              fill="none"
              stroke="#D3E0ED"
              strokeWidth="1"
            />
          ))}
        </>
      )}

      {/* Text and icons */}
      {displaySteps.map((ds, idx) => {
        let textColor = '#A2AEB9';
        if (ds.completed) textColor = '#015878';
        if (ds.active) textColor = '#015878';
        if (ds.isCanceled) textColor = '#B70B0B';

        const x0 = idx * stepWidth;
        const x1 = (idx + 1) * stepWidth;
        const visibleLeft = idx === 0 ? 8 : x0 + arrow;
        const visibleRight = idx === stepCount - 1 ? x1 - 8 : x1 - arrow;
        const centerX = (visibleLeft + visibleRight) / 2;

        const hasIcon = ds.completed || ds.isCanceled;
        // Center the icon+text pair as a group within the visible area
        const iconSize = 12; // tick/cross width
        const gap = 6; // gap between icon and text
        // Estimate text width (approx 7px per char at fontSize 12)
        const textWidth = ds.label.length * 7;
        const totalContentWidth = hasIcon ? iconSize + gap + textWidth : textWidth;
        const startX = centerX - totalContentWidth / 2;
        const iconX = hasIcon ? startX + iconSize / 2 : centerX;
        const textX = hasIcon ? startX + iconSize + gap + textWidth / 2 : centerX;
        const anchor = 'middle';

        return (
          <g key={idx}>
            {ds.completed && (
              <polyline
                points={`${iconX - 5},${h / 2} ${iconX},${h / 2 + 5} ${iconX + 7},${h / 2 - 5}`}
                fill="none"
                stroke={textColor}
                strokeWidth="1.2"
                strokeLinecap="round"
                strokeLinejoin="round"
              />
            )}
            {ds.isCanceled && (
              <>
                <line x1={iconX - 4} y1={h / 2 - 4} x2={iconX + 4} y2={h / 2 + 4} stroke={textColor} strokeWidth="1.2" strokeLinecap="round" />
                <line x1={iconX + 4} y1={h / 2 - 4} x2={iconX - 4} y2={h / 2 + 4} stroke={textColor} strokeWidth="1.2" strokeLinecap="round" />
              </>
            )}
            <text
              x={textX}
              y={h / 2 + 1}
              dominantBaseline="middle"
              textAnchor={anchor}
              fill={textColor}
              fontSize="12"
              fontWeight="700"
              fontFamily="Nunito, sans-serif"
            >
              {ds.label}
            </text>
          </g>
        );
      })}
    </svg>
  );
}

function CalendarIcon() {
  return (
    <svg viewBox="0 0 24 24" className="w-3.5 h-3.5 flex-shrink-0 text-[#015878]" fill="none" stroke="currentColor" strokeWidth="2">
      <rect x="3" y="4" width="18" height="18" rx="2" ry="2" />
      <line x1="16" y1="2" x2="16" y2="6" />
      <line x1="8" y1="2" x2="8" y2="6" />
      <line x1="3" y1="10" x2="21" y2="10" />
    </svg>
  );
}

function UtensilsIcon() {
  return (
    <svg viewBox="0 0 24 24" className="w-3.5 h-3.5 flex-shrink-0 text-[#015878]" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M3 2v7c0 1.1.9 2 2 2h4a2 2 0 0 0 2-2V2" />
      <path d="M7 2v20" />
      <path d="M21 15V2a5 5 0 0 0-5 5v6c0 1.1.9 2 2 2h3zm0 0v7" />
    </svg>
  );
}

function UserIcon() {
  return (
    <svg viewBox="0 0 24 24" className="w-3.5 h-3.5 flex-shrink-0 text-[#015878]" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" />
      <circle cx="9" cy="7" r="4" />
    </svg>
  );
}

function DollarIcon() {
  return (
    <svg viewBox="0 0 24 24" className="w-3.5 h-3.5 flex-shrink-0 text-[#015878]" fill="none" stroke="currentColor" strokeWidth="2">
      <line x1="12" y1="1" x2="12" y2="23" />
      <path d="M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6" />
    </svg>
  );
}

function DocIcon() {
  return (
    <svg viewBox="0 0 24 24" className="w-3.5 h-3.5 flex-shrink-0 text-[#015878]" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z" />
      <polyline points="14 2 14 8 20 8" />
    </svg>
  );
}

function EmailIcon() {
  return (
    <svg viewBox="0 0 24 24" className="w-3.5 h-3.5 flex-shrink-0 text-[#015878]" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z" />
      <polyline points="22,6 12,13 2,6" />
    </svg>
  );
}

function PhoneIcon() {
  return (
    <svg viewBox="0 0 24 24" className="w-3.5 h-3.5 flex-shrink-0 text-[#015878]" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72 12.84 12.84 0 0 0 .7 2.81 2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45 12.84 12.84 0 0 0 2.81.7A2 2 0 0 1 22 16.92z" />
    </svg>
  );
}

function MessengerIcon() {
  return (
    <svg viewBox="0 0 100 100" className="w-4 h-4 flex-shrink-0" xmlns="http://www.w3.org/2000/svg">
      <defs>
        <linearGradient id="msgGrad" x1="50%" y1="0%" x2="50%" y2="100%">
          <stop offset="0%" stopColor="#00C6FF" />
          <stop offset="50%" stopColor="#A855F7" />
          <stop offset="100%" stopColor="#EC4899" />
        </linearGradient>
      </defs>
      <path d="M50 2C24 2 2 21 2 46c0 13.5 5.5 25 14.5 33.5L14 90c-.5 2 1.5 3.5 3.5 2.5l13-7c6 2 12.5 3 19.5 3 26 0 48-19 48-44S76 2 50 2z" fill="url(#msgGrad)" />
      <path d="M30 55l12-19c2-3 6-3.5 8.5-1.5l9.5 7c1 .8 2.5.8 3.5 0l13-10c1.5-1.2 3.5.7 2.3 2.2L67 53c-2 3-6 3.5-8.5 1.5l-9.5-7c-1-.8-2.5-.8-3.5 0l-13 10c-1.5 1.2-3.5-.7-2.5-2.5z" fill="white" />
    </svg>
  );
}

function LocationIcon() {
  return (
    <svg viewBox="0 0 24 24" className="w-3.5 h-3.5 flex-shrink-0 text-[#015878]" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z" />
      <circle cx="12" cy="10" r="3" />
    </svg>
  );
}

export default function BookingCard({
  booking,
  onCancel,
  onEdit,
  onCheckAndConfirm,
  onFeedback,
  onApproveChangeRequest,
  onRejectChangeRequest,
  changeRequestProcessing = false,
  isAgent = false,
}) {
  const {
    state,
    tourImageUrl,
    name,
    destination,
    tourDetails,
    travelAgent,
    customerDetails,
    canceledBy,
    cancelReason,
    pendingChangeRequest,
  } = booking;
  const { showToast } = useContext(ToastContext);
  const canceled = isCanceled(state);
  const normalizedState = state?.charAt(0).toUpperCase() + state?.slice(1).toLowerCase();
  const showCancelButton = normalizedState === 'Booked' || normalizedState === 'Confirmed';
  const showEditButton = isAgent && normalizedState === 'Booked';
  const showConfirmButton = isAgent && normalizedState === 'Booked';
  const showFeedbackButton = !isAgent && (normalizedState === 'Finished' || normalizedState === 'Started');
  const freeCancelDeadline = getFreeCancellationDeadlineDisplay(booking);

  const [showUploadModal, setShowUploadModal] = useState(false);
  // Prefer actual URL list length; fall back to documentCount numeric field
  const [docCount, setDocCount] = useState(
    Array.isArray(booking.documentUrls)
      ? booking.documentUrls.length
      : (booking.documentCount || 0)
  );
  // Keep the live URL list so the modal can display previously uploaded docs
  const [docUrls, setDocUrls] = useState(
    Array.isArray(booking.documentUrls) ? booking.documentUrls : []
  );

  const imageSrc = tourImageUrl || '/bookings/tropical-caribe.png';

  return (
    <div className="bg-white rounded-xl shadow-sm border border-gray-100 p-5">
      {/* State Progress */}
      <StateProgressBar state={state} />

      {/* Tour Info Row */}
      <div className="flex gap-3 mb-5">
        <img
          src={imageSrc}
          alt={name}
          className="w-28 h-16 object-cover rounded-lg flex-shrink-0"
        />
        <div>
          <h3 className="font-bold text-sm text-gray-900">{name}</h3>
          <div className="flex items-center gap-1 text-xs text-gray-500 mt-0.5">
            <LocationIcon />
            <span>{destination}</span>
          </div>
        </div>
      </div>

      {/* Details Grid */}
      <div className="grid grid-cols-2 gap-x-6 gap-y-0">
        {/* Left: Tour details */}
        <div>
          <p className="text-xs font-bold text-gray-700 mb-2">Tour details</p>
          <div className="space-y-1.5">
            <div className="flex items-center gap-1.5 text-xs text-gray-600">
              <CalendarIcon />
              <span>{tourDetails.date}</span>
            </div>
            <div className="flex items-center gap-1.5 text-xs text-gray-600">
              <UtensilsIcon />
              <span>{tourDetails.mealPlan}</span>
            </div>
            <div className="flex items-center gap-1.5 text-xs text-gray-600">
              <UserIcon />
              <span>{tourDetails.guests}</span>
            </div>
            <div className="flex items-center gap-1.5 text-xs text-gray-600">
              <DollarIcon />
              <span>Total price <span className="font-bold text-gray-900">{tourDetails.totalPrice}</span></span>
            </div>
            <div className="flex items-center gap-1.5 text-xs text-gray-600">
              <DocIcon />
              <span>Documents uploaded: {docCount} items</span>
            </div>
          </div>
        </div>

        {/* Right: Travel agent */}
        <div>
          <p className="text-xs font-bold text-gray-700 mb-2">{isAgent ? 'Customer details' : 'Travel agent'}</p>
          <div className="space-y-1.5">
            {isAgent ? (
              <>
                <div className="flex items-center gap-1.5 text-xs text-gray-600">
                  <UserIcon />
                  <span>{customerDetails?.name || tourDetails?.guests}</span>
                </div>
                <div className="flex items-center gap-1.5 text-xs text-gray-600">
                  <EmailIcon />
                  <span>{customerDetails?.email}</span>
                </div>
                <button
                  type="button"
                  onClick={() => onCheckAndConfirm?.(booking)}
                  className="flex items-center gap-1.5 text-xs text-[#027EAC] underline text-left"
                >
                  <DocIcon />
                  <span>Documents uploaded: {customerDetails?.documents || tourDetails?.documents}</span>
                </button>
              </>
            ) : travelAgent ? (
              <>
                <div className="flex items-center gap-1.5 text-xs text-gray-600">
                  <UserIcon />
                  <span>{travelAgent.name}</span>
                </div>
                <div className="flex items-center gap-1.5 text-xs text-gray-600">
                  <EmailIcon />
                  <span>{travelAgent.email}</span>
                </div>
                <div className="flex items-center gap-1.5 text-xs text-gray-600">
                  <PhoneIcon />
                  <span>{travelAgent.phone}</span>
                </div>
                <div className="flex items-center gap-1.5 text-xs text-gray-600">
                  <MessengerIcon />
                  <span>Messenger</span>
                </div>
              </>
            ) : null}
          </div>
        </div>
      </div>

      {/* Canceled info */}
      {canceled && (
        <div className="mt-3 pt-3 border-t border-gray-100 space-y-1.5">
          <p className="text-xs text-red-600 flex gap-2">
            <span className="font-bold min-w-[90px]">Cancelled by:</span>
            <span className="text-red-500">{canceledBy || ''}</span>
          </p>
          <p className="text-xs text-red-600 flex gap-2">
            <span className="font-bold min-w-[90px]">Reason:</span>
            <span className="text-red-500">{cancelReason || ''}</span>
          </p>
        </div>
      )}

      {isAgent && pendingChangeRequest?.status === 'PENDING' && (
        <p className="mt-3 text-xs text-amber-800 bg-amber-50 border border-amber-200 rounded-lg px-3 py-2">
          Change request sent — waiting for customer approval.
        </p>
      )}

      {!isAgent && (
        <ChangeRequestBanner
          pendingChangeRequest={pendingChangeRequest}
          processing={changeRequestProcessing}
          onApprove={() => onApproveChangeRequest?.(booking)}
          onReject={() => onRejectChangeRequest?.(booking)}
        />
      )}

      {(showCancelButton || showEditButton || showConfirmButton) && freeCancelDeadline && (
        <p className="mt-3 text-xs text-emerald-700 flex items-center gap-1">
          <span className="text-emerald-600">✓</span>
          Free cancellation until {freeCancelDeadline}
        </p>
      )}

      {/* Action Buttons */}
      {(showCancelButton || showEditButton || showConfirmButton || showFeedbackButton) && (
        <div className="mt-4 pt-3 border-t border-gray-100 flex justify-end gap-3 flex-wrap">
          {showEditButton && (
            <button
              type="button"
              onClick={() => onEdit?.(booking)}
              className="px-5 py-1.5 border-2 border-[#015878] text-[#015878] rounded-lg text-xs font-bold hover:bg-[#015878] hover:text-white transition-colors"
            >
              Edit
            </button>
          )}
          {showCancelButton && (
            <button
              type="button"
              onClick={() => onCancel?.(booking)}
              className="px-5 py-1.5 border-2 border-[#015878] text-[#015878] rounded-lg text-xs font-bold hover:bg-[#015878] hover:text-white transition-colors"
            >
              Cancel
            </button>
          )}
          {showConfirmButton && (
            <button
              type="button"
              onClick={() => onCheckAndConfirm?.(booking)}
              className="px-5 py-1.5 bg-[#015878] text-white rounded-lg text-xs font-bold hover:bg-[#013d5c] transition-colors"
            >
              Check and confirm
            </button>
          )}
          {!isAgent && showCancelButton && (
            <button
              type="button"
              onClick={() => setShowUploadModal(true)}
              className="px-5 py-1.5 bg-[#015878] text-white rounded-lg text-xs font-bold hover:bg-[#027EAC] transition-colors"
            >
              {docCount > 0 ? 'Update documents' : 'Upload documents'}
            </button>
          )}
          {showFeedbackButton && (
            <button
              type="button"
              onClick={() => onFeedback?.(booking)}
              className="px-5 py-1.5 bg-[#027EAC] text-white rounded-lg text-xs font-bold hover:bg-[#015878] transition-colors"
            >
              {normalizedState === 'Finished' ? 'View / Edit Feedback' : 'Leave Feedback'}
            </button>
          )}
        </div>
      )}

      {/* Upload Documents Modal */}
      {showUploadModal && (
        <UploadDocumentsModal
          booking={{ ...booking, documentUrls: docUrls }}
          onClose={() => setShowUploadModal(false)}
          onSaved={(urls, { deleted } = {}) => {
            setDocUrls(urls);
            setDocCount(urls.length);
            showToast({
              title: 'Success',
              message: deleted ? 'Document deleted successfully.' : 'Documents uploaded successfully.',
            });
          }}
        />
      )}
    </div>
  );
}
