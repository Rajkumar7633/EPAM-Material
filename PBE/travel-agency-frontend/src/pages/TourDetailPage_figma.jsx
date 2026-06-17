import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import Navbar from '../components/Navbar';

const SORT_OPTIONS = ['Top rated first', 'Low rated first', 'Newest first', 'Oldest first'];

const REVIEWS = [
  {
    name: 'David',
    date: 'Aug 6, 2024',
    rating: 5,
    text: 'Incredible experience! The huts were cozy, and hiking the Brenta Dolomites was beyond breathtaking.',
  },
  {
    name: 'Giorgi',
    date: 'Jul 4, 2024',
    rating: 5,
    text: 'Seamless adventure from start to finish! The Dolomites offered stunning views, and the cozy mountain huts were perfect.',
  },
  {
    name: 'Camila',
    date: 'Jul 4, 2024',
    rating: 4,
    text: 'Good hiking experience, yet the small group size made social interactions limited. I enjoyed the trails though.',
  },
  {
    name: 'Anna',
    date: 'Jun 29, 2024',
    rating: 5,
    text: 'An exceptional week in the Dolomites with perfectly chosen trails leading to incredible views. Staying in mountain huts was magical.',
  },
];

const ABOUT_ITEMS = [
  { label: 'Accomodation',          value: 'During your hike in the Dolomites, you will be accommodated in cozy mountain huts. The tour package includes all nights in mountain huts.' },
  { label: 'Meal plans',            value: 'Breakfast (BB), Half-board (HB), Full-board (HB).' },
  { label: 'Tourguide',             value: 'Italian, English.' },
  { label: 'Transfer',              value: 'Organized transfer from Milan airport.' },
  { label: 'Small group',           value: 'Maximum number of participants: 8.' },
  { label: 'Free cancellation policy', value: 'Free cancellation until January 5' },
];

const MEAL_OPTIONS = ['Breakfast (BB)', 'Half-board (HB)', 'Full-board (HB)'];

function StarRating({ value }) {
  return (
    <span style={{ color: '#f5a623', fontSize: 14 }}>
      {'★'.repeat(Math.round(value))}{'☆'.repeat(5 - Math.round(value))}
    </span>
  );
}

