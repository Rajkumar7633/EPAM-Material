import { useEffect, useContext } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { ToastContext } from '../contexts/ToastContext';

export default function OAuth2CallbackPage() {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const { showToast } = useContext(ToastContext);

  useEffect(() => {
    const token = searchParams.get('token');
    const refreshToken = searchParams.get('refreshToken');
    const role = searchParams.get('role');
    const userName = searchParams.get('userName');
    const email = searchParams.get('email');
    const error = searchParams.get('error');

    if (error) {
      showToast({
        type: 'error',
        title: 'Social login failed',
        message: decodeURIComponent(error),
        duration: 5000,
      });
      navigate('/login', { replace: true });
      return;
    }

    if (!token) {
      navigate('/login', { replace: true });
      return;
    }

    localStorage.setItem('idToken', token);
    localStorage.setItem('userRole', role || '');
    localStorage.setItem('userName', userName || '');
    localStorage.setItem('userEmail', email || '');
    if (refreshToken) localStorage.setItem('refreshToken', refreshToken);

    const BASE_URL = import.meta.env.VITE_BACKEND_URL || 'http://localhost:8080';
    fetch(`${BASE_URL}/api/v1/auth/me`, {
      headers: { Authorization: `Bearer ${token}` },
    })
      .then(res => (res.ok ? res.json() : null))
      .then(data => { if (data?.userId) localStorage.setItem('userId', data.userId); })
      .catch(() => {});

    window.dispatchEvent(new Event('storage-update'));

    showToast({
      title: 'Welcome',
      message: `Signed in as ${userName || email}.`,
      duration: 4000,
    });

    navigate('/tours', { replace: true });
  }, []);

  return (
    <div className="min-h-screen flex items-center justify-center">
      <p className="text-gray-500 text-sm">Completing sign in...</p>
    </div>
  );
}
