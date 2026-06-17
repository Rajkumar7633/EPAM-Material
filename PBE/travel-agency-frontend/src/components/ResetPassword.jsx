import { useState, useEffect } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import signupImage from '../assets/signup.png';

const API_BASE = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api/v1';

export default function ResetPassword() {
  const [searchParams] = useSearchParams();
  const [token, setToken] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const [success, setSuccess] = useState(false);
  const [error, setError] = useState('');
  const [touchedPassword, setTouchedPassword] = useState(false);
  const [touchedConfirmPassword, setTouchedConfirmPassword] = useState(false);
  const navigate = useNavigate();

  useEffect(() => {
    const tokenParam = searchParams.get('token');
    if (!tokenParam) {
      setError('Invalid reset link. Please request a new password reset.');
    } else {
      setToken(tokenParam);
    }
  }, [searchParams]);

  // Password validation rules
  function passwordRules(pw) {
    return {
      hasUpper: /[A-Z]/.test(pw),
      hasLower: /[a-z]/.test(pw),
      hasNumber: /[0-9]/.test(pw),
      hasSpecial: /[^A-Za-z0-9]/.test(pw),
      hasLength: pw.length >= 8 && pw.length <= 16,
    };
  }

  const pwRules = passwordRules(newPassword);
  const passwordValid = Object.values(pwRules).every(Boolean);
  const confirmValid = confirmPassword && newPassword === confirmPassword;

  const handleSubmit = async (e) => {
    e.preventDefault();
    setTouchedPassword(true);
    setTouchedConfirmPassword(true);

    if (!passwordValid) {
      setError('Please meet all password requirements');
      return;
    }

    if (!confirmValid) {
      setError('Passwords do not match');
      return;
    }

    setError('');
    setLoading(true);

    try {
      const response = await fetch(`${API_BASE}/auth/reset-password`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          token,
          newPassword
        }),
      });

      const data = await response.json();

      if (response.ok) {
        setSuccess(true);
        // Redirect to login after 3 seconds
        setTimeout(() => {
          navigate('/login');
        }, 3000);
      } else {
        setError(data.message || 'Failed to reset password. The link may have expired.');
      }
    } catch (err) {
      setError('Network error. Please check your connection and try again.');
    } finally {
      setLoading(false);
    }
  };

  if (success) {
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

            {/* Left Panel - Success Message */}
            <div className="w-full lg:w-1/2 bg-white rounded-[2rem] p-4 md:p-5 lg:p-6 shadow-2xl shadow-[#027EAC33] flex flex-col justify-center min-h-[500px] lg:h-[650px]">
              <div className="w-full text-center">
                <div className="mx-auto flex items-center justify-center h-16 w-16 rounded-full bg-green-100 mb-6">
                  <svg className="h-8 w-8 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M5 13l4 4L19 7"></path>
                  </svg>
                </div>
                <h1 className="text-xl md:text-2xl font-extrabold text-[#1a365d] mb-4">
                  Password Reset Successful!
                </h1>
                <p className="text-sm text-gray-600 mb-4">
                  Your password has been successfully reset. You can now log in with your new password.
                </p>
                <p className="text-xs text-gray-500 mb-6">Redirecting to login...</p>
                <button
                  onClick={() => navigate('/login')}
                  className="w-full bg-[#027EAC] hover:bg-[#02688f] text-white font-bold py-2 rounded-lg transition-colors text-sm"
                >
                  Go to login
                </button>
              </div>
            </div>

            {/* Right Panel - Image */}
            <div className="w-full lg:w-1/2 rounded-[2rem] shadow-2xl shadow-[#027EAC33] overflow-hidden relative min-h-[400px] lg:h-[650px]">
              <img
                src={signupImage}
                alt="Tropical Beach"
                className="absolute inset-0 w-full h-full object-cover object-center shadow-2xl shadow-[#027EAC33]"
              />
              <div className="absolute inset-0 bg-gradient-to-t from-black/5 to-transparent"></div>
            </div>

          </div>
        </div>
      </>
    );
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
          <div className="w-full lg:w-1/2 bg-white rounded-[2rem] p-4 md:p-5 lg:p-6 shadow-2xl shadow-[#027EAC33] flex flex-col justify-center min-h-[500px] lg:h-[650px]">
            <div className="w-full">
              <p className="text-xs text-gray-400 tracking-wider uppercase mb-1">
                Create new password
              </p>
              <h1 className="text-xl md:text-2xl font-extrabold text-[#1a365d] mb-6">
                Reset your password
              </h1>

              <form className="space-y-4" onSubmit={handleSubmit}>
                {/* New Password */}
                <div>
                  <label htmlFor="newPassword" className="block text-sm font-bold text-[#1a365d] mb-1">
                    New password
                  </label>
                  <input
                    type="password"
                    id="newPassword"
                    placeholder="Enter new password"
                    value={newPassword}
                    onChange={(e) => setNewPassword(e.target.value)}
                    onBlur={() => setTouchedPassword(true)}
                    aria-invalid={!passwordValid && touchedPassword}
                    className="w-full border border-gray-200 rounded-lg px-4 py-2.5 focus:outline-none focus:border-[#7ab7cb] focus:ring-1 focus:ring-[#7ab7cb] text-sm text-gray-700 placeholder-gray-300"
                  />
                  <ul className="mt-1 text-[10px] font-semibold space-y-0.5 pl-0.5">
                    <li className={`flex items-center gap-2 ${(!pwRules.hasUpper && touchedPassword) ? 'text-red-600' : 'text-gray-500'}`}>
                      <div className={`w-1.5 h-1.5 rounded-full ${(!pwRules.hasUpper && touchedPassword) ? 'bg-red-600' : 'bg-gray-500'}`}></div>
                      At least one uppercase letter required
                    </li>
                    <li className={`flex items-center gap-2 ${(!pwRules.hasLower && touchedPassword) ? 'text-red-600' : 'text-gray-500'}`}>
                      <div className={`w-1.5 h-1.5 rounded-full ${(!pwRules.hasLower && touchedPassword) ? 'bg-red-600' : 'bg-gray-500'}`}></div>
                      At least one lowercase letter required
                    </li>
                    <li className={`flex items-center gap-2 ${(!pwRules.hasNumber && touchedPassword) ? 'text-red-600' : 'text-gray-500'}`}>
                      <div className={`w-1.5 h-1.5 rounded-full ${(!pwRules.hasNumber && touchedPassword) ? 'bg-red-600' : 'bg-gray-500'}`}></div>
                      At least one number required
                    </li>
                    <li className={`flex items-center gap-2 ${(!pwRules.hasSpecial && touchedPassword) ? 'text-red-600' : 'text-gray-500'}`}>
                      <div className={`w-1.5 h-1.5 rounded-full ${(!pwRules.hasSpecial && touchedPassword) ? 'bg-red-600' : 'bg-gray-500'}`}></div>
                      At least one special character required
                    </li>
                    <li className={`flex items-center gap-2 ${(!pwRules.hasLength && touchedPassword) ? 'text-red-600' : 'text-gray-500'}`}>
                      <div className={`w-1.5 h-1.5 rounded-full ${(!pwRules.hasLength && touchedPassword) ? 'bg-red-600' : 'bg-gray-500'}`}></div>
                      Password must be 8-16 characters long
                    </li>
                  </ul>
                </div>

                {/* Confirm Password */}
                <div>
                  <label htmlFor="confirmPassword" className="block text-sm font-bold text-[#1a365d] mb-1">
                    Confirm password
                  </label>
                  <input
                    type="password"
                    id="confirmPassword"
                    placeholder="Confirm your password"
                    value={confirmPassword}
                    onChange={(e) => setConfirmPassword(e.target.value)}
                    onBlur={() => setTouchedConfirmPassword(true)}
                    aria-invalid={!confirmValid && touchedConfirmPassword}
                    className="w-full border border-gray-200 rounded-lg px-4 py-2.5 focus:outline-none focus:border-[#7ab7cb] focus:ring-1 focus:ring-[#7ab7cb] text-sm text-gray-700 placeholder-gray-300"
                  />
                  <div className="mt-1.5 pl-0.5">
                    {!confirmValid && touchedConfirmPassword ? (
                      <p className="text-[11px] font-semibold text-red-600">Passwords don't match.</p>
                    ) : (
                      <p className="text-[11px] font-semibold text-gray-500">Confirm password must match your password</p>
                    )}
                  </div>
                </div>

                {/* Error */}
                {error && (
                  <p className="text-sm text-red-500">{error}</p>
                )}

                {/* Submit Button */}
                <div className="pt-1">
                  <button
                    type="submit"
                    disabled={loading || !passwordValid || !confirmValid || !token}
                    aria-disabled={loading || !passwordValid || !confirmValid || !token}
                    className={`w-full text-white font-bold py-2 rounded-lg transition-colors text-sm ${
                      loading || !passwordValid || !confirmValid || !token
                        ? 'bg-[#7CBAD1] cursor-not-allowed'
                        : 'bg-[#027EAC] hover:bg-[#02688f]'
                    }`}
                  >
                    {loading ? 'Resetting...' : 'Reset password'}
                  </button>
                </div>

                {/* Footer Link */}
                <p className="text-xs text-gray-500 mt-2">
                  Remember your password?{' '}
                  <Link to="/login" className="text-[#027EAC] font-semibold underline">
                    Sign in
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
              className="absolute inset-0 w-full h-full object-cover object-center shadow-2xl shadow-[#027EAC33]"
            />
            <div className="absolute inset-0 bg-gradient-to-t from-black/5 to-transparent"></div>
          </div>

        </div>
      </div>
    </>
  );
}

