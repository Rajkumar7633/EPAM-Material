import { useState, useEffect, useRef } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { fetchTourDetails, fetchTourReviews } from '../api/bookings';
import Navbar from '../components/Navbar';
import SignInModal from '../components/tours/SignInModal';
import BookingFormModal from '../components/bookings/BookingFormModal';
import BookingSuccessModal from '../components/bookings/BookingSuccessModal';
import userAvatar from '../assets/user.png';
import davidAvatar from '../assets/david.png';
import annaAvatar from '../assets/anna.png';
import camilaAvatar from '../assets/camila.png';
import giorgiAvatar from '../assets/giorgi.png';
import img1 from '../assets/image1.png';
import img2 from '../assets/image2.png';
import img3 from '../assets/image3.png';
import img4 from '../assets/image4.png';
import img5 from '../assets/image5.png';
import img6 from '../assets/image6.png';
import img7 from '../assets/image7.png';

const GALLERY_IMAGES = [img1, img2, img3, img4, img5, img6, img7];
const AVATARS = [annaAvatar, davidAvatar, giorgiAvatar, camilaAvatar];
function getAvatar(index) { return AVATARS[index % AVATARS.length]; }

// ─── Helpers ──────────────────────────────────────────────────────────────────

function parseDollarAmount(str) {
  if (!str) return 0;
  return parseInt(String(str).replace(/[^0-9]/g, ''), 10) || 0;
}

function extractMealCode(mealPlan) {
  const match = (mealPlan || '').match(/\(([^)]+)\)/);
  return match ? match[1] : mealPlan;
}

function formatISODate(iso) {
  if (!iso) return '';
  const d = new Date(iso);
  if (isNaN(d.getTime())) return iso;
  return `${d.toLocaleString('en', { month: 'short' })} ${d.getDate()}, ${d.getFullYear()}`;
}

function computeCancelDate(startDateISO, daysBefore) {
  if (!startDateISO || !daysBefore) return null;
  const d = new Date(startDateISO);
  d.setDate(d.getDate() - daysBefore);
  return formatISODate(d.toISOString());
}

// ─── Icons ───────────────────────────────────────────────────────────────────

function ChevronDownIcon({ className = 'w-4 h-4' }) {
  return (
    <svg viewBox="0 0 24 24" className={className} fill="none" stroke="currentColor" strokeWidth="2">
      <polyline points="6 9 12 15 18 9" />
    </svg>
  );
}

function ChevronUpIcon({ className = 'w-4 h-4' }) {
  return (
    <svg viewBox="0 0 24 24" className={className} fill="none" stroke="currentColor" strokeWidth="2">
      <polyline points="18 15 12 9 6 15" />
    </svg>
  );
}

function MapPinIcon() {
  return (
    <svg viewBox="0 0 24 24" className="w-4 h-4 flex-shrink-0 text-[#027EAC]" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z" />
      <circle cx="12" cy="10" r="3" />
    </svg>
  );
}

function CalendarIcon() {
  return (
    <svg viewBox="0 0 24 24" className="w-5 h-5 flex-shrink-0 text-[#027EAC]" fill="none" stroke="currentColor" strokeWidth="2">
      <rect x="3" y="4" width="18" height="18" rx="2" ry="2" />
      <line x1="16" y1="2" x2="16" y2="6" />
      <line x1="8" y1="2" x2="8" y2="6" />
      <line x1="3" y1="10" x2="21" y2="10" />
    </svg>
  );
}

function UserIcon() {
  return (
    <svg viewBox="0 0 24 24" className="w-5 h-5 flex-shrink-0 text-[#027EAC]" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" />
      <circle cx="9" cy="7" r="4" />
      <path d="M23 21v-2a4 4 0 0 0-3-3.87" />
      <path d="M16 3.13a4 4 0 0 1 0 7.75" />
    </svg>
  );
}

