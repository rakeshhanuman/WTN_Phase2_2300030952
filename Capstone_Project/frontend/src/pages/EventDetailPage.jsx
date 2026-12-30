import React, { useEffect, useState } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import { Calendar, MapPin, Users, ArrowLeft, Ticket, Building2, Tag } from 'lucide-react';
import api, { extractError } from '../api/client';
import { useAuth } from '../context/AuthContext';
import CheckoutModal from '../components/CheckoutModal';
import { formatCurrency, formatDateTime, statusBadgeClass } from '../utils/format';

export default function EventDetailPage() {
  const { id } = useParams();
  const { user } = useAuth();
  const navigate = useNavigate();
  const [event, setEvent] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [showCheckout, setShowCheckout] = useState(false);

  const load = async () => {
    setLoading(true);
    try {
      const { data } = await api.get(`/events/${id}`);
      setEvent(data);
    } catch (err) {
      setError(extractError(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { load(); }, [id]);

  if (loading) return <div className="card card-body" style={{ marginTop: 28 }}>Loading event details...</div>;
  if (error || !event) return <div className="alert alert-error" style={{ marginTop: 28 }}>{error || 'Event not found.'}</div>;

  const fillPct = event.capacity > 0 ? Math.min(100, Math.round((event.seatsBooked / event.capacity) * 100)) : 0;
  const tags = (event.tags || '').split(',').map((t) => t.trim()).filter(Boolean);

  const handleBookClick = () => {
    if (!user) {
      navigate('/auth', { state: { from: `/events/${id}` } });
      return;
    }
    setShowCheckout(true);
  };

  return (
    <div style={{ marginTop: 24 }}>
      <Link to="/" className="btn btn-secondary btn-sm" style={{ marginBottom: 16 }}>
        <ArrowLeft size={15} /> Back to Events
      </Link>

      <div className="card" style={{ overflow: 'hidden' }}>
        <img
          src={event.bannerUrl || 'https://images.unsplash.com/photo-1540575467063-178a50c2df87?auto=format&fit=crop&w=1400&q=80'}
          alt={event.title}
          style={{ width: '100%', height: 320, objectFit: 'cover' }}
        />
        <div className="card-body" style={{ padding: 28 }}>
          <div style={{ display: 'grid', gridTemplateColumns: '1.5fr 0.85fr', gap: 28, alignItems: 'start' }}>
            <div>
              <div style={{ display: 'flex', gap: 8, marginBottom: 12 }}>
                <span className="badge badge-primary">{event.category?.name}</span>
                <span className={`badge ${statusBadgeClass(event.status)}`}>{event.status}</span>
              </div>
              <h1 style={{ fontSize: '2rem', fontWeight: 800, letterSpacing: '-0.02em', marginBottom: 14 }}>{event.title}</h1>
              <p style={{ color: 'var(--ink-muted)', fontSize: '1rem', lineHeight: 1.7, marginBottom: 22 }}>
                {event.description}
              </p>

              <div className="grid-2" style={{ marginBottom: 20 }}>
                <div className="card" style={{ padding: 14, boxShadow: 'none', background: 'var(--surface-alt)' }}>
                  <div style={{ display: 'flex', alignItems: 'center', gap: 8, fontWeight: 700, fontSize: '0.88rem' }}>
                    <Calendar size={16} color="#4f46e5" /> Schedule
                  </div>
                  <div style={{ fontSize: '0.85rem', color: 'var(--ink-muted)', marginTop: 4 }}>
                    Starts: {formatDateTime(event.startTime)}<br />
                    Ends: {formatDateTime(event.endTime)}
                  </div>
                </div>
                <div className="card" style={{ padding: 14, boxShadow: 'none', background: 'var(--surface-alt)' }}>
                  <div style={{ display: 'flex', alignItems: 'center', gap: 8, fontWeight: 700, fontSize: '0.88rem' }}>
                    <MapPin size={16} color="#4f46e5" /> Venue
                  </div>
                  <div style={{ fontSize: '0.85rem', color: 'var(--ink-muted)', marginTop: 4 }}>
                    {event.venue}<br />{event.city}
                  </div>
                </div>
              </div>

              <div style={{ display: 'flex', alignItems: 'center', gap: 8, fontSize: '0.9rem', color: 'var(--ink-muted)', marginBottom: 16 }}>
                <Building2 size={16} /> Organized by <strong style={{ color: 'var(--ink)' }}>{event.organizerName}</strong> ({event.organizerEmail})
              </div>

              {tags.length > 0 && (
                <div style={{ display: 'flex', flexWrap: 'wrap', gap: 7, alignItems: 'center' }}>
                  <Tag size={14} color="#5b6478" />
                  {tags.map((tag) => (
                    <span key={tag} className="badge badge-neutral">#{tag}</span>
                  ))}
                </div>
              )}
            </div>

            <div className="card" style={{ padding: 22, background: 'var(--surface-alt)', boxShadow: 'none' }}>
              <div style={{ fontSize: '0.82rem', color: 'var(--ink-muted)', fontWeight: 600 }}>PASS PRICE</div>
              <div style={{ fontSize: '2.1rem', fontWeight: 800, color: 'var(--primary)', marginBottom: 16 }}>
                {formatCurrency(event.ticketPrice)}
              </div>

              <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.85rem', marginBottom: 6 }}>
                <span style={{ display: 'flex', alignItems: 'center', gap: 5 }}><Users size={15} /> Availability</span>
                <strong>{event.seatsAvailable} / {event.capacity} left</strong>
              </div>
              <div className="progress" style={{ marginBottom: 20 }}>
                <div style={{ width: `${fillPct}%` }} />
              </div>

              <button
                className="btn btn-primary"
                style={{ width: '100%', padding: '13px 18px' }}
                disabled={event.seatsAvailable === 0 || event.status === 'CANCELLED'}
                onClick={handleBookClick}
              >
                <Ticket size={18} />
                {event.status === 'CANCELLED'
                  ? 'Event Cancelled'
                  : event.seatsAvailable === 0
                  ? 'Sold Out'
                  : user
                  ? 'Book Tickets & Get QR Pass'
                  : 'Sign In to Book'}
              </button>

              <p style={{ fontSize: '0.78rem', color: 'var(--ink-muted)', textAlign: 'center', marginTop: 12 }}>
                Instant ZXing QR entry pass generated upon confirmation.
              </p>
            </div>
          </div>
        </div>
      </div>

      {showCheckout && (
        <CheckoutModal
          event={event}
          onClose={() => { setShowCheckout(false); load(); }}
          onSuccess={() => load()}
        />
      )}
    </div>
  );
}
