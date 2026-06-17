import React, { useEffect, useState, useContext } from 'react';
import { useNavigate } from 'react-router-dom';
import { ToastContext } from '../contexts/ToastContext';

export default function Dashboard() {
  const navigate = useNavigate();
  const { showToast } = useContext(ToastContext);
  const [profile, setProfile] = useState(null);
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(true);

  const BASE_URL = import.meta.env.VITE_BACKEND_URL || 'http://localhost:8080';

  useEffect(() => {
    const token = localStorage.getItem('idToken');
    if (!token) {
      navigate('/login', { replace: true });
      return;
    }

    (async () => {
      try {
        const res = await fetch(`${BASE_URL}/api/v1/auth/me`, {
          headers: { Authorization: `Bearer ${token}` },
        });
        if (res.status === 401 || res.status === 403) {
          localStorage.removeItem('idToken');
          localStorage.removeItem('userRole');
          localStorage.removeItem('userName');
          localStorage.removeItem('userEmail');
          navigate('/login', { replace: true });
          return;
        }
        if (!res.ok) {
          throw new Error(`Failed to load profile (${res.status})`);
        }
        const data = await res.json();
        setProfile(data);
      } catch (err) {
        setError(err.message || 'Failed to load profile');
      } finally {
        setLoading(false);
      }
    })();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  function handleLogout() {
    localStorage.removeItem('idToken');
    localStorage.removeItem('userRole');
    localStorage.removeItem('userName');
    localStorage.removeItem('userEmail');
    showToast({ title: 'Logged out', message: 'You have been signed out.', duration: 3000 });
    navigate('/login', { replace: true });
  }

  return (
    <>
      <style>
        {`
          @import url('https://fonts.googleapis.com/css2?family=Nunito:wght@400;600;700;800;900&display=swap');
          body { font-family: 'Nunito', sans-serif; background-color: #f8fafc; }
        `}
      </style>

      <div className="min-h-screen flex items-center justify-center p-4">
        <div className="w-full max-w-[640px] bg-white rounded-[2rem] p-8 shadow-2xl shadow-[#73d3f6]">
          <p className="text-xs text-gray-400 tracking-wider uppercase mb-1">Dashboard</p>
          <h1 className="text-2xl font-extrabold text-[#1a365d] mb-6">
            Welcome{profile?.userName ? `, ${profile.userName}` : ''}
          </h1>

          {loading && <p className="text-sm text-gray-500">Loading profile...</p>}

          {error && <p className="text-sm text-red-500">{error}</p>}

          {profile && (
            <div className="space-y-2 text-sm text-gray-700 mb-6">
              <p><span className="font-bold text-[#1a365d]">Name:</span> {profile.userName}</p>
              <p><span className="font-bold text-[#1a365d]">Email:</span> {profile.email}</p>
              <p><span className="font-bold text-[#1a365d]">Role:</span> {profile.role}</p>
            </div>
          )}

          <button
            type="button"
            onClick={handleLogout}
            className="w-full bg-[#027EAC] hover:bg-[#02688f] text-white font-bold py-2 rounded-lg transition-colors text-sm"
          >
            Log out
          </button>
        </div>
      </div>
    </>
  );
}