function UtensilsIcon() {
  return (
    <svg viewBox="0 0 24 24" className="w-5 h-5 flex-shrink-0 text-[#027EAC]" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M3 2v7c0 1.1.9 2 2 2h4a2 2 0 0 0 2-2V2" />
      <path d="M7 2v20" />
      <path d="M21 15V2a5 5 0 0 0-5 5v6c0 1.1.9 2 2 2h3zm0 0v7" />
    </svg>
  );
}

function StarIcon({ filled = true, className = 'w-4 h-4' }) {
  return (
    <svg viewBox="0 0 24 24" className={className} fill={filled ? '#027EAC' : 'none'} stroke={filled ? 'none' : '#027EAC'} strokeWidth="1.5">
      <path d="M12 17.27L18.18 21l-1.64-7.03L22 9.24l-7.19-.61L12 2 9.19 8.63 2 9.24l5.46 4.73L5.82 21z" />
    </svg>
  );
}

function SuitcaseIcon() {
  return (
    <svg viewBox="0 0 48 48" className="w-7 h-7" fill="none" xmlns="http://www.w3.org/2000/svg">
      <path d="M19 36V18H16V36M25.5 36V18H22.5V36M32 36V18H29V36M34.06 12C36.22 12 38 13.76 38 16V38C38 40.26 36.22 42 34.06 42C34.06 43.16 33.12 44 32 44C31 44 30 43.16 30 42H18C18 43.16 17 44 16 44C14.88 44 13.94 43.16 13.94 42C11.78 42 9.99998 40.26 9.99998 38V16C9.99998 13.76 11.78 12 13.94 12H18V6C18 4.84 18.92 4 20 4H28C29.08 4 30 4.84 30 6V12M21 7V12H27V7M34.06 38V16H13.94V38" fill="#027EAC"/>
    </svg>
  );
}

// ─── StarRating ───────────────────────────────────────────────────────────────

function StarRating({ rating, maxStars = 5, size = 'w-4 h-4' }) {
  return (
    <div className="flex gap-0.5">
      {Array.from({ length: maxStars }, (_, i) => (
        <StarIcon key={i} filled={i < Math.round(rating)} className={size} />
      ))}
    </div>
  );
}

// ─── ImageGallery ─────────────────────────────────────────────────────────────

function ImageGallery() {
  const [g1, g2, g3, g4, g5, g6, g7] = GALLERY_IMAGES;
  const imgClass = 'w-full h-full object-cover rounded-xl';
  const cell = { overflow: 'hidden', borderRadius: '12px', minHeight: 0, minWidth: 0 };
  return (
    <div className="bg-white rounded-xl shadow-sm p-4">
      <div
        style={{
          display: 'grid',
          height: '400px',
          gap: '8px',
          gridTemplateColumns: '1fr 1.7fr 1fr 1fr 1.3fr',
          gridTemplateRows: '1fr 1fr',
        }}
      >
        <div style={{ ...cell, gridColumn: 1, gridRow: 1 }}><img src={g1} alt="1" className={imgClass} /></div>
        <div style={{ ...cell, gridColumn: 1, gridRow: 2 }}><img src={g2} alt="2" className={imgClass} /></div>
        <div style={{ ...cell, gridColumn: 2, gridRow: '1 / 3' }}><img src={g3} alt="3" className={imgClass} /></div>
        <div style={{ ...cell, gridColumn: 3, gridRow: 1 }}><img src={g4} alt="4" className={imgClass} /></div>
        <div style={{ ...cell, gridColumn: 4, gridRow: 1 }}><img src={g5} alt="5" className={imgClass} /></div>
        <div style={{ ...cell, gridColumn: '3 / 5', gridRow: 2 }}><img src={g6} alt="6" className={imgClass} /></div>
        <div style={{ ...cell, gridColumn: 5, gridRow: '1 / 3' }}><img src={g7} alt="7" className={imgClass} /></div>
      </div>
    </div>
  );
}

// ─── BookingPanel ─────────────────────────────────────────────────────────────

