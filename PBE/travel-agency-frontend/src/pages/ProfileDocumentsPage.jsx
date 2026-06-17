import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import Navbar from '../components/Navbar';

const TABS = ['General information', 'Change password', 'Documents'];

export default function ProfileDocumentsPage() {
  const [activeTab, setActiveTab] = useState('Documents');
  const navigate = useNavigate();

  return (
    <div style={{ minHeight: '100vh', backgroundColor: '#e7f9ff', fontFamily: 'Nunito, sans-serif' }}>
      <Navbar />

      <div style={{ maxWidth: 1360, margin: '0 auto', padding: '40px 40px' }}>
        {/* Page heading */}
        <h1 style={{ fontSize: 32, fontWeight: 600, color: '#0b3857', marginBottom: 32 }}>
          My profile
        </h1>

        {/* Tab navigation */}
        <div style={{ display: 'flex', borderBottom: '2px solid #d0e8f0', marginBottom: 32 }}>
          {TABS.map((tab) => (
            <button
              key={tab}
              onClick={() => setActiveTab(tab)}
              style={{
                padding: '10px 24px',
                fontSize: 18,
                fontWeight: 700,
                color: activeTab === tab ? '#0b3857' : '#677883',
                background: 'none',
                border: 'none',
                borderBottom: activeTab === tab ? '3px solid #027eac' : '3px solid transparent',
                cursor: 'pointer',
                marginBottom: -2,
              }}
            >
              {tab}
            </button>
          ))}
        </div>

        {/* Documents tab content */}
        {activeTab === 'Documents' && (
          <div style={{ display: 'flex', flexDirection: 'column', gap: 32 }}>

            {/* Section heading */}
            <h2 style={{ fontSize: 24, fontWeight: 700, color: '#0b3857', margin: 0 }}>
              Documents
            </h2>

            {/* Passport photo page section */}
            <div style={{
              backgroundColor: '#ffffff',
              borderRadius: 8,
              padding: 24,
              display: 'flex',
              flexDirection: 'column',
              gap: 16,
            }}>
              <h3 style={{ fontSize: 18, fontWeight: 700, color: '#0b3857', margin: 0 }}>
                Passport photo page
              </h3>

              {/* Tourist passport upload row */}
              <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: 16 }}>
                <span style={{ fontSize: 14, fontWeight: 800, color: '#0b3857' }}>
                  Main tourist's passport (Johnson Doe)
                </span>
                <div style={{
                  flex: 1,
                  border: '2px dashed #a2aeb9',
                  borderRadius: 8,
                  padding: '16px 24px',
                  textAlign: 'center',
                  cursor: 'pointer',
                }}>
                  <span style={{ fontSize: 14, fontWeight: 700, color: '#0b3857' }}>
                    Click to upload or&nbsp;drag and drop
                  </span>
                  <br />
                  <span style={{ fontSize: 12, fontWeight: 400, color: '#666666' }}>
                    Supportive text
                  </span>
                </div>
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
                  Upload
                </button>
              </div>

              {/* Add tourist */}
              <button style={{
                alignSelf: 'flex-start',
                fontSize: 14,
                fontWeight: 700,
                color: '#027eac',
                background: 'none',
                border: '1px solid #027eac',
                borderRadius: 6,
                padding: '8px 16px',
                cursor: 'pointer',
              }}>
                Add tourist
              </button>
            </div>

            {/* Payment documents section */}
            <div style={{
              backgroundColor: '#ffffff',
              borderRadius: 8,
              padding: 24,
              display: 'flex',
              flexDirection: 'column',
              gap: 16,
            }}>
              <h3 style={{ fontSize: 18, fontWeight: 700, color: '#0b3857', margin: 0 }}>
                Payment documents confirmation
              </h3>

              <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: 16 }}>
                <span style={{ fontSize: 14, fontWeight: 800, color: '#0b3857' }}>
                  Payment receipt
                </span>
                <div style={{
                  flex: 1,
                  border: '2px dashed #a2aeb9',
                  borderRadius: 8,
                  padding: '16px 24px',
                  textAlign: 'center',
                  cursor: 'pointer',
                }}>
                  <span style={{ fontSize: 14, fontWeight: 700, color: '#0b3857' }}>
                    Click to upload or&nbsp;drag and drop
                  </span>
                  <br />
                  <span style={{ fontSize: 12, fontWeight: 400, color: '#666666' }}>
                    Supportive text
                  </span>
                </div>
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
                  Upload
                </button>
              </div>
            </div>

          </div>
        )}

        {/* Placeholder for other tabs */}
        {activeTab !== 'Documents' && (
          <div style={{ color: '#677883', fontSize: 16 }}>
            {activeTab} content
          </div>
        )}
      </div>
    </div>
  );
}
