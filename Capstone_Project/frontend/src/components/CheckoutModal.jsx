import React, { useState } from 'react';
import { X, CreditCard, Smartphone, Landmark, Wallet, CheckCircle2, AlertCircle, ShieldCheck } from 'lucide-react';
import api, { extractError } from '../api/client';
import { formatCurrency } from '../utils/format';
import { useAuth } from '../context/AuthContext';

export default function CheckoutModal({ event, existingBooking, onClose, onSuccess }) {
  const { user } = useAuth();
  const [step, setStep] = useState(existingBooking ? 'pay' : 'book');
  const [quantity, setQuantity] = useState(existingBooking?.quantity || 1);
  const [attendeeName, setAttendeeName] = useState(user?.fullName || '');
  const [booking, setBooking] = useState(existingBooking || null);
  const [paymentMethod, setPaymentMethod] = useState('UPI');
  const [paymentDetail, setPaymentDetail] = useState('student@okaxis');
  const [simulateFailure, setSimulateFailure] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [issuedTickets, setIssuedTickets] = useState([]);

  const unitPrice = Number(existingBooking?.unitPrice ?? event?.ticketPrice ?? 0);
  const totalAmount = unitPrice * (booking?.quantity || quantity);

  const handleBook = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
      const { data } = await api.post('/bookings', {
        eventId: event.id,
        quantity: Number(quantity),
        attendeeName,
      });
      setBooking(data);
      if (data.status === 'CONFIRMED') {
        setIssuedTickets(data.tickets || []);
        setStep('done');
        onSuccess?.(data);
      } else {
        setStep('pay');
      }
    } catch (err) {
      setError(extractError(err));
    } finally {
      setLoading(false);
    }
  };

  const handlePay = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
      const { data } = await api.post('/payments', {
        bookingId: booking.id,
        bookingReference: booking.bookingReference,
        eventId: booking.eventId,
        amount: booking.totalAmount,
        paymentMethod,
        paymentDetail,
        simulateFailure,
      });
      if (data.status === 'FAILED') {
        setError(data.failureReason || 'Payment failed. Uncheck simulate failure and retry.');
      } else {
        const confirmed = data.confirmedBooking;
        setIssuedTickets(confirmed?.tickets || []);
        setStep('done');
        onSuccess?.(confirmed || data);
      }
    } catch (err) {
      setError(extractError(err));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div className="modal" onClick={(e) => e.stopPropagation()}>
        <div className="modal-header">
          <div>
            <div style={{ fontWeight: 800, fontSize: '1.05rem' }}>
              {step === 'book' && 'Book Tickets'}
              {step === 'pay' && 'Secure Payment Checkout'}
              {step === 'done' && 'Booking Confirmed!'}
            </div>
            <div style={{ fontSize: '0.8rem', color: 'var(--ink-muted)' }}>
              {existingBooking?.eventTitle || event?.title}
            </div>
          </div>
          <button className="btn btn-secondary btn-sm btn-icon" onClick={onClose}><X size={16} /></button>
        </div>

        <div className="modal-body">
          {error && <div className="alert alert-error"><AlertCircle size={16} /> {error}</div>}

          {step === 'book' && (
            <form onSubmit={handleBook}>
              <div className="field">
                <label>Primary Attendee Name</label>
                <input className="input" value={attendeeName} onChange={(e) => setAttendeeName(e.target.value)} required />
              </div>
              <div className="field">
                <label>Number of Tickets (Available: {event.seatsAvailable})</label>
                <input
                  className="input"
                  type="number"
                  min={1}
                  max={Math.min(10, event.seatsAvailable)}
                  value={quantity}
                  onChange={(e) => setQuantity(e.target.value)}
                  required
                />
              </div>
              <div style={{ background: 'var(--surface-alt)', borderRadius: 12, padding: 14, marginBottom: 18 }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.88rem', marginBottom: 6 }}>
                  <span>Ticket Price × {quantity}</span>
                  <span>{formatCurrency(totalAmount)}</span>
                </div>
                <div style={{ display: 'flex', justifyContent: 'space-between', fontWeight: 800, fontSize: '1.05rem', borderTop: '1px solid var(--border)', paddingTop: 8 }}>
                  <span>Total Payable</span>
                  <span style={{ color: 'var(--primary)' }}>{formatCurrency(totalAmount)}</span>
                </div>
              </div>
              <button type="submit" className="btn btn-primary" style={{ width: '100%' }} disabled={loading}>
                {loading ? 'Reserving Seats...' : totalAmount === 0 ? 'Confirm Free Registration' : 'Proceed to Payment'}
              </button>
            </form>
          )}

          {step === 'pay' && booking && (
            <form onSubmit={handlePay}>
              <div className="alert alert-info">
                <ShieldCheck size={16} />
                Booking <strong>{booking.bookingReference}</strong> reserved — Pay <strong>{formatCurrency(booking.totalAmount)}</strong>
              </div>

              <div className="field">
                <label>Select Payment Method</label>
                <div style={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: 8 }}>
                  {[
                    { id: 'UPI', label: 'UPI', icon: Smartphone },
                    { id: 'CARD', label: 'Card', icon: CreditCard },
                    { id: 'NET_BANKING', label: 'Bank', icon: Landmark },
                    { id: 'WALLET', label: 'Wallet', icon: Wallet },
                  ].map(({ id, label, icon: Icon }) => (
                    <button
                      type="button"
                      key={id}
                      className={`btn btn-sm ${paymentMethod === id ? 'btn-primary' : 'btn-secondary'}`}
                      style={{ flexDirection: 'column', gap: 4, padding: '10px 6px' }}
                      onClick={() => {
                        setPaymentMethod(id);
                        setPaymentDetail(id === 'UPI' ? 'student@okaxis' : id === 'CARD' ? '4532 1234 5678 4242' : '');
                      }}
                    >
                      <Icon size={16} /> {label}
                    </button>
                  ))}
                </div>
              </div>

              <div className="field">
                <label>{paymentMethod === 'UPI' ? 'UPI ID' : paymentMethod === 'CARD' ? 'Card Number (Demo)' : 'Reference / Account'}</label>
                <input
                  className="input"
                  value={paymentDetail}
                  onChange={(e) => setPaymentDetail(e.target.value)}
                  placeholder={paymentMethod === 'UPI' ? 'name@okaxis' : '4532 •••• •••• 4242'}
                />
              </div>

              <label style={{ display: 'flex', alignItems: 'center', gap: 8, fontSize: '0.84rem', color: 'var(--ink-muted)', marginBottom: 16, cursor: 'pointer' }}>
                <input type="checkbox" checked={simulateFailure} onChange={(e) => setSimulateFailure(e.target.checked)} />
                Simulate gateway decline (test failure flow)
              </label>

              <button type="submit" className="btn btn-primary" style={{ width: '100%' }} disabled={loading}>
                {loading ? 'Processing Payment...' : `Pay ${formatCurrency(booking.totalAmount)} & Generate QR Pass`}
              </button>
            </form>
          )}

          {step === 'done' && (
            <div style={{ textAlign: 'center' }}>
              <CheckCircle2 size={46} color="#059669" style={{ margin: '0 auto 10px' }} />
              <h3 style={{ fontSize: '1.25rem', fontWeight: 800 }}>You're Registered!</h3>
              <p style={{ color: 'var(--ink-muted)', fontSize: '0.9rem', marginTop: 4, marginBottom: 16 }}>
                {issuedTickets.length} QR-code entry pass{issuedTickets.length === 1 ? '' : 'es'} issued for <strong>{booking?.bookingReference}</strong>.
              </p>

              {issuedTickets[0]?.qrCodeBase64 && (
                <div className="qr-pass" style={{ marginBottom: 16 }}>
                  <img src={issuedTickets[0].qrCodeBase64} alt="QR Pass" />
                  <div style={{ fontFamily: 'monospace', fontWeight: 700 }}>{issuedTickets[0].ticketCode}</div>
                </div>
              )}

              <button className="btn btn-primary" style={{ width: '100%' }} onClick={onClose}>
                View All Passes in My Tickets
              </button>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
