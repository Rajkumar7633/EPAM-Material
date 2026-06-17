import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import TourCard from '../components/tours/TourCard';
import SignInModal from '../components/tours/SignInModal';
import BookingFormModal from '../components/bookings/BookingFormModal';
import BookingSuccessModal from '../components/bookings/BookingSuccessModal';
import { fetchTours } from '../api/tours';
import Navbar from '../components/Navbar';
import {
  ALL_DESTINATIONS,
  MEAL_OPTIONS,
  TOUR_TYPES,
  SORT_OPTIONS,
  DURATION_OPTIONS,
  DURATION_DAYS_MAP,
  daySpanInclusive,
  inferDurationOptionFromInclusiveDays,
  endDateFromStartAndOffsetDays,
} from '../constants/filters';

// ─── Icons ───────────────────────────────────────────────────────────────────

function ChevronDown() {
  return (
    <svg viewBox="0 0 24 24" className="w-4 h-4 flex-shrink-0" fill="none" stroke="currentColor" strokeWidth="2">
      <polyline points="6 9 12 15 18 9" />
    </svg>
  );
}

function ChevronUp() {
  return (
    <svg viewBox="0 0 24 24" className="w-4 h-4 flex-shrink-0" fill="none" stroke="currentColor" strokeWidth="2">
      <polyline points="18 15 12 9 6 15" />
    </svg>
  );
}

function MapPinIcon() {
  return (
    <svg viewBox="0 0 24 24" className="w-4 h-4 flex-shrink-0 text-[#0B3857]" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z" />
      <circle cx="12" cy="10" r="3" />
    </svg>
  );
}

function CalendarIcon() {
  return (
    <svg viewBox="0 0 24 24" className="w-4 h-4 flex-shrink-0 text-[#0B3857]" fill="none" stroke="currentColor" strokeWidth="2">
      <rect x="3" y="4" width="18" height="18" rx="2" ry="2" />
      <line x1="16" y1="2" x2="16" y2="6" />
      <line x1="8" y1="2" x2="8" y2="6" />
      <line x1="3" y1="10" x2="21" y2="10" />
    </svg>
  );
}

function UserIcon() {
  return (
    <svg viewBox="0 0 24 24" className="w-4 h-4 flex-shrink-0 text-[#0B3857]" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" />
      <circle cx="9" cy="7" r="4" />
      <path d="M23 21v-2a4 4 0 0 0-3-3.87" />
      <path d="M16 3.13a4 4 0 0 1 0 7.75" />
    </svg>
  );
}

function UtensilsIcon() {
  return (
    <svg viewBox="0 0 24 24" className="w-4 h-4 flex-shrink-0 text-[#0B3857]" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M3 2v7c0 1.1.9 2 2 2h4a2 2 0 0 0 2-2V2" />
      <path d="M7 2v20" />
      <path d="M21 15V2a5 5 0 0 0-5 5v6c0 1.1.9 2 2 2h3zm0 0v7" />
    </svg>
  );
}

function CompassIcon() {
  return (
    <svg viewBox="0 0 24 24" className="w-4 h-4 flex-shrink-0" fill="none">
      <path d="M13 8C13 5.24 10.54 3 7.5 3C4.46 3 2 5.24 2 8H4L5 7L6 8H10" stroke="#0B3857" strokeWidth="1.75" strokeLinecap="round" strokeLinejoin="round"/>
      <path d="M13 7.13999C14.0126 6.39134 15.2407 5.99132 16.5 5.99999C19.54 5.99999 22 8.23999 22 11H19L18 9.99999L17 11H14" stroke="#0B3857" strokeWidth="1.75" strokeLinecap="round" strokeLinejoin="round"/>
      <path d="M5.89009 9.71C3.74009 11.86 3.59009 15.18 5.54009 17.14L9.78009 12.89L10.4801 12.19L11.1901 11.48L13.3101 9.36C11.3601 7.4 8.04009 7.56 5.89009 9.71Z" stroke="#0B3857" strokeWidth="1.75" strokeLinecap="round" strokeLinejoin="round"/>
      <path d="M11 15.5C11.5 18 10.83 20 10 22H14C16 16.5 13.5 10 13 8" stroke="#0B3857" strokeWidth="1.75" strokeLinecap="round" strokeLinejoin="round"/>
    </svg>
  );
}

