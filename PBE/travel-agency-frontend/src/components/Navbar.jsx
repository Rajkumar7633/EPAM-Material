import { useNavigate } from 'react-router-dom';
import { useState, useRef, useEffect } from 'react';
import logOutIcon from '../assets/log-out.svg';
import userIcon from '../assets/Person.svg';

const BASE_URL = import.meta.env.VITE_BACKEND_URL || 'http://localhost:8080';

/** Decode JWT payload without verifying signature (client-side only). */
function jwtRole(token) {
  try {
    const payload = JSON.parse(atob(token.split('.')[1]));
    return (payload.role || payload.authorities || '').toString().trim().toUpperCase();
  } catch {
    return '';
  }
}

export default function Navbar({ activePage }) {
  const navigate = useNavigate();
  const [token, setToken] = useState(() => localStorage.getItem('idToken'));
  const isLoggedIn = !!token;
  const [showDropdown, setShowDropdown] = useState(false);
  const dropdownRef = useRef(null);

  const [userName, setUserName] = useState(() => localStorage.getItem('userName') || '');
  const [userEmail, setUserEmail] = useState(() => localStorage.getItem('userEmail') || '');
  const [userRole, setUserRole] = useState(() => {
    const stored = (localStorage.getItem('userRole') || '').trim();
    // Fall back to JWT payload so the Reports tab shows immediately on load
    return stored || (localStorage.getItem('idToken') ? jwtRole(localStorage.getItem('idToken')) : '');
  });

  const isAdmin = userRole === 'ADMIN';

  // Listen for storage changes (from other tabs/windows or custom events)
  useEffect(() => {
    function handleStorageChange(e) {
      if (e.key === 'idToken' || e.type === 'storage-update') {
        const newToken = localStorage.getItem('idToken');
        setToken(newToken);
        if (!newToken) {
          // User signed out
          setUserRole('');
          setUserName('');
          setUserEmail('');
        }
      }
    }

    // Listen for storage events from other tabs
    window.addEventListener('storage', handleStorageChange);
    // Listen for custom event from same tab
    window.addEventListener('storage-update', handleStorageChange);

    return () => {
      window.removeEventListener('storage', handleStorageChange);
      window.removeEventListener('storage-update', handleStorageChange);
    };
  }, []);

  useEffect(() => {
    if (!token) return;
    let cancelled = false;
    fetch(`${BASE_URL}/api/v1/auth/me`, {
      headers: { Authorization: `Bearer ${token}` },
    })
      .then((res) => (res.ok ? res.json() : null))
      .then((me) => {
        if (!me || cancelled) return;
        const role = (me.role || '').trim();
        const name =
          me.userName ||
          [me.firstName, me.lastName].filter(Boolean).join(' ') ||
          localStorage.getItem('userName') ||
          '';
        const email = me.email || localStorage.getItem('userEmail') || '';
        if (role) localStorage.setItem('userRole', role);
        if (name) localStorage.setItem('userName', name);
        if (email) localStorage.setItem('userEmail', email);
        if (me.userId) localStorage.setItem('userId', me.userId);
        setUserRole(role);
        setUserName(name);
        setUserEmail(email);
      })
      .catch(() => {});
    return () => {
      cancelled = true;
    };
  }, [token]);

  /** Header chip next to avatar — matches Sprint US_3: TA vs tourist */
  const headerRoleLabel =
    userRole === 'TRAVEL_AGENT'
      ? 'Travel agent'
      : isAdmin
        ? 'Admin'
        : 'Tourist';

  /** Dropdown first line: tourists show "(Tourist)"; travel agents show name only (role in header) */
  const dropdownNameLine =
    userRole === 'TRAVEL_AGENT'
      ? userName
      : isAdmin
        ? `${userName} (Admin)`
        : `${userName} (Tourist)`;

  useEffect(() => {
    function handleOutside(e) {
      if (dropdownRef.current && !dropdownRef.current.contains(e.target)) {
        setShowDropdown(false);
      }
    }
    document.addEventListener('mousedown', handleOutside);
    return () => document.removeEventListener('mousedown', handleOutside);
  }, []);

  function handleSignOut() {
    localStorage.removeItem('idToken');
    localStorage.removeItem('userRole');
    localStorage.removeItem('userName');
    localStorage.removeItem('userEmail');
    localStorage.removeItem('userId');
    setUserRole('');
    setUserName('');
    setUserEmail('');
    setShowDropdown(false);
    navigate('/login');
  }

  return (
    <header className="bg-white shadow-sm">
      <div className="max-w-6xl mx-auto px-6 py-4 grid grid-cols-3 items-center">
        {/* Logo */}
        <div className="flex items-center gap-2 cursor-pointer" onClick={() => navigate('/')}>
          <svg className="w-7 h-7" viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M19 36V18H16V36M25.5 36V18H22.5V36M32 36V18H29V36M34.06 12C36.22 12 38 13.76 38 16V38C38 40.26 36.22 42 34.06 42C34.06 43.16 33.12 44 32 44C31 44 30 43.16 30 42H18C18 43.16 17 44 16 44C14.88 44 13.94 43.16 13.94 42C11.78 42 9.99998 40.26 9.99998 38V16C9.99998 13.76 11.78 12 13.94 12H18V6C18 4.84 18.92 4 20 4H28C29.08 4 30 4.84 30 6V12M21 7V12H27V7M34.06 38V16H13.94V38" fill="#027EAC"/>
          </svg>
          <span className="font-bold text-[#027EAC] text-lg">Travel Agency</span>
        </div>

        {/* Tabs */}
        <nav className="flex gap-6 justify-center">
          <button
            onClick={() => navigate('/tours')}
            className={`text-sm font-bold pb-0.5 transition-colors ${
              activePage === 'all-tours'
                ? 'text-[#027EAC] border-b-2 border-[#027EAC]'
                : 'text-gray-600 hover:text-[#027EAC]'
            }`}
          >
            All tours
          </button>
          {isLoggedIn && (
            <button
              onClick={() => navigate('/my-tours')}
              className={`text-sm font-bold pb-0.5 transition-colors ${
                activePage === 'my-tours' || activePage === 'bookings'
                  ? 'text-[#027EAC] border-b-2 border-[#027EAC]'
                  : 'text-gray-600 hover:text-[#027EAC]'
              }`}
            >
              {userRole === 'TRAVEL_AGENT' ? 'Bookings' : 'My tours'}
            </button>
          )}
          {isLoggedIn && isAdmin && (
            <button
              onClick={() => navigate('/admin')}
              className={`text-sm font-bold pb-0.5 transition-colors ${
                activePage === 'admin'
                  ? 'text-[#027EAC] border-b-2 border-[#027EAC]'
                  : 'text-gray-600 hover:text-[#027EAC]'
              }`}
            >
              Admin Dashboard
            </button>
          )}
        </nav>

        {/* Right side */}
        <div className="flex justify-end">
          {isLoggedIn ? (
            <div className="relative" ref={dropdownRef}>
              <button
                type="button"
                onClick={() => setShowDropdown((v) => !v)}
                className="flex items-center gap-2 text-gray-600 hover:text-[#027EAC] transition-colors"
              >
                <span className="text-sm font-semibold text--800 max-w-[140px] sm:max-w-[200px] truncate">
                  {headerRoleLabel}
                </span>
                <svg viewBox="0 0 24 24" className="w-6 h-6 flex-shrink-0" fill="none" stroke="currentColor" strokeWidth="1.5">
                  <circle cx="12" cy="12" r="10" />
                  <circle cx="12" cy="10" r="3" />
                  <path d="M6.168 18.849A4 4 0 0 1 10 16h4a4 4 0 0 1 3.834 2.855" />
                </svg>
              </button>

              {showDropdown && (
                <div className="absolute right-0 mt-2 w-56 bg-white rounded-xl shadow-lg border border-gray-100 z-50 py-2">
                  {/* User info */}
                  <div className="px-4 py-3 border-b border-gray-100">
                    <p className="text-sm font-extrabold text-[#0B3857]">{dropdownNameLine}</p>
                    <p className="text-xs text-gray-500 mt-0.5">{userEmail}</p>
                  </div>

                  {/* Menu items */}
                  <button
                    onClick={() => { setShowDropdown(false); navigate('/profile'); }}
                    className="w-full flex items-center gap-3 px-4 py-2.5 text-sm font-extrabold text-gray-700 hover:bg-gray-50 transition-colors"
                  >
                  <img src={userIcon} className="w-4 h-4" />
                    My Profile
                  </button>

                  <button
                    onClick={handleSignOut}
                    className="w-full flex items-center gap-3 px-4 py-2.5 text-sm font-extrabold text-gray-700 hover:bg-gray-50 transition-colors"
                  >
                  <img src={logOutIcon} className="w-4 h-4" />
                    Sign Out
                  </button>
                </div>
              )}
            </div>
          ) : (
            <button
              onClick={() => navigate('/login')}
              className="border border-[#027EAC] text-[#027EAC] px-4 py-1.5 rounded-lg text-sm font-medium hover:bg-[#027EAC] hover:text-white transition-colors"
            >
              Sign in
            </button>
          )}
        </div>
      </div>
    </header>
  );
}