function BookingPanel({ tour, onBook }) {
  const durations = tour.durations || [];
  const startDates = tour.startDates || [];
  const mealPlans = tour.mealPlans || [];
  const priceMap = tour.price || {};
  const mealSupplMap = tour.mealSupplementsPerDay || {};
  const maxAdults = tour.guestQuantity?.adultsMaxValue || 10;

  const today = new Date();
  const [calYear, setCalYear] = useState(today.getFullYear());
  const [calMonth, setCalMonth] = useState(today.getMonth());
  const [selectedDate, setSelectedDate] = useState('');
  const [selectedDuration, setSelectedDuration] = useState(durations[0] || '');
  const [adults, setAdults] = useState(1);
  const [selectedMeal, setSelectedMeal] = useState(mealPlans[0] || '');
  const [showCal, setShowCal] = useState(false);
  const [showGuestsDrop, setShowGuestsDrop] = useState(false);
  const [showMealDrop, setShowMealDrop] = useState(false);

  const panelRef = useRef(null);

  // Close dropdowns when clicking outside the panel
  useEffect(() => {
    function handleOutside(e) {
      if (panelRef.current && !panelRef.current.contains(e.target)) {
        setShowCal(false);
        setShowGuestsDrop(false);
        setShowMealDrop(false);
      }
    }
    document.addEventListener('mousedown', handleOutside);
    return () => document.removeEventListener('mousedown', handleOutside);
  }, []);

  const basePrice = parseDollarAmount(priceMap[selectedDuration]);
  const durationDays = parseInt(selectedDuration) || 7;
  const mealCode = extractMealCode(selectedMeal);
  const mealSupplement = parseDollarAmount(mealSupplMap[mealCode]);
  const pricePerPerson = basePrice + mealSupplement * durationDays;
  const totalPrice = pricePerPerson * adults;

  const closeAll = () => { setShowCal(false); setShowGuestsDrop(false); setShowMealDrop(false); };

  const daysInMonth = new Date(calYear, calMonth + 1, 0).getDate();
  const firstDayOfWeek = new Date(calYear, calMonth, 1).getDay();
  const monthName = new Date(calYear, calMonth).toLocaleString('en', { month: 'long' });
  const todayISO = `${today.getFullYear()}-${String(today.getMonth()+1).padStart(2,'0')}-${String(today.getDate()).padStart(2,'0')}`;

  // Button label: "Jan 15, 7 days" like the mock
  const dateLabel = (() => {
    if (!selectedDate) return 'Select date & duration';
    const d = new Date(selectedDate);
    const mon = d.toLocaleString('en', { month: 'short' });
    return `${mon} ${d.getDate()}, ${selectedDuration}`;
  })();

  return (
    <div ref={panelRef} className="bg-white rounded-xl shadow-sm p-5 space-y-3">

      {/* Combined Date + Duration picker */}
      <div className="relative">
        <button onClick={() => { closeAll(); setShowCal(!showCal); }} className="w-full flex items-center gap-3 px-4 py-3 border border-gray-200 rounded-lg hover:border-[#027EAC] transition-colors">
          <CalendarIcon />
          <span className="flex-1 text-left text-gray-700 text-sm">{dateLabel}</span>
          {showCal ? <ChevronUpIcon /> : <ChevronDownIcon />}
        </button>
        {showCal && (
          <div className="absolute top-full left-0 right-0 mt-1 bg-white border border-gray-200 rounded-xl shadow-lg z-20 p-3">
            {/* Month nav */}
            <div className="flex items-center justify-between mb-2">
              <button onClick={() => { const d = new Date(calYear, calMonth - 1); setCalYear(d.getFullYear()); setCalMonth(d.getMonth()); }} className="p-1 hover:text-[#027EAC]"><ChevronDownIcon className="w-4 h-4 rotate-90" /></button>
              <span className="text-sm font-semibold text-[#003D5B]">{monthName} {calYear}</span>
              <button onClick={() => { const d = new Date(calYear, calMonth + 1); setCalYear(d.getFullYear()); setCalMonth(d.getMonth()); }} className="p-1 hover:text-[#027EAC]"><ChevronDownIcon className="w-4 h-4 -rotate-90" /></button>
            </div>
            {/* Day headers */}
            <div className="grid grid-cols-7 mb-1">
              {['Su','Mo','Tu','We','Th','Fr','Sa'].map(d => <div key={d} className="text-center text-xs text-gray-400 py-1">{d}</div>)}
            </div>
            {/* Day cells */}
            <div className="grid grid-cols-7 mb-3">
              {Array.from({ length: firstDayOfWeek }).map((_, i) => <div key={`e${i}`} />)}
              {Array.from({ length: daysInMonth }, (_, i) => i + 1).map(day => {
                const iso = `${calYear}-${String(calMonth + 1).padStart(2,'0')}-${String(day).padStart(2,'0')}`;
                const isPast = iso < todayISO;
                const isSelected = selectedDate === iso;
                return (
                  <button key={day} disabled={isPast}
                    onClick={() => setSelectedDate(iso)}
                    className={`w-full aspect-square text-xs rounded-full flex items-center justify-center transition-colors
                      ${isSelected ? 'bg-[#027EAC] text-white font-bold' :
                        isPast ? 'text-gray-300 cursor-default' :
                        'text-gray-700 hover:bg-[#e8f4f8] hover:text-[#027EAC]'}`}>
                    {day}
                  </button>
                );
              })}
            </div>
            {/* Duration pills — from backend */}
            <div className="border-t border-gray-100 pt-3">
              <p className="text-xs text-gray-500 mb-2">Select duration</p>
              <div className="flex flex-wrap gap-2">
                {durations.map((d) => (
                  <button key={d}
                    onClick={() => { setSelectedDuration(d); if (selectedDate) setShowCal(false); }}
                    className={`px-3 py-1.5 rounded-full text-xs font-medium border transition-colors
                      ${selectedDuration === d ? 'bg-[#027EAC] text-white border-[#027EAC]' : 'border-gray-300 text-gray-600 hover:border-[#027EAC] hover:text-[#027EAC]'}`}>
                    {d}
                  </button>
                ))}
              </div>
            </div>
          </div>
        )}
      </div>

      {/* Guests */}
      <div className="relative">
        <button onClick={() => { closeAll(); setShowGuestsDrop(!showGuestsDrop); }} className="w-full flex items-center gap-3 px-4 py-3 border border-gray-200 rounded-lg hover:border-[#027EAC] transition-colors">
          <UserIcon />
          <span className="flex-1 text-left text-gray-700 text-sm">{adults} adult{adults > 1 ? 's' : ''}</span>
          {showGuestsDrop ? <ChevronUpIcon /> : <ChevronDownIcon />}
        </button>
        {showGuestsDrop && (
          <div className="absolute top-full left-0 right-0 mt-1 bg-white border border-gray-200 rounded-lg shadow-lg z-20 p-4">
            <div className="flex items-center justify-between">
              <span className="text-sm text-gray-700">Adults</span>
              <div className="flex items-center gap-3">
                <button onClick={() => setAdults(Math.max(1, adults - 1))} className="w-8 h-8 rounded-full border border-gray-300 flex items-center justify-center text-gray-500 hover:border-[#027EAC] hover:text-[#027EAC]">−</button>
                <span className="text-sm font-medium w-5 text-center">{adults}</span>
                <button onClick={() => setAdults(Math.min(maxAdults, adults + 1))} className="w-8 h-8 rounded-full border border-[#027EAC] text-[#027EAC] flex items-center justify-center hover:bg-[#027EAC] hover:text-white">+</button>
              </div>
            </div>
          </div>
        )}
      </div>

      {/* Meal Plan */}
      <div className="relative">
        <button onClick={() => { closeAll(); setShowMealDrop(!showMealDrop); }} className="w-full flex items-center gap-3 px-4 py-3 border border-gray-200 rounded-lg hover:border-[#027EAC] transition-colors">
          <UtensilsIcon />
          <span className="flex-1 text-left text-gray-700 text-sm">{selectedMeal || 'Select meal plan'}</span>
          {showMealDrop ? <ChevronUpIcon /> : <ChevronDownIcon />}
        </button>
        {showMealDrop && (
          <div className="absolute top-full left-0 right-0 mt-1 bg-white border border-gray-200 rounded-lg shadow-lg z-20">
            {mealPlans.map((meal) => (
              <button key={meal} onClick={() => { setSelectedMeal(meal); setShowMealDrop(false); }} className={`w-full text-left px-4 py-2.5 text-sm hover:bg-gray-50 ${selectedMeal === meal ? 'text-[#027EAC] font-medium' : 'text-gray-700'}`}>
                {meal}
              </button>
            ))}
          </div>
        )}
      </div>

      {/* Total Price */}
      <div className="flex justify-end">
        <span className="text-sm text-gray-600">Total price: <span className="font-semibold text-gray-900">${totalPrice.toLocaleString()}</span></span>
      </div>

      {/* Book Button */}
      <button onClick={() => onBook({ date: selectedDate, duration: selectedDuration, guests: adults, meal: selectedMeal })} className="w-full bg-[#027EAC] text-white py-3 rounded-lg font-medium hover:bg-[#025e82] transition-colors">
        Book the tour
      </button>
    </div>
  );
}

