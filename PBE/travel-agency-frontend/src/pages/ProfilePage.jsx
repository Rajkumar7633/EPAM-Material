import { useState, useEffect, useRef, useContext } from 'react';
import { useNavigate } from 'react-router-dom';
import Navbar from '../components/Navbar';
import { ToastContext } from '../contexts/ToastContext';
import {
  getProfile,
  updateProfile,
  uploadProfilePhoto,
  changePassword as apiChangePassword,
  requestEmailChange,
  verifyEmailChange,
} from '../api/profile';

// ── Shared style helpers ──────────────────────────────────────────────────────
const card = {
  backgroundColor: '#ffffff',
  borderRadius: 16,
  padding: 32,
  boxShadow: '0 2px 12px rgba(0,0,0,0.06)',
};

const labelStyle = {
  fontSize: 14,
  fontWeight: 700,
  color: '#0b3857',
  display: 'block',
  marginBottom: 6,
};

function inputStyle(hasError) {
  return {
    width: '100%',
    padding: '12px 14px',
    fontSize: 15,
    border: `1.5px solid ${hasError ? '#dc2626' : '#d1d9e0'}`,
    borderRadius: 8,
    outline: 'none',
    boxSizing: 'border-box',
    fontFamily: 'Nunito, sans-serif',
    color: '#0b3857',
    background: '#fff',
  };
}

const hintStyle = { fontSize: 12, color: '#677883', marginTop: 4, marginBottom: 0 };
const errorStyle = { fontSize: 12, color: '#dc2626', marginTop: 4, marginBottom: 0 };

function primaryBtn(disabled) {
  return {
    padding: '10px 28px',
    backgroundColor: disabled ? '#93b8cc' : '#0b6b96',
    color: '#ffffff',
    border: 'none',
    borderRadius: 8,
    fontSize: 15,
    fontWeight: 700,
    cursor: disabled ? 'not-allowed' : 'pointer',
    fontFamily: 'Nunito, sans-serif',
  };
}

const secondaryBtn = {
  padding: '10px 28px',
  backgroundColor: 'transparent',
  color: '#0b6b96',
  border: '1.5px solid #0b6b96',
  borderRadius: 8,
  fontSize: 15,
  fontWeight: 700,
  cursor: 'pointer',
  fontFamily: 'Nunito, sans-serif',
};

// ── Eye toggle SVG ────────────────────────────────────────────────────────────
function EyeIcon({ visible }) {
  return (
    <svg viewBox="0 0 24 24" fill="none" stroke="#677883" strokeWidth="1.8" style={{ width: 20, height: 20 }}>
      {visible ? (
        <>
          <path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94" />
          <path d="M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19" />
          <line x1="1" y1="1" x2="23" y2="23" />
        </>
      ) : (
        <>
          <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z" />
          <circle cx="12" cy="12" r="3" />
        </>
      )}
    </svg>
  );
}

function PasswordInput({ value, onChange, placeholder, hasError, showPw, onToggle }) {
  return (
    <div style={{ position: 'relative' }}>
      <input
        type={showPw ? 'text' : 'password'}
        value={value}
        onChange={onChange}
        placeholder={placeholder}
        style={{ ...inputStyle(hasError), paddingRight: 44 }}
      />
      <button
        type="button"
        onClick={onToggle}
        style={{
          position: 'absolute', right: 12, top: '50%',
          transform: 'translateY(-50%)',
          background: 'none', border: 'none', cursor: 'pointer', padding: 0,
        }}
      >
        <EyeIcon visible={showPw} />
      </button>
    </div>
  );
}

