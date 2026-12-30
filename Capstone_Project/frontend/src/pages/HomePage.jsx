import React, { useEffect, useState, useCallback } from 'react';
import { Link } from 'react-router-dom';
import { Search, MapPin, Calendar, Users, ArrowRight, Sparkles } from 'lucide-react';
import api, { extractError } from '../api/client';
import { formatCurrency, formatDateShort, statusBadgeClass } from '../utils/format';

export default function HomePage() {
  const [events, setEvents] = useState([]);
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const [q, setQ] = useState('');
  const [categoryId, setCategoryId] = useState('');
  const [city, setCity] = useState('');
  const [maxPrice, setMaxPrice] = useState('');

  const fetchCatalog = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const params = {};
      if (q.trim()) params.q = q.trim();
      if (categoryId) params.categoryId = categoryId;
      if (city) params.city = city;
      if (maxPrice !== '') params.maxPrice = maxPrice;

      const [evRes, catRes] = await Promise.all([
        api.get('/events', { params }),
        api.get('/categories'),
      ]);
      setEvents(evRes.data);
      setCategories(catRes.data);
    } catch (err) {
      setError(extractError(err));
    } finally {
      setLoading(false);
    }
  }, [q, categoryId, city, maxPrice]);

  useEffect(() => {
    const t = setTimeout(fetchCatalog, 180);
    return () => clearTimeout(t);
  }, [fetchCatalog]);

  const cities = ['Hyderabad', 'Bengaluru', 'Chennai', 'Pune', 'New Delhi', 'Mumbai'];
  const totalSeats = events.reduce((sum, e) => sum + (e.seatsAvailable || 0), 0);

  return (
    <div>
      <section className="hero">
        <div>
          <span className="hero-eyebrow"><Sparkles size={14} /> 7 Microservices • Kafka • QR Entry Passes</span>
          <h1>Discover Tech Conferences &amp; Book Instant QR Passes</h1>
          <p>
            From organizer event creation and student registration to secure payments, ZXing QR ticket passes,
            gate check-ins, and live attendance reporting — all in one unified platform.
          </p>
          <div style={{ display: 'flex', gap: 10, flexWrap: 'wrap' }}>
            <a href="#discover" className="btn btn-secondary" style={{ background: '#fff', color: '#1e1b4b' }}>
              Explore Events <ArrowRight size={16} />
            </a>
            <Link to="/auth" className="btn" style={{ background: 'rgba(255,255,255,0.16)', color: '#fff', borderColor: 'rgba(255,255,255,0.28)' }}>
              Create / Manage Events
            </Link>
          </div>
        </div>
        <div className="hero-stats">
          <div>
            <div className="hero-stat-val">{events.length}</div>
            <div className="hero-stat-lbl">Live Events</div>
          </div>
          <div>
            <div className="hero-stat-val">{categories.length}</div>
            <div className="hero-stat-lbl">Categories</div>
          </div>
          <div>
            <div className="hero-stat-val">{totalSeats}</div>
            <div className="hero-stat-lbl">Open Seats</div>
          </div>
          <div>
            <div className="hero-stat-val">Instant</div>
            <div className="hero-stat-lbl">QR Delivery</div>
          </div>
        </div>
      </section>

      <section id="discover">
        <div className="card filter-bar">
          <div className="search-wrap">
            <Search size={17} />
            <input
              className="input"
              placeholder="Search conferences, workshops, Kafka, React, hackathons..."
              value={q}
              onChange={(e) => setQ(e.target.value)}
            />
          </div>
          <select className="select" style={{ maxWidth: 180 }} value={city} onChange={(e) => setCity(e.target.value)}>
            <option value="">All Cities</option>
            {cities.map((c) => <option key={c} value={c}>{c}</option>)}
          </select>
          <select className="select" style={{ maxWidth: 180 }} value={maxPrice} onChange={(e) => setMaxPrice(e.target.value)}>
            <option value="">Any Price</option>
            <option value="0">Free Only</option>
            <option value="500">Up to ₹500</option>
            <option value="1000">Up to ₹1,000</option>
            <option value="2000">Up to ₹2,000</option>
          </select>
          {(q || categoryId || city || maxPrice !== '') && (
            <button
              className="btn btn-secondary"
              onClick={() => { setQ(''); setCategoryId(''); setCity(''); setMaxPrice(''); }}
            >
              Reset
            </button>
          )}
        </div>

        <div className="chip-row">
          <button className={`chip ${categoryId === '' ? 'active' : ''}`} onClick={() => setCategoryId('')}>
            All Categories
          </button>
          {categories.map((cat) => (
            <button
              key={cat.id}
              className={`chip ${String(categoryId) === String(cat.id) ? 'active' : ''}`}
              onClick={() => setCategoryId(String(cat.id))}
            >
              {cat.name}
            </button>
          ))}
        </div>

        {error && <div className="alert alert-error">{error}</div>}

        {loading ? (
          <div className="card card-body" style={{ textAlign: 'center', color: 'var(--ink-muted)' }}>
            Loading events from EventService...
          </div>
        ) : events.length === 0 ? (
          <div className="card card-body" style={{ textAlign: 'center', padding: 48 }}>
            <h3 style={{ fontWeight: 700, marginBottom: 6 }}>No events match your filters</h3>
            <p style={{ color: 'var(--ink-muted)', fontSize: '0.9rem' }}>Try clearing search terms or selecting another category.</p>
          </div>
        ) : (
          <div className="grid-3">
            {events.map((ev) => {
              const fillPct = ev.capacity > 0 ? Math.min(100, Math.round((ev.seatsBooked / ev.capacity) * 100)) : 0;
              return (
                <article key={ev.id} className="card event-card">
                  <img
                    className="event-img"
                    src={ev.bannerUrl || 'https://images.unsplash.com/photo-1540575467063-178a50c2df87?auto=format&fit=crop&w=1000&q=80'}
                    alt={ev.title}
                  />
                  <div className="card-body" style={{ display: 'flex', flexDirection: 'column', flex: 1 }}>
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 8 }}>
                      <span className="badge badge-primary" style={{ background: `${ev.category?.accentColor || '#4f46e5'}1a`, color: ev.category?.accentColor || '#4f46e5' }}>
                        {ev.category?.name}
                      </span>
                      <span className={`badge ${statusBadgeClass(ev.status)}`}>{ev.status}</span>
                    </div>

                    <h3 className="event-title">{ev.title}</h3>

                    <div style={{ display: 'grid', gap: 5, marginBottom: 12 }}>
                      <div className="event-meta"><Calendar size={14} /> {formatDateShort(ev.startTime)}</div>
                      <div className="event-meta"><MapPin size={14} /> {ev.venue}, {ev.city}</div>
                      <div className="event-meta"><Users size={14} /> {ev.seatsAvailable} / {ev.capacity} seats left</div>
                    </div>

                    <div className="progress" style={{ marginBottom: 14 }}>
                      <div style={{ width: `${fillPct}%` }} />
                    </div>

                    <div className="event-footer">
                      <span className="price">{formatCurrency(ev.ticketPrice)}</span>
                      <Link to={`/events/${ev.id}`} className="btn btn-primary btn-sm">
                        View &amp; Book <ArrowRight size={14} />
                      </Link>
                    </div>
                  </div>
                </article>
              );
            })}
          </div>
        )}
      </section>
    </div>
  );
}