// ─── TourDescription ──────────────────────────────────────────────────────────

function TourDescription({ tour }) {
  const accommodation = tour.accommodation || tour.accomodiation;

  return (
    <div className="bg-white rounded-xl shadow-sm p-6">
      <h2 className="text-xl font-semibold text-[#003D5B] mb-4">About the tour</h2>
      <div className="space-y-4 text-sm">
        {tour.freeCancelationDaysBefore > 0 && (
          <div>
            <h3 className="font-semibold text-[#003D5B] mb-1">Free cancellation policy</h3>
            <p className="text-gray-600">Free cancellation up to {tour.freeCancelationDaysBefore} days before your departure date</p>
          </div>
        )}
        {tour.durations?.length > 0 && (
          <div>
            <h3 className="font-semibold text-[#003D5B] mb-1">Duration</h3>
            <p className="text-gray-600">{tour.durations.join(', ')}</p>
          </div>
        )}
        {accommodation && (
          <div>
            <h3 className="font-semibold text-[#003D5B] mb-1">Accommodation</h3>
            <p className="text-gray-600 leading-relaxed">{accommodation}</p>
          </div>
        )}
        {tour.mealPlans?.length > 0 && (
          <div>
            <h3 className="font-semibold text-[#003D5B] mb-1">Meal plans</h3>
            <p className="text-gray-600">{tour.mealPlans.join(', ')}</p>
          </div>
        )}
        {tour.customDetails && Object.entries(tour.customDetails).map(([key, value]) => (
          <div key={key}>
            <h3 className="font-semibold text-[#003D5B] mb-1">{key}</h3>
            <p className="text-gray-600">{value}</p>
          </div>
        ))}
      </div>
    </div>
  );
}

