import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { completeRequiredPasswordChange } from '../api/profile';

function passwordRules(pw) {
  return {
    length: pw.length >= 8 && pw.length <= 128,
    upper: /[A-Z]/.test(pw),
    lower: /[a-z]/.test(pw),
    digit: /\d/.test(pw),
    special: /[^A-Za-z0-9]/.test(pw),
  };
}

export default function SetPasswordPage() {
  const navigate = useNavigate();
  const [newPassword, setNewPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const pwRules = passwordRules(newPassword);
  const passwordValid = Object.values(pwRules).every(Boolean);
  const confirmValid = confirmPassword && newPassword === confirmPassword;

  async function handleSubmit(e) {
    e.preventDefault();
    if (!passwordValid || !confirmValid) return;

    setLoading(true);
    setError(null);
    try {
      await completeRequiredPasswordChange(newPassword);
      navigate('/tours', {
        replace: true,
        state: {
          toast: {
            title: 'Password updated',
            message: 'Your account is ready. Welcome!',
          },
        },
      });
    } catch (err) {
      setError(err.message || 'Could not update password');
    } finally {
      setLoading(false);
    }
  }

  const token = localStorage.getItem('idToken');
  if (!token) {
    navigate('/login', { replace: true });
    return null;
  }

  return (
    <div className="min-h-screen flex items-center justify-center p-4" style={{ backgroundColor: '#e8f4f8' }}>
      <div className="w-full max-w-md bg-white rounded-2xl shadow-md p-6">
        <h1 className="text-xl font-bold text-[#0B3857] mb-2">Set your password</h1>
        <p className="text-sm text-gray-600 mb-6">
          You signed in with a temporary password. Choose a new password to continue.
        </p>
        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label className="block text-sm font-bold text-[#1a365d] mb-1">New password</label>
            <input
              type="password"
              className="w-full border border-gray-200 rounded-lg px-3 py-2 text-sm"
              value={newPassword}
              onChange={(e) => setNewPassword(e.target.value)}
              required
            />
          </div>
          <div>
            <label className="block text-sm font-bold text-[#1a365d] mb-1">Confirm password</label>
            <input
              type="password"
              className="w-full border border-gray-200 rounded-lg px-3 py-2 text-sm"
              value={confirmPassword}
              onChange={(e) => setConfirmPassword(e.target.value)}
              required
            />
          </div>
          {error && <p className="text-red-600 text-sm">{error}</p>}
          <button
            type="submit"
            disabled={loading || !passwordValid || !confirmValid}
            className="w-full bg-[#027EAC] text-white py-2 rounded-lg font-bold text-sm disabled:opacity-50"
          >
            {loading ? 'Saving...' : 'Save and continue'}
          </button>
        </form>
      </div>
    </div>
  );
}