// ─── Constants ───────────────────────────────────────────────────────────────

const PAGE_SIZE = 6;

const SORT_MAP = {
  'Top rated first': 'RATING_DESC',
  'Price: low to high': 'PRICE_ASC',
  'Price: high to low': 'PRICE_DESC',
};

const TYPE_MAP = {
  Resorts: 'RESORT',
  Cruises: 'CRUISE',
  Hikes: 'HIKE',
};

function extractMealCode(mealLabel) {
  const m = (mealLabel || '').match(/\(([^)]+)\)/);
  return m ? m[1] : '';
}

function toISODate(date) {
  if (!date) return '';
  const y = date.getFullYear();
  const mo = String(date.getMonth() + 1).padStart(2, '0');
  const d = String(date.getDate()).padStart(2, '0');
  return `${y}-${mo}-${d}`;
}

// ─── Pagination ───────────────────────────────────────────────────────────────

function Pagination({ page, totalPages, onPageChange }) {
  if (totalPages <= 1) return null;

  const pages = [];
  if (totalPages <= 7) {
    for (let i = 1; i <= totalPages; i++) pages.push(i);
  } else if (page <= 4) {
    pages.push(1, 2, 3, 4, 5, '...', totalPages);
  } else if (page >= totalPages - 3) {
    pages.push(1, '...', totalPages - 4, totalPages - 3, totalPages - 2, totalPages - 1, totalPages);
  } else {
    pages.push(1, '...', page - 1, page, page + 1, '...', totalPages);
  }

  const btnBase = 'min-w-[36px] h-9 px-2 rounded-lg text-sm transition-colors';
  return (
    <div className="flex justify-center items-center gap-1 mt-8 mb-4">
      <button
        onClick={() => onPageChange(page - 1)}
        disabled={page === 1}
        className={`${btnBase} border border-gray-200 hover:bg-gray-50 disabled:opacity-30 disabled:cursor-not-allowed`}
      >
        ←
      </button>
      {pages.map((p, i) =>
        p === '...' ? (
          <span key={`ellipsis-${i}`} className="px-1 text-gray-400 text-sm">…</span>
        ) : (
          <button
            key={p}
            onClick={() => onPageChange(p)}
            className={`${btnBase} ${
              p === page
                ? 'bg-[#027EAC] text-white font-medium'
                : 'border border-gray-200 hover:bg-gray-50 text-gray-700'
            }`}
          >
            {p}
          </button>
        )
      )}
      <button
        onClick={() => onPageChange(page + 1)}
        disabled={page === totalPages}
        className={`${btnBase} border border-gray-200 hover:bg-gray-50 disabled:opacity-30 disabled:cursor-not-allowed`}
      >
        →
      </button>
    </div>
  );
}

// ─── Helpers ─────────────────────────────────────────────────────────────────

function formatDate(date) {
  if (!date) return '';
  return `${date.toLocaleString('en', { month: 'short' })} ${date.getDate()}`;
}

function isSameDay(a, b) {
  if (!a || !b) return false;
  return (
    a.getFullYear() === b.getFullYear() &&
    a.getMonth() === b.getMonth() &&
    a.getDate() === b.getDate()
  );
}

function getCalendarDays(year, month) {
  const firstDay = new Date(year, month, 1);
  const lastDay = new Date(year, month + 1, 0);
  let startDow = firstDay.getDay();
  if (startDow === 0) startDow = 7;
  startDow -= 1; // Monday = 0

  const days = [];
  for (let i = 0; i < startDow; i++) days.push(null);
  for (let d = 1; d <= lastDay.getDate(); d++) {
    days.push(new Date(year, month, d));
  }
  return days;
}

// ─── Main Page ────────────────────────────────────────────────────────────────

