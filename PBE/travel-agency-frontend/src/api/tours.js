import image1Url from '../assets/image1.png';
import image3Url from '../assets/image3.png';
import image5Url from '../assets/image5.png';
import image6Url from '../assets/image6.png';
import jungleUrl from '../assets/jungle.png';
import tropicalUrl from '../assets/tropical.png';

const _BACKEND = import.meta.env.VITE_BACKEND_URL || 'http://localhost:8080';
const API_BASE = `${_BACKEND}/api/v1`;

const IMAGE_MAP = {
  'a guided hike in the dolomites': '/bookings/a-guided-hike-dolomites.png',
  'dolomites: 7-day guided hike': '/bookings/a-guided-hike-dolomites.png',
  'swiss alps hiking adventure': '/bookings/a-guided-hike-dolomites.png',
  'tropical caribe': '/bookings/tropical-caribe.png',
  'riverside resort': '/bookings/riverside-resort.png',
  'costa cruise': '/bookings/costa-cruise.png',
  'caribbean cruise adventure': '/bookings/costa-cruise.png',
  'mediterranean cruise': '/bookings/costa-cruise.png',
  'garden resort & spa': '/bookings/garden-resort-spa.png',
  'jungle villa': '/bookings/jungle-villa.png',
  'barahona beach escape': '/bookings/riverside-resort.png',
};

function pickImage(name) {
  const key = (name || '').toLowerCase();
  if (IMAGE_MAP[key]) return IMAGE_MAP[key];
  if (key.includes('cruise')) return '/bookings/costa-cruise.png';
  if (key.includes('hike') || key.includes('alps') || key.includes('dolomit')) return '/bookings/a-guided-hike-dolomites.png';
  if (key.includes('villa') || key.includes('jungle')) return '/bookings/jungle-villa.png';
  if (key.includes('garden') || key.includes('spa')) return '/bookings/garden-resort-spa.png';
  if (key.includes('beach') || key.includes('barahona')) return '/bookings/riverside-resort.png';
  return '/bookings/tropical-caribe.png';
}

function parsePrice(priceStr) {
  if (priceStr === null || priceStr === undefined) return 0;
  // If already a number (backend sends numeric value), just round it
  if (typeof priceStr === 'number') return Math.round(priceStr);
  const str = String(priceStr);
  // Backend sends "from $1400 for 1 person" — extract number after $ to avoid
  // concatenating digits from "1 person" (old bug: "from $1400 for 1 person" → "14001")
  const dollarMatch = str.match(/\$([0-9,]+(?:\.[0-9]+)?)/);
  if (dollarMatch) {
    const num = parseFloat(dollarMatch[1].replace(/,/g, ''));
    return isNaN(num) ? 0 : Math.round(num);
  }
  // Fallback: extract the very first number in the string
  const firstNum = str.match(/([0-9]+(?:\.[0-9]+)?)/);
  if (firstNum) return Math.round(parseFloat(firstNum[1]));
  return 0;
}

function inferType(name, destination) {
  const n = `${name} ${destination}`.toLowerCase();
  if (n.includes('cruise')) return 'Cruises';
  if (n.includes('hike') || n.includes('alps') || n.includes('dolomit')) return 'Hikes';
  return 'Resorts';
}

function formatStartDate(iso) {
  if (!iso) return '';
  const d = new Date(iso);
  if (Number.isNaN(d.getTime())) return iso;
  return `${d.toLocaleString('en', { month: 'short' })} ${d.getDate()}`;
}

/** Normalise free-cancellation text to "Free cancellation until [Full Month] [Day]".
 *  Handles:
 *    - Already-formatted strings  e.g. "Free cancellation until January 5"
 *    - ISO date embedded          e.g. "2026-01-05" or "until 2026-01-05"
 *    - Short month names          e.g. "Free cancellation until Jan 5"
 */
function formatCancellationText(text) {
  if (!text) return null;

  // Try to extract an ISO date (YYYY-MM-DD)
  const isoMatch = text.match(/(\d{4}-\d{2}-\d{2})/);
  if (isoMatch) {
    const d = new Date(isoMatch[1]);
    if (!Number.isNaN(d.getTime())) {
      return `Free cancellation until ${d.toLocaleString('en', { month: 'long' })} ${d.getDate()}`;
    }
  }

  // Try to extract a short or long month name + day number
  const monthMatch = text.match(
    /\b(January|February|March|April|May|June|July|August|September|October|November|December|Jan|Feb|Mar|Apr|Jun|Jul|Aug|Sep|Oct|Nov|Dec)\s+(\d{1,2})\b/i
  );
  if (monthMatch) {
    const d = new Date(`${monthMatch[1]} ${monthMatch[2]}, ${new Date().getFullYear()}`);
    if (!Number.isNaN(d.getTime())) {
      return `Free cancellation until ${d.toLocaleString('en', { month: 'long' })} ${d.getDate()}`;
    }
  }

  // Fallback: return as-is
  return text;
}