// ── Avatar with camera badge ──────────────────────────────────────────────────
function AvatarUpload({ photoUrl, onUpload, uploading }) {
  const inputRef = useRef(null);

  function handleFileChange(e) {
    const file = e.target.files[0];
    if (!file) return;
    e.target.value = '';
    onUpload(file);
  }

  return (
    <div style={{ position: 'relative', width: 100, height: 100, flexShrink: 0 }}>
      {/* Circle */}
      <div style={{
        width: 100, height: 100, borderRadius: '50%',
        backgroundColor: '#9ca3af',
        overflow: 'hidden',
        display: 'flex', alignItems: 'center', justifyContent: 'center',
      }}>
        {photoUrl ? (
          <img src={photoUrl} alt="Profile" style={{ width: '100%', height: '100%', objectFit: 'cover' }} />
        ) : (
          <svg viewBox="0 0 48 48" fill="none" style={{ width: 58, height: 58 }}>
            <circle cx="24" cy="18" r="9" fill="rgba(255,255,255,0.75)" />
            <path d="M6 44c0-9.941 8.059-18 18-18s18 8.059 18 18" fill="rgba(255,255,255,0.75)" />
          </svg>
        )}
      </div>
      {/* Camera badge */}
      <button
        type="button"
        onClick={() => inputRef.current?.click()}
        disabled={uploading}
        title="Change profile photo"
        style={{
          position: 'absolute', bottom: 2, right: 2,
          width: 30, height: 30, borderRadius: '50%',
          backgroundColor: '#ffffff',
          border: '2px solid #027eac',
          display: 'flex', alignItems: 'center', justifyContent: 'center',
          cursor: uploading ? 'wait' : 'pointer',
          padding: 0,
        }}
      >
        <svg viewBox="0 0 24 24" fill="none" stroke="#027eac" strokeWidth="2" style={{ width: 15, height: 15 }}>
          <path d="M23 19a2 2 0 0 1-2 2H3a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h4l2-3h6l2 3h4a2 2 0 0 1 2 2z" />
          <circle cx="12" cy="13" r="4" />
        </svg>
      </button>
      <input
        ref={inputRef}
        type="file"
        accept="image/jpeg,image/jpg,image/png"
        style={{ display: 'none' }}
        onChange={handleFileChange}
      />
    </div>
  );
}

