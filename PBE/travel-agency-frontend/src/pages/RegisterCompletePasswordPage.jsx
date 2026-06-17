import { useState, useEffect, useRef, useContext } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { ToastContext } from '../contexts/ToastContext';
import signupImage from '../assets/signup.png';

const BASE_URL = import.meta.env.VITE_BACKEND_URL || 'http://localhost:8080';

function passwordRules(pw) {
  return {
    hasUpper:   /[A-Z]/.test(pw),
    hasLower:   /[a-z]/.test(pw),
    hasNumber:  /[0-9]/.test(pw),
    hasSpecial: /[^A-Za-z0-9]/.test(pw),
    hasLength:  pw.length >= 8 && pw.length <= 128,
  };
}

export default function RegisterCompletePasswordPage() {
  const navigate = useNavigate();
  const { showToast } = useContext(ToastContext);

  const [password, setPassword]       = useState('');
  const [confirmPassword, setConfirm] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [touched, setTouched]           = useState(false);
  const [touchedConfirm, setTouchedConfirm] = useState(false);
  const [loading, setLoading]           = useState(false);
  const [error, setError]               = useState('');

  const verificationToken = localStorage.getItem('registrationToken') || '';
  const justCompleted = useRef(false);

  // Guard – if no token AND we haven't just finished, send back to verify page
  useEffect(() => {
    if (!verificationToken && !justCompleted.current) {
      navigate('/auth/verify', { replace: true });
    }
  }, [verificationToken, navigate]);

  const pwRules       = passwordRules(password);
  const passwordValid = Object.values(pwRules).every(Boolean);
  const confirmValid  = confirmPassword.length > 0 && password === confirmPassword;
  const formValid     = passwordValid && confirmValid;

  async function handleSubmit(e) {
    e.preventDefault();
    setTouched(true);
    setTouchedConfirm(true);
    if (!formValid) return;

    setLoading(true);
    setError('');
    try {
      const res = await fetch(`${BASE_URL}/api/v1/auth/register/complete`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ verificationToken, password }),
      });
      const data = await res.json().catch(() => ({}));
      if (!res.ok) throw new Error(data.message || `Error ${res.status}`);

      // Mark as completed BEFORE removing token so the guard useEffect doesn't fire
      justCompleted.current = true;
      const registeredEmail = localStorage.getItem('pendingEmail') || '';
      localStorage.removeItem('registrationToken');
      localStorage.removeItem('pendingEmail');

      showToast({
        title: '🎉 Account created!',
        message: 'Your account has been created successfully. Please sign in to continue.',
        duration: 7000,
      });
      navigate('/login', { state: { prefillEmail: registeredEmail } });
    } catch (err) {
      setError(err.message || 'Could not complete registration. Please try again.');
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
                  <div className="w-6 h-6 rounded-full bg-green-500 flex items-center justify-center text-white text-xs font-bold">✓</div>
                  <span className="text-xs text-gray-400">Your info</span>
                </div>
                <div className="w-6 h-px bg-gray-300" />
                <div className="flex items-center gap-1">
                  <div className="w-6 h-6 rounded-full bg-green-500 flex items-center justify-center text-white text-xs font-bold">✓</div>
                  <span className="text-xs text-gray-400">Email verified</span>
                </div>
                <div className="w-6 h-px bg-gray-300" />
                <div className="flex items-center gap-1">
                  <div className="w-6 h-6 rounded-full bg-[#027EAC] flex items-center justify-center text-white text-xs font-bold">3</div>
                  <span className="text-xs text-[#027EAC] font-semibold">Set password</span>
                </div>
              </div>

            {/* Form content – centered in remaining space */}
            <div className="flex-1 flex flex-col justify-center w-full">
              <p className="text-xs text-gray-400 tracking-wider uppercase mb-1">Step 3 of 3</p>
              <h1 className="text-xl md:text-2xl font-extrabold text-[#1a365d] mb-1">Set your password</h1>
              <p className="text-xs text-gray-500 mb-4">Choose a strong password to protect your account.</p>

              <form onSubmit={handleSubmit} className="space-y-4">
                {/* Password */}
                <div>
                  <label htmlFor="password" className="block text-sm font-bold text-[#1a365d] mb-1">Password</label>
                  <div className="relative">
                    <input
                      type={showPassword ? 'text' : 'password'}
                      id="password"
                      placeholder="Enter your password"
                      value={password}
                      onChange={e => setPassword(e.target.value)}
                      onBlur={() => setTouched(true)}
                      className="w-full border border-gray-200 rounded-lg px-4 py-2.5 pr-10 focus:outline-none focus:border-[#7ab7cb] focus:ring-1 focus:ring-[#7ab7cb] text-sm text-gray-700 placeholder-gray-300"
                    />
                    <button type="button" onClick={() => setShowPassword(v => !v)}
                      className="absolute right-3 top-1/2 -translate-y-1/2 text-gray-400 hover:text-gray-600 text-xs"
                      aria-label={showPassword ? 'Hide password' : 'Show password'}>
                      {showPassword ? '🙈' : '👁'}
                    </button>
                  </div>
                  <ul className="mt-1 text-[10px] font-semibold space-y-0.5 pl-0.5">
                    {[
                      [pwRules.hasUpper,   'At least one uppercase letter'],
                      [pwRules.hasLower,   'At least one lowercase letter'],
                      [pwRules.hasNumber,  'At least one number'],
                      [pwRules.hasSpecial, 'At least one special character'],
                      [pwRules.hasLength,  '8–128 characters long'],
                    ].map(([ok, label]) => (
                      <li key={label} className={`flex items-center gap-2 ${(!ok && touched) ? 'text-red-600' : ok ? 'text-green-600' : 'text-gray-400'}`}>
                        <div className={`w-1.5 h-1.5 rounded-full ${(!ok && touched) ? 'bg-red-600' : ok ? 'bg-green-600' : 'bg-gray-400'}`} />
                        {label}
                      </li>
                    ))}
                  </ul>
                </div>

                {/* Confirm Password */}
                <div>
                  <label htmlFor="confirm" className="block text-sm font-bold text-[#1a365d] mb-1">Confirm password</label>
                  <input
                    type={showPassword ? 'text' : 'password'}
                    id="confirm"
                    placeholder="Confirm your password"
                    value={confirmPassword}
                    onChange={e => setConfirm(e.target.value)}
                    onBlur={() => setTouchedConfirm(true)}
                    className="w-full border border-gray-200 rounded-lg px-4 py-2.5 focus:outline-none focus:border-[#7ab7cb] focus:ring-1 focus:ring-[#7ab7cb] text-sm text-gray-700 placeholder-gray-300"
                  />
                  {!confirmValid && touchedConfirm && (
                    <p className="text-[11px] text-red-600 mt-1">Passwords don't match.</p>
                  )}
                  {confirmValid && (
                    <p className="text-[11px] text-green-600 mt-1">✓ Passwords match.</p>
                  )}
                </div>

                {error && <p className="text-sm text-red-600">{error}</p>}

                <div className="pt-1">
                  <button
                    type="submit"
                    disabled={loading || !formValid}
                    className={`w-full text-white font-bold py-2 rounded-lg transition-colors text-sm ${
                      loading || !formValid ? 'bg-[#7CBAD1] cursor-not-allowed' : 'bg-[#027EAC] hover:bg-[#02688f] cursor-pointer'
                    }`}
                  >
                    {loading ? 'Creating account...' : 'Create account'}
                  </button>
                </div>
              </form>

              <p className="text-xs text-gray-500 mt-4">
                Already have an account?{' '}
                <Link to="/login" className="text-[#027EAC] font-semibold underline">Sign in</Link>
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
