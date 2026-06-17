import { useState } from 'react';
import Navbar from '../components/Navbar';

const TABLE_HEADERS = [
  'Report name',
  'Travel agent name',
  'Date created',
  'Reporting period',
  'Destination',
  'Tour name',
  'Actions',
];

const SAMPLE_ROWS = [
  { name: 'Report #1',  agent: 'Stephanie Robel',   created: 'Jan 31, 2025', period: 'Jan 13, 2025 - Jan 18, 2025', destination: 'Punta Cana, Dominican Republic', tour: 'Tropical Caribe' },
  { name: 'Report #2',  agent: 'Jean Collier',       created: 'Jan 31, 2025', period: 'Jan 13, 2025 - Jan 18, 2025', destination: 'Punta Cana, Dominican Republic', tour: 'Tropical Caribe' },
  { name: 'Report #3',  agent: 'Jeannette Feeney',   created: 'Jan 31, 2025', period: 'Jan 13, 2025 - Jan 18, 2025', destination: 'Punta Cana, Dominican Republic', tour: 'Tropical Caribe' },
  { name: 'Report #4',  agent: 'Leslie Smitham',     created: 'Jan 31, 2025', period: 'Jan 13, 2025 - Jan 18, 2025', destination: 'Punta Cana, Dominican Republic', tour: 'Tropical Caribe' },
  { name: 'Report #5',  agent: 'Alfredo Hansen',     created: 'Jan 31, 2025', period: 'Jan 13, 2025 - Jan 18, 2025', destination: 'Punta Cana, Dominican Republic', tour: 'Tropical Caribe' },
  { name: 'Report #6',  agent: 'Shannon Robel',      created: 'Jan 31, 2025', period: 'Jan 13, 2025 - Jan 18, 2025', destination: 'Punta Cana, Dominican Republic', tour: 'Tropical Caribe' },
  { name: 'Report #7',  agent: 'Pat Hirthe',         created: 'Jan 31, 2025', period: 'Jan 13, 2025 - Jan 18, 2025', destination: 'Punta Cana, Dominican Republic', tour: 'Tropical Caribe' },
  { name: 'Report #8',  agent: 'Rosalie Mayer',      created: 'Jan 31, 2025', period: 'Jan 13, 2025 - Jan 18, 2025', destination: 'Punta Cana, Dominican Republic', tour: 'Tropical Caribe' },
  { name: 'Report #9',  agent: "Earnest O'Connell",  created: 'Jan 31, 2025', period: 'Jan 13, 2025 - Jan 18, 2025', destination: 'Punta Cana, Dominican Republic', tour: 'Tropical Caribe' },
  { name: 'Report #10', agent: 'Kelvin Fadel',       created: 'Jan 31, 2025', period: 'Jan 13, 2025 - Jan 18, 2025', destination: 'Punta Cana, Dominican Republic', tour: 'Tropical Caribe' },
];

export default function ReportsPage() {
  const [reportNameFilter, setReportNameFilter] = useState('');
  const [agentFilter, setAgentFilter] = useState('All');
  const [dateCreatedFilter, setDateCreatedFilter] = useState('');
  const [periodFilter, setPeriodFilter] = useState('');
  const [destinationFilter, setDestinationFilter] = useState('All');
  const [tourFilter, setTourFilter] = useState('All');

  const thStyle = {
    fontSize: 14,
    fontWeight: 800,
    color: '#0b3857',
    padding: '12px 16px',
    textAlign: 'left',
    borderBottom: '2px solid #d0e8f0',
    whiteSpace: 'nowrap',
  };

  const tdStyle = {
    fontSize: 14,
    fontWeight: 400,
    color: '#0b3857',
    padding: '12px 16px',
    borderBottom: '1px solid #e7f0f5',
  };

  const inputStyle = {
    fontSize: 14,
    fontWeight: 400,
    color: '#a2aeb9',
    padding: '8px 12px',
    border: '1px solid #d0e8f0',
    borderRadius: 6,
    width: '100%',
    outline: 'none',
    fontFamily: 'inherit',
  };

  return (
    <div style={{ minHeight: '100vh', backgroundColor: '#e7f9ff', fontFamily: 'Nunito, sans-serif' }}>
      <Navbar />

      <div style={{ maxWidth: 1360, margin: '0 auto', padding: '40px 40px' }}>

        {/* Header row */}
        <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: 32 }}>
          <h1 style={{ fontSize: 24, fontWeight: 700, color: '#0b3857', margin: 0 }}>
            All reports
          </h1>
          <button style={{
            fontSize: 14,
            fontWeight: 700,
            color: '#ffffff',
            backgroundColor: '#027eac',
            border: 'none',
            borderRadius: 6,
            padding: '10px 20px',
            cursor: 'pointer',
          }}>
            Generate report
          </button>
        </div>

        {/* Table */}
        <div style={{ backgroundColor: '#ffffff', borderRadius: 8, overflow: 'hidden' }}>
          <table style={{ width: '100%', borderCollapse: 'collapse' }}>
            <thead>
              <tr>
                {TABLE_HEADERS.map((h) => (
                  <th key={h} style={thStyle}>{h}</th>
                ))}
              </tr>
              {/* Filter row */}
              <tr style={{ backgroundColor: '#f5fbfd' }}>
                <td style={{ padding: '8px 16px' }}>
                  <input
                    style={inputStyle}
                    placeholder="Report name"
                    value={reportNameFilter}
                    onChange={(e) => setReportNameFilter(e.target.value)}
                  />
                </td>
                <td style={{ padding: '8px 16px' }}>
                  <span style={{ fontSize: 14, fontWeight: 400, color: '#0b3857' }}>All</span>
                </td>
                <td style={{ padding: '8px 16px' }}>
                  <input
                    style={inputStyle}
                    placeholder="Date created"
                    value={dateCreatedFilter}
                    onChange={(e) => setDateCreatedFilter(e.target.value)}
                  />
                </td>
                <td style={{ padding: '8px 16px' }}>
                  <input
                    style={inputStyle}
                    placeholder="Reporting period"
                    value={periodFilter}
                    onChange={(e) => setPeriodFilter(e.target.value)}
                  />
                </td>
                <td style={{ padding: '8px 16px' }}>
                  <span style={{ fontSize: 14, fontWeight: 400, color: '#0b3857' }}>All</span>
                </td>
                <td style={{ padding: '8px 16px' }}>
                  <input
                    style={inputStyle}
                    placeholder="Tropical Caribe"
                    value={tourFilter === 'All' ? '' : tourFilter}
                    onChange={(e) => setTourFilter(e.target.value || 'All')}
                  />
                </td>
                <td style={{ padding: '8px 16px' }} />
              </tr>
            </thead>
            <tbody>
              {SAMPLE_ROWS.map((row) => (
                <tr key={row.name}>
                  <td style={tdStyle}>{row.name}</td>
                  <td style={tdStyle}>{row.agent}</td>
                  <td style={tdStyle}>{row.created}</td>
                  <td style={tdStyle}>{row.period}</td>
                  <td style={tdStyle}>{row.destination}</td>
                  <td style={tdStyle}>{row.tour}</td>
                  <td style={tdStyle}>
                    <button style={{
                      fontSize: 14,
                      fontWeight: 700,
                      color: '#027eac',
                      background: 'none',
                      border: 'none',
                      cursor: 'pointer',
                      padding: 0,
                    }}>
                      Download
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>

      </div>
    </div>
  );
}