// ─── ReviewCard ───────────────────────────────────────────────────────────────

function ReviewCard({ review, index = 0 }) {
  const avatar = review.authorImageUrl || getAvatar(index);
  return (
    <div className="bg-white rounded-xl shadow-sm p-5">
      <div className="flex items-center gap-3 mb-3">
        <img src={avatar} alt={review.authorName} className="w-12 h-12 rounded-full object-cover flex-shrink-0" />
        <div className="flex-1">
          <h4 className="font-semibold text-gray-900">{review.authorName}</h4>
          <p className="text-xs text-gray-500">{new Date(review.createdAt).toLocaleDateString('en-US', { year: 'numeric', month: 'short', day: 'numeric' })}</p>
        </div>
        <StarRating rating={review.rate} />
      </div>
      <p className="text-sm text-gray-600 leading-relaxed">{review.reviewContent}</p>
    </div>
  );
}

// ─── ReviewsSection ───────────────────────────────────────────────────────────

const SORT_OPTIONS = [
  { label: 'Top rated first', value: 'RATING_DESC' },
  { label: 'Low rated first', value: 'RATING_ASC' },
  { label: 'Newest first',    value: 'NEWEST' },
  { label: 'Oldest first',    value: 'OLDEST' },
];

function ReviewsSection({ tourId }) {
  const [reviews, setReviews] = useState([]);
  const [page, setPage] = useState(1);
  const [totalPages, setTotalPages] = useState(1);
  const [sortBy, setSortBy] = useState('RATING_DESC');
  const [sortLabel, setSortLabel] = useState('Top rated first');
  const [loading, setLoading] = useState(true);
  const [showSortDrop, setShowSortDrop] = useState(false);
  const sortRef = useRef(null);

  // Close sort dropdown when clicking outside
  useEffect(() => {
    function handleOutside(e) {
      if (sortRef.current && !sortRef.current.contains(e.target)) {
        setShowSortDrop(false);
      }
    }
    document.addEventListener('mousedown', handleOutside);
    return () => document.removeEventListener('mousedown', handleOutside);
  }, []);

  useEffect(() => {
    let cancelled = false;
    setLoading(true);
    fetchTourReviews(tourId, page, 4, sortBy)
      .then((data) => {
        if (!cancelled) {
          setReviews(data.reviews || []);
          setTotalPages(data.totalPages || 1);
        }
      })
      .catch(() => {})
      .finally(() => { if (!cancelled) setLoading(false); });
    return () => { cancelled = true; };
  }, [tourId, page, sortBy]);

  return (
    <div className="mt-8">
      <div className="flex items-center justify-between mb-4">
        <h2 className="text-xl font-semibold text-[#003D5B]">Customer Reviews</h2>
        <div ref={sortRef} className="relative flex items-center gap-2">
          <span className="text-sm font-semibold text-gray-700">Sort by:</span>
          <button onClick={() => setShowSortDrop(!showSortDrop)} className="flex items-center gap-1 border border-[#027EAC] text-[#027EAC] rounded-md px-3 py-1.5 text-sm font-medium hover:bg-[#e8f4f8]">
            {sortLabel}
            {showSortDrop ? <ChevronUpIcon className="w-3 h-3" /> : <ChevronDownIcon className="w-3 h-3" />}
          </button>
          {showSortDrop && (
            <div className="absolute top-full right-0 mt-1 bg-white border border-gray-200 rounded-lg shadow-lg z-20 min-w-[150px]">
              {SORT_OPTIONS.map((opt) => (
                <button key={opt.value} onClick={() => { setSortBy(opt.value); setSortLabel(opt.label); setPage(1); setShowSortDrop(false); }} className={`w-full text-left px-4 py-2 text-sm hover:bg-gray-50 ${sortBy === opt.value ? 'text-[#027EAC] font-medium' : 'text-gray-700'}`}>
                  {opt.label}
                </button>
              ))}
            </div>
          )}
        </div>
      </div>

      {loading ? (
        <div className="text-center py-8 text-gray-400 text-sm">Loading reviews...</div>
      ) : reviews.length === 0 ? (
        <div className="text-center py-8 text-gray-400 text-sm">No reviews yet.</div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
          {reviews.map((review, i) => <ReviewCard key={i} review={review} index={(page - 1) * 4 + i} />)}
        </div>
      )}

      {totalPages > 1 && (
        <div className="flex items-center justify-center gap-3 mt-6">
          {page > 1 && (
            <button onClick={() => setPage(page - 1)} className="px-2 py-1 text-xl font-bold text-gray-600 border-b-2 border-transparent hover:text-[#027EAC] transition-colors">
              «
            </button>
          )}
          {Array.from({ length: totalPages }, (_, i) => i + 1).map((p) => (
            <button key={p} onClick={() => setPage(p)} className={`px-1 py-0.5 text-sm font-medium transition-colors border-b-2 ${page === p ? 'text-[#027EAC] border-[#027EAC]' : 'text-gray-600 border-transparent hover:text-[#027EAC]'}`}>
              {p}
            </button>
          ))}
          {page < totalPages && (
            <button onClick={() => setPage(page + 1)} className="px-2 py-1 text-xl font-bold text-gray-600 border-b-2 border-transparent hover:text-[#027EAC] transition-colors">
              »
            </button>
          )}
        </div>
      )}
    </div>
  );
}

