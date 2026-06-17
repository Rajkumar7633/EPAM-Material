import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import signupImage from '../assets/signup.png';

const API_BASE = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api/v1';

export default function ForgotPassword() {
  const [email, setEmail] = useState('');
  const [loading, setLoading] = useState(false);
  const [success, setSuccess] = useState(false);
  const [maskedEmail, setMaskedEmail] = useState('');
  const [error, setError] = useState('');
  const [touchedEmail, setTouchedEmail] = useState(false);
  const navigate = useNavigate();

  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  const emailValid = email && emailRegex.test(email);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setTouchedEmail(true);

    if (!emailValid) {
      return;
    }

    setLoading(true);

    try {
      const response = await fetch(`${API_BASE}/auth/forgot-password`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({ email }),
      });

      const data = await response.json();

      if (response.ok) {
        setSuccess(true);
        setMaskedEmail(data.maskedEmail || email);
      } else {
        setError(data.message || 'Failed to send reset link. Please try again.');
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
                  Email sent
                </h1>
                <p className="text-sm text-gray-600 mb-4">
                  We sent an email to <span className="font-bold text-[#1a365d]">{maskedEmail}</span> with a link to reset your password. Please click on the link in the email.
                </p>
                <p className="text-xs text-gray-500 mb-6">
                  Didn't receive the email? Check your spam folder or try again.
                </p>
                <button
                  onClick={() => navigate('/login')}
                  className="w-full bg-[#027EAC] hover:bg-[#02688f] text-white font-bold py-2 rounded-lg transition-colors text-sm"
                >
                  Back to login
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
                Password recovery
              </p>
              <h1 className="text-xl md:text-2xl font-extrabold text-[#1a365d] mb-6">
                Reset your password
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
                    onChange={(e) => setEmail(e.target.value)}
                    onBlur={() => setTouchedEmail(true)}
                    aria-invalid={!emailValid && touchedEmail}
                    className="w-full border border-gray-200 rounded-lg px-4 py-2.5 focus:outline-none focus:border-[#7ab7cb] focus:ring-1 focus:ring-[#7ab7cb] text-sm text-gray-700 placeholder-gray-300"
                  />
                  {!emailValid && touchedEmail ? (
                    <p className="text-[11px] text-red-600 mt-1">Invalid email address. Please ensure it follows the format: username@domain.com</p>
                  ) : (
                    <p className="text-[11px] text-gray-400 mt-1">e.g. username@domain.com</p>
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
                    disabled={loading || !emailValid}
                    aria-disabled={loading || !emailValid}
                    className={`w-full text-white font-bold py-2 rounded-lg transition-colors text-sm ${
                      loading || !emailValid
                        ? 'bg-[#7CBAD1] cursor-not-allowed'
                        : 'bg-[#027EAC] hover:bg-[#02688f]'
                    }`}
                  >
                    {loading ? 'Sending...' : 'Request a reset link'}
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