// ── General Information section ───────────────────────────────────────────────
function GeneralInfoSection({ showToast }) {
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(true);
  const [editing, setEditing] = useState(false);
  const [form, setForm] = useState({ firstName: '', lastName: '' });
  const [errors, setErrors] = useState({});
  const [saving, setSaving] = useState(false);
  const [uploading, setUploading] = useState(false);

  const NAME_PATTERN = /^[\p{L} .'-]+$/u;
  const NAME_ERROR = 'First name must be up to 50 characters. Only Latin letters, hyphens, and apostrophes are allowed.';
  const LAST_NAME_ERROR = 'Last name must be up to 50 characters. Only Latin letters, hyphens, and apostrophes are allowed.';

  useEffect(() => {
    getProfile()
      .then((data) => {
        setProfile(data);
        setForm({ firstName: data.firstName || '', lastName: data.lastName || '' });
      })
      .catch(() => showToast({ title: 'Error', message: 'Could not load profile.', type: 'error' }))
      .finally(() => setLoading(false));
  }, []);

  function startEdit() {
    setForm({ firstName: profile.firstName || '', lastName: profile.lastName || '' });
    setErrors({});
    setEditing(true);
  }

  function cancelEdit() {
    setEditing(false);
    setErrors({});
  }

  function validate() {
    const errs = {};
    const fn = form.firstName.trim();
    const ln = form.lastName.trim();
    if (!fn) errs.firstName = 'First name is required.';
    else if (fn.length > 50 || !NAME_PATTERN.test(fn)) errs.firstName = NAME_ERROR;
    if (!ln) errs.lastName = 'Last name is required.';
    else if (ln.length > 50 || !NAME_PATTERN.test(ln)) errs.lastName = LAST_NAME_ERROR;
    return errs;
  }

  async function handleSave() {
    const errs = validate();
    if (Object.keys(errs).length) { setErrors(errs); return; }
    setSaving(true);
    try {
      const updated = await updateProfile({ firstName: form.firstName.trim(), lastName: form.lastName.trim() });
      setProfile(updated);
      localStorage.setItem('userName', `${updated.firstName} ${updated.lastName}`.trim());
      window.dispatchEvent(new Event('storage-update'));
      setEditing(false);
      showToast({ title: 'Success', message: 'Your account has been updated successfully.' });
    } catch (err) {
      showToast({ title: 'Error', message: err.message, type: 'error' });
    } finally {
      setSaving(false);
    }
  }

  async function handlePhotoUpload(file) {
    setUploading(true);
    try {
      const updated = await uploadProfilePhoto(file);
      setProfile(updated);
      showToast({ title: 'Success', message: 'Profile photo updated.' });
    } catch (err) {
      showToast({ title: 'Error', message: err.message, type: 'error' });
    } finally {
      setUploading(false);
    }
  }

  if (loading) {
    return <div style={card}><p style={{ color: '#677883', margin: 0 }}>Loading…</p></div>;
  }

  return (
    <div style={card}>
      {/* Card header */}
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 28 }}>
        <h2 style={{ fontSize: 20, fontWeight: 700, color: '#0b3857', margin: 0 }}>General information</h2>
        {!editing && (
          <button
            type="button"
            onClick={startEdit}
            style={{ background: 'none', border: 'none', cursor: 'pointer', padding: 4 }}
            title="Edit profile"
          >
            <svg viewBox="0 0 24 24" fill="none" stroke="#677883" strokeWidth="1.8" style={{ width: 22, height: 22 }}>
              <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7" />
              <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z" />
            </svg>
          </button>
        )}
      </div>

      <div style={{ display: 'flex', gap: 32, alignItems: 'flex-start' }}>
        {/* Avatar */}
        <AvatarUpload photoUrl={profile?.photoUrl} onUpload={handlePhotoUpload} uploading={uploading} />

        {/* Fields */}
        <div style={{ flex: 1, minWidth: 0 }}>
          {!editing ? (
            /* View mode */
            <div style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
              <div style={{ display: 'flex', gap: 12 }}>
                <span style={{ fontSize: 14, fontWeight: 700, color: '#0b3857', minWidth: 90 }}>First name</span>
                <span style={{ fontSize: 15, color: '#0b3857' }}>{profile?.firstName || '—'}</span>
              </div>
              <div style={{ display: 'flex', gap: 12 }}>
                <span style={{ fontSize: 14, fontWeight: 700, color: '#0b3857', minWidth: 90 }}>Last name</span>
                <span style={{ fontSize: 15, color: '#0b3857' }}>{profile?.lastName || '—'}</span>
              </div>
            </div>
          ) : (
            /* Edit mode */
            <div style={{ display: 'flex', flexDirection: 'column', gap: 20 }}>
              <div>
                <label style={labelStyle}>First name</label>
                <input
                  value={form.firstName}
                  onChange={(e) => setForm((f) => ({ ...f, firstName: e.target.value }))}
                  placeholder="e.g. Johnson"
                  style={inputStyle(!!errors.firstName)}
                />
                {errors.firstName
                  ? <p style={errorStyle}>{errors.firstName}</p>
                  : <p style={hintStyle}>e.g. Johnson</p>}
              </div>
              <div>
                <label style={labelStyle}>Last name</label>
                <input
                  value={form.lastName}
                  onChange={(e) => setForm((f) => ({ ...f, lastName: e.target.value }))}
                  placeholder="e.g. Doe"
                  style={inputStyle(!!errors.lastName)}
                />
                {errors.lastName
                  ? <p style={errorStyle}>{errors.lastName}</p>
                  : <p style={hintStyle}>e.g. Doe</p>}
              </div>
            </div>
          )}
        </div>
      </div>

      {editing && (
        <div style={{ display: 'flex', justifyContent: 'flex-end', gap: 12, marginTop: 32 }}>
          <button type="button" onClick={cancelEdit} style={secondaryBtn}>Cancel</button>
          <button type="button" onClick={handleSave} disabled={saving} style={primaryBtn(saving)}>
            {saving ? 'Saving…' : 'Save changes'}
          </button>
        </div>
      )}
    </div>
  );
}

