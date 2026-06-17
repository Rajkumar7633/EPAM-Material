import { useState, useEffect, useRef } from 'react';
import PropTypes from 'prop-types';
import Navbar from '../components/Navbar';
import FeedbackModeration from '../components/FeedbackModeration';
import { fetchReport, downloadAgentCsv, downloadTourCsv, analyzeReport } from '../api/reports';
import { fetchAdminUsers, inviteAdminUser, resendAdminInvitation, updateAdminUserStatus } from '../api/adminUsers';

import Bulb from "../assets/bulb.svg";
import {
  DURATION_OPTIONS,
  DURATION_DAYS_MAP,
  daySpanInclusive,
  inferDurationOptionFromInclusiveDays,
  endDateFromStartAndOffsetDays,
} from '../constants/filters';

// ── Period generation ─────────────────────────────────────────────────────────

function generateWeeklyPeriods(count = 12) {
  const periods = [];
  const today = new Date();
  const dow = today.getDay();
  const lastMonday = new Date(today);
  lastMonday.setDate(today.getDate() - ((dow + 6) % 7));

  for (let i = 0; i < count; i++) {
    const start = new Date(lastMonday);
    start.setDate(lastMonday.getDate() - i * 7);
    const end = new Date(start);
    end.setDate(start.getDate() + 6);
    const fmt = (d) =>
      `${d.toLocaleString('en', { month: 'short' })} ${d.getDate()}, ${d.getFullYear()}`;
    periods.push({ label: `${fmt(start)} – ${fmt(end)}`, start: fmt(start), end: fmt(end) });
  }
  return periods;
}

const WEEKLY_PERIODS = generateWeeklyPeriods();

const REPORT_TYPES = ['Staff performance', 'Sales statistics'];

const LOCATIONS = [
  'Any location',
  'Punta Cana, Dominican Republic',
  'Barahona, Dominican Republic',
  'Ao Nang, Thailand',
  'Bali, Indonesia',
  'Dolomite Mountains, Italy',
  'Swiss Alps, Switzerland',
  'Mediterranean Sea',
];

// ── Icons ─────────────────────────────────────────────────────────────────────

function ChevronDown() {
  return (
    <svg viewBox="0 0 24 24" className="w-4 h-4 flex-shrink-0" fill="none" stroke="currentColor" strokeWidth="2">
      <polyline points="6 9 12 15 18 9" />
    </svg>
  );
}

function ChevronUp() {
  return (
    <svg viewBox="0 0 24 24" className="w-4 h-4 flex-shrink-0" fill="none" stroke="currentColor" strokeWidth="2">
      <polyline points="18 15 12 9 6 15" />
    </svg>
  );
}

function CalendarIcon() {
  return (
    <svg viewBox="0 0 24 24" className="w-4 h-4 flex-shrink-0 text-[#0B3857]" fill="none" stroke="currentColor" strokeWidth="2">
      <rect x="3" y="4" width="18" height="18" rx="2" ry="2" />
      <line x1="16" y1="2" x2="16" y2="6" />
      <line x1="8" y1="2" x2="8" y2="6" />
      <line x1="3" y1="10" x2="21" y2="10" />
    </svg>
  );
}

function MapPinIcon() {
  return (
    <svg viewBox="0 0 24 24" className="w-4 h-4 flex-shrink-0 text-[#0B3857]" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z" />
      <circle cx="12" cy="10" r="3" />
    </svg>
  );
}

function ReportTypeIcon() {
  return (
    <svg viewBox="0 0 24 24" className="w-4 h-4 flex-shrink-0 text-[#0B3857]" fill="none" stroke="currentColor" strokeWidth="2">
      <rect x="3" y="3" width="18" height="18" rx="2" />
      <path d="M9 9h6M9 12h6M9 15h4" />
    </svg>
  );
}

function BadgeIcon({ className = 'w-5 h-5' }) {
  return (
    <svg viewBox="0 0 24 24" className={className} fill="none" stroke="#0B3857" strokeWidth="1.75" strokeLinecap="round" strokeLinejoin="round">
      {/* Outer badge / rosette shape */}
      <path d="M12 2l2.09 1.52L16.5 2.5l1.02 2.18L20 5.5l-.5 2.4L21 10l-1.5 1.6.5 2.4-2.48.82-1.02 2.18-2.41-1-2.09 1-2.09-1-2.41 1-1.02-2.18L4 13.5l.5-2.4L3 9.5l1.5-1.6L4 5.5l2.48-.82L7.5 2.5l2.41 1z" />
      {/* Inner star */}
      <path d="M12 7.5l.9 2.7h2.85l-2.3 1.67.87 2.73L12 12.9l-2.32 1.7.87-2.73L8.25 10.2h2.85z" fill="#0B3857" stroke="none"/>
    </svg>
  );
}

function DownloadIcon() { return null; } // reserved for future use

// ── Filter dropdown button style (exact same as AllToursPage) ─────────────────
const filterBtn = (open) =>
  `w-full flex items-center gap-2 px-3 py-2 bg-white border rounded-lg text-sm cursor-pointer hover:bg-gray-50 transition-colors select-none ${
    open ? 'border-[#027EAC]' : 'border-gray-200'
  }`;

// ── Delta cell colour helper ──────────────────────────────────────────────────
function deltaClass(val) {
  if (!val || val === 'N/A') return 'text-gray-500';
  return val.startsWith('+') ? 'text-green-600 font-medium' : 'text-red-500 font-medium';
}

// ── Revenue formatter ─────────────────────────────────────────────────────────
function fmtRevenue(v) {
  return `$${Number(v).toLocaleString('en-US')}`;
}

// ── Generic Report Table ──────────────────────────────────────────────────────

