import { useState, useEffect } from 'react';
import { fetchTourDetails } from '../../api/bookings';
import { createBooking } from '../../api/bookings';

function StarIcon() {
  return (
    <svg viewBox="0 0 24 24" className="w-4 h-4 inline" fill="#f59e0b">
      <path d="M12 17.27L18.18 21l-1.64-7.03L22 9.24l-7.19-.61L12 2 9.19 8.63 2 9.24l5.46 4.73L5.82 21z" />
    </svg>
  );
}

function CloseIcon() {
  return (
    <svg viewBox="0 0 24 24" className="w-5 h-5" fill="none" stroke="currentColor" strokeWidth="2">
      <line x1="18" y1="6" x2="6" y2="18" />
      <line x1="6" y1="6" x2="18" y2="18" />
    </svg>
  );
}

function CalendarIcon() {
  return (
    <svg viewBox="0 0 24 24" className="w-4 h-4 text-[#027EAC]" fill="none" stroke="currentColor" strokeWidth="2">
      <rect x="3" y="4" width="18" height="18" rx="2" ry="2" />
      <line x1="16" y1="2" x2="16" y2="6" />
      <line x1="8" y1="2" x2="8" y2="6" />
      <line x1="3" y1="10" x2="21" y2="10" />
    </svg>
  );
}

function UserIcon() {
  return (
    <svg viewBox="0 0 24 24" className="w-4 h-4 text-[#027EAC]" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" />
      <circle cx="9" cy="7" r="4" />
    </svg>
  );
}

function UtensilsIcon() {
  return (
    <svg viewBox="0 0 24 24" className="w-4 h-4 text-[#027EAC]" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M3 2v7c0 1.1.9 2 2 2h4a2 2 0 0 0 2-2V2" />
      <path d="M7 2v20" />
      <path d="M21 15V2a5 5 0 0 0-5 5v6c0 1.1.9 2 2 2h3zm0 0v7" />
    </svg>
  );
}

function ChevronDown() {
  return (
    <svg viewBox="0 0 24 24" className="w-4 h-4" fill="none" stroke="currentColor" strokeWidth="2">
      <polyline points="6 9 12 15 18 9" />
    </svg>
  );
}

function PersonalDetailsSection({ index, totalGuests, firstName, lastName, onFirstNameChange, onLastNameChange }) {
  const label = totalGuests > 1 ? `Personal details (Customer ${index + 1})` : 'Personal details';

  return (
    <div className="mb-4">
      <h3 className="font-bold text-sm text-gray-900 mb-3">{label}</h3>
      <div className="flex gap-4">
        <div className="flex-1">
          <label className="block text-xs font-bold text-gray-700 mb-1">First name</label>
          <input
            type="text"
            value={firstName}
            onChange={(e) => onFirstNameChange(e.target.value)}
            placeholder="e.g. Johnson"
            className="w-full border border-gray-200 rounded-lg px-3 py-2.5 text-sm focus:outline-none focus:border-[#027EAC] focus:ring-1 focus:ring-[#027EAC]"
          />
          <p className="text-[11px] text-gray-400 mt-1">e.g. Johnson</p>
        </div>
        <div className="flex-1">
          <label className="block text-xs font-bold text-gray-700 mb-1">Last name</label>
          <input
            type="text"
            value={lastName}
            onChange={(e) => onLastNameChange(e.target.value)}
            placeholder="e.g. Doe"
            className="w-full border border-gray-200 rounded-lg px-3 py-2.5 text-sm focus:outline-none focus:border-[#027EAC] focus:ring-1 focus:ring-[#027EAC]"
          />
          <p className="text-[11px] text-gray-400 mt-1">e.g. Doe</p>
        </div>
      </div>
    </div>
  );
}

