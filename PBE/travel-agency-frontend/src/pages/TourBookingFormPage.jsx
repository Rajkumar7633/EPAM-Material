import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import Navbar from '../components/Navbar';

const MEAL_OPTIONS = ['Breakfast (BB)', 'Half-board (HB)', 'Full-board (HB)', 'All inclusive (AI)'];

export default function TourBookingFormPage() {
  const navigate = useNavigate();
  const isLoggedIn = !!localStorage.getItem('idToken');

  const [firstName, setFirstName] = useState(localStorage.getItem('userName')?.split(' ')[0] || '');
  const [lastName, setLastName]   = useState(localStorage.getItem('userName')?.split(' ')[1] || '');
  const [startDate, setStartDate] = useState('January 4, 2025');
  const [duration, setDuration]   = useState('7 days');
  const [adults, setAdults]       = useState(1);
  const [meal, setMeal]           = useState('Breakfast (BB)');
  const [booked, setBooked]       = useState(false);

  // Not-logged-in state: show inline sign-in panel
  const [email, setEmail]       = useState('');
  const [password, setPassword] = useState('');

  function handleBook(e) {
    e.preventDefault();
    setBooked(true);
  }

  const inputStyle = {
    fontSize: 14, fontWeight: 400, color: '#0b3857',
    padding: '10px 14px', border: '1px solid #d0e8f0',
    borderRadius: 6, outline: 'none', fontFamily: 'inherit', width: '100%',
    boxSizing: 'border-box',
  };

  const hintStyle = {
    fontSize: 12, fontWeight: 400, color: '#677883', marginTop: 4,
  };

  const primaryBtn = {
    fontSize: 14, fontWeight: 700, color: '#ffffff',
    backgroundColor: '#027eac', border: 'none',
    borderRadius: 6, padding: '14px', cursor: 'pointer',
    fontFamily: 'inherit', width: '100%',
  };

  return (
    <div style={{ minHeight: '100vh', backgroundColor: '#e7f9ff', fontFamily: 'Nunito, sans-serif' }}>
      <Navbar />

      <div style={{ maxWidth: 1360, margin: '0 auto', padding: '40px 40px 60px', display: 'flex', gap: 40, alignItems: 'flex-start' }}>

        {/* ── Left column — tour list stays visible in background ── */}
        <div style={{ flex: 1 }}>
          <h2 style={{ fontSize: 32, fontWeight: 600, color: '#0b3857', marginBottom: 24 }}>
            Search for your next tour
          </h2>

          {/* Tour card: Tropical Caribe Hotel */}
          <div style={{
            backgroundColor: '#ffffff', borderRadius: 8, padding: 20,
            display: 'flex', gap: 16, alignItems: 'flex-start', marginBottom: 16,
          }}>
            <div style={{ flex: 1 }}>
              <h3 style={{ fontSize: 18, fontWeight: 700, color: '#0b3857', margin: '0 0 4px' }}>
                Tropical Caribe Hotel
              </h3>
              <p style={{ fontSize: 12, fontWeight: 400, color: '#677883', margin: '0 0 12px' }}>
                Punta Cana, Dominican Republic
              </p>
              <div style={{ fontSize: 12, fontWeight: 400, color: '#0b3857', marginBottom: 8 }}>
                <span>5,0</span>
                <span style={{ marginLeft: 8 }}>19 reviews</span>
              </div>
              <p style={{ fontSize: 14, fontWeight: 400, color: '#0b3857', margin: '0 0 4px' }}>
                Jan 4 (7 days, 10 days, 12 days)
              </p>
              <p style={{ fontSize: 14, fontWeight: 400, color: '#0b3857', margin: '0 0 4px' }}>
                Breakfast (BB), Half-board (HB), Full-board (HB), All inclusive (AI)
              </p>
              <p style={{ fontSize: 14, fontWeight: 400, color: '#0b3857', margin: '0 0 8px' }}>
                From $1400 for 1 person
              </p>
              <p style={{ fontSize: 14, fontWeight: 400, color: '#118819', margin: '0 0 4px' }}>
                Free cancellation until January 5
              </p>
              <p style={{ fontSize: 14, fontWeight: 400, color: '#b70b0b', margin: 0 }}>
                Free cancellation is no longer available
              </p>
            </div>
            <div style={{ display: 'flex', flexDirection: 'column', gap: 8, alignItems: 'flex-end' }}>
              <Link to="/tours/tropical-caribe" style={{ fontSize: 14, fontWeight: 700, color: '#027eac' }}>
                See details
              </Link>
              <button style={{
                fontSize: 14, fontWeight: 700, color: '#ffffff',
                backgroundColor: '#027eac', border: 'none', borderRadius: 6,
                padding: '10px 16px', cursor: 'pointer', whiteSpace: 'nowrap',
              }}>
                Book the tour
              </button>
            </div>
          </div>
        </div>

        {/* ── Right column — booking form / sign-in panel ─────────── */}
        <div style={{
          width: 380, flexShrink: 0, backgroundColor: '#ffffff',
          borderRadius: 8, padding: 28,
          display: 'flex', flexDirection: 'column', gap: 20,
          position: 'sticky', top: 24,
        }}>

          {/* Tour summary header */}
          <div>
            <h3 style={{ fontSize: 24, fontWeight: 700, color: '#0b3857', margin: '0 0 4px' }}>
              Tropical Caribe Hotel
            </h3>
            <div style={{ fontSize: 12, fontWeight: 400, color: '#0b3857' }}>5,0</div>
            <div style={{ fontSize: 12, fontWeight: 400, color: '#677883' }}>Punta Cana, Dominican Republic</div>
          </div>

          {/* ── Not logged in: show sign-in prompt ─────────────────── */}
          {!isLoggedIn && !booked && (
            <div style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
              <h4 style={{ fontSize: 18, fontWeight: 700, color: '#0b3857', margin: 0 }}>
                To book a tour please sign in or create an account
              </h4>
              <div style={{ display: 'flex', flexDirection: 'column', gap: 4 }}>
                <label style={{ fontSize: 14, fontWeight: 800, color: '#0b3857' }}>Email</label>
                <input style={inputStyle} placeholder="Enter your email" value={email} onChange={(e) => setEmail(e.target.value)} />
                <span style={hintStyle}>e.g. username@domain.com</span>
              </div>
              <div style={{ display: 'flex', flexDirection: 'column', gap: 4 }}>
                <label style={{ fontSize: 14, fontWeight: 800, color: '#0b3857' }}>Password</label>
                <input style={inputStyle} type="password" placeholder="Enter your Password" value={password} onChange={(e) => setPassword(e.target.value)} />
              </div>
              <button style={primaryBtn} onClick={() => navigate('/login')}>
                Sign in
              </button>
              <button
                onClick={() => navigate('/register')}
                style={{
                  fontSize: 14, fontWeight: 700, color: '#027eac',
                  backgroundColor: '#ffffff', border: '1px solid #027eac',
                  borderRadius: 6, padding: 14, cursor: 'pointer', fontFamily: 'inherit', width: '100%',
                }}
              >
                Create an account
              </button>
            </div>
          )}

          {/* ── Logged in: booking form ─────────────────────────────── */}
          {isLoggedIn && !booked && (
            <form onSubmit={handleBook} style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
              <h4 style={{ fontSize: 18, fontWeight: 700, color: '#0b3857', margin: 0 }}>
                Personal details
              </h4>
              <div style={{ display: 'flex', flexDirection: 'column', gap: 4 }}>
                <label style={{ fontSize: 14, fontWeight: 800, color: '#0b3857' }}>First name</label>
                <input style={inputStyle} placeholder="e.g. Johnson" value={firstName} onChange={(e) => setFirstName(e.target.value)} />
                <span style={hintStyle}>e.g. Johnson</span>
              </div>
              <div style={{ display: 'flex', flexDirection: 'column', gap: 4 }}>
                <label style={{ fontSize: 14, fontWeight: 800, color: '#0b3857' }}>Last name</label>
                <input style={inputStyle} placeholder="e.g. Doe" value={lastName} onChange={(e) => setLastName(e.target.value)} />
                <span style={hintStyle}>e.g. Doe</span>
              </div>

              <h4 style={{ fontSize: 18, fontWeight: 700, color: '#0b3857', margin: 0 }}>
                Tour details
              </h4>
              <div style={{ display: 'flex', flexDirection: 'column', gap: 4 }}>
                <label style={{ fontSize: 14, fontWeight: 800, color: '#0b3857' }}>Start date</label>
                <input style={inputStyle} value={startDate} onChange={(e) => setStartDate(e.target.value)} />
              </div>
              <div style={{ display: 'flex', flexDirection: 'column', gap: 4 }}>
                <label style={{ fontSize: 14, fontWeight: 800, color: '#0b3857' }}>Duration</label>
                <input style={inputStyle} value={duration} onChange={(e) => setDuration(e.target.value)} />
              </div>
              <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
                <span style={{ fontSize: 14, fontWeight: 400, color: '#0b3857', flex: 1 }}>
                  {adults === 1 ? 'Tourist' : `${adults} tourists`}
                </span>
                <button type="button" onClick={() => setAdults(Math.max(1, adults - 1))} style={btnSmall}>−</button>
                <span style={{ fontSize: 14, color: '#0b3857', minWidth: 20, textAlign: 'center' }}>{adults}</span>
                <button type="button" onClick={() => setAdults(adults + 1)} style={btnSmall}>+</button>
              </div>
              <div style={{ display: 'flex', flexDirection: 'column', gap: 4 }}>
                <label style={{ fontSize: 14, fontWeight: 800, color: '#0b3857' }}>Meal plan</label>
                <select value={meal} onChange={(e) => setMeal(e.target.value)} style={inputStyle}>
                  {MEAL_OPTIONS.map((m) => <option key={m}>{m}</option>)}
                </select>
              </div>
              <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                <span style={{ fontSize: 14, fontWeight: 800, color: '#0b3857' }}>Total price:</span>
                <span style={{ fontSize: 14, fontWeight: 800, color: '#0b3857' }}>$1400</span>
              </div>
              <button type="submit" style={primaryBtn}>
                Book the tour
              </button>
            </form>
          )}

          {/* ── Booking confirmation ─────────────────────────────────── */}
          {booked && (
            <div style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
              <h3 style={{ fontSize: 24, fontWeight: 700, color: '#0b3857', margin: 0 }}>
                Booking confirmation
              </h3>
              <p style={{ fontSize: 14, fontWeight: 400, color: '#0b3857', margin: 0, lineHeight: 1.6 }}>
                Free cancellation is possible until January 5, 2025.
              </p>
              <p style={{ fontSize: 14, fontWeight: 400, color: '#0b3857', margin: 0, lineHeight: 1.6 }}>
                You have booked a tour at Tropical Caribe Hotel, starting date January 15, 2025 (7 days), Breakfast (BB).
              </p>
              <button type="submit" style={primaryBtn} onClick={() => navigate('/my-tours')}>
                View my tours
              </button>
            </div>
          )}

        </div>
      </div>
    </div>
  );
}

const btnSmall = {
  fontSize: 16, fontWeight: 700, color: '#027eac',
  background: 'none', border: '1px solid #d0e8f0',
  borderRadius: 4, width: 28, height: 28,
  cursor: 'pointer',
};