export default function AllToursPage() {
  // Auth state
  const [isLoggedIn, setIsLoggedIn] = useState(() => !!localStorage.getItem('idToken'));

  // Destination
  const [destinationInput, setDestinationInput] = useState('');
  const [selectedDestination, setSelectedDestination] = useState('');
  const [showDestDrop, setShowDestDrop] = useState(false);

  // Date / Duration
  const [showDateDrop, setShowDateDrop] = useState(false);
  const [calendarDate, setCalendarDate] = useState(() => {
    const now = new Date();
    return new Date(now.getFullYear(), now.getMonth(), 1);
  });
  const [startDate, setStartDate] = useState(null);
  /** End date from calendar (2nd click) or from duration offset — drives range highlight + label. */
  const [rangeEndDate, setRangeEndDate] = useState(null);
  const [selectedDuration, setSelectedDuration] = useState('');

  // Guests
  const [showGuestsDrop, setShowGuestsDrop] = useState(false);
  const [adults, setAdults] = useState(1);
  const [children, setChildren] = useState(0);

  // Meal
  const [showMealDrop, setShowMealDrop] = useState(false);
  const [selectedMeals, setSelectedMeals] = useState([]);

  // Tour type
  const [showTypeDrop, setShowTypeDrop] = useState(false);
  const [selectedTypes, setSelectedTypes] = useState([]);

  // Sort
  const [showSortDrop, setShowSortDrop] = useState(false);
  const [sortBy, setSortBy] = useState('Top rated first');

  // Results + pagination
  const [tours, setTours] = useState([]);
  const [currentPage, setCurrentPage] = useState(1);
  const [totalPages, setTotalPages] = useState(1);
  const [totalItems, setTotalItems] = useState(0);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState(null);

  // Applied (committed) filter params that drive the fetch
  const [appliedFilters, setAppliedFilters] = useState({
    destination: 'Any destination',
    startDate: '',
    adults: 1,
    children: 0,
    mealPlan: '',
    tourType: '',
    sortBy: 'RATING_DESC',
  });

  // Modal
  const [showSignInModal, setShowSignInModal] = useState(false);
  const [bookingTourId, setBookingTourId] = useState(null);
  const [bookingResult, setBookingResult] = useState(null);

  const navigate = useNavigate();

  // Close filter/sort dropdowns when the click is outside any filter trigger/panel (marked with data-dropdown-root).
  useEffect(() => {
    function handleOutside(e) {
      if (e.target.closest('[data-dropdown-root]')) return;
      setShowDestDrop(false);
      setShowDateDrop(false);
      setShowGuestsDrop(false);
      setShowMealDrop(false);
      setShowTypeDrop(false);
      setShowSortDrop(false);
    }
    document.addEventListener('mousedown', handleOutside);
    return () => document.removeEventListener('mousedown', handleOutside);
  }, []);

  // Fetch tours whenever applied filters or page changes.
  useEffect(() => {
    let cancelled = false;
    setLoading(true);
    setLoadError(null);
    fetchTours({
      page: currentPage,
      pageSize: PAGE_SIZE,
      destination: appliedFilters.destination || 'Any destination',
      startDate: appliedFilters.startDate,
      adults: appliedFilters.adults,
      children: appliedFilters.children,
      mealPlan: appliedFilters.mealPlan,
      tourType: appliedFilters.tourType,
      sortBy: appliedFilters.sortBy,
    })
      .then((result) => {
        if (cancelled) return;
        setTours(result.tours);
        setTotalPages(result.totalPages);
        setTotalItems(result.totalItems);
      })
      .catch((err) => {
        if (cancelled) return;
        setLoadError(err.message || 'Failed to load tours');
      })
      .finally(() => {
        if (!cancelled) setLoading(false);
      });
    return () => { cancelled = true; };
  }, [appliedFilters, currentPage]);

  function closeOthers(keep) {
    if (keep !== 'dest') setShowDestDrop(false);
    if (keep !== 'date') setShowDateDrop(false);
    if (keep !== 'guests') setShowGuestsDrop(false);
    if (keep !== 'meal') setShowMealDrop(false);
    if (keep !== 'type') setShowTypeDrop(false);
    if (keep !== 'sort') setShowSortDrop(false);
  }

  function closeAllFilterDropdowns() {
    setShowDestDrop(false);
    setShowDateDrop(false);
    setShowGuestsDrop(false);
    setShowMealDrop(false);
    setShowTypeDrop(false);
    setShowSortDrop(false);
  }

  // Derived values — end shown in calendar & filter chip
  const effectiveEndDate =
    rangeEndDate ??
    (startDate && selectedDuration
      ? endDateFromStartAndOffsetDays(startDate, DURATION_DAYS_MAP[selectedDuration])
      : null);

  function compareCalendarDay(a, b) {
    const da = new Date(a.getFullYear(), a.getMonth(), a.getDate()).getTime();
    const db = new Date(b.getFullYear(), b.getMonth(), b.getDate()).getTime();
    return da - db;
  }

  /** First click = start; second click = end + auto duration; third click = new start. Duration checkbox sets end from start. */
  function handleCalendarDayClick(day) {
    if (!startDate || rangeEndDate) {
      setStartDate(day);
      setRangeEndDate(null);
      setSelectedDuration('');
      return;
    }
    if (compareCalendarDay(day, startDate) < 0) {
      setStartDate(day);
      setRangeEndDate(null);
      setSelectedDuration('');
      return;
    }
    setRangeEndDate(day);
    const span = daySpanInclusive(startDate, day);
    setSelectedDuration(inferDurationOptionFromInclusiveDays(span));
  }

  function handleDurationOptionChange(dur) {
    setSelectedDuration((prev) => {
      const next = prev === dur ? '' : dur;
      if (startDate && next) {
        setRangeEndDate(endDateFromStartAndOffsetDays(startDate, DURATION_DAYS_MAP[next]));
      }
      return next;
    });
  }

  const calendarDays = getCalendarDays(calendarDate.getFullYear(), calendarDate.getMonth());

  const monthLabel = calendarDate.toLocaleString('en', { month: 'long', year: 'numeric' });

  const destinationSuggestions = destinationInput
    ? ALL_DESTINATIONS.filter((d) =>
        d.toLowerCase().includes(destinationInput.toLowerCase())
      )
    : [];

  const dateLabel = (() => {
    if (!startDate && !selectedDuration) return 'Any start date, any durati...';
    const parts = [];
    if (startDate) {
      parts.push(
        effectiveEndDate
          ? `${formatDate(startDate)} - ${formatDate(effectiveEndDate)}`
          : formatDate(startDate)
      );
    }
    if (selectedDuration) parts.push(selectedDuration);
    return parts.join(', ');
  })();

  const guestsLabel = (() => {
    if (children === 0) return adults === 1 ? '1 adult' : `${adults} adults`;
    return `${adults + children} guests`;
  })();

  const mealLabel =
    selectedMeals.length === 0
      ? 'Meal'
      : selectedMeals.length === 1
      ? selectedMeals[0]
      : `${selectedMeals[0].split(' ')[0]} (${selectedMeals[0].match(/\(([^)]+)\)/)?.[1] ?? 'BB'})...`;

  const typeLabel = selectedTypes.length === 0 ? 'Tour type' : selectedTypes[0];

  const hasActiveFilters =
    (appliedFilters.destination && appliedFilters.destination !== 'Any destination') ||
    appliedFilters.startDate ||
    appliedFilters.mealPlan ||
    appliedFilters.tourType;

  // Actions
  function handleSearch() {
    setAppliedFilters({
      destination: selectedDestination || 'Any destination',
      startDate: toISODate(startDate),
      adults,
      children,
      mealPlan: selectedMeals.length > 0 ? extractMealCode(selectedMeals[0]) : '',
      tourType: selectedTypes.length > 0 ? (TYPE_MAP[selectedTypes[0]] || '') : '',
      sortBy: SORT_MAP[sortBy] || 'RATING_DESC',
    });
    setCurrentPage(1);
    closeOthers(null);
  }

  function clearFilters() {
    setDestinationInput('');
    setSelectedDestination('');
    setStartDate(null);
    setRangeEndDate(null);
    setSelectedDuration('');
    setAdults(1);
    setChildren(0);
    setSelectedMeals([]);
    setSelectedTypes([]);
    setSortBy('Top rated first');
    setAppliedFilters({
      destination: 'Any destination',
      startDate: '',
      adults: 1,
      children: 0,
      mealPlan: '',
      tourType: '',
      sortBy: 'RATING_DESC',
    });
    setCurrentPage(1);
  }

  function toggleMeal(meal) {
    setSelectedMeals((prev) =>
      prev.includes(meal) ? prev.filter((m) => m !== meal) : [...prev, meal]
    );
  }

  function toggleType(type) {
    setSelectedTypes((prev) =>
      prev.includes(type) ? prev.filter((t) => t !== type) : [...prev, type]
    );
  }

  const filterBtn = (open) =>
    `w-full min-w-0 flex items-center gap-2 px-3 py-2 bg-white border rounded-lg text-sm cursor-pointer hover:bg-gray-50 transition-colors select-none ${
      open ? 'border-[#027EAC]' : 'border-gray-200'
    }`;

  return (
    <div className="min-h-screen" style={{ backgroundColor: '#e8f4f8' }}>
      <Navbar activePage="all-tours" />

      {/* ── Search Section ── */}
      <div className="pt-10 pb-8">
        <h2 className="text-2xl font-semibold text-center text-gray-800 mb-7">
          Search for your next tour
        </h2>

        <div className="max-w-6xl mx-auto px-4">
          {/* Grid instead of flex-1 + wrap — avoids uneven gaps when meal/adult labels change length */}
          <div
            className="bg-white rounded-2xl shadow-md px-5 py-4 grid w-full gap-2 items-stretch [grid-template-columns:repeat(auto-fit,minmax(140px,1fr))]"
          >

            {/* Destination */}
            <div className="relative min-w-0" data-dropdown-root>
              <button
                className={filterBtn(showDestDrop)}
                onClick={() => { closeOthers('dest'); setShowDestDrop((v) => !v); }}
              >
                <MapPinIcon />
                <span className="flex-1 text-left text-gray-600 truncate">
                  {selectedDestination || 'Any destination'}
                </span>
                {showDestDrop ? <ChevronUp /> : <ChevronDown />}
              </button>

              {showDestDrop && (
                <div className="absolute top-full left-0 right-0 mt-1 bg-white border border-gray-200 rounded-lg shadow-lg z-30">
                  <input
                    autoFocus
                    value={destinationInput}
                    onChange={(e) => {
                      setDestinationInput(e.target.value);
                      setSelectedDestination('');
                    }}
                    placeholder="Search destination..."
                    className="w-full px-3 py-2.5 text-sm outline-none border-b border-gray-100"
                  />
                  {destinationSuggestions.length > 0
                    ? destinationSuggestions.map((d) => (
                        <button
                          key={d}
                          className="w-full text-left px-3 py-2.5 text-sm hover:bg-gray-50 text-gray-700"
                          onClick={() => {
                            setDestinationInput(d);
                            setSelectedDestination(d);
                            setShowDestDrop(false);
                          }}
                        >
                          {d}
                        </button>
                      ))
                    : destinationInput && (
                        <p className="px-3 py-2.5 text-sm text-gray-400">No destinations found</p>
                      )}
                </div>
              )}
            </div>

            {/* Date / Duration */}
            <div className="relative min-w-0" data-dropdown-root>
              <button
                className={filterBtn(showDateDrop)}
                onClick={() => { closeOthers('date'); setShowDateDrop((v) => !v); }}
              >
                <CalendarIcon />
                <span className="flex-1 text-left text-gray-600 truncate text-sm">{dateLabel}</span>
                {showDateDrop ? <ChevronUp /> : <ChevronDown />}
              </button>

              {showDateDrop && (
                <div className="absolute top-full left-0 mt-1 bg-white border border-gray-200 rounded-xl shadow-xl z-30 flex">
                  {/* Calendar */}
                  <div className="p-4 min-w-[260px]">
                    <p className="text-sm font-semibold text-gray-700 mb-3">Start date</p>
                    <div className="flex items-center justify-between mb-2">
                      <button
                        onClick={() =>
                          setCalendarDate((d) => new Date(d.getFullYear(), d.getMonth() - 1, 1))
                        }
                        className="p-1.5 hover:bg-gray-100 rounded-md"
                      >
                        <svg viewBox="0 0 24 24" className="w-4 h-4" fill="none" stroke="currentColor" strokeWidth="2">
                          <polyline points="15 18 9 12 15 6" />
                        </svg>
                      </button>
                      <span className="text-sm font-medium">{monthLabel}</span>
                      <button
                        onClick={() =>
                          setCalendarDate((d) => new Date(d.getFullYear(), d.getMonth() + 1, 1))
                        }
                        className="p-1.5 hover:bg-gray-100 rounded-md"
                      >
                        <svg viewBox="0 0 24 24" className="w-4 h-4" fill="none" stroke="currentColor" strokeWidth="2">
                          <polyline points="9 18 15 12 9 6" />
                        </svg>
                      </button>
                    </div>

                    <div className="grid grid-cols-7 mb-1">
                      {['M', 'T', 'W', 'T', 'F', 'S', 'S'].map((d, i) => (
                        <div key={i} className="text-center text-xs text-gray-400 py-1">
                          {d}
                        </div>
                      ))}
                    </div>

                    <div className="grid grid-cols-7 gap-y-1">
                      {calendarDays.map((day, i) => {
                        if (!day) return <div key={i} />;
                        const isStart = isSameDay(day, startDate);
                        const isEnd = effectiveEndDate && isSameDay(day, effectiveEndDate);
                        const isSingleDay = isStart && isEnd;
                        const hasRange = !!(startDate && effectiveEndDate && !isSingleDay);
                        const inRange =
                          hasRange &&
                          compareCalendarDay(day, startDate) > 0 &&
                          compareCalendarDay(day, effectiveEndDate) < 0;

                        // Disable past dates
                        const today = new Date();
                        today.setHours(0, 0, 0, 0);
                        const isPast = compareCalendarDay(day, today) < 0;

                        // Wrapper background: rectangular strip with half-gradients on start/end
                        const col = i % 7; // 0=Mon … 6=Sun
                        let wrapperStyle = {};
                        if (!isSingleDay && !isPast) {
                          if (isStart && hasRange) {
                            if (col !== 6) {
                              wrapperStyle.background = 'linear-gradient(to right, transparent 50%, #EDF4FA 50%)';
                            }
                          } else if (isEnd && hasRange) {
                            if (col !== 0) {
                              wrapperStyle.background = 'linear-gradient(to left, transparent 50%, #EDF4FA 50%)';
                            }
                          } else if (inRange) {
                            wrapperStyle.backgroundColor = '#EDF4FA';
                          }
                        }

                        return (
                          <div key={i} className="flex items-center justify-center h-7" style={wrapperStyle}>
                            <button
                              type="button"
                              onClick={() => !isPast && handleCalendarDayClick(day)}
                              disabled={isPast}
                              className={[
                                'text-center text-xs w-7 h-7 flex items-center justify-center flex-shrink-0 transition-colors rounded-full',
                                isPast
                                  ? 'text-gray-300 cursor-not-allowed'
                                  : isStart || isEnd
                                  ? 'bg-[#027EAC] text-white font-semibold'
                                  : inRange
                                  ? 'text-[#027EAC]'
                                  : 'hover:bg-gray-100 text-gray-700',
                              ].join(' ')}
                            >
                              {day.getDate()}
                            </button>
                          </div>
                        );
                      })}
                    </div>
                  </div>

                  {/* Duration */}
                  <div className="p-4 border-l border-gray-100 min-w-[150px]">
                    <p className="text-sm font-semibold text-gray-700 mb-3">Duration</p>
                    <div className="space-y-2.5">
                      {DURATION_OPTIONS.map((dur) => (
                        <label key={dur} className="flex items-center gap-2 cursor-pointer">
                          <input
                            type="checkbox"
                            checked={selectedDuration === dur}
                            onChange={() => handleDurationOptionChange(dur)}
                            className="accent-[#027EAC] w-4 h-4"
                          />
                          <span className="text-sm text-gray-700">{dur}</span>
                        </label>
                      ))}
                    </div>
                  </div>
                </div>
              )}
            </div>

            {/* Guests */}
            <div className="relative min-w-0" data-dropdown-root>
              <button
                className={filterBtn(showGuestsDrop)}
                onClick={() => { closeOthers('guests'); setShowGuestsDrop((v) => !v); }}
              >
                <UserIcon />
                <span className="flex-1 text-left text-gray-600 truncate">{guestsLabel}</span>
                {showGuestsDrop ? <ChevronUp /> : <ChevronDown />}
              </button>

              {showGuestsDrop && (
                <div className="absolute top-full left-0 mt-1 bg-white border border-gray-200 rounded-xl shadow-xl z-30 p-4 min-w-[220px]">
                  {[
                    { label: 'Adults', value: adults, set: setAdults, min: 1 },
                    { label: 'Children', value: children, set: setChildren, min: 0 },
                  ].map(({ label, value, set, min }) => (
                    <div key={label} className="flex items-center justify-between py-2">
                      <span className="text-sm text-gray-700">{label}</span>
                      <div className="flex items-center gap-3">
                        <button
                          onClick={() => set((v) => Math.max(min, v - 1))}
                          className="w-7 h-7 rounded-full border border-gray-300 flex items-center justify-center text-gray-500 hover:border-[#027EAC] hover:text-[#027EAC] transition-colors"
                        >
                          −
                        </button>
                        <span className="text-sm font-medium w-5 text-center">{value}</span>
                        <button
                          onClick={() => set((v) => v + 1)}
                          className="w-7 h-7 rounded-full border border-[#027EAC] text-[#027EAC] flex items-center justify-center hover:bg-[#027EAC] hover:text-white transition-colors"
                        >
                          +
                        </button>
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>

            {/* Meal */}
            <div className="relative min-w-0" data-dropdown-root>
              <button
                className={filterBtn(showMealDrop)}
                onClick={() => { closeOthers('meal'); setShowMealDrop((v) => !v); }}
              >
                <UtensilsIcon />
                <span className="flex-1 text-left text-gray-600 truncate">
                  {mealLabel}
                </span>
                {showMealDrop ? <ChevronUp /> : <ChevronDown />}
              </button>

              {showMealDrop && (
                <div className="absolute top-full left-0 mt-1 bg-white border border-gray-200 rounded-xl shadow-xl z-30 p-3 min-w-[190px]">
                  {MEAL_OPTIONS.map((meal) => (
                    <label key={meal} className="flex items-center gap-2 py-1.5 cursor-pointer">
                      <input
                        type="checkbox"
                        checked={selectedMeals.includes(meal)}
                        onChange={() => toggleMeal(meal)}
                        className="accent-[#027EAC] w-4 h-4"
                      />
                      <span className="text-sm text-gray-700">{meal}</span>
                    </label>
                  ))}
                </div>
              )}
            </div>

            {/* Tour type */}
            <div className="relative min-w-0" data-dropdown-root>
              <button
                className={filterBtn(showTypeDrop)}
                onClick={() => { closeOthers('type'); setShowTypeDrop((v) => !v); }}
              >
                <CompassIcon />
                <span className="flex-1 text-left text-gray-600 truncate">{typeLabel}</span>
                {showTypeDrop ? <ChevronUp /> : <ChevronDown />}
              </button>

              {showTypeDrop && (
                <div className="absolute top-full left-0 mt-1 bg-white border border-gray-200 rounded-xl shadow-xl z-30 p-3 min-w-[160px]">
                  {TOUR_TYPES.map((type) => (
                    <label key={type} className="flex items-center gap-2 py-1.5 cursor-pointer">
                      <input
                        type="checkbox"
                        checked={selectedTypes.includes(type)}
                        onChange={() => toggleType(type)}
                        className="accent-[#027EAC] w-4 h-4"
                      />
                      <span className="text-sm text-gray-700">{type}</span>
                    </label>
                  ))}
                </div>
              )}
            </div>

            {/* Search — same grid row/cell rules as filters */}
            <button
              type="button"
              onClick={handleSearch}
              className="w-full min-w-0 min-h-[42px] bg-[#027EAC] text-white px-4 py-2 rounded-lg text-sm font-medium hover:bg-[#025e82] transition-colors"
            >
              Search
            </button>
          </div>
        </div>
      </div>

      {/* ── Results Section ── */}
      <div className="max-w-6xl mx-auto px-4 py-6">
        <div className="flex justify-between items-center mb-4">
          <div>
            {!loading && totalItems > 0 && (
              <p className="text-sm text-gray-600">
                Showing{' '}
                <span className="font-medium">
                  {(currentPage - 1) * PAGE_SIZE + 1}–{Math.min(currentPage * PAGE_SIZE, totalItems)}
                </span>{' '}
                of <span className="font-medium">{totalItems}</span> tours
                {hasActiveFilters && (
                  <>{' '}·{' '}
                    <button onClick={clearFilters} className="text-[#027EAC] underline hover:no-underline">
                      Clear filters
                    </button>
                  </>
                )}
              </p>
            )}
          </div>

          {/* Sort */}
          <div className="relative flex items-center gap-2" data-dropdown-root>
            <span className="text-sm font-bold text-gray-700 whitespace-nowrap">Sort by:</span>
            <button
              className="flex items-center gap-2 border-2 border-[#027EAC] text-[#027EAC] bg-white rounded-full px-4 py-1.5 text-sm font-bold hover:bg-[#e8f4f8] transition-colors"
              onClick={() => { closeOthers('sort'); setShowSortDrop((v) => !v); }}
            >
              {sortBy}
              {showSortDrop ? <ChevronUp /> : <ChevronDown />}
            </button>

            {showSortDrop && (
              <div className="absolute top-full right-0 mt-1 bg-white border border-gray-200 rounded-xl shadow-xl z-30 min-w-[200px]">
                {SORT_OPTIONS.map((opt) => (
                  <button
                    key={opt}
                    onClick={() => {
                      setSortBy(opt);
                      setAppliedFilters((prev) => ({ ...prev, sortBy: SORT_MAP[opt] || 'RATING_DESC' }));
                      setCurrentPage(1);
                      setShowSortDrop(false);
                    }}
                    className={`w-full text-left px-4 py-2.5 text-sm hover:bg-gray-50 transition-colors ${
                      sortBy === opt ? 'text-[#027EAC] font-medium' : 'text-gray-700'
                    }`}
                  >
                    {opt}
                  </button>
                ))}
              </div>
            )}
          </div>
        </div>

        {loading ? (
          <div className="text-center py-20 text-gray-500">
            <p className="text-sm">Loading tours…</p>
          </div>
        ) : loadError ? (
          <div className="text-center py-20 text-red-500">
            <p className="text-lg font-medium mb-2">Could not load tours</p>
            <p className="text-sm">{loadError}</p>
          </div>
        ) : tours.length === 0 ? (
          <div className="text-center py-20 text-gray-500">
            <p className="text-lg font-medium mb-2">No tours found</p>
            <p className="text-sm">Try adjusting your filters</p>
            {hasActiveFilters && (
              <button
                onClick={clearFilters}
                className="mt-4 text-[#027EAC] underline text-sm"
              >
                Clear all filters
              </button>
            )}
          </div>
        ) : (
          <>
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              {tours.map((tour) => (
                <TourCard
                  key={tour.id}
                  tour={tour}
                  startDate={startDate}
                  onBook={() => {
                    const token = localStorage.getItem('idToken');
                    if (token) {
                      closeAllFilterDropdowns();
                      setBookingTourId(tour.id);
                    } else {
                      setShowSignInModal(true);
                    }
                  }}
                />
              ))}
            </div>
            <Pagination
              page={currentPage}
              totalPages={totalPages}
              onPageChange={(p) => {
                setCurrentPage(p);
                window.scrollTo({ top: 0, behavior: 'smooth' });
              }}
            />
          </>
        )}
      </div>

      {showSignInModal && (
        <SignInModal
          onClose={() => setShowSignInModal(false)}
          onSignIn={() => navigate('/login')}
          onCreateAccount={() => navigate('/register')}
        />
      )}

      {bookingTourId && !bookingResult && (
        <BookingFormModal
          tourId={bookingTourId}
          onClose={() => setBookingTourId(null)}
          onSuccess={(result) => {
            setBookingResult(result);
          }}
        />
      )}

      {bookingResult && (
        <BookingSuccessModal
          bookingResult={bookingResult}
          onClose={() => {
            setBookingResult(null);
            setBookingTourId(null);
          }}
        />
      )}
    </div>
  );
}
