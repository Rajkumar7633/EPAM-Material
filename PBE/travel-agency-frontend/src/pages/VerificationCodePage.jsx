import { useState, useEffect, useContext } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { ToastContext } from '../contexts/ToastContext';
import signupImage from '../assets/signup.png';

const BASE_URL = import.meta.env.VITE_BACKEND_URL || 'http://localhost:8080';
const RESEND_COOLDOWN = 60;

export default function VerificationCodePage() {
  const navigate = useNavigate();
  const { showToast } = useContext(ToastContext);

  const email   = localStorage.getItem('pendingEmail') || '';
  const devCode = sessionStorage.getItem('devCode') || '';

  const [code, setCode]           = useState('');
  const [loading, setLoading]     = useState(false);
  const [error, setError]         = useState('');
  const [countdown, setCountdown] = useState(RESEND_COOLDOWN);
  const [resending, setResending] = useState(false);

  useEffect(() => {
    if (countdown <= 0) return;
    const id = setTimeout(() => setCountdown(c => c - 1), 1000);
    return () => clearTimeout(id);
  }, [countdown]);

  useEffect(() => {
    if (!email) navigate('/register', { replace: true });
  }, [email, navigate]);

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');
    if (!/^\d{6}$/.test(code.trim())) {
      setError('Please enter the 6-digit code from your email.');
      return;
    }
    setLoading(true);
    try {
      const res = await fetch(`${BASE_URL}/api/v1/auth/register/verify-code`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email, code: code.trim() }),
      });
      const data = await res.json().catch(() => ({}));
      if (!res.ok) throw new Error(data.message || `Error ${res.status}`);

      localStorage.setItem('registrationToken', data.verificationToken);
      sessionStorage.removeItem('devCode');
      navigate('/register/complete');
    } catch (err) {
      setError(err.message || 'Verification failed. Please try again.');
    } finally {
      setLoading(false);
    }
  }

  async function handleResend() {
    if (countdown > 0 || resending) return;
    setResending(true);
    setError('');
    try {
      await fetch(`${BASE_URL}/api/v1/auth/register/resend-code`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email }),
      });
      setCountdown(RESEND_COOLDOWN);
      setCode('');
      showToast({ title: 'Code resent', message: 'A new verification code has been sent to your email.', duration: 5000 });
    } catch {
      showToast({ type: 'error', title: 'Failed to resend', message: 'Could not resend code. Please try again.', duration: 4000 });
    } finally {
      setResending(false);
    }
  }

  function maskEmail(e) {
    if (!e || !e.includes('@')) return e;
    const [local, domain] = e.split('@');
    if (local.length <= 2) return local[0] + '***@' + domain;
    return local[0] + '***' + local[local.length - 1] + '@' + domain;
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
                  <div className="w-6 h-6 rounded-full bg-green-500 flex items-center justify-center text-white text-xs font-bold">✓</div>
                  <span className="text-xs text-gray-400">Your info</span>
                </div>
                <div className="w-6 h-px bg-gray-300" />
                <div className="flex items-center gap-1">
                  <div className="w-6 h-6 rounded-full bg-[#027EAC] flex items-center justify-center text-white text-xs font-bold">2</div>
                  <span className="text-xs text-[#027EAC] font-semibold">Verify email</span>
                </div>
                <div className="w-6 h-px bg-gray-300" />
                <div className="flex items-center gap-1">
                  <div className="w-6 h-6 rounded-full bg-gray-200 flex items-center justify-center text-gray-500 text-xs font-bold">3</div>
                  <span className="text-xs text-gray-400">Set password</span>
                </div>
              </div>

            {/* Form content – centered in remaining space */}
            <div className="flex-1 flex flex-col justify-center w-full">
              <p className="text-xs text-gray-400 tracking-wider uppercase mb-1">Step 2 of 3</p>
              <h1 className="text-xl md:text-2xl font-extrabold text-[#1a365d] mb-2">Enter verification code</h1>
              <p className="text-sm text-gray-600 mb-4">
                We sent a 6-digit code to <strong>{maskEmail(email)}</strong>. Enter it below to continue.
              </p>

              {/* Dev-mode banner */}
              {devCode && (
                <div className="mb-4 p-3 rounded-lg bg-amber-50 border border-amber-300 text-amber-800 text-sm">
                  <p className="font-bold mb-0.5">⚠ Dev mode — email not sent</p>
                  <p className="text-xs mb-1">Gmail credentials are invalid. Your one-time code is:</p>
                  <p className="text-2xl font-black tracking-[0.3em] text-center py-1">{devCode}</p>
                  <p className="text-[10px] text-amber-600 text-center">Update <code>spring.mail.password</code> in application-local.properties to fix email</p>
                </div>
              )}

              <form onSubmit={handleSubmit} className="space-y-4">
                <div>
                  <label htmlFor="code" className="block text-sm font-bold text-[#1a365d] mb-1">Verification code</label>
                  <input
                    type="text"
                    id="code"
                    inputMode="numeric"
                    maxLength={6}
                    placeholder="Enter 6-digit code"
                    value={code}
                    onChange={e => setCode(e.target.value.replace(/\D/g, '').slice(0, 6))}
                    className="w-full border border-gray-200 rounded-lg px-4 py-2.5 focus:outline-none focus:border-[#7ab7cb] focus:ring-1 focus:ring-[#7ab7cb] text-lg font-bold text-[#1a365d] tracking-[0.4em] placeholder-gray-300 placeholder:text-sm placeholder:font-normal placeholder:tracking-normal"
                  />
                  {error && <p className="text-[11px] text-red-600 mt-1">{error}</p>}
                </div>

                <p className="text-xs text-gray-500">
                  Didn't receive it?{' '}
                  {countdown > 0 ? (
                    <span className="text-gray-400">Resend in {countdown}s</span>
                  ) : (
                    <button type="button" onClick={handleResend} disabled={resending}
                      className="text-[#027EAC] font-semibold underline cursor-pointer disabled:opacity-50">
                      {resending ? 'Sending...' : 'Resend code'}
                    </button>
                  )}
                </p>

                <div className="pt-1">
                  <button
                    type="submit"
                    disabled={loading || code.length !== 6}
                    className={`w-full text-white font-bold py-2 rounded-lg transition-colors text-sm ${
                      loading || code.length !== 6 ? 'bg-[#7CBAD1] cursor-not-allowed' : 'bg-[#027EAC] hover:bg-[#02688f] cursor-pointer'
                    }`}
                  >
                    {loading ? 'Verifying...' : 'Continue'}
                  </button>
                </div>
              </form>

              <p className="text-xs text-gray-500 mt-4">
                Wrong email?{' '}
                <Link to="/register" onClick={() => { localStorage.removeItem('pendingEmail'); sessionStorage.removeItem('devCode'); }}
                  className="text-[#027EAC] font-semibold underline">
                  Start over
                </Link>
              </p>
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