export default function TourDetailPage_figma() {
  const navigate = useNavigate();
  const [reviewSort, setReviewSort] = useState('Top rated first');
  const [sortOpen, setSortOpen] = useState(false);
  const [selectedDate, setSelectedDate] = useState('Jan 15, 7 days');
  const [adults, setAdults] = useState(1);
  const [meal, setMeal] = useState('Breakfast (BB)');

  const isLoggedIn = !!localStorage.getItem('idToken');

  function handleBook() {
    if (!isLoggedIn) {
      navigate('/login');
    } else {
      navigate('/bookings/new');
    }
  }

  return (
    <div style={{ minHeight: '100vh', backgroundColor: '#e7f9ff', fontFamily: 'Nunito, sans-serif' }}>
      <Navbar />

      <div style={{ maxWidth: 1360, margin: '0 auto', padding: '24px 40px 60px' }}>

        {/* Breadcrumb */}
        <nav style={{ fontSize: 14, fontWeight: 300, color: '#677883', marginBottom: 24 }}>
          <Link to="/tours" style={{ color: '#677883', textDecoration: 'none' }}>Main page</Link>
          <span style={{ margin: '0 8px' }}>›</span>
          <span style={{ color: '#0b3857', fontWeight: 500 }}>A guided hike in the Dolomites</span>
        </nav>

        <div style={{ display: 'flex', gap: 40, alignItems: 'flex-start' }}>

          {/* ── Left column ─────────────────────────────────────────── */}
          <div style={{ flex: 1, display: 'flex', flexDirection: 'column', gap: 32 }}>

            {/* Title + rating */}
            <div>
              <h1 style={{ fontSize: 32, fontWeight: 600, color: '#0b3857', marginBottom: 8 }}>
                A guided hike in the Dolomites
              </h1>
              <p style={{ fontSize: 12, fontWeight: 400, color: '#677883', margin: '0 0 12px' }}>
                Dolomite Mountains, Italy
              </p>
              <span style={{ fontSize: 32, fontWeight: 600, color: '#0b3857' }}>4.73</span>
              {' '}
              <StarRating value={4.73} />
            </div>

            {/* Tour description */}
            <p style={{ fontSize: 14, fontWeight: 800, color: '#0b3857', lineHeight: 1.6, margin: 0 }}>
              Experience the excitement among the wonders of the Brenta Dolomites! Unforgettable
              excursions, breathtaking panoramas and authentic mountain hospitality await you.
            </p>

            {/* About the tour */}
            <div style={{ backgroundColor: '#ffffff', borderRadius: 8, padding: 24 }}>
              <h2 style={{ fontSize: 24, fontWeight: 700, color: '#0b3857', marginBottom: 20 }}>
                About the tour
              </h2>

              {/* Duration + download links */}
              <div style={{ marginBottom: 20 }}>
                <p style={{ fontSize: 14, fontWeight: 800, color: '#0b3857', marginBottom: 8 }}>
                  Duration - 7 days, 10 days, 12 days
                </p>
                <p style={{ fontSize: 14, fontWeight: 400, color: '#0b3857', margin: '0 0 4px' }}>
                  Download program description:
                </p>
                {['Dolomites_7days_tour.pdf', 'Dolomites_10days_tour.pdf', 'Dolomites_12days_tour.pdf'].map((f) => (
                  <a key={f} href="#" style={{ display: 'block', fontSize: 14, fontWeight: 400, color: '#027eac', marginBottom: 2 }}>
                    {f}
                  </a>
                ))}
              </div>

              {/* About items grid */}
              <div style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
                {ABOUT_ITEMS.map((item) => (
                  <div key={item.label} style={{ display: 'flex', gap: 16 }}>
                    <span style={{ fontSize: 14, fontWeight: 800, color: '#0b3857', minWidth: 180, flexShrink: 0 }}>
                      {item.label}
                    </span>
                    <span style={{ fontSize: 14, fontWeight: 400, color: '#0b3857' }}>
                      {item.value}
                    </span>
                  </div>
                ))}
              </div>
            </div>

            {/* Customer Reviews */}
            <div style={{ backgroundColor: '#ffffff', borderRadius: 8, padding: 24 }}>
              <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: 20 }}>
                <h2 style={{ fontSize: 24, fontWeight: 700, color: '#0b3857', margin: 0 }}>
                  Customer Reviews
                </h2>
                {/* Sort dropdown */}
                <div style={{ position: 'relative' }}>
                  <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                    <span style={{ fontSize: 14, fontWeight: 800, color: '#0b3857' }}>Sort by:</span>
                    <button
                      onClick={() => setSortOpen(!sortOpen)}
                      style={{
                        fontSize: 14, fontWeight: 700, color: '#027eac',
                        background: '#ffffff', border: '1px solid #d0e8f0',
                        borderRadius: 6, padding: '6px 12px', cursor: 'pointer',
                      }}
                    >
                      {reviewSort} ▾
                    </button>
                  </div>
                  {sortOpen && (
                    <div style={{
                      position: 'absolute', top: '100%', right: 0, zIndex: 10,
                      backgroundColor: '#ffffff', border: '1px solid #d0e8f0',
                      borderRadius: 6, minWidth: 160, boxShadow: '0 4px 12px rgba(0,0,0,0.1)',
                    }}>
                      {SORT_OPTIONS.map((o) => (
                        <button
                          key={o}
                          onClick={() => { setReviewSort(o); setSortOpen(false); }}
                          style={{
                            display: 'block', width: '100%', textAlign: 'left',
                            fontSize: 14, fontWeight: 700, color: '#0b3857',
                            padding: '10px 16px', background: 'none', border: 'none', cursor: 'pointer',
                          }}
                        >
                          {o}
                        </button>
                      ))}
                    </div>
                  )}
                </div>
              </div>

              <div style={{ display: 'flex', flexDirection: 'column', gap: 20 }}>
                {REVIEWS.map((r) => (
                  <div key={r.name} style={{ borderBottom: '1px solid #e7f0f5', paddingBottom: 16 }}>
                    <div style={{ display: 'flex', alignItems: 'center', gap: 12, marginBottom: 6 }}>
                      <span style={{ fontSize: 14, fontWeight: 500, color: '#0b3857' }}>{r.name}</span>
                      <span style={{ fontSize: 12, fontWeight: 300, color: '#0b3857' }}>{r.date}</span>
                      <StarRating value={r.rating} />
                    </div>
                    <p style={{ fontSize: 14, fontWeight: 300, color: '#0b3857', margin: 0, lineHeight: 1.5 }}>
                      {r.text}
                    </p>
                  </div>
                ))}
              </div>

              {/* Pagination */}
              <div style={{ display: 'flex', gap: 8, marginTop: 20, alignItems: 'center' }}>
                {['1', '2', '3'].map((p, i) => (
                  <button
                    key={p}
                    style={{
                      fontSize: 14,
                      fontWeight: i === 0 ? 500 : 300,
                      color: '#0b3857',
                      background: i === 0 ? '#e7f9ff' : 'none',
                      border: '1px solid #d0e8f0',
                      borderRadius: 4,
                      padding: '4px 10px',
                      cursor: 'pointer',
                    }}
                  >
                    {p}
                  </button>
                ))}
                <button style={{ fontSize: 14, fontWeight: 400, color: '#002c48', background: 'none', border: 'none', cursor: 'pointer' }}>
                  ››
                </button>
              </div>
            </div>
          </div>

          {/* ── Right column — booking panel ──────────────────────── */}
          <div style={{
            width: 340,
            flexShrink: 0,
            backgroundColor: '#ffffff',
            borderRadius: 8,
            padding: 24,
            display: 'flex',
            flexDirection: 'column',
            gap: 16,
            position: 'sticky',
            top: 24,
          }}>
            <h3 style={{ fontSize: 18, fontWeight: 700, color: '#0b3857', margin: 0 }}>Start date</h3>

            {/* Inline calendar placeholder */}
            <div style={{
              border: '1px solid #d0e8f0', borderRadius: 6, padding: 12,
              fontSize: 14, fontWeight: 800, color: '#0b3857', textAlign: 'center',
            }}>
              January 2025
            </div>

            {/* Adults selector */}
            <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
              <span style={{ fontSize: 14, fontWeight: 400, color: '#0b3857', flex: 1 }}>Adults</span>
              <button onClick={() => setAdults(Math.max(1, adults - 1))} style={btnSmall}>−</button>
              <span style={{ fontSize: 14, fontWeight: 400, color: '#0b3857', minWidth: 20, textAlign: 'center' }}>{adults}</span>
              <button onClick={() => setAdults(adults + 1)} style={btnSmall}>+</button>
            </div>

            {/* Meal selector */}
            <div style={{ display: 'flex', flexDirection: 'column', gap: 6 }}>
              <span style={{ fontSize: 14, fontWeight: 400, color: '#0b3857' }}>Meal plan</span>
              <select
                value={meal}
                onChange={(e) => setMeal(e.target.value)}
                style={{
                  fontSize: 14, fontWeight: 400, color: '#0b3857',
                  padding: '8px 12px', border: '1px solid #d0e8f0',
                  borderRadius: 6, fontFamily: 'inherit',
                }}
              >
                {MEAL_OPTIONS.map((m) => <option key={m}>{m}</option>)}
              </select>
            </div>

            {/* Total */}
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <span style={{ fontSize: 14, fontWeight: 800, color: '#0b3857' }}>Total price:</span>
              <span style={{ fontSize: 14, fontWeight: 800, color: '#0b3857' }}>$1400</span>
            </div>

            {/* Book button */}
            <button
              onClick={handleBook}
              style={{
                fontSize: 14, fontWeight: 700, color: '#ffffff',
                backgroundColor: '#027eac', border: 'none',
                borderRadius: 6, padding: 14, cursor: 'pointer',
                fontFamily: 'inherit',
              }}
            >
              Book the tour
            </button>
          </div>

        </div>
      </div>
    </div>
  );
}

const btnSmall = {
  fontSize: 16, fontWeight: 700, color: '#027eac',
  background: 'none', border: '1px solid #d0e8f0',
  borderRadius: 4, width: 28, height: 28,
  cursor: 'pointer', display: 'flex', alignItems: 'center', justifyContent: 'center',
};