/** Returns true only if the cancellation deadline is today or in the future. */
function isCancellationValid(text) {
  if (!text) return false;
  if (/no longer/i.test(text)) return false;

  const today = new Date();
  today.setHours(0, 0, 0, 0);

  // ISO date embedded e.g. "2026-01-05"
  const isoMatch = text.match(/(\d{4}-\d{2}-\d{2})/);
  if (isoMatch) {
    const d = new Date(isoMatch[1]);
    return !Number.isNaN(d.getTime()) && d >= today;
  }

  // Month name + day e.g. "January 5" or "Jan 5"
  const monthMatch = text.match(
    /\b(January|February|March|April|May|June|July|August|September|October|November|December|Jan|Feb|Mar|Apr|Jun|Jul|Aug|Sep|Oct|Nov|Dec)\s+(\d{1,2})\b/i
  );
  if (monthMatch) {
    // Try current year first; if that date is in the past try next year
    let d = new Date(`${monthMatch[1]} ${monthMatch[2]}, ${today.getFullYear()}`);
    if (!Number.isNaN(d.getTime())) return d >= today;
  }

  // Can't parse a date — treat as still valid
  return true;
}

function mapTour(t) {
  const free = t.freeCancelation;
  const hasCancellation = isCancellationValid(free);
  return {
    id: t.id,
    name: t.name,
    location: t.destination,
    rating: typeof t.rating === 'number' ? t.rating : 0,
    reviews: t.reviews ?? 0,
    image: t.imageUrl || pickImage(t.name),
    availableDates: formatStartDate(t.startDate),
    durations: t.durations || [],
    mealOptions: t.mealPlans || [],
    priceFrom: parsePrice(t.price),
    freeCancellationText: hasCancellation ? formatCancellationText(free) : null,
    hasCancellation,
    type: inferType(t.name, t.destination),
  };
}

// Hardcoded tours data for frontend-only development
const HARDCODED_TOURS = [
  {
    id: 'dolomites-hike-001',
    name: 'A guided hike in the Dolomites',
    destination: 'Dolomite Mountains, Italy',
    rating: 4.73,
    reviews: 128,
    imageUrl: image1Url,
    startDate: '2026-01-15',
    durations: ['7 days', '10 days', '12 days'],
    mealPlans: ['Breakfast (BB)', 'Half-board (HB)', 'Full-board (FB)'],
    price: '$1,400',
    freeCancelation: 'Free cancellation until January 5',
  },
  {
    id: 'tropical-caribe-001',
    name: 'Tropical Caribe Resort',
    destination: 'Punta Cana, Dominican Republic',
    rating: 4.5,
    reviews: 256,
    imageUrl: tropicalUrl,
    startDate: '2026-02-01',
    durations: ['5 days', '7 days', '10 days'],
    mealPlans: ['All inclusive (AI)', 'Full-board (FB)'],
    price: '$2,100',
    freeCancelation: 'Free cancellation until January 20',
  },
  {
    id: 'costa-cruise-001',
    name: 'Costa Cruise Adventure',
    destination: 'Mediterranean Sea',
    rating: 4.2,
    reviews: 189,
    imageUrl: image3Url,
    startDate: '2026-03-10',
    durations: ['7 days', '14 days'],
    mealPlans: ['Full-board (FB)', 'All inclusive (AI)'],
    price: '$1,800',
    freeCancelation: null,
  },
  {
    id: 'jungle-villa-001',
    name: 'Jungle Villa Retreat',
    destination: 'Bali, Indonesia',
    rating: 4.8,
    reviews: 342,
    imageUrl: jungleUrl,
    startDate: '2026-04-05',
    durations: ['5 days', '8 days', '12 days'],
    mealPlans: ['Breakfast (BB)', 'Half-board (HB)'],
    price: '$1,600',
    freeCancelation: 'Free cancellation until March 25',
  },
  {
    id: 'swiss-alps-001',
    name: 'Swiss Alps Hiking Adventure',
    destination: 'Swiss Alps, Switzerland',
    rating: 4.9,
    reviews: 156,
    imageUrl: image5Url,
    startDate: '2026-05-12',
    durations: ['7 days', '10 days'],
    mealPlans: ['Breakfast (BB)', 'Half-board (HB)', 'Full-board (FB)'],
    price: '$2,400',
    freeCancelation: 'Free cancellation until April 28',
  },
  {
    id: 'riverside-resort-001',
    name: 'Riverside Resort & Spa',
    destination: 'Barahona, Dominican Republic',
    rating: 4.4,
    reviews: 98,
    imageUrl: image6Url,
    startDate: '2026-02-20',
    durations: ['4 days', '7 days'],
    mealPlans: ['All inclusive (AI)'],
    price: '$1,900',
    freeCancelation: 'Free cancellation until February 5',
  },
];

export async function fetchTours(params = {}) {
  const query = new URLSearchParams({
    page: params.page || '1',
    pageSize: params.pageSize || '6',
    destination: params.destination || 'Any destination',
    adults: String(params.adults || 1),
    children: String(params.children || 0),
  });
  if (params.startDate) query.set('startDate', params.startDate);
  if (params.duration) query.set('duration', params.duration);
  if (params.mealPlan) query.set('mealPlan', params.mealPlan);
  if (params.tourType) query.set('tourType', params.tourType);
  if (params.sortBy) query.set('sortBy', params.sortBy);

  try {
    const res = await fetch(`${API_BASE}/tours/available?${query}`);
    if (!res.ok) throw new Error('API error');
    const data = await res.json();
    return {
      tours: (data.tours || []).map(mapTour),
      totalPages: data.totalPages ?? 1,
      totalItems: data.totalItems ?? (data.tours || []).length,
      page: data.page ?? 1,
      pageSize: data.pageSize ?? 6,
    };
  } catch (e) {
    const mapped = HARDCODED_TOURS.map(mapTour);
    return { tours: mapped, totalPages: 1, totalItems: mapped.length, page: 1, pageSize: 6 };
  }
}
