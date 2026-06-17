import React, { useState, useContext, useEffect } from 'react';
import { Link, useNavigate, useLocation } from 'react-router-dom';
import { ToastContext } from '../contexts/ToastContext';
import signupImage from '../assets/signup.png';

export default function Login() {
  const navigate = useNavigate();
  const location = useLocation();
  const { showToast } = useContext(ToastContext);

  useEffect(() => {
    const toast = location.state?.toast;
    if (toast) {
      showToast({ title: toast.title, message: toast.message });
      window.history.replaceState({}, '');
    }
  }, []);

  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [touchedEmail, setTouchedEmail] = useState(false);

  // Pre-fill email if coming from registration or another page that passes it
  useEffect(() => {
    const prefill = location.state?.prefillEmail;
    if (prefill) {
      setEmail(prefill);
      setTouchedEmail(false);
      window.history.replaceState({}, '');
    }
  }, []);
  const [touchedPassword, setTouchedPassword] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [credentialsError, setCredentialsError] = useState(false);

  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  const emailValid = email && emailRegex.test(email);
  const passwordValid = password && password.length > 0;

  const CREDENTIALS_ERROR_MESSAGE = 'Incorrect email or password. Try again or create an account';

  const BASE_URL = import.meta.env.VITE_BACKEND_URL || 'http://localhost:8080';
  const SIGNIN_URL = `${BASE_URL}/api/v1/auth/sign-in`;

  function handleGoogleLogin() {
    window.location.href = `${BASE_URL}/api/v1/oauth2/authorization/google`;
  }

  const isDisabled = loading || !email || !password;

  async function handleSubmit(e) {
    e.preventDefault();
    setError(null);
    setCredentialsError(false);
    setTouchedEmail(true);
    setTouchedPassword(true);

    if (!emailValid || !passwordValid) {
      return;
    }

    setLoading(true);
    try {
      const res = await fetch(SIGNIN_URL, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email, password }),
      });

      if (!res.ok) {
        if (res.status === 401 || res.status === 403 || res.status === 400 || res.status === 404) {
          setCredentialsError(true);
          return;
        }
        const data = await res.json().catch(() => ({}));
        throw new Error(data.message || `Request failed with status ${res.status}`);
      }

      const data = await res.json();
      localStorage.setItem('idToken', data.idToken);
      localStorage.setItem('userRole', data.role || '');
      localStorage.setItem('userName', data.userName || '');
      localStorage.setItem('userEmail', data.email || '');

      // Fetch userId from /auth/me
      try {
        const meRes = await fetch(`${BASE_URL}/api/v1/auth/me`, {
          headers: { Authorization: `Bearer ${data.idToken}` },
        });
        if (meRes.ok) {
          const meData = await meRes.json();
          if (meData.userId) localStorage.setItem('userId', meData.userId);
        }
      } catch {
        // non-critical, continue
      }

      // Notify other components that storage has been updated
      window.dispatchEvent(new Event('storage-update'));

      if (data.mustChangePassword) {
        showToast({
          title: 'Temporary password accepted',
          message: 'Please set a new password to continue.',
          duration: 5000,
        });
        navigate('/set-password', { replace: true });
        return;
      }

      showToast({
        title: 'Welcome back',
        message: `Signed in as ${data.userName || data.email}.`,
        duration: 4000,
      });
      navigate('/tours');
    } catch (err) {
      setError(err.message || 'Sign in failed');
    } finally {
      setLoading(false);
    }
  }

  return (
    <>
      <style>
        {`
          @import url('https://fonts.googleapis.com/css2?family=Nunito:wght@400;600;700;800;900&display=swap');

          body {
            font-family: 'Nunito', sans-serif;
            background-color: #ffffffff;
          }
        `}
      </style>

      <div className="min-h-screen flex items-center justify-center p-2 md:p-3 lg:p-4">
        <div className="w-full max-w-[960px] flex flex-col lg:flex-row gap-3 lg:gap-4">

          {/* Left Panel - Form */}
          <div className="w-full lg:w-1/2 bg-white rounded-[2rem] p-4 md:p-5 lg:p-6 shadow-2xl shadow-[#73d3f6] flex flex-col justify-center min-h-[500px] lg:h-[650px]">
            <div className="w-full">
              <p className="text-xs text-gray-400 tracking-wider uppercase mb-1">
                Welcome back
              </p>
              <h1 className="text-xl md:text-2xl font-extrabold text-[#1a365d] mb-6">
                Sign in to your account
              </h1>

              <form className="space-y-4" onSubmit={handleSubmit}>
                {/* Email */}
                <div>
                  <label htmlFor="email" className="block text-sm font-bold text-[#1a365d] mb-1">
                    Email
                  </label>
                  <input
                    type="email"
                    id="email"
                    placeholder="Enter your email"
                    value={email}
                    onChange={(e) => { setEmail(e.target.value); if (credentialsError) setCredentialsError(false); }}
                    onBlur={() => setTouchedEmail(true)}
                    aria-invalid={(!emailValid && touchedEmail) || credentialsError}
                    className="w-full border border-gray-200 rounded-lg px-4 py-2.5 focus:outline-none focus:border-[#7ab7cb] focus:ring-1 focus:ring-[#7ab7cb] text-sm text-gray-700 placeholder-gray-300"
                  />
                  {credentialsError ? (
                    <p className="text-[11px] text-red-600 mt-1">{CREDENTIALS_ERROR_MESSAGE}</p>
                  ) : !emailValid && touchedEmail ? (
                    <p className="text-[11px] text-red-600 mt-1">Invalid email address. Please ensure it follows the format: username@domain.com</p>
                  ) : (
                    <p className="text-[11px] text-gray-400 mt-1">e.g. username@domain.com</p>
                  )}
                </div>

                {/* Password */}
                <div>
                  <label htmlFor="password" className="block text-sm font-bold text-[#1a365d] mb-1">
                    Password
                  </label>
                  <input
                    type="password"
                    id="password"
                    placeholder="Enter your password"
                    value={password}
                    onChange={(e) => { setPassword(e.target.value); if (credentialsError) setCredentialsError(false); }}
                    onBlur={() => setTouchedPassword(true)}
                    aria-invalid={(!passwordValid && touchedPassword) || credentialsError}
                    className="w-full border border-gray-200 rounded-lg px-4 py-2.5 focus:outline-none focus:border-[#7ab7cb] focus:ring-1 focus:ring-[#7ab7cb] text-sm text-gray-700 placeholder-gray-300"
                  />
                  {credentialsError ? (
                    <p className="text-[11px] text-red-600 mt-1">{CREDENTIALS_ERROR_MESSAGE}</p>
                  ) : !passwordValid && touchedPassword ? (
                    <p className="text-[11px] text-red-600 mt-1">Password is required.</p>
                  ) : (
                    <div className="mt-1.5">
                      <Link to="/forgot-password" className="text-xs text-[#027EAC] font-semibold hover:underline">
                        Forgot password?
                      </Link>
                    </div>
                  )}
                </div>

                {/* Error */}
                {error && (
                  <p className="text-sm text-red-500">{error}</p>
                )}

                {/* Submit Button */}
                <div className="pt-1">
                  <button
                    type="submit"
                    disabled={isDisabled}
                    aria-disabled={isDisabled}
                    className={`w-full text-white font-bold py-2 rounded-lg transition-colors text-sm ${isDisabled ? 'bg-[#7CBAD1] cursor-not-allowed' : 'bg-[#027EAC] hover:bg-[#02688f]'}`}
                  >
                    {loading ? 'Signing in...' : 'Sign in'}
                  </button>
                </div>

                {/* Divider */}
                <div className="relative my-1">
                  <div className="absolute inset-0 flex items-center">
                    <div className="w-full border-t border-gray-200" />
                  </div>
                  <div className="relative flex justify-center text-xs">
                    <span className="bg-white px-3 text-gray-400 font-medium">or continue with</span>
                  </div>
                </div>

                {/* Google Login */}
                <button
                  type="button"
                  onClick={handleGoogleLogin}
                  className="w-full flex items-center justify-center gap-3 border border-gray-200 rounded-lg px-4 py-2.5 bg-white hover:bg-gray-50 transition-colors text-sm font-semibold text-gray-700 shadow-sm cursor-pointer"
                >
                  <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" width="18" height="18" aria-hidden="true">
                    <path fill="#4285F4" d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92c-.26 1.37-1.04 2.53-2.21 3.31v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.09z"/>
                    <path fill="#34A853" d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z"/>
                    <path fill="#FBBC05" d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.07H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.93l3.66-2.84z"/>
                    <path fill="#EA4335" d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.07l3.66 2.84c.87-2.6 3.3-4.53 6.16-4.53z"/>
                  </svg>
                  Sign in with Google
                </button>

                {/* Footer Link */}
                <p className="text-xs text-gray-500 mt-2">
                  Don't have an account?{' '}
                  <Link to="/register" className="text-[#027EAC] font-semibold underline">
                    Create an account
                  </Link>
                </p>
              </form>
            </div>
          </div>

          {/* Right Panel - Image */}
          <div className="w-full lg:w-1/2 rounded-[2rem] shadow-2xl shadow-[#027EAC33] overflow-hidden relative min-h-[400px] lg:h-[650px]">
            <img
              src={signupImage}
              alt="Tropical Beach"
              className="absolute inset-0 w-full h-full object-cover object-center shadow-2xl shadow-[#027EAC33] "
            />
            <div className="absolute inset-0 bg-gradient-to-t from-black/5 to-transparent"></div>
          </div>

        </div>
      </div>
    </>
  );
}