// ─── Main Page ────────────────────────────────────────────────────────────────

export default function TourDetailPage() {
  const navigate = useNavigate();
  const { tourId } = useParams();
  const [tour, setTour] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  // Booking flow — same as AllToursPage
  const [showSignInModal, setShowSignInModal] = useState(false);
  const [bookingTourId, setBookingTourId] = useState(null);
  const [bookingResult, setBookingResult] = useState(null);
  const [bookingPrefill, setBookingPrefill] = useState(null);

  useEffect(() => {
    if (!tourId) return;
    let cancelled = false;
    setLoading(true);
    setError(null);
    fetchTourDetails(tourId)
      .then((data) => { if (!cancelled) setTour(data); })
      .catch((err) => { if (!cancelled) setError(err.message || 'Failed to load tour'); })
      .finally(() => { if (!cancelled) setLoading(false); });
    return () => { cancelled = true; };
  }, [tourId]);

  function handleBookClick(selections) {
    const token = localStorage.getItem('idToken');
    if (token) {
      setBookingPrefill(selections || null);
      setBookingTourId(tourId);
    } else {
      setShowSignInModal(true);
    }
  }

  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center" style={{ backgroundColor: '#e8f4f8' }}>
        <p className="text-gray-500 text-sm">Loading tour details...</p>
      </div>
    );
  }

  if (error || !tour) {
    return (
      <div className="min-h-screen flex flex-col items-center justify-center gap-4" style={{ backgroundColor: '#e8f4f8' }}>
        <p className="text-red-500 text-sm">{error || 'Tour not found.'}</p>
        <button onClick={() => navigate('/tours')} className="text-[#027EAC] underline text-sm">Back to tours</button>
      </div>
    );
  }

  return (
    <>
      <style>{`
        @import url('https://fonts.googleapis.com/css2?family=Nunito:ital,wght@0,200..1000;1,200..1000&display=swap');
        .font-nunito { font-family: 'Nunito', sans-serif; }
      `}</style>
      <div className="min-h-screen font-nunito" style={{ backgroundColor: '#e8f4f8', fontFamily: "'Nunito', sans-serif" }}>

        {/* Global Navbar */}
        <Navbar activePage="tours" />

        {/* Breadcrumb */}
        <div className="max-w-6xl mx-auto px-6 py-4">
          <div className="flex items-center gap-2 text-sm text-gray-500">
            <button onClick={() => navigate('/tours')} className="hover:text-[#027EAC]">Main page</button>
            <span>&gt;</span>
            <span className="text-gray-700">{tour.name}</span>
          </div>
        </div>

        {/* Title + Rating */}
        <div className="max-w-6xl mx-auto px-6 pb-4">
          <div className="flex items-center justify-between">
            <div>
              <h1 className="text-2xl font-semibold text-[#003D5B]">{tour.name}</h1>
              <div className="flex items-center gap-1 text-gray-500 text-sm mt-1">
                <MapPinIcon />
                <span>{tour.destination}</span>
              </div>
            </div>
            <div className="flex items-center gap-1">
              <StarIcon className="w-5 h-5" />
              <span className="text-xl font-semibold text-[#003D5B]">{tour.rating?.toFixed(2)}</span>
            </div>
          </div>
        </div>

        {/* Main Content */}
        <div className="max-w-6xl mx-auto px-6 pb-8">
          <ImageGallery />

          <div className="grid grid-cols-1 lg:grid-cols-3 gap-6 mt-6">
            <div className="lg:col-span-2">
              {tour.summary && <p className="text-gray-700 text-sm mb-6 leading-relaxed">{tour.summary}</p>}
              <TourDescription tour={tour} />
            </div>
            <div className="lg:col-span-1">
              <BookingPanel tour={tour} onBook={handleBookClick} />
            </div>
          </div>

          <ReviewsSection tourId={tourId} />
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
            prefill={bookingPrefill}
            onClose={() => { setBookingTourId(null); setBookingPrefill(null); }}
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
    </>
  );
}