export default function BookingFormModal({ tourId, onClose, onSuccess, prefill }) {
  const [tour, setTour] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [submitting, setSubmitting] = useState(false);

  const [selectedDate, setSelectedDate] = useState('');
  const [selectedDuration, setSelectedDuration] = useState('');
  const [adults, setAdults] = useState(prefill?.guests || 1);
  const [children, setChildren] = useState(0);
  const [selectedMeal, setSelectedMeal] = useState('');

  const getInitialPersonalDetails = () => {
    const userName = localStorage.getItem('userName') || '';
    const parts = userName.trim().split(/\s+/);
    const firstName = parts[0] || '';
    const lastName = parts.slice(1).join(' ') || '';
    return [{ firstName, lastName }];
  };

  const [personalDetails, setPersonalDetails] = useState(getInitialPersonalDetails);

  const [showDateDrop, setShowDateDrop] = useState(false);
  const [showGuestDrop, setShowGuestDrop] = useState(false);
  const [showMealDrop, setShowMealDrop] = useState(false);

  useEffect(() => {
    function closeDropdownsUnlessInside(e) {
      if (e.target.closest('[data-booking-dropdown-root]')) return;
      setShowDateDrop(false);
      setShowGuestDrop(false);
      setShowMealDrop(false);
    }
    document.addEventListener('mousedown', closeDropdownsUnlessInside);
    return () => document.removeEventListener('mousedown', closeDropdownsUnlessInside);
  }, []);

  useEffect(() => {
    let cancelled = false;
    setLoading(true);
    fetchTourDetails(tourId)
      .then((data) => {
        if (cancelled) return;
        setTour(data);
        // Use prefill values if provided, otherwise fall back to first available option
        if (prefill?.date) {
          setSelectedDate(prefill.date);
        } else if (data.startDates?.length > 0) {
          setSelectedDate(data.startDates[0]);
        }
        if (prefill?.duration) {
          setSelectedDuration(prefill.duration);
        } else if (data.durations?.length > 0) {
          setSelectedDuration(data.durations[0]);
        }
        if (prefill?.meal) {
          setSelectedMeal(getMealCode(prefill.meal));
        } else if (data.mealPlans?.length > 0) {
          setSelectedMeal(getMealCode(data.mealPlans[0]));
        }
        if (prefill?.guests) {
          setAdults(prefill.guests);
        }
      })
      .catch((err) => {
        if (!cancelled) setError(err.message);
      })
      .finally(() => {
        if (!cancelled) setLoading(false);
      });
    return () => { cancelled = true; };
  }, [tourId]);

  useEffect(() => {
    const totalGuests = adults + children;
    setPersonalDetails((prev) => {
      if (prev.length === totalGuests) return prev;
      if (prev.length < totalGuests) {
        return [...prev, ...Array.from({ length: totalGuests - prev.length }, () => ({ firstName: '', lastName: '' }))];
      }
      return prev.slice(0, totalGuests);
    });
  }, [adults, children]);

  function getMealCode(mealLabel) {
    if (mealLabel.includes('BB') || mealLabel.toLowerCase().includes('breakfast')) return 'BB';
    if (mealLabel.includes('HB') || mealLabel.toLowerCase().includes('half')) return 'HB';
    if (mealLabel.includes('FB') || mealLabel.toLowerCase().includes('full')) return 'FB';
    if (mealLabel.includes('AI') || mealLabel.toLowerCase().includes('inclusive')) return 'AI';
    return 'BB';
  }

  function getMealLabel(code) {
    const map = { BB: 'Breakfast (BB)', HB: 'Half-board (HB)', FB: 'Full-board (FB)', AI: 'All inclusive (AI)' };
    return map[code] || code;
  }

  function computeTotalPrice() {
    if (!tour || !selectedDuration) return 0;
    const basePrice = tour.price?.[selectedDuration] || '$0';
    const base = Number.parseInt(String(basePrice).replaceAll(/\D/g, ''), 10) || 0;
    const supplementStr = tour.mealSupplementsPerDay?.[selectedMeal] || '$0';
    const supplement = Number.parseInt(String(supplementStr).replaceAll(/\D/g, ''), 10) || 0;
    const days = Number.parseInt(String(selectedDuration).replaceAll(/\D/g, ''), 10) || 0;
    const totalGuests = adults + children;
    return (base + supplement * days) * totalGuests;
  }

  function isFormValid() {
    if (!selectedDate || !selectedDuration || !selectedMeal) return false;
    return personalDetails.every((p) => p.firstName.trim() && p.lastName.trim());
  }

  async function handleSubmit() {
    if (!isFormValid() || submitting) return;
    setSubmitting(true);
    setError(null);

    const userId = localStorage.getItem('userId') || '';

    try {
      const result = await createBooking({
        userId,
        tourId,
        date: selectedDate,
        duration: selectedDuration,
        mealPlan: selectedMeal,
        guests: { adult: adults, children },
        personalDetails: personalDetails.map((p) => ({
          firstName: p.firstName.trim(),
          lastName: p.lastName.trim(),
        })),
      });
      onSuccess(result);
    } catch (err) {
      setError(err.message);
    } finally {
      setSubmitting(false);
    }
  }

  function updatePersonalDetail(index, field, value) {
    setPersonalDetails((prev) =>
      prev.map((p, i) => (i === index ? { ...p, [field]: value } : p))
    );
  }

  const totalPrice = computeTotalPrice();
  const totalGuests = adults + children;
  const maxAdults = tour?.guestQuantity?.adultsMaxValue || 10;
  const maxChildren = tour?.guestQuantity?.childrenMaxValue || 10;
  const totalMax = tour?.guestQuantity?.totalMaxVelue || 20;
  const isFullyBooked = totalGuests > totalMax;

  const dateLabel = selectedDate && selectedDuration
    ? `${new Date(selectedDate).toLocaleString('en', { month: 'short' })} ${new Date(selectedDate).getDate()}, ${selectedDuration}`
    : 'Select date';

  const guestLabel = children > 0
    ? `${adults} adult${adults > 1 ? 's' : ''}, ${children} child${children > 1 ? 'ren' : ''}`
    : `${adults} adult${adults > 1 ? 's' : ''}`;

  return (
    <div
      className="fixed inset-0 flex items-center justify-center z-50"
      style={{ backgroundColor: 'rgba(0,0,0,0.25)', backdropFilter: 'blur(2px)' }}
      onClick={(e) => e.target === e.currentTarget && onClose()}
    >
      <div className="bg-white rounded-2xl shadow-2xl w-full max-w-lg mx-4 max-h-[90vh] overflow-y-auto">
        {loading ? (
          <div className="p-6 animate-pulse">
            {/* Header skeleton */}
            <div className="flex justify-between items-start mb-5">
              <div className="flex-1">
                <div className="h-5 bg-gray-200 rounded w-48 mb-2" />
                <div className="h-3 bg-gray-200 rounded w-32" />
              </div>
              <div className="w-5 h-5 bg-gray-200 rounded" />
            </div>
            {/* Personal details skeleton */}
            <div className="mb-4">
              <div className="h-4 bg-gray-200 rounded w-32 mb-3" />
              <div className="flex gap-4">
                <div className="flex-1 space-y-1">
                  <div className="h-3 bg-gray-200 rounded w-20" />
                  <div className="h-10 bg-gray-200 rounded-lg" />
                </div>
                <div className="flex-1 space-y-1">
                  <div className="h-3 bg-gray-200 rounded w-20" />
                  <div className="h-10 bg-gray-200 rounded-lg" />
                </div>
              </div>
            </div>
            {/* Tour details skeleton */}
            <div className="h-4 bg-gray-200 rounded w-24 mb-3" />
            <div className="h-12 bg-gray-200 rounded-lg mb-3" />
            <div className="h-12 bg-gray-200 rounded-lg mb-3" />
            <div className="h-12 bg-gray-200 rounded-lg mb-4" />
            {/* Price + button skeleton */}
            <div className="flex justify-end mb-4">
              <div className="h-4 bg-gray-200 rounded w-36" />
            </div>
            <div className="h-11 bg-gray-200 rounded-lg" />
          </div>
        ) : error && !tour ? (
          <div className="p-8 text-center text-red-500">{error}</div>
        ) : tour ? (
          <div className="p-6">
            {/* Header */}
            <div className="flex justify-between items-start mb-5">
              <div>
                <div className="flex items-center gap-2">
                  <h2 className="text-lg font-bold text-gray-900">{tour.hotelName || tour.name}</h2>
                  {tour.rating > 0 && (
                    <span className="flex items-center gap-0.5 text-sm">
                      <StarIcon />
                      <span className="font-semibold">{tour.rating.toFixed(1)}</span>
                    </span>
                  )}
                </div>
                <p className="text-xs text-gray-500 mt-0.5">{tour.destination}</p>
              </div>
              <button onClick={onClose} className="text-gray-400 hover:text-gray-600">
                <CloseIcon />
              </button>
            </div>

            {/* Personal Details */}
            {personalDetails.map((person, index) => (
              <PersonalDetailsSection
                key={index}
                index={index}
                totalGuests={totalGuests}
                firstName={person.firstName}
                lastName={person.lastName}
                onFirstNameChange={(val) => updatePersonalDetail(index, 'firstName', val)}
                onLastNameChange={(val) => updatePersonalDetail(index, 'lastName', val)}
              />
            ))}

            {/* Tour Details */}
            <h3 className="font-bold text-sm text-gray-900 mb-3">Tour details</h3>

            {/* Date + Duration */}
            <div className="relative mb-3" data-booking-dropdown-root>
              <button
                onClick={() => { setShowDateDrop(!showDateDrop); setShowGuestDrop(false); setShowMealDrop(false); }}
                className="w-full flex items-center gap-2 px-3 py-3 border border-gray-200 rounded-lg text-sm hover:border-[#027EAC] transition-colors"
              >
                <CalendarIcon />
                <span className="flex-1 text-left text-gray-700">{dateLabel}</span>
                <ChevronDown />
              </button>
              {showDateDrop && (
                <div className="absolute top-full left-0 right-0 mt-1 bg-white border border-gray-200 rounded-lg shadow-lg z-10 max-h-48 overflow-y-auto">
                  {tour.startDates?.map((date) =>
                    tour.durations?.map((dur) => (
                      <button
                        key={`${date}-${dur}`}
                        onClick={() => { setSelectedDate(date); setSelectedDuration(dur); setShowDateDrop(false); }}
                        className={`w-full text-left px-3 py-2.5 text-sm hover:bg-gray-50 ${
                          selectedDate === date && selectedDuration === dur ? 'text-[#027EAC] font-medium' : 'text-gray-700'
                        }`}
                      >
                        {new Date(date).toLocaleString('en', { month: 'short' })} {new Date(date).getDate()}, {dur}
                      </button>
                    ))
                  )}
                </div>
              )}
            </div>

            {/* Guests */}
            <div className="relative mb-3" data-booking-dropdown-root>
              <button
                onClick={() => { setShowGuestDrop(!showGuestDrop); setShowDateDrop(false); setShowMealDrop(false); }}
                className="w-full flex items-center gap-2 px-3 py-3 border border-gray-200 rounded-lg text-sm hover:border-[#027EAC] transition-colors"
              >
                <UserIcon />
                <span className="flex-1 text-left text-gray-700">{guestLabel}</span>
                <ChevronDown />
              </button>
              {showGuestDrop && (
                <div className="absolute top-full left-0 right-0 mt-1 bg-white border border-gray-200 rounded-lg shadow-lg z-10 p-4">
                  {[
                    { label: 'Adults', value: adults, set: setAdults, min: 1, max: Math.min(maxAdults, totalMax - children) },
                    { label: 'Children', value: children, set: setChildren, min: 0, max: Math.min(maxChildren, totalMax - adults) },
                  ].map(({ label, value, set, min, max }) => (
                    <div key={label} className="flex items-center justify-between py-2">
                      <span className="text-sm text-gray-700">{label}</span>
                      <div className="flex items-center gap-3">
                        <button
                          onClick={() => set(Math.max(min, value - 1))}
                          className="w-7 h-7 rounded-full border border-gray-300 flex items-center justify-center text-gray-500 hover:border-[#027EAC]"
                        >−</button>
                        <span className="text-sm font-medium w-5 text-center">{value}</span>
                        <button
                          onClick={() => set(Math.min(max, value + 1))}
                          className="w-7 h-7 rounded-full border border-[#027EAC] text-[#027EAC] flex items-center justify-center hover:bg-[#027EAC] hover:text-white"
                        >+</button>
                      </div>
                    </div>
                  ))}
                  {isFullyBooked && (
                    <p className="text-xs text-red-500 mt-2">Maximum capacity reached for this tour.</p>
                  )}
                </div>
              )}
            </div>

            {/* Meal Plan */}
            <div className="relative mb-4" data-booking-dropdown-root>
              <button
                onClick={() => { setShowMealDrop(!showMealDrop); setShowDateDrop(false); setShowGuestDrop(false); }}
                className="w-full flex items-center gap-2 px-3 py-3 border border-gray-200 rounded-lg text-sm hover:border-[#027EAC] transition-colors"
              >
                <UtensilsIcon />
                <span className="flex-1 text-left text-gray-700">{getMealLabel(selectedMeal)}</span>
                <ChevronDown />
              </button>
              {showMealDrop && (
                <div className="absolute top-full left-0 right-0 mt-1 bg-white border border-gray-200 rounded-lg shadow-lg z-10">
                  {tour.mealPlans?.map((meal) => {
                    const code = getMealCode(meal);
                    return (
                      <button
                        key={code}
                        onClick={() => { setSelectedMeal(code); setShowMealDrop(false); }}
                        className={`w-full text-left px-3 py-2.5 text-sm hover:bg-gray-50 ${
                          selectedMeal === code ? 'text-[#027EAC] font-medium' : 'text-gray-700'
                        }`}
                      >
                        {meal}
                      </button>
                    );
                  })}
                </div>
              )}
            </div>

            {/* Total Price */}
            <div className="flex justify-end mb-4">
              <p className="text-sm text-gray-700">
                Total price: <span className="font-bold text-gray-900">${totalPrice.toLocaleString()}</span>
              </p>
            </div>

            {/* Error */}
            {error && <p className="text-sm text-red-500 mb-3">{error}</p>}

            {/* Submit */}
            <button
              onClick={handleSubmit}
              disabled={!isFormValid() || submitting || isFullyBooked}
              className={`w-full py-3 rounded-lg font-medium text-sm transition-colors ${
                isFormValid() && !submitting && !isFullyBooked
                  ? 'bg-[#027EAC] text-white hover:bg-[#025e82]'
                  : 'bg-[#7CBAD1] text-white cursor-not-allowed'
              }`}
            >
              {submitting ? 'Booking...' : isFullyBooked ? 'Tour fully booked' : 'Book the tour'}
            </button>
          </div>
        ) : null}
      </div>
    </div>
  );
}
