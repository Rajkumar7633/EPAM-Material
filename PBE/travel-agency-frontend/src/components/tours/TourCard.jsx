import { useNavigate } from 'react-router-dom';

function StarIcon() {
  return (
    <svg viewBox="0 0 24 24" className="w-4 h-4" fill="#0B3857">
      <path d="M12 17.27L18.18 21l-1.64-7.03L22 9.24l-7.19-.61L12 2 9.19 8.63 2 9.24l5.46 4.73L5.82 21z" />
    </svg>
  );
}

function LocationIcon() {
  return (
    <svg viewBox="0 0 24 24" className="w-3.5 h-3.5 flex-shrink-0" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z" />
      <circle cx="12" cy="10" r="3" />
    </svg>
  );
}

function CalendarSmIcon() {
  return (
    <svg viewBox="0 0 24 24" className="w-3.5 h-3.5 flex-shrink-0" fill="none" stroke="currentColor" strokeWidth="2">
      <rect x="3" y="4" width="18" height="18" rx="2" ry="2" />
      <line x1="16" y1="2" x2="16" y2="6" />
      <line x1="8" y1="2" x2="8" y2="6" />
      <line x1="3" y1="10" x2="21" y2="10" />
    </svg>
  );
}

function UtensilsSmIcon() {
  return (
    <svg viewBox="0 0 24 24" className="w-3.5 h-3.5 flex-shrink-0" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M3 2v7c0 1.1.9 2 2 2h4a2 2 0 0 0 2-2V2" />
      <path d="M7 2v20" />
      <path d="M21 15V2a5 5 0 0 0-5 5v6c0 1.1.9 2 2 2h3zm0 0v7" />
    </svg>
  );
}

function WalletIcon() {
  return (
    <svg viewBox="0 0 16 16" className="w-3.5 h-3.5 flex-shrink-0" fill="none">
      <path d="M12.6667 4.66667V2.66667C12.6667 2.48986 12.5964 2.32029 12.4714 2.19526C12.3464 2.07024 12.1768 2 12 2H3.33333C2.97971 2 2.64057 2.14048 2.39052 2.39052C2.14048 2.64057 2 2.97971 2 3.33333C2 3.68696 2.14048 4.02609 2.39052 4.27614C2.64057 4.52619 2.97971 4.66667 3.33333 4.66667H13.3333C13.5101 4.66667 13.6797 4.7369 13.8047 4.86193C13.9298 4.98695 14 5.15652 14 5.33333V8M14 8H12C11.6464 8 11.3072 8.14048 11.0572 8.39052C10.8071 8.64057 10.6667 8.97971 10.6667 9.33333C10.6667 9.68696 10.8071 10.0261 11.0572 10.2761C11.3072 10.5262 11.6464 10.6667 12 10.6667H14C14.1768 10.6667 14.3464 10.5964 14.4714 10.4714C14.5964 10.3464 14.6667 10.1768 14.6667 10V8.66667C14.6667 8.48986 14.5964 8.32029 14.4714 8.19526C14.3464 8.07024 14.1768 8 14 8Z" stroke="#0B3857" strokeWidth="1.16667" strokeLinecap="round" strokeLinejoin="round"/>
      <path d="M2 3.3335V12.6668C2 13.0205 2.14048 13.3596 2.39052 13.6096C2.64057 13.8597 2.97971 14.0002 3.33333 14.0002H13.3333C13.5101 14.0002 13.6797 13.9299 13.8047 13.8049C13.9298 13.6799 14 13.5103 14 13.3335V10.6668" stroke="#0B3857" strokeWidth="1.16667" strokeLinecap="round" strokeLinejoin="round"/>
    </svg>
  );
}

function formatDate(date) {
  if (!date) return '';
  return `${date.toLocaleString('en', { month: 'short' })} ${date.getDate()}`;
}

export default function TourCard({ tour, startDate, onBook }) {
  const navigate = useNavigate();
  const displayDate = startDate ? formatDate(startDate) : tour.availableDates;

  return (
    <div className="bg-white rounded-xl shadow-sm p-2">
      <div className="flex h-full gap-3">
        <div className="w-48 flex-shrink-0 self-stretch">
          <img
            src={tour.image}
            alt={tour.name}
            className="w-full h-full object-cover rounded-lg"
          />
        </div>

        <div className="flex-1 py-2 pr-3 flex flex-col min-w-0">
          <div className="flex justify-between items-start gap-2 mb-0.5">
            <h3 className="font-bold text-[#0B3857] text-sm leading-tight">{tour.name}</h3>
            <div className="flex items-center gap-0.5 flex-shrink-0">
              <StarIcon />
              <span className="text-xs font-semibold text-[#0B3857]">{tour.rating.toFixed(1)}</span>
            </div>
          </div>

          <div className="flex justify-between items-center mb-2">
            <div className="flex items-center gap-1 text-gray-500 text-xs">
              <LocationIcon />
              <span className="truncate">{tour.location}</span>
            </div>
            <span className="text-xs text-[#0B3857] flex-shrink-0 ml-1">{tour.reviews} reviews</span>
          </div>

          <div className="space-y-2 flex-1">
            <div className="flex items-start gap-1.5 text-[#0B3857] text-xs">
              <CalendarSmIcon />
              <span>{displayDate} ({tour.durations.join(', ')})</span>
            </div>

            <div className="flex items-start gap-1.5 text-[#0B3857] text-xs">
              <UtensilsSmIcon />
              <span className="leading-tight">{tour.mealOptions.join(', ')}</span>
            </div>

            <div className="flex items-center gap-1.5 text-[#0B3857] text-xs">
              <WalletIcon />
              <span>
                From{' '}
                <span className="font-bold">${tour.priceFrom.toLocaleString()}</span>{' '}
                for 1 person
              </span>
            </div>

            {tour.hasCancellation ? (
              <div className="flex items-center gap-1 text-green-600 text-xs">
                <svg viewBox="0 0 24 24" className="w-3.5 h-3.5 flex-shrink-0" fill="none" stroke="currentColor" strokeWidth="2.5">
                  <polyline points="20 6 9 17 4 12" />
                </svg>
                <span>{tour.freeCancellationText}</span>
              </div>
            ) : (
              <div className="flex items-center gap-1 text-red-500 text-xs">
                <svg viewBox="0 0 24 24" className="w-3.5 h-3.5 flex-shrink-0" fill="none" stroke="currentColor" strokeWidth="2">
                  <circle cx="12" cy="12" r="10" />
                  <line x1="12" y1="8" x2="12" y2="12" />
                  <circle cx="12" cy="16" r="0.5" fill="currentColor" strokeWidth="1" />
                </svg>
                <span>Free cancellation is no longer available</span>
              </div>
            )}
          </div>

          <div className="flex gap-2 mt-3 justify-end">
            <button
              onClick={() => navigate(`/tours/${tour.id}`)}
              className="border-2 border-[#027EAC] text-[#027EAC] rounded-full px-4 py-1.5 text-xs font-bold hover:bg-[#027EAC] hover:text-white transition-colors whitespace-nowrap"
            >
              See details
            </button>
            <button
              onClick={onBook}
              className="bg-[#027EAC] text-white rounded-full px-4 py-1.5 text-xs font-bold hover:bg-[#025e82] transition-colors whitespace-nowrap"
            >
              Book the tour
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
