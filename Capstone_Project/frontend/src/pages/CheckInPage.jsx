import React, { useEffect, useState } from 'react';
import { QrCode, CheckCircle2, XCircle, ScanLine } from 'lucide-react';
import api, { extractError } from '../api/client';
import { formatDateTime } from '../utils/format';

export default function CheckInPage() {
  const [codeOrPayload, setCodeOrPayload] = useState('');
  const [gate, setGate] = useState('Main Gate A');
  const [result, setResult] = useState(null);
  const [recent, setRecent] = useState([]);
  const [loading, setLoading] = useState(false);

  const loadRecent = async () => {
    try {
      const { data } = await api.get('/checkins/recent');
      setRecent(data);
    } catch {
      // ignore initial empty load errors
    }
  };

  useEffect(() => { loadRecent(); }, []);

  const handleScan = async (e) => {
    e.preventDefault();
    if (!codeOrPayload.trim()) return;
    setLoading(true);
    setResult(null);
    try {
      const { data } = await api.post('/checkins/scan', {
        codeOrPayload: codeOrPayload.trim(),
        gate,
      });
      setResult({ ok: true, data });
      setCodeOrPayload('');
      loadRecent();
    } catch (err) {
      setResult({ ok: false, message: extractError(err) });
    } finally {
      setLoading(false);
    }
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Venue Check-In Desk</h1>
          <p className="page-subtitle">Scan or paste a ticket code / QR payload to validate entry and prevent duplicates.</p>
        </div>
      </div>

      <div className="grid-2" style={{ alignItems: 'start' }}>
        <div className="card card-body">
          <div style={{ display: 'flex', alignItems: 'center', gap: 10, marginBottom: 16 }}>
            <span className="brand-badge"><ScanLine size={19} /></span>
            <div>
              <h2 style={{ fontSize: '1.1rem', fontWeight: 800 }}>QR Ticket Scanner</h2>
              <div style={{ fontSize: '0.8rem', color: 'var(--ink-muted)' }}>Powered by CheckInService + Kafka</div>
            </div>
          </div>

          <form onSubmit={handleScan}>
            <div className="field">
              <label>Entry Gate</label>
              <select className="select" value={gate} onChange={(e) => setGate(e.target.value)}>
                <option value="Main Gate A">Main Gate A</option>
                <option value="Hall B Express">Hall B Express</option>
                <option value="Student Registration Desk">Student Registration Desk</option>
                <option value="VIP & Speakers Desk">VIP &amp; Speakers Desk</option>
              </select>
            </div>
            <div className="field">
              <label>Ticket Code or Full QR Payload</label>
              <input
                className="input"
                style={{ fontFamily: 'monospace', fontSize: '1rem', padding: '14px' }}
                placeholder="EVT-1-XXXXXXXX  or  EVENTPULSE|EVT-..."
                value={codeOrPayload}
                onChange={(e) => setCodeOrPayload(e.target.value)}
                autoFocus
                required
              />
            </div>
            <button type="submit" className="btn btn-primary" style={{ width: '100%', padding: '13px' }} disabled={loading}>
              <QrCode size={18} /> {loading ? 'Verifying Pass...' : 'Verify & Check In Attendee'}
            </button>
          </form>

          {result && (
            <div
              className={`alert ${result.ok ? 'alert-success' : 'alert-error'}`}
              style={{ marginTop: 18, padding: 18, alignItems: 'flex-start', flexDirection: 'column' }}
            >
              <div style={{ display: 'flex', alignItems: 'center', gap: 8, fontWeight: 800, fontSize: '1.05rem' }}>
                {result.ok ? <CheckCircle2 size={22} /> : <XCircle size={22} />}
                {result.ok ? 'ENTRY GRANTED' : 'ENTRY DENIED'}
              </div>
              {result.ok ? (
                <div style={{ fontSize: '0.88rem', lineHeight: 1.6 }}>
                  <strong>{result.data.attendeeName}</strong> ({result.data.attendeeEmail})<br />
                  Event: {result.data.eventTitle}<br />
                  Ticket: <code>{result.data.ticketCode}</code> • Gate: {result.data.gate}
                </div>
              ) : (
                <div style={{ fontSize: '0.88rem' }}>{result.message}</div>
              )}
            </div>
          )}
        </div>

        <div className="card table-wrap">
          <div style={{ padding: '16px 18px', borderBottom: '1px solid var(--border)', fontWeight: 800 }}>
            Recent Check-Ins ({recent.length})
          </div>
          {recent.length === 0 ? (
            <div style={{ padding: 32, textAlign: 'center', color: 'var(--ink-muted)', fontSize: '0.9rem' }}>
              No check-ins recorded yet.
            </div>
          ) : (
            <table>
              <thead>
                <tr>
                  <th>Attendee</th>
                  <th>Ticket</th>
                  <th>Gate</th>
                  <th>Time</th>
                </tr>
              </thead>
              <tbody>
                {recent.map((r) => (
                  <tr key={r.id}>
                    <td><strong>{r.attendeeName}</strong><div style={{ fontSize: '0.76rem', color: 'var(--ink-muted)' }}>{r.eventTitle}</div></td>
                    <td style={{ fontFamily: 'monospace', fontSize: '0.8rem' }}>{r.ticketCode}</td>
                    <td>{r.gate}</td>
                    <td style={{ fontSize: '0.8rem' }}>{formatDateTime(r.checkedInAt)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      </div>
    </div>
  );
}
