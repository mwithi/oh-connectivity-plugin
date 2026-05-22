import React, { useState } from 'react';
import ConnectivityBanner from '../ConnectivityBanner.jsx';

const MOCK_RESPONSES = {
  OK:      { status: 'OK',      message: 'Connection to https://conf.open-hospital.org/oh-conf.json successful' },
  TIMEOUT: { status: 'TIMEOUT', message: 'Connection to https://conf.open-hospital.org/oh-conf.json timed out' },
  ERROR:   { status: 'ERROR',   message: 'Connection to https://conf.open-hospital.org/oh-conf.json failed' },
  UNKNOWN: { status: 'UNKNOWN', message: 'Check not yet performed' },
};

export default function DevApp() {
  const [mock, setMock] = useState('UNKNOWN');

  // Override fetch to return mock data
  window.fetch = (url) => {
    if (url.includes('/connectivity')) {
      return Promise.resolve({
        ok: true,
        json: () => Promise.resolve(MOCK_RESPONSES[mock] ?? MOCK_RESPONSES.UNKNOWN),
      });
    }
    return Promise.reject(new Error('Not mocked: ' + url));
  };

  return (
    <div style={{ minHeight: '100vh', background: '#f0f2f5', fontFamily: 'sans-serif' }}>
      <div style={{ background: '#1a3a5c', color: 'white', padding: '10px 16px', fontSize: '14px' }}>
        <span style={{ fontWeight: 600 }}>Open Hospital</span>
        <span style={{ opacity: 0.5, margin: '0 8px' }}>›</span>
        <span style={{ opacity: 0.8 }}>Dashboard</span>
      </div>
      <div style={{ background: '#fffbe6', borderBottom: '1px dashed #faad14', padding: '2px 16px', fontSize: '11px', color: '#ad6800', fontFamily: 'monospace' }}>
        ↓ slot: <strong>header.banner</strong>
      </div>
      <ConnectivityBanner key={mock} />
      <div style={{ padding: '24px' }}>
        <div style={{ background: 'white', borderRadius: '8px', padding: '16px', boxShadow: '0 1px 3px rgba(0,0,0,0.1)' }}>
          <p style={{ margin: '0 0 12px', fontWeight: 600, fontSize: '13px', color: '#333' }}>Simulate status:</p>
          <div style={{ display: 'flex', gap: '8px' }}>
            {['OK','TIMEOUT','ERROR','UNKNOWN'].map(s => (
              <button key={s} onClick={() => setMock(s)} style={{
                padding: '6px 14px', borderRadius: '4px', border: '1px solid #ccc',
                background: mock === s ? '#1a3a5c' : 'white',
                color: mock === s ? 'white' : '#333', cursor: 'pointer', fontSize: '12px',
              }}>{s}</button>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