// ── Change Password section ───────────────────────────────────────────────────
function ChangePasswordSection({ showToast }) {
  const [form, setForm] = useState({ oldPassword: '', newPassword: '', confirmPassword: '' });
  const [show, setShow] = useState({ old: false, new: false, confirm: false });
  const [saving, setSaving] = useState(false);
  const [hasLocalPassword, setHasLocalPassword] = useState(true);
  const [loadingProfile, setLoadingProfile] = useState(true);

  useEffect(() => {
    getProfile()
      .then((data) => {
        setHasLocalPassword(data.hasLocalPassword !== false);
      })
      .catch(() => {})
      .finally(() => setLoadingProfile(false));
  }, []);

  const toggleShow = (field) => setShow((s) => ({ ...s, [field]: !s[field] }));

  const pw = form.newPassword;
  const rules = [
    { label: 'At least one uppercase letter required', pass: /[A-Z]/.test(pw) },
    { label: 'At least one lowercase letter required', pass: /[a-z]/.test(pw) },
    { label: 'At least one number required', pass: /[0-9]/.test(pw) },
    { label: 'At least one special character required', pass: /[^A-Za-z0-9]/.test(pw) },
    { label: 'Password must be 8-16 characters long', pass: pw.length >= 8 && pw.length <= 16 },
    { label: 'Confirm password must match new password', pass: !!form.confirmPassword && form.confirmPassword === pw },
  ];

  const allRulesPass = rules.every((r) => r.pass);
  const canSubmit = allRulesPass && (hasLocalPassword ? !!form.oldPassword.trim() : true) && !saving;

  async function handleSave() {
    if (!canSubmit) return;
    setSaving(true);
    try {
      const payload = { newPassword: form.newPassword };
      if (hasLocalPassword) {
        payload.currentPassword = form.oldPassword;
      }
      await apiChangePassword(payload);
      setForm({ oldPassword: '', newPassword: '', confirmPassword: '' });
      setHasLocalPassword(true); // After setting password, user now has local password
      showToast({ title: 'Success', message: 'Your account has been updated successfully.' });
    } catch (err) {
      showToast({ title: 'Error', message: err.message, type: 'error' });
    } finally {
      setSaving(false);
    }
  }

  if (loadingProfile) {
    return <div style={card}><p style={{ color: '#677883', margin: 0 }}>Loading…</p></div>;
  }

  return (
    <div style={card}>
      <h2 style={{ fontSize: 20, fontWeight: 700, color: '#0b3857', marginBottom: 28 }}>Change password</h2>

      {!hasLocalPassword && (
        <p style={{ fontSize: 13, color: '#027EAC', marginBottom: 20, background: '#e7f9ff', padding: '10px 14px', borderRadius: 8 }}>
          Your account was created via Google sign-in. You can set a password below to also sign in with email &amp; password.
        </p>
      )}

      <div style={{ display: 'flex', flexDirection: 'column', gap: 20 }}>
        {/* Old password — only shown if user has a local password */}
        {hasLocalPassword && (
          <div>
            <label style={labelStyle}>Old password</label>
            <PasswordInput
              value={form.oldPassword}
              onChange={(e) => setForm((f) => ({ ...f, oldPassword: e.target.value }))}
              placeholder="Enter your password"
              hasError={false}
              showPw={show.old}
              onToggle={() => toggleShow('old')}
            />
          </div>
        )}

        {/* New password */}
        <div>
          <label style={labelStyle}>New password</label>
          <PasswordInput
            value={form.newPassword}
            onChange={(e) => setForm((f) => ({ ...f, newPassword: e.target.value }))}
            placeholder="Enter your new password"
            hasError={false}
            showPw={show.new}
            onToggle={() => toggleShow('new')}
          />
          <ul style={{ marginTop: 8, paddingLeft: 20, listStyleType: 'disc' }}>
            {rules.map(({ label }) => (
              <li key={label} style={{ fontSize: 12, color: '#677883', marginBottom: 2 }}>{label}</li>
            ))}
          </ul>
        </div>

        {/* Confirm password */}
        <div>
          <label style={labelStyle}>Confirm password</label>
          <PasswordInput
            value={form.confirmPassword}
            onChange={(e) => setForm((f) => ({ ...f, confirmPassword: e.target.value }))}
            placeholder="Confirm your new password"
            hasError={false}
            showPw={show.confirm}
            onToggle={() => toggleShow('confirm')}
          />
          <ul style={{ marginTop: 8, paddingLeft: 20, listStyleType: 'disc' }}>
            <li style={{ fontSize: 12, color: '#677883' }}>Confirm password must match new password</li>
          </ul>
        </div>
      </div>

      <div style={{ display: 'flex', justifyContent: 'flex-end', marginTop: 32 }}>
        <button type="button" onClick={handleSave} disabled={!canSubmit} style={primaryBtn(!canSubmit)}>
          {saving ? 'Saving…' : 'Save changes'}
        </button>
      </div>
    </div>
  );
}

