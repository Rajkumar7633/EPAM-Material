const _BACKEND = import.meta.env.VITE_BACKEND_URL || 'http://localhost:8080';
const API_BASE = `${_BACKEND}/api/v1`;

function getAuthHeaders() {
  const token = localStorage.getItem('idToken') || sessionStorage.getItem('idToken') || '';
  return token ? { Authorization: `Bearer ${token}` } : {};
}

// ── Mock data (fallback when not logged-in as ADMIN or backend unreachable) ──

const MOCK_AGENT_ROWS = [
  {
    agentName: 'Lola Diaz', agentEmail: 'LolaDiaz@sparkl.com',
    periodStart: 'Jan 13, 2025', periodEnd: 'Jan 18, 2025',
    toursSold: 130, deltaToursPercent: '+10%',
    avgFeedbackRate: 4.5, minFeedbackRate: 3, deltaAvgFeedback: '+5%',
    revenueUsd: 246500, deltaRevenue: '+5%',
  },
  {
    agentName: 'Diana Rossi', agentEmail: 'DiRossi@sparkl.com',
    periodStart: 'Jan 13, 2025', periodEnd: 'Jan 18, 2025',
    toursSold: 128, deltaToursPercent: '-4%',
    avgFeedbackRate: 3.7, minFeedbackRate: 2, deltaAvgFeedback: '-10%',
    revenueUsd: 229120, deltaRevenue: '-3%',
  },
  {
    agentName: 'Mark Fisher', agentEmail: 'MarkFisher@sparkl.com',
    periodStart: 'Jan 13, 2025', periodEnd: 'Jan 18, 2025',
    toursSold: 138, deltaToursPercent: '+15%',
    avgFeedbackRate: 4.7, minFeedbackRate: 3, deltaAvgFeedback: '+10%',
    revenueUsd: 267820, deltaRevenue: '+10%',
  },
];

const MOCK_TOUR_ROWS = [
  {
    tourName: 'Tropical Caribe', country: 'Dominican Republic', city: 'Punta Cana',
    periodStart: 'Jan 13, 2025', periodEnd: 'Jan 18, 2025',
    toursSold: 254, deltaToursPercent: '+9%',
    avgFeedbackRate: 4.8, minFeedbackRate: 3, deltaAvgFeedback: '+5%',
    revenueUsd: 472650, deltaRevenue: '+5%',
  },
  {
    tourName: 'Garden Resort & SPA', country: 'Dominican Republic', city: 'Punta Cana',
    periodStart: 'Jan 13, 2025', periodEnd: 'Jan 18, 2025',
    toursSold: 179, deltaToursPercent: '-2%',
    avgFeedbackRate: 3.9, minFeedbackRate: 2, deltaAvgFeedback: '-10%',
    revenueUsd: 335730, deltaRevenue: '-3%',
  },
  {
    tourName: 'Haven Island', country: 'Dominican Republic', city: 'Barahona',
    periodStart: 'Jan 13, 2025', periodEnd: 'Jan 18, 2025',
    toursSold: 154, deltaToursPercent: '-6%',
    avgFeedbackRate: 4.3, minFeedbackRate: 3, deltaAvgFeedback: '-5%',
    revenueUsd: 298760, deltaRevenue: '-10%',
  },
];

// ── API call (falls back to mock when backend is unavailable) ─────────────────

export async function fetchReport({ reportType, periodStart, periodEnd, location } = {}) {
  try {
    const params = new URLSearchParams({ type: reportType || 'AGENT' });
    if (periodStart) params.set('periodStart', periodStart);
    if (periodEnd)   params.set('periodEnd',   periodEnd);
    if (location)    params.set('location',    location);

    const res = await fetch(`${API_BASE}/admin/reports?${params}`, {
      headers: { 'Content-Type': 'application/json', ...getAuthHeaders() },
    });
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    const data = await res.json();

    // Backend returns { agentRows: [...], tourRows: [...] }
    return {
      agentRows: data.agentRows || [],
      tourRows:  data.tourRows  || [],
    };
  } catch (e) {
    console.warn('fetchReport: backend unavailable, using mock data.', e.message);
    return { agentRows: MOCK_AGENT_ROWS, tourRows: MOCK_TOUR_ROWS };
  }
}

// ── AI analysis ──────────────────────────────────────────────────────────────

export async function analyzeReport({ reportType, periodStart, periodEnd, location } = {}) {
  const res = await fetch(`${API_BASE}/admin/reports/analyze`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', ...getAuthHeaders() },
    body: JSON.stringify({ reportType, periodStart, periodEnd, location }),
  });

  if (!res.ok) {
    throw new Error(`Analysis request failed (HTTP ${res.status})`);
  }

  const data = await res.json();

  if (data.analysisStatus === 'ERROR') {
    throw new Error(data.errorMessage || 'AI analysis returned an error');
  }

  return {
    summary:            data.summary            || '',
    keyTrends:          data.keyTrends          || [],
    anomalies:          data.anomalies          || [],
    actionableInsights: data.actionableInsights || [],
  };
}

// ── Client-side CSV export helpers ────────────────────────────────────────────

function escapeCell(v) {
  const s = String(v ?? '');
  return s.includes(',') || s.includes('"') || s.includes('\n')
    ? `"${s.replaceAll('"', '""')}"` : s;
}

function rowsToCsv(headers, rows) {
  const lines = [headers.map(escapeCell).join(',')];
  for (const r of rows) lines.push(r.map(escapeCell).join(','));
  return lines.join('\r\n');
}

export function downloadAgentCsv(rows, filename = 'agent-performance.csv') {
  const headers = [
    'Travel Agent', 'TA e-mail', 'Period start', 'Period end',
    'Tours sold', 'Delta tours sold %', 'Avg feedback', 'Min feedback',
    'Delta avg feedback %', 'Revenue (USD)', 'Delta revenue %',
  ];
  const data = rows.map((r) => [
    r.agentName, r.agentEmail, r.periodStart, r.periodEnd,
    r.toursSold, r.deltaToursPercent, r.avgFeedbackRate, r.minFeedbackRate,
    r.deltaAvgFeedback, r.revenueUsd, r.deltaRevenue,
  ]);
  triggerDownload(rowsToCsv(headers, data), filename, 'text/csv');
}

export function downloadTourCsv(rows, filename = 'sales-statistics.csv') {
  const headers = [
    'Tour name', 'Country', 'City', 'Period start', 'Period end',
    'Tours sold', 'Delta tours sold %', 'Avg feedback', 'Min feedback',
    'Delta avg feedback %', 'Revenue (USD)', 'Delta revenue %',
  ];
  const data = rows.map((r) => [
    r.tourName, r.country, r.city, r.periodStart, r.periodEnd,
    r.toursSold, r.deltaToursPercent, r.avgFeedbackRate, r.minFeedbackRate,
    r.deltaAvgFeedback, r.revenueUsd, r.deltaRevenue,
  ]);
  triggerDownload(rowsToCsv(headers, data), filename, 'text/csv');
}

function triggerDownload(content, filename, mimeType) {
  const blob = new Blob([content], { type: mimeType });
  const url  = URL.createObjectURL(blob);
  const a    = document.createElement('a');
  a.href = url; a.download = filename;
  document.body.appendChild(a); a.click();
  a.remove(); URL.revokeObjectURL(url);
}
