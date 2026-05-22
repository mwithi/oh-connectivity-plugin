import React, { useEffect, useState } from 'react';

const STATUS_CONFIG = {
  OK: {
    background: '#d4edda', border: '#28a745', color: '#155724',
    icon: '✅', text: 'OH server is connected to the internet — configuration endpoint reachable.',
  },
  TIMEOUT: {
    background: '#fff3cd', border: '#ffc107', color: '#856404',
    icon: '⏱️', text: 'OH server connectivity check timed out — internet may be slow or unreachable.',
  },
  ERROR: {
    background: '#f8d7da', border: '#dc3545', color: '#721c24',
    icon: '❌', text: 'OH server cannot reach the internet — configuration endpoint unreachable.',
  },
  UNKNOWN: {
    background: '#e2e3e5', border: '#6c757d', color: '#383d41',
    icon: '⋯', text: 'Checking connectivity…',
  },
};

export const id = 'connectivity';
export const dismissible = true;
export const priority = 10;
export const severity = 'success';

export default function ConnectivityBanner() {
  const [status, setStatus]     = useState('UNKNOWN');
  const [message, setMessage]   = useState('');
  const [checking, setChecking] = useState(false);

  const pluginId = 'org.isf.plugin.connectivity';
  const connectionKey = 'openHospitalConf';
  const apiBase = window.__OH_API_BASE__ ?? '/openhospital-api-0.1.0';
  const proxyPath = `/plugins/${pluginId}/proxy/${connectionKey}/oh-conf.json`;

  const fetchStatus = async () => {
    setChecking(true);
    const timeout = new AbortController();
    const timeoutId = window.setTimeout(() => timeout.abort(), 10000);

    try {
      const token = sessionStorage.getItem('token') ??
                    JSON.parse(sessionStorage.getItem('auth') ?? '{}')?.token;

      const res = await fetch(`${apiBase}${proxyPath}`, {
        method: 'GET',
        signal: timeout.signal,
        headers: {
          Accept: 'application/json',
          ...(token ? { Authorization: `Bearer ${token}` } : {}),
        },
      });

      if (res.ok) {
        setStatus('OK');
        setMessage('OH server can reach the Open Hospital configuration endpoint.');
      } else {
        setStatus('ERROR');
        setMessage(`Connectivity proxy returned HTTP ${res.status}.`);
      }
    } catch (error) {
      if (error?.name === 'AbortError') {
        setStatus('TIMEOUT');
        setMessage('Connectivity check timed out.');
      } else {
        setStatus('ERROR');
        setMessage('Could not reach OH API connectivity proxy.');
      }
    } finally {
      window.clearTimeout(timeoutId);
      setChecking(false);
    }
  };

  useEffect(() => { fetchStatus(); }, []);

  const cfg = STATUS_CONFIG[status] ?? STATUS_CONFIG.UNKNOWN;

  return (
    <div style={{
      background:   cfg.background,
      borderBottom: `2px solid ${cfg.border}`,
      color:        cfg.color,
      padding:      '6px 16px',
      fontSize:     '13px',
      display:      'flex',
      alignItems:   'center',
      gap:          '10px',
      fontFamily:   'sans-serif',
    }}>
      <span style={{ fontSize: '16px' }}>{cfg.icon}</span>
      <span style={{ flex: 1 }}>
        <strong>Connectivity:</strong>{' '}
        {message || cfg.text}
      </span>
      <button
        onClick={fetchStatus}
        disabled={checking}
        style={{
          background: 'transparent', border: `1px solid ${cfg.border}`,
          color: cfg.color, borderRadius: '4px', padding: '2px 10px',
          fontSize: '12px', cursor: checking ? 'wait' : 'pointer',
          opacity: checking ? 0.6 : 1,
        }}
      >
        {checking ? 'Checking…' : 'Re-check'}
      </button>
    </div>
  );
}