// ── Change Email section ──────────────────────────────────────────────────────
function ChangeEmailSection({ showToast, navigate }) {
  const currentEmail = localStorage.getItem('userEmail') || '';

  const [form, setForm] = useState({ newEmail: '', confirmEmail: '', password: '' });
  const [showPassword, setShowPassword] = useState(false);
  const [errors, setErrors] = useState({});
  const [submitting, setSubmitting] = useState(false);

  const [emailSent, setEmailSent] = useState(false);
  const [sentToEmail, setSentToEmail] = useState('');

  const [token, setToken] = useState('');
  const [tokenError, setTokenError] = useState('');
  const [verifying, setVerifying] = useState(false);

  const EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

  function validateForm() {
    const errs = {};
    if (!form.newEmail.trim()) {
      errs.newEmail = 'New email is required.';
    } else if (!EMAIL_REGEX.test(form.newEmail.trim())) {
      errs.newEmail = 'Please enter a valid email address.';
    }
    if (!form.confirmEmail.trim()) {
      errs.confirmEmail = 'Please confirm your new email.';
    } else if (form.newEmail.trim() !== form.confirmEmail.trim()) {
      errs.confirmEmail = 'Email addresses do not match.';
    }
    if (!form.password.trim()) {
      errs.password = 'Please enter your current password.';
    }
    return errs;
  }

  async function handleConfirm() {
    const errs = validateForm();
    if (Object.keys(errs).length) { setErrors(errs); return; }
    setSubmitting(true);
    try {
      await requestEmailChange(form.newEmail.trim());
      setSentToEmail(form.newEmail.trim());
      setEmailSent(true);
    } catch (err) {
      showToast({ title: 'Error', message: err.message, type: 'error' });
    } finally {
      setSubmitting(false);
    }
  }

  function handleLogout() {
    localStorage.removeItem('idToken');
    localStorage.removeItem('userRole');
    localStorage.removeItem('userName');
    localStorage.removeItem('userEmail');
    localStorage.removeItem('userId');
    window.dispatchEvent(new Event('storage-update'));
  }

  async function handleVerify() {
    if (!token.trim()) { setTokenError('Please enter the verification code.'); return; }
    setVerifying(true);
    try {
      await verifyEmailChange(token.trim());
      handleLogout();
      navigate('/login', {
        state: { toast: { title: 'Email changed successfully', message: 'Your email address has been updated. Please sign in with your new email.' } },
      });
    } catch (err) {
      setTokenError(err.message);
    } finally {
      setVerifying(false);
    }
  }

  // ── Step 2: email sent confirmation + token entry ──────────────────────────
  if (emailSent) {
    return (
      <div style={card}>
        <h2 style={{ fontSize: 20, fontWeight: 700, color: '#0b3857', marginBottom: 20 }}>Change email</h2>
        <p style={{ fontSize: 15, color: '#0b3857', lineHeight: 1.7, marginBottom: 28 }}>
          We sent an email to <strong>{sentToEmail}</strong> with a confirmation link.
          Please follow the instructions in the email.
        </p>

        {/* Token input */}
        <div>
          <label style={labelStyle}>Verification code</label>
          <input
            value={token}
            onChange={(e) => { setToken(e.target.value); setTokenError(''); }}
            placeholder="Paste the code from your email"
            style={inputStyle(!!tokenError)}
          />
          {tokenError && <p style={errorStyle}>{tokenError}</p>}
        </div>

        <div style={{ display: 'flex', justifyContent: 'flex-end', marginTop: 24 }}>
          <button type="button" onClick={handleVerify} disabled={verifying} style={primaryBtn(verifying)}>
            {verifying ? 'Verifying…' : 'Verify'}
          </button>
        </div>
      </div>
    );
  }

  // ── Step 1: form ──────────────────────────────────────────────────────────
  return (
    <div style={card}>
      <h2 style={{ fontSize: 20, fontWeight: 700, color: '#0b3857', marginBottom: 16 }}>Change email</h2>

      <p style={{ fontSize: 14, color: '#0b3857', marginBottom: 24 }}>
        <strong>Current email:</strong>&nbsp;{currentEmail}
      </p>

      <div style={{ display: 'flex', flexDirection: 'column', gap: 20 }}>
        {/* New email */}
        <div>
          <label style={labelStyle}>New email</label>
          <input
            type="email"
            value={form.newEmail}
            onChange={(e) => setForm((f) => ({ ...f, newEmail: e.target.value }))}
            placeholder="Enter your new email"
            style={inputStyle(!!errors.newEmail)}
          />
          {errors.newEmail
            ? <p style={errorStyle}>{errors.newEmail}</p>
            : <p style={hintStyle}>e.g. username@domain.com</p>}
        </div>

        {/* Confirm new email */}
        <div>
          <label style={labelStyle}>Confirm new email</label>
          <input
            type="email"
            value={form.confirmEmail}
            onChange={(e) => setForm((f) => ({ ...f, confirmEmail: e.target.value }))}
            placeholder="Confirm your new email"
            style={inputStyle(!!errors.confirmEmail)}
          />
          {errors.confirmEmail
            ? <p style={errorStyle}>{errors.confirmEmail}</p>
            : <p style={hintStyle}>e.g. username@domain.com</p>}
        </div>

        {/* Current password */}
        <div>
          <label style={labelStyle}>Current password</label>
          <PasswordInput
            value={form.password}
            onChange={(e) => setForm((f) => ({ ...f, password: e.target.value }))}
            placeholder="Enter your password"
            hasError={!!errors.password}
            showPw={showPassword}
            onToggle={() => setShowPassword((v) => !v)}
          />
          {errors.password && <p style={errorStyle}>{errors.password}</p>}
        </div>
      </div>

      <div style={{ display: 'flex', justifyContent: 'flex-end', marginTop: 32 }}>
        <button type="button" onClick={handleConfirm} disabled={submitting} style={primaryBtn(submitting)}>
          {submitting ? 'Sending…' : 'Confirm'}
        </button>
      </div>
    </div>
  );
}