const SHARED_COLS = [
  { key: 'periodStart',       label: 'Reporting period start',        title: 'Reporting period start', cellClass: 'px-3 py-3 text-gray-600 whitespace-nowrap' },
  { key: 'periodEnd',         label: 'Reporting period end',          title: 'Reporting period end',   cellClass: 'px-3 py-3 text-gray-600 whitespace-nowrap' },
  { key: 'toursSold',         label: 'Tours sold',                    title: 'Tours sold',             cellClass: 'px-3 py-3 text-gray-800 text-center' },
  { key: 'deltaToursPercent', label: 'Delta of tours sold %',         title: 'Delta of tours sold %',  cellClass: 'px-3 py-3 text-center', render: (val) => <span className={deltaClass(val)}>{val}</span> },
  { key: 'avgFeedbackRate',   label: 'Average Feedback rate (1-5)',   title: <>Average Feedback for<br/>Travel experience (1 to 5)</>, cellClass: 'px-3 py-3 text-gray-800 text-center' },
  { key: 'minFeedbackRate',   label: 'Min Feedback rate (1-5)',       title: <>Minimum Feedback rate<br/>(1 to 5)</>, cellClass: 'px-3 py-3 text-gray-800 text-center' },
  { key: 'deltaAvgFeedback',  label: 'Delta of Avg Feedback %',      title: 'Delta of Average Feedback %', cellClass: 'px-3 py-3 text-center', render: (val) => <span className={deltaClass(val)}>{val}</span> },
  { key: 'revenueUsd',        label: 'Revenue (USD)',                 title: 'Revenue (USD)',          cellClass: 'px-3 py-3 text-gray-800 text-right whitespace-nowrap', render: fmtRevenue },
  { key: 'deltaRevenue',      label: 'Delta of revenue %',           title: 'Delta of revenue %',      cellClass: 'px-3 py-3 text-center', render: (val) => <span className={deltaClass(val)}>{val}</span> },
];

const AGENT_COLS = [
  { key: 'agentName',  label: 'Travel Agent',        title: 'Travel Agent',        cellClass: 'px-3 py-3 font-medium text-gray-800 whitespace-nowrap' },
  { key: 'agentEmail', label: 'Travel Agent e-mail', title: 'Travel Agent e-mail', cellClass: 'px-3 py-3 text-[#027EAC] whitespace-nowrap' },
  ...SHARED_COLS,
];

const TOUR_COLS = [
  { key: 'tourName', label: 'Tour name', title: 'Tour name', cellClass: 'px-3 py-3 font-medium text-gray-800 whitespace-nowrap' },
  { key: 'country',  label: 'Country',   title: 'Country',   cellClass: 'px-3 py-3 text-gray-600 whitespace-nowrap' },
  { key: 'city',     label: 'City',      title: 'City',      cellClass: 'px-3 py-3 text-[#027EAC] whitespace-nowrap' },
  ...SHARED_COLS,
];

