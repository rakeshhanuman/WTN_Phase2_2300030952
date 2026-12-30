import React, { useEffect, useState } from 'react';
import { QrCode, Calendar, MapPin, CreditCard, XCircle } from 'lucide-react';
import api, { extractError } from '../api/client';
import TicketPassModal from '../components/TicketPassModal';
import CheckoutModal from '../components/CheckoutModal';
import { formatCurrency, formatDateTime, statusBadgeClass } from '../utils/format';

export default function MyTicketsPage() {
  const [tab, setTab] = useState('tickets');
  const [tickets, setTickets] = useState([]);
  const [bookings, setBookings] = useState([]);
  const [payments, setPayments] = useState([]);
  const [selectedTicket, setSelectedTicket] = useState(null);
  const [retryBooking, setRetryBooking] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const [tRes, bRes, pRes] = await Promise.all([
        api.get('/tickets/my'),
        api.get('/bookings/my'),
        api.get('/payments/my'),
      ]);
      setTickets(tRes.data);
      setBookings(bRes.data);
      setPayments(pRes.data);
    } catch (err) {
      setError(extractError(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, []);

  const handleCancel = async (bookingRef) => {
    if (!window.confirm(`Cancel booking ${bookingRef}?`)) return;
    try {
      await api.post(`/bookings/${bookingRef}/cancel`);
      load();
    } catch (err) {
      setError(extractError(err));
    }
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">My Tickets &amp; Bookings</h1>
          <p className="page-subtitle">Present your QR-code entry pass at the venue check-in gate.</p>
        </div>
      </div>

      <div className="tabs">
        <button className={`tab ${tab === 'tickets' ? 'active' : ''}`} onClick={() => setTab('tickets')}>
          QR Entry Passes ({tickets.length})
        </button>
        <button className={`tab ${tab === 'bookings' ? 'active' : ''}`} onClick={() => setTab('bookings')}>
          Bookings ({bookings.length})
        </button>
        <button className={`tab ${tab === 'payments' ? 'active' : ''}`} onClick={() => setTab('payments')}>
          Payment Receipts ({payments.length})
        </button>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {loading ? (
        <div className="card card-body">Loading wallet...</div>
      ) : tab === 'tickets' ? (
        tickets.length === 0 ? (
          <div className="card card-body" style={{ textAlign: 'center', padding: 48, color: 'var(--ink-muted)' }}>
            No QR passes issued yet. Browse events to book your first conference ticket!
          </div>
        ) : (
          <div className="grid-3">
            {tickets.map((t) => (
              <div key={t.id} className="card card-body" style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                  <span className={`badge ${statusBadgeClass(t.status)}`}>{t.status}</span>
                  <span style={{ fontFamily: 'monospace', fontSize: '0.78rem', fontWeight: 700 }}>{t.ticketCode}</span>
                </div>
                <h3 style={{ fontWeight: 800, fontSize: '1.05rem' }}>{t.eventTitle}</h3>
                <div className="event-meta"><Calendar size={14} /> {formatDateTime(t.eventStartTime)}</div>
                <div className="event-meta"><MapPin size={14} /> {t.venue}, {t.city}</div>
                {t.qrCodeBase64 && (
                  <img
                    src={t.qrCodeBase64}
                    alt={t.ticketCode}
                    style={{ width: 132, height: 132, margin: '8px auto', borderRadius: 10, border: '1px solid var(--border)', padding: 4 }}
                  />
                )}
                <button className="btn btn-primary btn-sm" onClick={() => setSelectedTicket(t)}>
                  <QrCode size={15} /> Open Full Pass / Print
                </button>
              </div>
            ))}
          </div>
        )
      ) : tab === 'bookings' ? (
        <div className="card table-wrap">
          <table>
            <thead>
              <tr>
                <th>Reference</th>
                <th>Event</th>
                <th>Qty</th>
                <th>Total</th>
                <th>Status</th>
                <th>Created</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {bookings.map((b) => (
                <tr key={b.id}>
                  <td><strong>{b.bookingReference}</strong></td>
                  <td>{b.eventTitle}</td>
                  <td>{b.quantity}</td>
                  <td>{formatCurrency(b.totalAmount)}</td>
                  <td><span className={`badge ${statusBadgeClass(b.status)}`}>{b.status}</span></td>
                  <td>{formatDateTime(b.createdAt)}</td>
                  <td style={{ display: 'flex', gap: 6 }}>
                    {b.status === 'PENDING_PAYMENT' && (
                      <button className="btn btn-primary btn-sm" onClick={() => setRetryBooking(b)}>
                        <CreditCard size={13} /> Pay
                      </button>
                    )}
                    {b.status !== 'CANCELLED' && (
                      <button className="btn btn-danger btn-sm" onClick={() => handleCancel(b.bookingReference)}>
                        <XCircle size={13} /> Cancel
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      ) : (
        <div className="card table-wrap">
          <table>
            <thead>
              <tr>
                <th>Transaction Ref</th>
                <th>Booking</th>
                <th>Method</th>
                <th>Amount</th>
                <th>Status</th>
                <th>Time</th>
              </tr>
            </thead>
            <tbody>
              {payments.map((p) => (
                <tr key={p.id}>
                  <td style={{ fontFamily: 'monospace', fontWeight: 700 }}>{p.transactionRef}</td>
                  <td>{p.bookingReference}</td>
                  <td>{p.paymentMethod} <span style={{ color: 'var(--ink-muted)', fontSize: '0.78rem' }}>({p.paymentDetailMasked})</span></td>
                  <td>{formatCurrency(p.amount)}</td>
                  <td><span className={`badge ${statusBadgeClass(p.status)}`}>{p.status}</span></td>
                  <td>{formatDateTime(p.createdAt)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {selectedTicket && <TicketPassModal ticket={selectedTicket} onClose={() => setSelectedTicket(null)} />}
      {retryBooking && (
        <CheckoutModal
          existingBooking={retryBooking}
          onClose={() => { setRetryBooking(null); load(); }}
          onSuccess={() => load()}
        />
      )}
    </div>
  );
}
