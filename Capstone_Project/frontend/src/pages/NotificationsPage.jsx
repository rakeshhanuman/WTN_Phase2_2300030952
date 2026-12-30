import React, { useEffect, useState } from 'react';
import { Bell, Check, Radio } from 'lucide-react';
import api, { extractError } from '../api/client';
import { useAuth } from '../context/AuthContext';
import { formatDateTime } from '../utils/format';

export default function NotificationsPage() {
  const { isOrganizer } = useAuth();
  const [scope, setScope] = useState('my');
  const [items, setItems] = useState([]);
  const [error, setError] = useState('');

  const load = async () => {
    try {
      const endpoint = scope === 'all' && isOrganizer ? '/notifications/all' : '/notifications/my';
      const { data } = await api.get(endpoint);
      setItems(data);
    } catch (err) {
      setError(extractError(err));
    }
  };

  useEffect(() => { load(); }, [scope]);

  const markRead = async (id) => {
    try {
      await api.patch(`/notifications/${id}/read`);
      load();
    } catch (err) {
      setError(extractError(err));
    }
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Notifications &amp; Kafka Event Log</h1>
          <p className="page-subtitle">Real-time notifications triggered by user, payment, ticket, and check-in Kafka topics.</p>
        </div>
        {isOrganizer && (
          <div style={{ display: 'flex', gap: 8 }}>
            <button className={`btn btn-sm ${scope === 'my' ? 'btn-primary' : 'btn-secondary'}`} onClick={() => setScope('my')}>My Inbox</button>
            <button className={`btn btn-sm ${scope === 'all' ? 'btn-primary' : 'btn-secondary'}`} onClick={() => setScope('all')}>All Platform Events</button>
          </div>
        )}
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      {items.length === 0 ? (
        <div className="card card-body" style={{ textAlign: 'center', padding: 48, color: 'var(--ink-muted)' }}>
          <Bell size={28} style={{ margin: '0 auto 10px', opacity: 0.45 }} />
          <div>No notifications logged yet. Book a ticket or run with Kafka enabled to see live event messages.</div>
        </div>
      ) : (
        <div style={{ display: 'grid', gap: 12 }}>
          {items.map((n) => (
            <div
              key={n.id}
              className="card card-body"
              style={{
                display: 'flex',
                justifyContent: 'space-between',
                alignItems: 'center',
                gap: 14,
                borderLeft: n.readFlag ? '1px solid var(--border)' : '4px solid var(--primary)',
              }}
            >
              <div>
                <div style={{ display: 'flex', alignItems: 'center', gap: 8, marginBottom: 4 }}>
                  <span className="badge badge-primary"><Radio size={11} /> {n.eventTopic}</span>
                  <span className="badge badge-neutral">{n.channel}</span>
                  <span style={{ fontSize: '0.78rem', color: 'var(--ink-muted)' }}>{n.recipientEmail} • {formatDateTime(n.createdAt)}</span>
                </div>
                <div style={{ fontWeight: 700 }}>{n.subject}</div>
                <div style={{ fontSize: '0.88rem', color: 'var(--ink-muted)', marginTop: 2 }}>{n.message}</div>
              </div>
              {!n.readFlag && (
                <button className="btn btn-secondary btn-sm" onClick={() => markRead(n.id)}>
                  <Check size={14} /> Mark Read
                </button>
              )}
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
