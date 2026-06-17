import React, { useState, useContext, useRef } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import ReCAPTCHA from 'react-google-recaptcha';
import { ToastContext } from '../contexts/ToastContext';
import signupImage from '../assets/signup.png';

const BASE_URL = import.meta.env.VITE_BACKEND_URL || 'http://localhost:8080';

export default function Signup() {
  const navigate = useNavigate();
  const { showToast } = useContext(ToastContext);

  const [firstName, setFirstName] = useState('');
  const [lastName, setLastName] = useState('');
  const [email, setEmail] = useState('');
  const [captchaToken, setCaptchaToken] = useState(null);
  const recaptchaRef = useRef(null);
  const [loading, setLoading] = useState(false);

  const [touchedFirstName, setTouchedFirstName] = useState(false);
  const [touchedLastName, setTouchedLastName] = useState(false);
  const [touchedEmail, setTouchedEmail] = useState(false);

  const nameRegex = /^[\p{L} .'-]+$/u;
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

  const firstNameValid = firstName.length > 0 && firstName.length <= 120 && nameRegex.test(firstName);
  const lastNameValid  = lastName.length > 0  && lastName.length <= 120  && nameRegex.test(lastName);
  const emailValid     = emailRegex.test(email);
  const formValid      = firstNameValid && lastNameValid && emailValid && !!captchaToken;

  function handleGoogleSignUp() {
    window.location.href = `${BASE_URL}/api/v1/oauth2/authorization/google`;
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setTouchedFirstName(true);
    setTouchedLastName(true);
    setTouchedEmail(true);
    if (!formValid) return;

    setLoading(true);
    try {
      const res = await fetch(`${BASE_URL}/api/v1/auth/register/initiate`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ firstName, lastName, email, captchaToken }),
      });
      const data = await res.json().catch(() => ({}));
      if (!res.ok) throw new Error(data.message || `Error ${res.status}`);

      localStorage.setItem('pendingEmail', email);
      if (data.devCode) {
        sessionStorage.setItem('devCode', data.devCode);
      } else {
        sessionStorage.removeItem('devCode');
      }
      showToast({
        title: data.devCode ? '⚠ Dev mode: Email failed' : 'Check your inbox',
        message: data.devCode
          ? `Email not sent. Code: ${data.devCode} — it also appears on the next page.`
          : `A 6-digit verification code has been sent to ${data.maskedEmail}.`,
        duration: data.devCode ? 15000 : 6000,
      });
      navigate('/auth/verify');
    } catch (err) {
      setCaptchaToken(null);
      recaptchaRef.current?.reset();
      showToast({
        type: 'error',
        title: 'Registration failed',
        message: err.message || 'Something went wrong. Please try again.',
        duration: 5000,
      });
    } finally {
      setLoading(false);
    }
  }

  return (
    <>
      <style>{`
        @import url('https://fonts.googleapis.com/css2?family=Nunito:wght@400;600;700;800;900&display=swap');
        body { font-family: 'Nunito', sans-serif; background-color: #ffffff; }
      `}</style>

      <div className="min-h-screen flex items-center justify-center p-2 md:p-3 lg:p-4">
        <div className="w-full max-w-[960px] flex flex-col lg:flex-row gap-3 lg:gap-4">

          {/* Left Panel – Form */}
          <div className="w-full lg:w-1/2 bg-white rounded-[2rem] p-4 md:p-5 lg:p-6 shadow-2xl shadow-[#027EAC33] flex flex-col min-h-[500px] lg:h-[650px]">
            {/* Step indicator – pinned top */}
            <div className="flex items-center gap-2 mb-2">
                <div className="flex items-center gap-1">
                  <div className="w-6 h-6 rounded-full bg-[#027EAC] flex items-center justify-center text-white text-xs font-bold">1</div>
                  <span className="text-xs text-[#027EAC] font-semibold">Your info</span>
                </div>
                <div className="w-6 h-px bg-gray-300" />
                <div className="flex items-center gap-1">
                  <div className="w-6 h-6 rounded-full bg-gray-200 flex items-center justify-center text-gray-500 text-xs font-bold">2</div>
                  <span className="text-xs text-gray-400">Verify email</span>
                </div>
                <div className="w-6 h-px bg-gray-300" />
                <div className="flex items-center gap-1">
                  <div className="w-6 h-6 rounded-full bg-gray-200 flex items-center justify-center text-gray-500 text-xs font-bold">3</div>
                  <span className="text-xs text-gray-400">Set password</span>
                </div>
              </div>

            {/* Form content – centered in remaining space */}
            <div className="flex-1 flex flex-col justify-center w-full">
              <p className="text-xs text-gray-400 tracking-wider uppercase mb-1">Let's get you started</p>
              <h1 className="text-xl md:text-2xl font-extrabold text-[#1a365d] mb-1">Create an account</h1>
              <p className="text-xs text-gray-500 mb-4">Enter your name and email — we'll send you a verification code.</p>

              <form className="space-y-3" onSubmit={handleSubmit}>
                {/* Name row */}
                <div className="flex flex-col sm:flex-row gap-3">
                  <div className="flex-1">
                    <label htmlFor="firstName" className="block text-sm font-bold text-[#1a365d] mb-1">First name</label>
                    <input
                      type="text" id="firstName" placeholder="e.g. Johnson"
                      value={firstName}
                      onChange={e => setFirstName(e.target.value)}
                      onBlur={() => setTouchedFirstName(true)}
                      className="w-full border border-gray-200 rounded-lg px-4 py-2.5 focus:outline-none focus:border-[#7ab7cb] focus:ring-1 focus:ring-[#7ab7cb] text-sm text-gray-700 placeholder-gray-300"
                    />
                    {!firstNameValid && touchedFirstName && (
                      <p className="text-[11px] text-red-600 mt-1">Letters, spaces, hyphens, apostrophes only. Max 120 chars.</p>
                    )}
                  </div>
                  <div className="flex-1">
                    <label htmlFor="lastName" className="block text-sm font-bold text-[#1a365d] mb-1">Last name</label>
                    <input
                      type="text" id="lastName" placeholder="e.g. Doe"
                      value={lastName}
                      onChange={e => setLastName(e.target.value)}
                      onBlur={() => setTouchedLastName(true)}
                      className="w-full border border-gray-200 rounded-lg px-4 py-2.5 focus:outline-none focus:border-[#7ab7cb] focus:ring-1 focus:ring-[#7ab7cb] text-sm text-gray-700 placeholder-gray-300"
                    />
                    {!lastNameValid && touchedLastName && (
                      <p className="text-[11px] text-red-600 mt-1">Letters, spaces, hyphens, apostrophes only. Max 120 chars.</p>
                    )}
                  </div>
                </div>

                {/* Email */}
                <div>
                  <label htmlFor="email" className="block text-sm font-bold text-[#1a365d] mb-1">Email</label>
                  <input
                    type="email" id="email" placeholder="username@domain.com"
                    value={email}
                    onChange={e => setEmail(e.target.value)}
                    onBlur={() => setTouchedEmail(true)}
                    className="w-full border border-gray-200 rounded-lg px-4 py-2.5 focus:outline-none focus:border-[#7ab7cb] focus:ring-1 focus:ring-[#7ab7cb] text-sm text-gray-700 placeholder-gray-300"
                  />
                  {!emailValid && touchedEmail && (
                    <p className="text-[11px] text-red-600 mt-1">Please enter a valid email address.</p>
                  )}
                </div>

                {/* CAPTCHA */}
                <div>
                  <ReCAPTCHA
                    ref={recaptchaRef}
                    sitekey={import.meta.env.VITE_RECAPTCHA_SITE_KEY || '6LfWp_4sAAAAAKKdmT_blJ3_uwLB4mBPKCNYmcLU'}
                    onChange={token => setCaptchaToken(token)}
                    onExpired={() => setCaptchaToken(null)}
                  />
                </div>

                {/* Submit */}
                <div className="pt-1">
                  <button
                    type="submit"
                    disabled={loading || !formValid}
                    className={`w-full text-white font-bold py-2 rounded-lg transition-colors text-sm ${
                      loading || !formValid ? 'bg-[#7CBAD1] cursor-not-allowed' : 'bg-[#027EAC] hover:bg-[#02688f] cursor-pointer'
                    }`}
                  >
                    {loading ? 'Sending code...' : 'Send verification code'}
                  </button>
                </div>

                {/* Divider */}
                <div className="relative my-1">
                  <div className="absolute inset-0 flex items-center"><div className="w-full border-t border-gray-200" /></div>
                  <div className="relative flex justify-center text-xs">
                    <span className="bg-white px-3 text-gray-400 font-medium">or continue with</span>
                  </div>
                </div>

                {/* Google */}
                <button
                  type="button"
                  onClick={handleGoogleSignUp}
                  className="w-full flex items-center justify-center gap-3 border border-gray-200 rounded-lg px-4 py-2.5 bg-white hover:bg-gray-50 transition-colors text-sm font-semibold text-gray-700 shadow-sm cursor-pointer"
                >
                  <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" width="18" height="18" aria-hidden="true">
                    <path fill="#4285F4" d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92c-.26 1.37-1.04 2.53-2.21 3.31v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.09z"/>
                    <path fill="#34A853" d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z"/>
                    <path fill="#FBBC05" d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.07H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.93l3.66-2.84z"/>
                    <path fill="#EA4335" d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.07l3.66 2.84c.87-2.6 3.3-4.53 6.16-4.53z"/>
                  </svg>
                  Sign up with Google
                </button>

                <p className="text-xs text-gray-500">
                  Already have an account?{' '}
                  <Link to="/login" className="text-[#027EAC] font-semibold underline">Sign in</Link>
                </p>
              </form>
            </div>
          </div>

          {/* Right Panel – Image (same as Login) */}
          <div className="w-full lg:w-1/2 rounded-[2rem] shadow-2xl shadow-[#027EAC33] overflow-hidden relative min-h-[400px] lg:h-[650px]">
            <img src={signupImage} alt="Travel destination" className="absolute inset-0 w-full h-full object-cover object-center" />
            <div className="absolute inset-0 bg-gradient-to-t from-black/5 to-transparent" />
          </div>

        </div>
      </div>
    </>
  );
}