function ReportTable({ columns, rows }) {
  return (
    <div className="overflow-x-auto">
      <table className="min-w-full text-sm border-collapse bg-white">
        <thead className="bg-[#F5F9FA] border-b border-[#D5E1E8]">
          <tr>
            {columns.map((c, idx) => {
              const thBaseClass = "py-4 px-3 text-[12px] font-extrabold text-[#0B3857] leading-tight text-center relative align-middle group cursor-default";
              const thSeparatorClass = idx > 0 ? "before:absolute before:top-1/2 before:-translate-y-1/2 before:h-1/2 before:left-0 before:w-[1px] before:bg-[#D5E1E8]" : "";

              const isFirst = idx === 0;
              const isLast  = idx === columns.length - 1;
              const tooltipAlignClass = isFirst ? "left-0" : isLast ? "right-0" : "left-1/2 -translate-x-1/2";
              const arrowAlignClass   = isFirst ? "left-6" : isLast ? "right-6"  : "left-1/2 -translate-x-1/2";

              return (
                <th
                  key={c.key}
                  className={`${thBaseClass} ${thSeparatorClass}`}
                >
                  <span
                    className="inline-block mx-auto"
                    style={{
                      display: '-webkit-box',
                      WebkitLineClamp: 2,
                      WebkitBoxOrient: 'vertical',
                      overflow: 'hidden',
                      maxWidth: 120,
                    }}
                  >
                    {c.label}
                  </span>

                  {c.title && (
                    <div className={`absolute top-full ${tooltipAlignClass} hidden group-hover:block z-50 pt-2 pointer-events-none`}>
                      <div className="bg-white border border-gray-100 shadow-[0_2px_10px_rgba(0,0,0,0.08)] rounded p-2.5 w-max text-left relative mx-auto">
                        <div className={`absolute -top-[5px] ${arrowAlignClass} w-2.5 h-2.5 bg-white border-t border-l border-gray-100 rotate-45 z-0`}></div>
                        <div className="text-[11px] text-[#0B3857] font-bold leading-[1.3] relative z-20 whitespace-nowrap normal-case tracking-normal">
                          {c.title}
                        </div>
                      </div>
                    </div>
                  )}
                </th>
              );
            })}
          </tr>
        </thead>
        <tbody>
          {rows.map((r, rowIndex) => (
            <tr key={r.agentEmail || r.tourName || rowIndex} className="border-b border-gray-100 hover:bg-gray-50 transition-colors">
              {columns.map((c) => (
                <td key={c.key} className={c.cellClass}>
                  {c.render ? c.render(r[c.key], r) : r[c.key]}
                </td>
              ))}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

// ── KPI Summary Cards ─────────────────────────────────────────────────────────

function KpiCard({ label, value, delta }) {
  const isPositive = delta?.startsWith('+');
  const isNegative = delta?.startsWith('-');
  let deltaColor;
  if (isPositive) {
    deltaColor = 'text-green-600';
  } else if (isNegative) {
    deltaColor = 'text-red-500';
  } else {
    deltaColor = 'text-gray-400';
  }

  return (
    <div className="bg-white rounded-2xl shadow-sm border border-gray-100 px-5 py-4 flex flex-col gap-1 min-w-[160px] flex-1">
      <p className="text-xs text-gray-500 font-medium uppercase tracking-wide">{label}</p>
      <p className="text-2xl font-extrabold text-[#0B3857]">{value}</p>
      {delta && (
        <p className={`text-xs font-bold ${deltaColor}`}>
          {delta} vs previous period
        </p>
      )}
    </div>
  );
}

function ReportKpiCards({ rows, isAgentReport }) {
  if (!rows || rows.length === 0) return null;

  const totalToursSold = rows.reduce((sum, r) => sum + (Number(r.toursSold) || 0), 0);
  const totalRevenue   = rows.reduce((sum, r) => sum + (Number(r.revenueUsd) || 0), 0);
  const avgFeedback    = (
    rows.reduce((sum, r) => sum + (Number(r.avgFeedbackRate) || 0), 0) / rows.length
  ).toFixed(1);

  const topRow = [...rows].sort((a, b) => (Number(b.toursSold) || 0) - (Number(a.toursSold) || 0))[0];
  const topLabel = isAgentReport ? topRow?.agentName : topRow?.tourName;

  return (
    <div className="flex flex-wrap gap-3 mb-6 mt-2">
      <KpiCard label="Total tours sold" value={totalToursSold.toLocaleString('en-US')} />
      <KpiCard label="Total revenue" value={`$${totalRevenue.toLocaleString('en-US')}`} />
      <KpiCard label="Avg feedback score" value={`${avgFeedback} / 5`} />
      {topLabel && (
        <KpiCard label={isAgentReport ? 'Top agent' : 'Top tour'} value={topLabel} />
      )}
    </div>
  );
}

// ── AI Summary components ─────────────────────────────────────────────────────

KpiCard.propTypes = {
  label: PropTypes.string.isRequired,
  value: PropTypes.oneOfType([PropTypes.string, PropTypes.number]).isRequired,
  delta: PropTypes.string,
};

KpiCard.defaultProps = { delta: null };

ReportKpiCards.propTypes = {
  rows:          PropTypes.arrayOf(PropTypes.object).isRequired,
  isAgentReport: PropTypes.bool.isRequired,
};

function AiSummaryLoading() {
  return (
    <div className="mt-6 bg-white rounded-2xl shadow-sm border border-gray-100 p-6">
      <div className="flex items-center gap-2 mb-5">
        <h3 className="text-base font-bold text-[#0B3857]">AI summary</h3>
      </div>
      <div className="flex flex-col items-center justify-center py-10 gap-3 text-gray-500">
        <svg className="animate-spin w-6 h-6 text-[#027EAC]" viewBox="0 0 24 24" fill="none">
          <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4" />
          <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8v4a4 4 0 00-4 4H4z" />
        </svg>
        <p className="text-sm">AI is analyzing your report…</p>
      </div>
    </div>
  );
}

function AiSummaryError({ message, onRetry }) {
  return (
    <div className="mt-6 bg-white rounded-2xl shadow-sm border border-red-100 p-6">
      <div className="flex items-center gap-2 mb-4">
        <h3 className="text-base font-bold text-[#0B3857]">AI summary</h3>
      </div>
      <p className="text-sm text-red-600 mb-4">{message || 'AI analysis failed. Please try again.'}</p>
      <button
        type="button"
        onClick={onRetry}
        className="text-sm font-bold text-[#027EAC] border border-[#027EAC] px-4 py-1.5 rounded-lg hover:bg-[#e8f4f8] transition-colors"
      >
        Retry
      </button>
    </div>
  );
}

AiSummaryError.propTypes = {
  message: PropTypes.string.isRequired,
  onRetry: PropTypes.func.isRequired,
};

const AI_SECTION_CONFIG = [
  { key: 'summary',            title: 'Summary',                   isSummary: true },
  { key: 'keyTrends',          title: 'Key trends' },
  { key: 'anomalies',          title: 'Anomalies & issues' },
  { key: 'actionableInsights', title: 'Actionable recommendations' },
];

function AiSummary({ summary, keyTrends, anomalies, actionableInsights }) {
  const listSections = AI_SECTION_CONFIG.filter((s) => !s.isSummary);

  return (
    <div className="mt-6 bg-white rounded-2xl shadow-sm border border-gray-100 p-6">
      <div className="flex items-center gap-2 mb-5">
        <h3 className="text-base font-bold text-[#0B3857]">AI summary</h3>
      </div>

      {summary && (
        <>
          <div className="flex items-center gap-2 py-4">
            <img src={Bulb} alt="Section icon" />
            <h4 className="text-sm font-semibold text-[#0B3857]">Summary</h4>
          </div>
          <p className="ml-6 text-sm text-[#0B3857] pb-3 leading-relaxed">{summary}</p>
          <hr className="border-gray-100" />
        </>
      )}

      <div className="space-y-0">
        {listSections.map(({ key, title }, i) => {
          const items = { keyTrends, anomalies, actionableInsights }[key] || [];
          if (items.length === 0) return null;
          return (
            <div key={key}>
              <div className="flex items-center gap-2 py-4">
                <img src={Bulb} alt="Section icon" />
                <h4 className="text-sm font-semibold text-[#0B3857]">{title}</h4>
              </div>
              <ul className="ml-6 space-y-1.5 pb-3">
                {items.map((item) => (
                  <li key={item} className="text-sm text-[#0B3857] flex gap-2 items-start">
                    <span className="mt-2 w-1.5 h-1.5 rounded-full bg-[#0B3857] flex-shrink-0" />
                    {item}
                  </li>
                ))}
              </ul>
              {i < listSections.length - 1 && <hr className="border-gray-100" />}
            </div>
          );
        })}
      </div>
    </div>
  );
}

AiSummary.propTypes = {
  summary:            PropTypes.string,
  keyTrends:          PropTypes.arrayOf(PropTypes.string),
  anomalies:          PropTypes.arrayOf(PropTypes.string),
  actionableInsights: PropTypes.arrayOf(PropTypes.string),
};

AiSummary.defaultProps = {
  summary:            '',
  keyTrends:          [],
  anomalies:          [],
  actionableInsights: [],
};

function UserManagementTab({ type }) {
  const isAdminList = type === 'ADMIN';
  const title = isAdminList ? 'Admins List' : 'Travel Agents List';
  const addLabel = isAdminList ? 'Add Admin' : 'Add Travel Agent';
  const successLabel = isAdminList ? 'Admin list updated successfully' : 'Travel Agent list updated successfully';

  const [showArchived, setShowArchived] = useState(false);
  const [page, setPage] = useState(0);
  const [size] = useState(10);
  const [data, setData] = useState({ users: [], totalPages: 1, page: 0 });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [email, setEmail] = useState('');
  const [notice, setNotice] = useState(null);
  const [submitting, setSubmitting] = useState(false);
  const [updatingId, setUpdatingId] = useState(null);

  async function loadUsers() {
    setLoading(true);
    setError(null);
    try {
      const result = await fetchAdminUsers({ type, showArchived, page, size });
      setData(result);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadUsers();
  }, [type, showArchived, page]);

  async function handleInvite(e) {
    e.preventDefault();
    if (!email.trim()) return;
    setSubmitting(true);
    setNotice(null);
    setError(null);
    try {
      const result = await inviteAdminUser(email, type);
      setNotice(result.message || successLabel);
      setEmail('');
      setPage(0);
      await loadUsers();
    } catch (err) {
      setError(err.message);
    } finally {
      setSubmitting(false);
    }
  }

  async function handleStatusChange(user, status) {
    setUpdatingId(user.id);
    setNotice(null);
    setError(null);
    try {
      const result = await updateAdminUserStatus(user.id, status);
      setNotice(result.message || successLabel);
      await loadUsers();
    } catch (err) {
      setError(err.message);
    } finally {
      setUpdatingId(null);
    }
  }

  async function handleResendInvitation(user) {
    setUpdatingId(user.id);
    setNotice(null);
    setError(null);
    try {
      const result = await resendAdminInvitation(user.id, type);
      setNotice(result.message || 'Invitation resent successfully.');
      await loadUsers();
    } catch (err) {
      setError(err.message);
    } finally {
      setUpdatingId(null);
    }
  }

  return (
    <div className="max-w-6xl mx-auto px-4 pb-10">
      <div className="bg-white rounded-2xl shadow-md p-5 mb-4">
        <h2 className="text-xl font-bold text-gray-800 mb-4">{title}</h2>
        <form onSubmit={handleInvite} className="flex flex-wrap gap-3 items-center">
          <input
            type="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            placeholder="Enter e-mail address"
            className="flex-1 min-w-[240px] border border-gray-200 rounded-lg px-3 py-2 text-sm"
            required
          />
          <button
            type="submit"
            disabled={submitting}
            className="bg-[#027EAC] text-white px-4 py-2 rounded-lg text-sm font-bold hover:bg-[#025e82] disabled:opacity-50"
          >
            {submitting ? 'Saving...' : addLabel}
          </button>
          <label className="flex items-center gap-2 text-sm text-gray-700">
            <input
              type="checkbox"
              checked={showArchived}
              onChange={(e) => {
                setShowArchived(e.target.checked);
                setPage(0);
              }}
            />
            Show Archived Users
          </label>
        </form>
        {notice && <p className="text-emerald-700 text-sm mt-3">{notice}</p>}
        {error && <p className="text-red-600 text-sm mt-3">{error}</p>}
      </div>

      <div className="bg-white rounded-2xl shadow-md overflow-x-auto">
        <table className="min-w-full text-sm">
          <thead className="bg-[#F5F9FA] border-b border-[#D5E1E8]">
            <tr>
              <th className="text-left px-4 py-3 font-bold text-[#0B3857]">Name</th>
              <th className="text-left px-4 py-3 font-bold text-[#0B3857]">E-mail</th>
              <th className="text-left px-4 py-3 font-bold text-[#0B3857]">Last login date</th>
              <th className="text-left px-4 py-3 font-bold text-[#0B3857]">Date added</th>
              <th className="text-left px-4 py-3 font-bold text-[#0B3857]">Status</th>
              <th className="text-left px-4 py-3 font-bold text-[#0B3857]">Actions</th>
            </tr>
          </thead>
          <tbody>
            {!loading && data.users?.length === 0 && (
              <tr>
                <td colSpan={6} className="px-4 py-8 text-center text-gray-500">No users found</td>
              </tr>
            )}
            {data.users?.map((user) => (
              <tr key={`${user.id}-${user.email}`} className="border-b border-gray-100">
                <td className="px-4 py-3 text-gray-800">{user.name || '—'}</td>
                <td className="px-4 py-3 text-[#027EAC]">{user.email}</td>
                <td className="px-4 py-3 text-gray-600">{user.lastLoginDate || '—'}</td>
                <td className="px-4 py-3 text-gray-600">{user.dateAdded || '—'}</td>
                <td className="px-4 py-3">
                  <span className={`px-2 py-1 rounded text-xs font-bold ${
                    user.status === 'ACTIVE'
                      ? 'bg-emerald-100 text-emerald-800'
                      : user.status === 'BLOCKED'
                        ? 'bg-amber-100 text-amber-800'
                        : user.status === 'ARCHIVED'
                          ? 'bg-gray-200 text-gray-700'
                          : user.status === 'EXPIRED'
                            ? 'bg-red-100 text-red-800'
                            : 'bg-sky-100 text-sky-800'
                  }`}>
                    {user.status}
                  </span>
                </td>
                <td className="px-4 py-3">
                  {!user.registered && <span className="text-xs text-gray-400">Awaiting registration</span>}
                  {user.registered && user.status === 'EXPIRED' && (
                    <button
                      type="button"
                      disabled={updatingId === user.id}
                      onClick={() => handleResendInvitation(user)}
                      className="px-3 py-1 border border-[#027EAC] bg-[#027EAC] text-white rounded text-xs font-bold hover:bg-[#025e82] disabled:opacity-50"
                    >
                      {updatingId === user.id ? 'Sending...' : 'Resend invitation'}
                    </button>
                  )}
                  {user.registered && user.status !== 'EXPIRED' && (
                    <div className="flex flex-wrap gap-2">
                      {user.status === 'ACTIVE' && (
                        <button
                          type="button"
                          disabled={updatingId === user.id}
                          onClick={() => handleStatusChange(user, 'BLOCKED')}
                          className="px-3 py-1 border border-[#015878] text-[#015878] rounded text-xs font-bold hover:bg-[#015878] hover:text-white"
                        >
                          Block
                        </button>
                      )}
                      {(user.status === 'BLOCKED' || user.status === 'ARCHIVED') && (
                        <button
                          type="button"
                          disabled={updatingId === user.id}
                          onClick={() => handleStatusChange(user, 'ACTIVE')}
                          className="px-3 py-1 border border-[#015878] text-[#015878] rounded text-xs font-bold hover:bg-[#015878] hover:text-white"
                        >
                          {user.status === 'ARCHIVED' ? 'Restore' : 'Activate'}
                        </button>
                      )}
                      {user.status !== 'ARCHIVED' && (
                        <button
                          type="button"
                          disabled={updatingId === user.id}
                          onClick={() => handleStatusChange(user, 'ARCHIVED')}
                          className="px-3 py-1 border border-red-600 text-red-600 rounded text-xs font-bold hover:bg-red-600 hover:text-white"
                        >
                          Archive
                        </button>
                      )}
                    </div>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <div className="flex justify-end items-center gap-3 mt-4">
        <button
          type="button"
          disabled={loading || (data.page || 0) <= 0}
          onClick={() => setPage((p) => Math.max(0, p - 1))}
          className="px-3 py-1.5 border border-gray-300 rounded text-sm disabled:opacity-40"
        >
          Previous
        </button>
        <span className="text-sm text-gray-600">
          Page {(data.page || 0) + 1} / {Math.max(1, data.totalPages || 1)}
        </span>
        <button
          type="button"
          disabled={loading || (data.page || 0) >= (Math.max(1, data.totalPages || 1) - 1)}
          onClick={() => setPage((p) => p + 1)}
          className="px-3 py-1.5 border border-gray-300 rounded text-sm disabled:opacity-40"
        >
          Next
        </button>
      </div>
    </div>
  );
}

// ── Main page ─────────────────────────────────────────────────────────────────

export default function ReportsPage() {
  const [adminTab, setAdminTab] = useState('reports');

  // Filter state
  const [selectedReportType, setSelectedReportType] = useState('');
  const [selectedPeriod,     setSelectedPeriod]     = useState(null);
  const [selectedLocation,   setSelectedLocation]   = useState('');

  // Dropdown open/close
  const [showTypeDrop,     setShowTypeDrop]     = useState(false);
  const [showPeriodDrop,   setShowPeriodDrop]   = useState(false);
  const [showLocationDrop, setShowLocationDrop] = useState(false);
  const [showDownloadMenu, setShowDownloadMenu] = useState(false);

  // New Date / Duration States to match AllToursPage exactly
  const [calendarDate, setCalendarDate] = useState(() => {
    const now = new Date();
    return new Date(now.getFullYear(), now.getMonth(), 1);
  });
  const [startDate, setStartDate] = useState(null);
  const [rangeEndDate, setRangeEndDate] = useState(null);
  const [selectedDuration, setSelectedDuration] = useState('');

  // Report data
  const [reportData, setReportData] = useState(null);
  const [loading,    setLoading]    = useState(false);
  const [loadError,  setLoadError]  = useState(null);

  // AI analysis data
  const [aiData,    setAiData]    = useState(null);
  const [aiLoading, setAiLoading] = useState(false);
  const [aiError,   setAiError]   = useState(null);

  const downloadRef = useRef(null);

  // Close all dropdowns on outside click
  useEffect(() => {
    function handleOutside(e) {
      if (e.target.closest('[data-dropdown-root]')) return;
      setShowTypeDrop(false);
      setShowPeriodDrop(false);
      setShowLocationDrop(false);
    }
    document.addEventListener('mousedown', handleOutside);
    return () => document.removeEventListener('mousedown', handleOutside);
  }, []);

  // Close download menu on outside click
  useEffect(() => {
    function handleOutside(e) {
      if (downloadRef.current && !downloadRef.current.contains(e.target)) {
        setShowDownloadMenu(false);
      }
    }
    document.addEventListener('mousedown', handleOutside);
    return () => document.removeEventListener('mousedown', handleOutside);
  }, []);

  function closeOthers(keep) {
    if (keep !== 'type')     setShowTypeDrop(false);
    if (keep !== 'period')   setShowPeriodDrop(false);
    if (keep !== 'location') setShowLocationDrop(false);
  }

  // --- Calendar logic from AllToursPage ---
  const effectiveEndDate =
    rangeEndDate ??
    (startDate && selectedDuration
      ? endDateFromStartAndOffsetDays(startDate, DURATION_DAYS_MAP[selectedDuration])
      : null);

  function compareCalendarDay(a, b) {
    const da = new Date(a.getFullYear(), a.getMonth(), a.getDate()).getTime();
    const db = new Date(b.getFullYear(), b.getMonth(), b.getDate()).getTime();
    return da - db;
  }

  function handleCalendarDayClick(day) {
    if (!startDate || rangeEndDate) {
      setStartDate(day);
      setRangeEndDate(null);
      setSelectedDuration('');
      return;
    }
    if (compareCalendarDay(day, startDate) < 0) {
      setStartDate(day);
      setRangeEndDate(null);
      setSelectedDuration('');
      return;
    }
    setRangeEndDate(day);
    const span = daySpanInclusive(startDate, day);
    setSelectedDuration(inferDurationOptionFromInclusiveDays(span));

    // Automatically set the report period when selection is completed
    const endDate = rangeEndDate || endDateFromStartAndOffsetDays(startDate, DURATION_DAYS_MAP[inferDurationOptionFromInclusiveDays(span)]);
    if(endDate) {
       // Optional: automatically apply or prepare the report dates if needed
    }
  }

  function handleDurationOptionChange(dur) {
    setSelectedDuration((prev) => {
      const next = prev === dur ? '' : dur;
      if (startDate && next) {
        setRangeEndDate(endDateFromStartAndOffsetDays(startDate, DURATION_DAYS_MAP[next]));
      }
      return next;
    });
  }

  function getCalendarDays(year, month) {
    const firstDay = new Date(year, month, 1);
    const lastDay = new Date(year, month + 1, 0);
    let startDow = firstDay.getDay();
    if (startDow === 0) startDow = 7;
    startDow -= 1; // Monday = 0

    const days = [];
    for (let i = 0; i < startDow; i++) days.push(null);
    for (let d = 1; d <= lastDay.getDate(); d++) {
      days.push(new Date(year, month, d));
    }
    return days;
  }

  function formatDate(date) {
    if (!date) return '';
    return `${date.toLocaleString('en', { month: 'short' })} ${date.getDate()}`;
  }

  function isSameDay(a, b) {
    if (!a || !b) return false;
    return (
      a.getFullYear() === b.getFullYear() &&
      a.getMonth() === b.getMonth() &&
      a.getDate() === b.getDate()
    );
  }

  const calendarDays = getCalendarDays(calendarDate.getFullYear(), calendarDate.getMonth());
  const monthLabel = calendarDate.toLocaleString('en', { month: 'long', year: 'numeric' });

  const dateLabel = (() => {
    if (!startDate && !selectedDuration) return 'Any start date, any durati...';
    const parts = [];
    if (startDate) {
      parts.push(
        effectiveEndDate
          ? `${formatDate(startDate)} - ${formatDate(effectiveEndDate)}`
          : formatDate(startDate)
      );
    }
    if (selectedDuration) parts.push(selectedDuration);
    return parts.join(', ');
  })();
  // ------------------------------------

  // ISO date helper for backend (YYYY-MM-DD)
  function toIsoDate(d) {
    if (!d) return '';
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
  }

  async function handleGenerate() {
    if (!selectedReportType) {
      alert('Please select a report type.');
      return;
    }
    setLoading(true);
    setLoadError(null);
    setReportData(null);
    setAiData(null);
    setAiError(null);
    try {
      const data = await fetchReport({
        reportType:  selectedReportType === 'Staff performance' ? 'AGENT' : 'TOUR',
        periodStart: startDate ? toIsoDate(startDate) : '',
        periodEnd:   effectiveEndDate ? toIsoDate(effectiveEndDate) : '',
        location: selectedLocation === 'Any location' ? '' : selectedLocation,
      });
      setReportData(data);
    } catch (e) {
      setLoadError(e.message || 'Failed to generate report');
    } finally {
      setLoading(false);
    }
  }

  async function handleAnalyze() {
    setAiLoading(true);
    setAiError(null);
    setAiData(null);
    try {
      const result = await analyzeReport({
        reportType:  selectedReportType === 'Staff performance' ? 'AGENT' : 'TOUR',
        periodStart: startDate ? toIsoDate(startDate) : '',
        periodEnd:   effectiveEndDate ? toIsoDate(effectiveEndDate) : '',
        location:    selectedLocation === 'Any location' ? '' : selectedLocation,
      });
      setAiData(result);
    } catch (e) {
      setAiError(e.message || 'AI analysis failed. Please try again.');
    } finally {
      setAiLoading(false);
    }
  }

  // Download handlers
  const isAgentReport = selectedReportType === 'Staff performance';

  function handleDownloadCsv() {
    if (!reportData) return;
    setShowDownloadMenu(false);
    if (isAgentReport) downloadAgentCsv(reportData.agentRows);
    else               downloadTourCsv(reportData.tourRows);
  }

  function handleDownloadExcel() {
    if (!reportData) return;
    setShowDownloadMenu(false);
    // Same CSV format — Excel opens it natively
    if (isAgentReport) downloadAgentCsv(reportData.agentRows, 'agent-performance.xlsx');
    else               downloadTourCsv(reportData.tourRows,  'sales-statistics.xlsx');
  }

  function handleDownloadPdf() {
    setShowDownloadMenu(false);
    globalThis.print();
  }

  let rows = [];
  if (reportData) {
    rows = isAgentReport ? reportData.agentRows : reportData.tourRows;
  }

  // Labels
  const typeBtnLabel     = selectedReportType  || 'Select report type';
  const locationBtnLabel = selectedLocation    || 'Select location';

  return (
    <div className="min-h-screen" style={{ backgroundColor: '#e8f4f8' }}>
      <Navbar activePage="admin" />

      {/* Admin Dashboard Tabs */}
      <div className="pt-8 pb-4 flex justify-center gap-4">
        <button
          onClick={() => setAdminTab('reports')}
          className={`px-4 py-2 rounded-lg font-bold text-sm transition-colors ${
            adminTab === 'reports' ? 'bg-[#027EAC] text-white' : 'bg-white text-gray-700 hover:bg-gray-100'
          }`}
        >
          Reports
        </button>
        <button
          onClick={() => setAdminTab('travel-agents')}
          className={`px-4 py-2 rounded-lg font-bold text-sm transition-colors ${
            adminTab === 'travel-agents' ? 'bg-[#027EAC] text-white' : 'bg-white text-gray-700 hover:bg-gray-100'
          }`}
        >
          Travel Agents List
        </button>
        <button
          onClick={() => setAdminTab('admins')}
          className={`px-4 py-2 rounded-lg font-bold text-sm transition-colors ${
            adminTab === 'admins' ? 'bg-[#027EAC] text-white' : 'bg-white text-gray-700 hover:bg-gray-100'
          }`}
        >
          Admins List
        </button>
        <button
          onClick={() => setAdminTab('feedback')}
          className={`px-4 py-2 rounded-lg font-bold text-sm transition-colors ${
            adminTab === 'feedback' ? 'bg-[#027EAC] text-white' : 'bg-white text-gray-700 hover:bg-gray-100'
          }`}
        >
          Feedback Moderation
        </button>
      </div>

      {adminTab === 'reports' ? (
        <>
          {/* ── Filter section ─────────────────────────────────────────────────── */}
          <div className="pb-8">
            <h2 className="text-2xl font-bold text-center text-gray-800 mb-7">
              Generate a report
            </h2>

            <div className="max-w-5xl mx-auto px-4">
              <div className="bg-white rounded-2xl shadow-md px-5 py-4 flex flex-wrap gap-3 items-stretch">

                {/* Report type dropdown */}
                <div className="relative flex-1 min-w-[180px]" data-dropdown-root>
                  <button
                    className={filterBtn(showTypeDrop)}
                    onClick={() => { closeOthers('type'); setShowTypeDrop((v) => !v); }}
                  >
                    <ReportTypeIcon />
                    <span className="flex-1 text-left text-gray-600 truncate">{typeBtnLabel}</span>
                    {showTypeDrop ? <ChevronUp /> : <ChevronDown />}
                  </button>

                  {showTypeDrop && (
                    <div className="absolute top-full left-0 right-0 mt-1 bg-white border border-gray-200 rounded-xl shadow-xl z-30 overflow-hidden">
                      {REPORT_TYPES.map((t) => (
                        <button
                          key={t}
                          className={`w-full text-left px-4 py-2.5 text-sm hover:bg-gray-50 transition-colors ${
                            selectedReportType === t ? 'text-[#027EAC] font-medium' : 'text-gray-700'
                          }`}
                          onClick={() => { setSelectedReportType(t); setShowTypeDrop(false); }}
                        >
                          {t}
                        </button>
                      ))}
                    </div>
                  )}
                </div>

                {/* Period dropdown */}
                <div className="relative flex-1 min-w-[220px]" data-dropdown-root>
                  <button
                    className={filterBtn(showPeriodDrop)}
                    onClick={() => { closeOthers('period'); setShowPeriodDrop((v) => !v); }}
                  >
                    <CalendarIcon />
                    <span className="flex-1 text-left text-gray-600 truncate">{dateLabel}</span>
                    {showPeriodDrop ? <ChevronUp /> : <ChevronDown />}
                  </button>

                  {showPeriodDrop && (
                    <div className="absolute top-full left-0 mt-1 bg-white border border-gray-200 rounded-xl shadow-xl z-30 flex">
                      {/* Calendar */}
                      <div className="p-4 min-w-[260px]">
                        <p className="text-sm font-semibold text-gray-700 mb-3">Start date</p>
                        <div className="flex items-center justify-between mb-2">
                          <button
                            onClick={() =>
                              setCalendarDate((d) => new Date(d.getFullYear(), d.getMonth() - 1, 1))
                            }
                            className="p-1.5 hover:bg-gray-100 rounded-md"
                          >
                            <svg viewBox="0 0 24 24" className="w-4 h-4" fill="none" stroke="currentColor" strokeWidth="2">
                              <polyline points="15 18 9 12 15 6" />
                            </svg>
                          </button>
                          <span className="text-sm font-medium">{monthLabel}</span>
                          <button
                            onClick={() =>
                              setCalendarDate((d) => new Date(d.getFullYear(), d.getMonth() + 1, 1))
                            }
                            className="p-1.5 hover:bg-gray-100 rounded-md"
                          >
                            <svg viewBox="0 0 24 24" className="w-4 h-4" fill="none" stroke="currentColor" strokeWidth="2">
                              <polyline points="9 18 15 12 9 6" />
                            </svg>
                          </button>
                        </div>

                        <div className="grid grid-cols-7 mb-1">
                          {['M', 'T', 'W', 'T', 'F', 'S', 'S'].map((d, i) => (
                            <div key={i} className="text-center text-xs text-gray-400 py-1">
                              {d}
                            </div>
                          ))}
                        </div>

                        <div className="grid grid-cols-7 gap-y-1">
                          {calendarDays.map((day, i) => {
                            if (!day) return <div key={i} />;
                            const isStart = isSameDay(day, startDate);
                            const isEnd = effectiveEndDate && isSameDay(day, effectiveEndDate);
                            const isSingleDay = isStart && isEnd;
                            const hasRange = !!(startDate && effectiveEndDate && !isSingleDay);
                            const inRange =
                              hasRange &&
                              compareCalendarDay(day, startDate) > 0 &&
                              compareCalendarDay(day, effectiveEndDate) < 0;

                            // Disable past dates
                            const today = new Date();
                            today.setHours(0, 0, 0, 0);
                            const isPast = compareCalendarDay(day, today) < 0;

                            // Wrapper background: rectangular strip with half-gradients on start/end
                            const col = i % 7; // 0=Mon … 6=Sun
                            let wrapperStyle = {};
                            if (!isSingleDay && !isPast) {
                              if (isStart && hasRange) {
                                if (col !== 6) {
                                  wrapperStyle.background = 'linear-gradient(to right, transparent 50%, #EDF4FA 50%)';
                            }
                          } else if (isEnd && hasRange) {
                            if (col !== 0) {
                              wrapperStyle.background = 'linear-gradient(to left, transparent 50%, #EDF4FA 50%)';
                            }
                          } else if (inRange) {
                            wrapperStyle.backgroundColor = '#EDF4FA';
                          }
                        }

                        return (
                          <div key={i} className="flex items-center justify-center h-7" style={wrapperStyle}>
                            <button
                              type="button"
                              onClick={() => !isPast && handleCalendarDayClick(day)}
                              disabled={isPast}
                              className={[
                                'text-center text-xs w-7 h-7 flex items-center justify-center flex-shrink-0 transition-colors rounded-full',
                                isPast
                                  ? 'text-gray-300 cursor-not-allowed'
                                  : isStart || isEnd
                                  ? 'bg-[#027EAC] text-white font-semibold'
                                  : inRange
                                  ? 'text-[#027EAC]'
                                  : 'hover:bg-gray-100 text-gray-700',
                              ].join(' ')}
                            >
                              {day.getDate()}
                            </button>
                          </div>
                        );
                      })}
                    </div>
                  </div>

                  {/* Duration */}
                  <div className="p-4 border-l border-gray-100 min-w-[150px]">
                    <p className="text-sm font-semibold text-gray-700 mb-3">Duration</p>
                    <div className="space-y-2.5">
                      {DURATION_OPTIONS.map((dur) => (
                        <label key={dur} className="flex items-center gap-2 cursor-pointer">
                          <input
                            type="checkbox"
                            checked={selectedDuration === dur}
                            onChange={() => handleDurationOptionChange(dur)}
                            className="accent-[#027EAC] w-4 h-4"
                          />
                          <span className="text-sm text-gray-700">{dur}</span>
                        </label>
                      ))}
                    </div>
                  </div>
                </div>
              )}
            </div>

            {/* Location dropdown */}
            <div className="relative flex-1 min-w-[180px]" data-dropdown-root>
              <button
                className={filterBtn(showLocationDrop)}
                onClick={() => { closeOthers('location'); setShowLocationDrop((v) => !v); }}
              >
                <MapPinIcon />
                <span className="flex-1 text-left text-gray-600 truncate">{locationBtnLabel}</span>
                {showLocationDrop ? <ChevronUp /> : <ChevronDown />}
              </button>

              {showLocationDrop && (
                <div className="absolute top-full left-0 mt-1 bg-white border border-gray-200 rounded-xl shadow-xl z-30 min-w-[240px] max-h-64 overflow-y-auto">
                  {LOCATIONS.map((loc) => (
                    <button
                      key={loc}
                      className={`w-full text-left px-4 py-2.5 text-sm hover:bg-gray-50 transition-colors ${
                        selectedLocation === loc ? 'text-[#027EAC] font-medium' : 'text-gray-700'
                      }`}
                      onClick={() => { setSelectedLocation(loc); setShowLocationDrop(false); }}
                    >
                      {loc}
                    </button>
                  ))}
                </div>
              )}
            </div>

            {/* Generate button */}
            <button
              type="button"
              onClick={handleGenerate}
              disabled={loading}
              className="flex-shrink-0 bg-[#027EAC] text-white px-6 py-2 rounded-lg text-sm font-medium hover:bg-[#025e82] transition-colors disabled:opacity-60 disabled:cursor-not-allowed whitespace-nowrap"
            >
              {loading ? 'Generating…' : 'Generate report'}
            </button>
          </div>
        </div>
      </div>

      {/* ── Report section ─────────────────────────────────────────────────── */}
      <div className="max-w-5xl mx-auto px-4 pb-12">

        {loadError && (
          <div className="text-center py-12 text-red-500">
            <p className="text-lg font-medium mb-1">Could not generate report</p>
            <p className="text-sm">{loadError}</p>
          </div>
        )}

        {loading && (
          <div className="text-center py-16 text-gray-500">
            <p className="text-sm">Generating report…</p>
          </div>
        )}

        {!loading && reportData && (
          <>
            {/* "Report" heading — directly on page background, no card */}
            <h3 className="text-base font-bold text-[#0B3857] mb-3">Report</h3>

            {/* KPI summary cards */}
            <ReportKpiCards rows={rows} isAgentReport={isAgentReport} />

            {/* Table — no wrapping card, white rows on the light-blue background */}
            <div className="overflow-x-auto">
              {rows.length === 0 && (
                <p className="text-center text-gray-500 text-sm py-8">
                  No data available for the selected filters.
                </p>
              )}
              {rows.length > 0 && <ReportTable columns={isAgentReport ? AGENT_COLS : TOUR_COLS} rows={rows} />}
            </div>

            {/* Download button — standalone, right-aligned, no surrounding box */}
            <div className="flex justify-end mt-3 mb-6">
              <div className="relative" ref={downloadRef}>
                <button
                  type="button"
                  onClick={() => setShowDownloadMenu((v) => !v)}
                  className="flex items-center gap-1 border-2 border-[#027EAC] text-[#027EAC] bg-white px-2 py-1 rounded-xl text-sm font-bold hover:bg-[#e8f4f8] transition-colors"
                  style={{ fontFamily: 'Nunito, sans-serif' }}
                >
                  Download
                  {showDownloadMenu ? <ChevronUp /> : <ChevronDown />}
                </button>

                {showDownloadMenu && (
                  <div className="absolute right-0 top-full mt-2 bg-white border border-gray-200 rounded-2xl shadow-xl z-30 min-w-[200px] overflow-hidden">
                    <button
                      className="w-full text-left px-5 py-3.5 text-sm font-bold text-[#0B3857] hover:bg-[#e8f4f8] transition-colors border-b border-gray-100"
                      style={{ fontFamily: 'Nunito, sans-serif' }}
                      onClick={handleDownloadPdf}
                    >
                      Download PDF
                    </button>
                    <button
                      className="w-full text-left px-5 py-3.5 text-sm font-bold text-[#0B3857] hover:bg-[#e8f4f8] transition-colors border-b border-gray-100"
                      style={{ fontFamily: 'Nunito, sans-serif' }}
                      onClick={handleDownloadExcel}
                    >
                      Download Excel
                    </button>
                    <button
                      className="w-full text-left px-5 py-3.5 text-sm font-bold text-[#0B3857] hover:bg-[#e8f4f8] transition-colors"
                      style={{ fontFamily: 'Nunito, sans-serif' }}
                      onClick={handleDownloadCsv}
                    >
                      Download CSV
                    </button>
                  </div>
                )}
              </div>
            </div>

            {/* AI Summary — has its own white card */}

            {/* Analyze with AI button */}
            <div className="flex justify-end mt-4">
              <button
                type="button"
                onClick={handleAnalyze}
                disabled={aiLoading}
                className="flex items-center gap-2 border-2 border-[#027EAC] text-[#027EAC] bg-white px-4 py-1.5 rounded-xl text-sm font-bold hover:bg-[#e8f4f8] transition-colors disabled:opacity-60 disabled:cursor-not-allowed"
                style={{ fontFamily: 'Nunito, sans-serif' }}
              >
                <svg viewBox="0 0 24 24" className="w-4 h-4 flex-shrink-0" fill="none" stroke="currentColor" strokeWidth="2">
                  <path d="M12 2a7 7 0 0 1 7 7c0 3-1.7 5.6-4.2 6.8L14 18h-4l-.8-2.2C6.7 14.6 5 12 5 9a7 7 0 0 1 7-7z" />
                  <line x1="9" y1="21" x2="15" y2="21" />
                  <line x1="10" y1="18" x2="14" y2="18" />
                </svg>
                {aiLoading ? 'Analyzing…' : 'Analyze with AI'}
              </button>
            </div>

            {aiLoading && <AiSummaryLoading />}
            {!aiLoading && aiError && <AiSummaryError message={aiError} onRetry={handleAnalyze} />}
            {!aiLoading && aiData && (
              <AiSummary
                summary={aiData.summary}
                keyTrends={aiData.keyTrends}
                anomalies={aiData.anomalies}
                actionableInsights={aiData.actionableInsights}
              />
            )}
          </>
        )}
      </div>
        </>
      ) : adminTab === 'travel-agents' ? (
        <UserManagementTab type="TRAVEL_AGENT" />
      ) : adminTab === 'admins' ? (
        <UserManagementTab type="ADMIN" />
      ) : (
        <FeedbackModeration />
      )}
    </div>
  );
}