// ── Main ProfilePage ──────────────────────────────────────────────────────────
export default function ProfilePage() {
  const navigate = useNavigate();
  const { showToast } = useContext(ToastContext);
  const [activeSection, setActiveSection] = useState('general');

  const navItems = [
    { id: 'general', label: 'General information' },
    { id: 'password', label: 'Change password' },
    { id: 'email', label: 'Change email' },
  ];

  return (
    <div style={{ minHeight: '100vh', backgroundColor: '#e7f9ff', fontFamily: 'Nunito, sans-serif' }}>
      <Navbar activePage="profile" />

      <div style={{ maxWidth: 1100, margin: '0 auto', padding: '40px 40px' }}>
        <h1 style={{ fontSize: 32, fontWeight: 700, color: '#0b3857', marginBottom: 36 }}>My profile</h1>

        <div style={{ display: 'flex', gap: 60, alignItems: 'flex-start' }}>
          {/* Left sidebar */}
          <nav style={{ display: 'flex', flexDirection: 'column', gap: 24, minWidth: 180 }}>
            {navItems.map(({ id, label }) => (
              <button
                key={id}
                type="button"
                onClick={() => setActiveSection(id)}
                style={{
                  background: 'none',
                  border: 'none',
                  borderBottom: activeSection === id ? '2px solid #027eac' : '2px solid transparent',
                  padding: '0 0 4px 0',
                  textAlign: 'left',
                  cursor: 'pointer',
                  fontSize: 16,
                  fontWeight: activeSection === id ? 700 : 400,
                  color: activeSection === id ? '#0b3857' : '#677883',
                  width: 'fit-content',
                  fontFamily: 'Nunito, sans-serif',
                }}
              >
                {label}
              </button>
            ))}
          </nav>

          {/* Content */}
          <div style={{ flex: 1, minWidth: 0 }}>
            {activeSection === 'general' && <GeneralInfoSection showToast={showToast} />}
            {activeSection === 'password' && <ChangePasswordSection showToast={showToast} />}
            {activeSection === 'email' && <ChangeEmailSection showToast={showToast} navigate={navigate} />}
          </div>
        </div>
      </div>
    </div>
  );
}
